package com.xadarr.backlight

import android.app.Activity
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.HandlerThread
import android.os.IBinder
import android.os.SystemClock
import com.xadarr.backlight.R

/** Start / stop the whole-screen backlight. Only ever runs where this device's own setting says so. */
object BacklightCapture {
    /** When the consent screen last actually opened. A start Android blocked (e.g. from the
     *  boot receiver before the background-start permission) doesn't count, so the next
     *  app open still tries. */
    @Volatile var consentOpenedAt = 0L

    /** Called on app start, at boot and when the setting is turned on: start if wanted and not running. */
    fun ensure(ctx: Context) {
        BacklightSettings.load(ctx)
        if (!BacklightSettings.enabled || BacklightSettings.host.isBlank() || BacklightService.running) return
        if (SystemClock.elapsedRealtime() - consentOpenedAt < 15_000) return   // it's up / just answered
        runCatching {
            ctx.startActivity(
                Intent(ctx, BacklightConsentActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_ANIMATION)
            )
        }
    }

    fun stop(ctx: Context) {
        runCatching { ctx.stopService(Intent(ctx, BacklightService::class.java)) }
    }

    /** Address or LED count changed. */
    fun reload(ctx: Context) {
        if (BacklightService.running) {
            runCatching { ctx.startService(Intent(ctx, BacklightService::class.java).setAction(BacklightService.ACTION_RELOAD)) }
        } else ensure(ctx)
    }

    fun toggle(ctx: Context) {
        BacklightSettings.setEnabled(ctx, !BacklightSettings.enabled)
        if (BacklightSettings.enabled) { consentOpenedAt = 0L; ensure(ctx) } else stop(ctx)
    }
}

/**
 * Android's "start screen capture?" step. Invisible once the PROJECT_MEDIA app-op is allowed for
 * Xadarr on that device (set once over adb), so it doesn't ask again after restarts.
 */
class BacklightConsentActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        BacklightCapture.consentOpenedAt = SystemClock.elapsedRealtime()
        val mpm = getSystemService(MediaProjectionManager::class.java)
        if (mpm == null) { finish(); return }
        @Suppress("DEPRECATION")
        startActivityForResult(mpm.createScreenCaptureIntent(), 1)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == RESULT_OK && data != null) {
            val i = Intent(this, BacklightService::class.java)
                .putExtra(BacklightService.EXTRA_CODE, resultCode)
                .putExtra(BacklightService.EXTRA_DATA, data)
            runCatching {
                if (Build.VERSION.SDK_INT >= 26) startForegroundService(i) else startService(i)
            }
        }
        finish()
        overridePendingTransition(0, 0)
    }
}

/** After a Shield restart, pick the backlight back up without opening Xadarr. */
class BacklightBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            BacklightCapture.ensure(context)
        }
    }
}

class BacklightService : Service() {
    companion object {
        @Volatile var running = false
        /** Show the test pattern instead of the screen until this uptime. */
        @Volatile var testUntil = 0L
        const val EXTRA_CODE = "code"
        const val EXTRA_DATA = "data"
        const val ACTION_RELOAD = "com.xadarr.backlight.RELOAD"
        private const val CHANNEL = "backlight"
        private const val NOTIF_ID = 4048
        private const val FRAME_MS = 33L
    }

    private var projection: MediaProjection? = null
    private var display: VirtualDisplay? = null
    private var reader: ImageReader? = null
    private var thread: HandlerThread? = null
    private var handler: Handler? = null
    @Volatile private var sender: DdpSender? = null
    @Volatile private var edges: EdgeSampler? = null
    private val frame = IntArray(W * H)
    private var raw = ByteArray(W * H * 4)
    private var haveFrame = false
    @Volatile private var screenOn = true
    /** The light's own on/off in WLED (Home Assistant's Family Room switch): off = stay quiet. */
    @Volatile private var stripOn = true
    /** WLED live override set (music mode from Home Assistant): don't send, don't switch it off. */
    @Volatile private var musicMode = false
    /** Something else (the phone's music app) is streaming to the strip: don't fight it. */
    private val otherSender get() = SystemClock.uptimeMillis() < otherSenderUntil
    /** Once the phone's Art-Net is seen, stay quiet this long after the last sighting: while we
     *  also send, WLED reports whichever packet came last, so polls catch the phone only some of
     *  the time and the two fought (white flicker during music, 2026-12-26). */
    @Volatile private var otherSenderUntil = 0L
    private var lastStateCheck = 0L
    private val stateExec = java.util.concurrent.Executors.newSingleThreadExecutor()

