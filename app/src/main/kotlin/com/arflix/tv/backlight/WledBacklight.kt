package com.arflix.tv.backlight

import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.os.SystemClock
import android.view.PixelCopy
import android.view.SurfaceView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.Player
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import kotlin.coroutines.resume
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * TV backlight follows the picture (Joe, 2026-12-24: WLED strip behind the living-room LG).
 *
 * While Xadarr's own player is playing, ~30 times a second: copy the video surface into a tiny
 * bitmap (PixelCopy), average the left / top / right edges, and send one colour per LED to WLED
 * over DDP (UDP 4048). Paused, stopped or left the player = stop sending; WLED drops out of
 * realtime mode by itself after its timeout and Home Assistant's colour comes back.
 *
 * Strip layout assumed: starts bottom-left, up the left side, across the top, down the right
 * side, no bottom edge. Sides are split by a 16:9 screen's proportions.
 *
 * Per device ONLY: kept in its own SharedPreferences file, never in the settings DataStore, so
 * the cloud/LAN sync snapshot can't carry it to other TVs or phones. Off and blank by default;
 * nothing looks for a strip on its own.
 */
object BacklightSettings {
    private const val PREFS = "xadarr_backlight_local"
    const val DEFAULT_LEDS = 213

    var enabled by mutableStateOf(false); private set
    var host by mutableStateOf(""); private set
    var ledCount by mutableIntStateOf(DEFAULT_LEDS); private set
    private var loaded = false

    private fun prefs(ctx: Context) = ctx.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun load(ctx: Context) {
        if (loaded) return
        val p = prefs(ctx)
        enabled = p.getBoolean("enabled", false)
        host = p.getString("host", "") ?: ""
        ledCount = p.getInt("leds", DEFAULT_LEDS)
        loaded = true
    }

    fun setEnabled(ctx: Context, on: Boolean) {
        load(ctx); enabled = on
        prefs(ctx).edit().putBoolean("enabled", on).apply()
    }

    fun setHost(ctx: Context, value: String) {
        load(ctx)
        host = value.trim().removePrefix("http://").removePrefix("https://").substringBefore('/').substringBefore(':')
        prefs(ctx).edit().putString("host", host).apply()
    }

    /** Returns false for a bad number (kept as it was). */
    fun setLedCount(ctx: Context, value: String): Boolean {
        load(ctx)
        val n = value.trim().toIntOrNull()?.takeIf { it in 3..2000 } ?: return false
        ledCount = n
        prefs(ctx).edit().putInt("leds", n).apply()
        return true
    }

    fun summary(): String = when {
        !enabled -> "Off"
        host.isBlank() -> "On · no address"
        else -> "On"
    }
}

/** Live TV's video view, with the backlight attached (its own composable: LiveTvScreen must stay small). */
@Composable
fun BacklitPlayerView(player: Player?, modifier: Modifier = Modifier) {
    val target = remember { BacklightTarget() }
    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                this.player = player
                useController = false
                setKeepContentOnPlayerReset(true)
                target.view = this
            }
        },
        update = { it.player = player },
        modifier = modifier,
    )
    BacklightSync(player, target)
}

@Stable
class BacklightTarget {
    var view by mutableStateOf<PlayerView?>(null)
}

@Composable
fun BacklightSync(player: Player?, target: BacklightTarget) {
    val ctx = LocalContext.current
    remember { BacklightSettings.load(ctx) }
    val view = target.view
    if (!BacklightSettings.enabled || BacklightSettings.host.isBlank() || player == null || view == null) return
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return
    var playing by remember(player) { mutableStateOf(player.isPlaying) }
    DisposableEffect(player) {
        val l = object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) { playing = isPlaying }
        }
        player.addListener(l)
        playing = player.isPlaying
        onDispose { player.removeListener(l) }
    }
    if (!playing) return
    val host = BacklightSettings.host
    val leds = BacklightSettings.ledCount
    LaunchedEffect(view, host, leds) { runBacklight(view, host, leds) }
}

private const val W = 96
private const val H = 54
private const val FRAME_MS = 33L

