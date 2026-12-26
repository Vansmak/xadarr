package com.xadarr.backlight

import android.content.Context
import android.os.SystemClock
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Xadarr Backlight: the WLED strip behind the TV follows the screen (Joe, 2026-12-24/25).
 * Its own small app since 2026-12-25 (was inside Xadarr v2.80-2.81), installed only on the
 * living-room Shield, so no other device ever drives the strip and changes build in a minute.
 *
 * BacklightService mirrors the whole screen into a small image (MediaProjection) ~30 times a
 * second, averages the left / top / right edges and sends one colour per LED to WLED over DDP
 * (UDP 4048). Screen off = stop sending; WLED drops out of realtime by itself and Home
 * Assistant's colour comes back. Protected video (Prime, Netflix) captures as black.
 *
 * Strip layout assumed: starts bottom-left, up the left side, across the top, down the right
 * side, no bottom edge. Sides are split by a 16:9 screen's proportions.
 * Off and blank until set; nothing looks for a strip on its own.
 */
object BacklightSettings {
    private const val PREFS = "xadarr_backlight_local"
    const val DEFAULT_LEDS = 213

    @Volatile var enabled = false; private set
    @Volatile var host = ""; private set
    @Volatile var ledCount = DEFAULT_LEDS; private set
    /** Strip wired the other way round: starts bottom-right, up the right, across, down the left. */
    @Volatile var reversed = false; private set
    /** LEDs to slide the picture counter-clockwise (left side down, top leftward); fixes corners that land late. */
    @Volatile var shift = 0; private set
    /** Measured LEDs per stretch, clockwise from bottom-left: left, top-left corner, top, top-right corner,
     *  right. Null = guess from a 16:9 screen. Joe counted 55 / 0 (wire gap) / 90 / ~3 folded / 59. */
    @Volatile var layout: IntArray? = null; private set
    /** Corner LEDs stay off (folded LEDs face odd ways). Joe 2026-12-26: try the fold dark. */
    @Volatile var darkCorners = false; private set
    private var loaded = false

    private fun prefs(ctx: Context) = ctx.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun load(ctx: Context) {
        if (loaded) return
        val p = prefs(ctx)
        enabled = p.getBoolean("enabled", false)
        host = p.getString("host", "") ?: ""
        ledCount = p.getInt("leds", DEFAULT_LEDS)
        reversed = p.getBoolean("reversed", false)
        shift = p.getInt("shift", 0)
        layout = parseLayout(p.getString("layout", "") ?: "")
        darkCorners = p.getBoolean("dark_corners", false)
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

    fun setReversed(ctx: Context, on: Boolean) {
        load(ctx); reversed = on
        prefs(ctx).edit().putBoolean("reversed", on).apply()
    }

    fun setShift(ctx: Context, value: Int) {
        load(ctx); shift = value.coerceIn(-20, 20)
        prefs(ctx).edit().putInt("shift", shift).apply()
    }

    fun setDarkCorners(ctx: Context, on: Boolean) {
        load(ctx); darkCorners = on
        prefs(ctx).edit().putBoolean("dark_corners", on).apply()
    }

    fun parseLayout(v: String): IntArray? =
        v.split(',').map { it.trim().toIntOrNull() ?: return null }.takeIf { it.size == 5 && it.all { n -> n >= 0 } && it.sum() >= 3 }
            ?.toIntArray()

    /** Blank clears it (back to the 16:9 guess). */
    fun setLayout(ctx: Context, v: String) {
        load(ctx); layout = parseLayout(v)
        prefs(ctx).edit().putString("layout", layout?.joinToString(",") ?: "").apply()
    }

    fun summary(): String = when {
        !enabled -> "Off"
        host.isBlank() -> "On · no address"
        else -> "On"
    }
}

// 384x216: big enough that each LED averages 100+ pixels. At 96x54 the GPU's downscale picked a
// few raw pixels per LED and film grain made the strip flicker (Joe, Project Hail Mary, 2026-12-25).
internal const val W = 384
internal const val H = 216

/**
 * Edge colours for a U-shaped strip: left (bottom->top), top (left->right), right (top->bottom).
 * Skips letterbox / pillarbox bars so a 2.39:1 movie lights the top from the picture, not the bar.
 */
internal class EdgeSampler(private val wire: Int, layout: IntArray? = null) {
    /** LEDs that show the picture; the wire may be longer (extra LEDs at the strip's end stay dark). */
    private val n = layout?.sum()?.coerceAtMost(wire) ?: wire
    private val nTop = layout?.get(2) ?: (n * 16.0 / (16 + 9 + 9)).roundToInt().coerceIn(1, n - 2)
    private val nLeft = layout?.get(0) ?: ((n - nTop) / 2)
    private val nTL = layout?.get(1) ?: 0
    private val nTR = layout?.get(3) ?: 0
    private val nRight = n - nTop - nLeft - nTL - nTR
    private val oriented = ByteArray(wire * 3)