    private fun checkStripOn() = stateExec.execute { checkStripOnNow() }

    private fun checkStripOnNow() {
        val host = BacklightSettings.host
        run {
            runCatching {
                val c = java.net.URL("http://$host/json/state").openConnection() as java.net.HttpURLConnection
                c.connectTimeout = 1500; c.readTimeout = 1500
                val body = c.inputStream.bufferedReader().use { it.readText() }
                c.disconnect()
                Regex("\"on\"\\s*:\\s*(true|false)").find(body)?.groupValues?.get(1)?.let { stripOn = it == "true" }
                // WLED "live override" (lor 1/2): Home Assistant's music mode owns the strip.
                Regex("\"lor\"\\s*:\\s*(\\d+)").find(body)?.groupValues?.get(1)?.let { musicMode = it != "0" }
                // Another sender (the phone's music app sends Art-Net; we send DDP) has the strip:
                // step aside until it stops (WLED drops it after its realtime timeout).
                val ic = java.net.URL("http://$host/json/info").openConnection() as java.net.HttpURLConnection
                ic.connectTimeout = 1500; ic.readTimeout = 1500
                val info = ic.inputStream.bufferedReader().use { it.readText() }
                ic.disconnect()
                val live = Regex("\"live\"\\s*:\\s*(true|false)").find(info)?.groupValues?.get(1) == "true"
                val mode = Regex("\"lm\"\\s*:\\s*\"([^\"]*)\"").find(info)?.groupValues?.get(1) ?: ""
                if (live && mode.isNotEmpty() && !mode.startsWith("DDP")) otherSenderUntil = SystemClock.uptimeMillis() + 30_000
            }   // unreachable: keep the last answer
        }
    }

    private val screenRx = object : BroadcastReceiver() {
        override fun onReceive(c: Context, i: Intent) {
            screenOn = i.action != Intent.ACTION_SCREEN_OFF
            if (screenOn) wakeStrip() else sleepStrip()
        }
    }

    // TV off = strip off (Joe, 2026-12-25: "turned off but led is still on"). Back on when the
    // Shield wakes, but only if we were the ones who switched it off: a strip he turned off
    // himself (Home Assistant / Family Room switch) stays off.
    private val wePutToSleep get() = getSharedPreferences("xadarr_backlight_local", MODE_PRIVATE)

    private fun postOn(on: Boolean): Boolean = runCatching {
        val c = java.net.URL("http://${BacklightSettings.host}/json/state").openConnection() as java.net.HttpURLConnection
        c.connectTimeout = 2000; c.readTimeout = 2000
        c.requestMethod = "POST"; c.doOutput = true
        c.setRequestProperty("Content-Type", "application/json")
        c.outputStream.use { it.write("{\"on\":$on}".toByteArray()) }
        val ok = c.responseCode in 200..299
        c.disconnect()
        ok
    }.getOrDefault(false)

    private fun sleepStrip() = stateExec.execute {
        checkStripOnNow()
        if (stripOn && !musicMode && !otherSender && postOn(false)) {
            stripOn = false
            wePutToSleep.edit().putBoolean("we_turned_off", true).apply()
        }
    }