private suspend fun runBacklight(view: PlayerView, host: String, leds: Int) {
    val thread = HandlerThread("xadarr-backlight").apply { start() }
    val handler = Handler(thread.looper)
    val sender = DdpSender(host)
    // Not recycled on exit: a copy may still be in flight when the effect is cancelled.
    val bmp = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888)
    val edges = EdgeSampler(leds)
    try {
        while (kotlin.coroutines.coroutineContext.isActive) {
            val t0 = SystemClock.uptimeMillis()
            val sv = view.videoSurfaceView as? SurfaceView
            if (sv != null && sv.width > 0 && sv.holder.surface?.isValid == true && copyFrame(sv, bmp, handler)) {
                withContext(Dispatchers.IO) {
                    edges.update(bmp)
                    sender.send(edges.bytes)
                }
            }
            delay((FRAME_MS - (SystemClock.uptimeMillis() - t0)).coerceAtLeast(5L))
        }
    } finally {
        thread.quitSafely()
        withContext(kotlinx.coroutines.NonCancellable + Dispatchers.IO) { sender.close() }
    }
}

@androidx.annotation.RequiresApi(Build.VERSION_CODES.N)
private suspend fun copyFrame(sv: SurfaceView, bmp: Bitmap, handler: Handler): Boolean =
    suspendCancellableCoroutine { cont ->
        try {
            PixelCopy.request(sv, bmp, { r -> if (cont.isActive) cont.resume(r == PixelCopy.SUCCESS) }, handler)
        } catch (_: Throwable) {   // surface gone between the check and the call
            if (cont.isActive) cont.resume(false)
        }
    }

/**
 * Edge colours for a U-shaped strip: left (bottom->top), top (left->right), right (top->bottom).
 * Skips letterbox / pillarbox bars so a 2.39:1 movie lights the top from the picture, not the bar.
 */
private class EdgeSampler(private val n: Int) {
    private val nTop = (n * 16.0 / (16 + 9 + 9)).roundToInt().coerceIn(1, n - 2)
    private val nLeft = (n - nTop) / 2
    private val nRight = n - nTop - nLeft
    private val px = IntArray(W * H)
    private val smooth = FloatArray(n * 3)
    val bytes = ByteArray(n * 3)

    fun update(bmp: Bitmap) {
        bmp.getPixels(px, 0, W, 0, 0, W, H)
        val top = bar(rows = true, fromStart = true)
        val bottom = H - 1 - bar(rows = true, fromStart = false)
        val left = bar(rows = false, fromStart = true)
        val right = W - 1 - bar(rows = false, fromStart = false)
        if (bottom - top < 8 || right - left < 8) { fill(0, n, 0, 0, 0); return }
        val dx = max(3, (right - left + 1) / 16)   // sample depth into the picture
        val dy = max(3, (bottom - top + 1) / 9)
        val ch = (bottom - top + 1).toFloat()
        val cw = (right - left + 1).toFloat()
        var led = 0
        for (i in 0 until nLeft) {                 // bottom -> top
            val y0 = bottom + 1 - ((i + 1) * ch / nLeft)
            val y1 = bottom + 1 - (i * ch / nLeft)
            put(led++, left, left + dx, y0, y1, vertical = true)
        }
        for (i in 0 until nTop) {                  // left -> right
            val x0 = left + i * cw / nTop
            val x1 = left + (i + 1) * cw / nTop
            put(led++, top, top + dy, x0, x1, vertical = false)
        }
        for (i in 0 until nRight) {                // top -> bottom
            val y0 = top + i * ch / nRight
            val y1 = top + (i + 1) * ch / nRight
            put(led++, right - dx, right, y0, y1, vertical = true)
        }
    }

    /** Rows (or columns) of near-black bar at one edge, up to a quarter of the picture. */
    private fun bar(rows: Boolean, fromStart: Boolean): Int {
        val len = if (rows) H else W
        val across = if (rows) W else H
        var count = 0
        while (count < len / 4) {
            val line = if (fromStart) count else len - 1 - count
            var bright = 0
            for (k in 0 until across) {
                val c = if (rows) px[line * W + k] else px[k * W + line]
                bright = max(bright, max((c shr 16) and 0xFF, max((c shr 8) and 0xFF, c and 0xFF)))
            }
            if (bright > 22) break
            count++
        }
        return count
    }