    /** What goes on the wire: [bytes] in the strip's own order. */
    fun output(reversed: Boolean): ByteArray = orient(bytes, reversed)

    /** Logical (clockwise from bottom-left) colours -> strip order, slid by [BacklightSettings.shift]. */
    private fun orient(src: ByteArray, reversed: Boolean): ByteArray {
        val k = BacklightSettings.shift
        if (!reversed && k == 0 && n == wire) return src
        for (i in 0 until n) {
            val logical = if (reversed) n - 1 - i else i
            val b = (logical + k).coerceIn(0, n - 1) * 3
            val a = i * 3
            oriented[a] = src[b]; oriented[a + 1] = src[b + 1]; oriented[a + 2] = src[b + 2]
        }
        return oriented
    }

    /** Left red, top green, right blue (as the screen sees them), first LED of the strip white. */
    fun testPattern(reversed: Boolean): ByteArray {
        val t = ByteArray(n * 3)
        for (i in 0 until n) {
            // Corner LEDs: top-left yellow, top-right cyan, so a fold shows up.
            val a = nLeft; val b = a + nTL; val c = b + nTop; val d = c + nTR
            val corner = if (BacklightSettings.darkCorners) 0 else 0xC0
            val (r, g, bl) = when { i < a -> Triple(0xC0, 0, 0); i < b -> Triple(corner, corner, 0)
                i < c -> Triple(0, 0xC0, 0); i < d -> Triple(0, corner, corner); else -> Triple(0, 0, 0xC0) }
            t[i * 3] = r.toByte(); t[i * 3 + 1] = g.toByte(); t[i * 3 + 2] = bl.toByte()
        }
        val out = orient(t, reversed).copyOf()
        out[0] = 0xFF.toByte(); out[1] = 0xFF.toByte(); out[2] = 0xFF.toByte()
        // Last LED white too: if it isn't at the very end of the strip, the LED count is wrong.
        val e = (n - 1) * 3
        out[e] = 0xFF.toByte(); out[e + 1] = 0xFF.toByte(); out[e + 2] = 0xFF.toByte()
        return out
    }
    private var px = IntArray(0)
    private val bars = Array(4) { Steady() }

    private class Steady {
        var value = 0; private var cand = 0; private var count = 0
        fun settle(v: Int): Int {
            if (kotlin.math.abs(v - value) <= 2) { count = 0; return value }
            if (kotlin.math.abs(v - cand) <= 2) count++ else { cand = v; count = 1 }
            if (count >= 30) { value = cand; count = 0 }
            return value
        }
    }
    private val smooth = FloatArray(n * 3)
    val bytes = ByteArray(n * 3)

    /** [frame]: W x H pixels, 0xRRGGBB. */
    fun update(frame: IntArray) {
        px = frame
        // Black bars move only after holding ~1 s: in dark scenes the detection flips frame to
        // frame, and the sampled band jumping with it flickered the strip.
        val top = bars[0].settle(bar(rows = true, fromStart = true))
        val bottom = H - 1 - bars[1].settle(bar(rows = true, fromStart = false))
        val left = bars[2].settle(bar(rows = false, fromStart = true))
        val right = W - 1 - bars[3].settle(bar(rows = false, fromStart = false))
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
        val dark = BacklightSettings.darkCorners
        for (i in 0 until nTL) if (dark) blend(led++, 0, 0, 0) else put(led++, left, left + dx, top.toFloat(), (top + dy).toFloat(), vertical = true)   // corner
        for (i in 0 until nTop) {                  // left -> right
            val x0 = left + i * cw / nTop
            val x1 = left + (i + 1) * cw / nTop
            put(led++, top, top + dy, x0, x1, vertical = false)
        }
        for (i in 0 until nTR) if (dark) blend(led++, 0, 0, 0) else put(led++, right - dx, right, top.toFloat(), (top + dy).toFloat(), vertical = true)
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
        val pad = (s1 - s0) * 1.0f   // wide overlap: neighbouring LEDs blend into a soft gradient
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

    /** Smoothing: ~0.6 s to settle at 30 fps (Joe: 0.3 was too jumpy); a gentle fade, not a flash. */
    private val K = 0.15f
    private fun blend(led: Int, r: Int, g: Int, b: Int) {
        val o = led * 3
        smooth[o] += (r - smooth[o]) * K
        smooth[o + 1] += (g - smooth[o + 1]) * K
        smooth[o + 2] += (b - smooth[o + 2]) * K
        bytes[o] = smooth[o].roundToInt().coerceIn(0, 255).toByte()
        bytes[o + 1] = smooth[o + 1].roundToInt().coerceIn(0, 255).toByte()
        bytes[o + 2] = smooth[o + 2].roundToInt().coerceIn(0, 255).toByte()
    }
}

/** WLED realtime over DDP (UDP 4048). RGB order; WLED reorders for the strip (GRB) itself. */
internal class DdpSender(private val host: String) {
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