    // TV on = strip on, whoever turned it off (Joe, 2026-12-25: it stayed off after something else
    // switched it off). Except while HA's music mode holds the strip (live override).
    private fun wakeStrip() = stateExec.execute {
        checkStripOnNow()
        if (!musicMode && (stripOn || postOn(true))) {
            stripOn = true
            wePutToSleep.edit().putBoolean("we_turned_off", false).apply()
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        goForeground()
        if (projection != null) {
            if (intent?.action == ACTION_RELOAD) handler?.post { configure() }
            return START_NOT_STICKY
        }
        val code = intent?.getIntExtra(EXTRA_CODE, 0) ?: 0
        @Suppress("DEPRECATION")
        val data: Intent? = intent?.getParcelableExtra(EXTRA_DATA)
        BacklightSettings.load(this)
        if (data == null || !BacklightSettings.enabled || BacklightSettings.host.isBlank()) { stopSelf(); return START_NOT_STICKY }
        val mpm = getSystemService(MediaProjectionManager::class.java)
        val proj = runCatching { mpm?.getMediaProjection(code, data) }.getOrNull()
        if (proj == null) { stopSelf(); return START_NOT_STICKY }
        projection = proj
        val t = HandlerThread("xadarr-backlight").apply { start() }
        thread = t
        val h = Handler(t.looper)
        handler = h
        proj.registerCallback(object : MediaProjection.Callback() {
            override fun onStop() { stopSelf() }
        }, h)
        val r = ImageReader.newInstance(W, H, PixelFormat.RGBA_8888, 2)
        reader = r
        display = runCatching {
            proj.createVirtualDisplay("xadarr-backlight", W, H, resources.displayMetrics.densityDpi,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR, r.surface, null, h)
        }.getOrNull()
        if (display == null) { stopSelf(); return START_NOT_STICKY }
        registerReceiver(screenRx, IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF); addAction(Intent.ACTION_SCREEN_ON)
        })
        running = true
        screenOn = getSystemService(android.os.PowerManager::class.java)?.isInteractive != false
        if (screenOn) wakeStrip()   // started with the TV already on (boot, app update)
        if (screenOn) wakeStrip()   // started after a reboot with the strip still put to sleep by us
        h.post { configure(); h.post(tick) }
        return START_NOT_STICKY
    }

    private fun configure() {
        sender?.close()
        sender = DdpSender(BacklightSettings.host)
        edges = EdgeSampler(BacklightSettings.ledCount, BacklightSettings.layout)
        haveFrame = false
    }

    private val tick = object : Runnable {
        override fun run() {
            val h = handler ?: return
            val t0 = SystemClock.uptimeMillis()
            val now = SystemClock.uptimeMillis()
            if (screenOn && now - lastStateCheck > (if (otherSender) 3_000 else 1_000)) { lastStateCheck = now; checkStripOn() }
            if (screenOn && ((stripOn && !musicMode && !otherSender) || now < testUntil)) {
                readFrame()
                val e = edges
                // A still screen (launcher, paused) gives no new image: resend the last colours
                // anyway, or WLED times out of realtime and flips back to its own colour.
                val rev = BacklightSettings.reversed
                if (e != null && SystemClock.uptimeMillis() < testUntil) sender?.send(e.testPattern(rev))
                else if (haveFrame && e != null) sender?.send(e.output(rev))
            }
            h.postDelayed(this, (FRAME_MS - (SystemClock.uptimeMillis() - t0)).coerceAtLeast(5L))
        }
    }

    private fun readFrame() {
        val img = runCatching { reader?.acquireLatestImage() }.getOrNull() ?: return
        try {
            val plane = img.planes[0]
            val buf = plane.buffer
            val ps = plane.pixelStride
            val rs = plane.rowStride
            val w = minOf(W, img.width)
            val h = minOf(H, img.height)
            buf.rewind()
            if (raw.size < buf.remaining()) raw = ByteArray(buf.remaining())   // row padding
            val n = buf.remaining()
            buf.get(raw, 0, n)                      // one bulk copy, not 250k single reads
            for (y in 0 until h) {
                var o = y * rs
                if (o + (w - 1) * ps + 2 >= n) break
                for (x in 0 until w) {
                    frame[y * W + x] = ((raw[o].toInt() and 0xFF) shl 16) or
                        ((raw[o + 1].toInt() and 0xFF) shl 8) or (raw[o + 2].toInt() and 0xFF)
                    o += ps
                }
            }
        } finally {
            img.close()
        }
        edges?.update(frame)
        haveFrame = true
    }

    private fun goForeground() {
        val nm = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= 26 && nm?.getNotificationChannel(CHANNEL) == null) {
            nm?.createNotificationChannel(NotificationChannel(CHANNEL, "TV backlight", NotificationManager.IMPORTANCE_MIN))
        }
        val n = (if (Build.VERSION.SDK_INT >= 26) Notification.Builder(this, CHANNEL) else @Suppress("DEPRECATION") Notification.Builder(this))
            .setSmallIcon(R.drawable.ic_launcher)
            .setContentTitle("TV backlight")
            .setContentText("Strip follows the screen")
            .setOngoing(true)
            .build()
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(NOTIF_ID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION)
        } else startForeground(NOTIF_ID, n)
    }

    override fun onDestroy() {
        running = false
        handler?.removeCallbacksAndMessages(null)
        stateExec.shutdownNow()
        runCatching { unregisterReceiver(screenRx) }
        runCatching { display?.release() }
        runCatching { reader?.close() }
        runCatching { projection?.stop() }
        val s = sender
        val t = thread
        // Socket close off the main thread; then let the capture thread go.
        Thread { s?.close(); t?.quitSafely() }.start()
        projection = null
        super.onDestroy()
    }
}