    /** Average a band: a0..a1 across the depth, s0 to s1 along the edge (widened for overlap). */
    private fun put(led: Int, a0: Int, a1: Int, s0: Float, s1: Float, vertical: Boolean) {
        val pad = (s1 - s0) * 0.5f
        val lim = if (vertical) H - 1 else W - 1
        val b0 = (s0 - pad).toInt().coerceIn(0, lim)
        val b1 = (s1 + pad).toInt().coerceIn(b0, lim)
        val d0 = min(a0, a1).coerceIn(0, if (vertical) W - 1 else H - 1)
        val d1 = max(a0, a1).coerceIn(d0, if (vertical) W - 1 else H - 1)
        var r = 0; var g = 0; var b = 0; var cnt = 0
        for (s in b0..b1) for (d in d0..d1) {
            val c = if (vertical) px[s * W + d] else px[d * W + s]
            r += (c shr 16) and 0xFF; g += (c shr 8) and 0xFF; b += c and 0xFF; cnt++
        }
        if (cnt == 0) cnt = 1
        var tr = r / cnt; var tg = g / cnt; var tb = b / cnt
        if (max(tr, max(tg, tb)) < 14) { tr = 0; tg = 0; tb = 0 }   // near-black: off, not dim grey
        blend(led, tr, tg, tb)
    }

    private fun fill(from: Int, to: Int, r: Int, g: Int, b: Int) { for (i in from until to) blend(i, r, g, b) }

    /** Light smoothing: ~60 ms to settle at 30 fps, so cuts still feel instant but nothing flickers. */
    private fun blend(led: Int, r: Int, g: Int, b: Int) {
        val o = led * 3
        smooth[o] += (r - smooth[o]) * 0.5f
        smooth[o + 1] += (g - smooth[o + 1]) * 0.5f
        smooth[o + 2] += (b - smooth[o + 2]) * 0.5f
        bytes[o] = smooth[o].roundToInt().coerceIn(0, 255).toByte()
        bytes[o + 1] = smooth[o + 1].roundToInt().coerceIn(0, 255).toByte()
        bytes[o + 2] = smooth[o + 2].roundToInt().coerceIn(0, 255).toByte()
    }
}

/** WLED realtime over DDP (UDP 4048). RGB order; WLED reorders for the strip (GRB) itself. */
private class DdpSender(private val host: String) {
    private var socket: DatagramSocket? = null
    private var addr: InetAddress? = null
    private var seq = 0
    private var failedAt = 0L

    fun send(rgb: ByteArray) {
        val now = SystemClock.uptimeMillis()
        if (failedAt != 0L && now - failedAt < 5_000) return   // bad address: retry every 5 s, not every frame
        try {
            val a = addr ?: InetAddress.getByName(host).also { addr = it }
            val s = socket ?: DatagramSocket().also { socket = it }
            seq = seq % 15 + 1
            var off = 0
            while (off < rgb.size) {
                val len = min(1440, rgb.size - off)
                val last = off + len >= rgb.size
                val pkt = ByteArray(10 + len)
                pkt[0] = (0x40 or if (last) 0x01 else 0).toByte()   // version 1, push on the last packet
                pkt[1] = seq.toByte()
                pkt[2] = 0x0B                                        // RGB, 8 bits per channel
                pkt[3] = 0x01                                        // display
                pkt[4] = (off ushr 24).toByte(); pkt[5] = (off ushr 16).toByte()
                pkt[6] = (off ushr 8).toByte(); pkt[7] = off.toByte()
                pkt[8] = (len ushr 8).toByte(); pkt[9] = len.toByte()
                System.arraycopy(rgb, off, pkt, 10, len)
                s.send(DatagramPacket(pkt, pkt.size, a, 4048))
                off += len
            }
            failedAt = 0L
        } catch (_: Exception) {
            failedAt = now
            addr = null
        }
    }

    fun close() { runCatching { socket?.close() }; socket = null }
}
