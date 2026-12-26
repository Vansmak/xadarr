package com.xadarr.backlight

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView

/**
 * One small settings screen: on/off, WLED address, LED count. Plain Views, nothing to load.
 *
 * Can also be set up over adb (typing an IP with a TV remote is no fun):
 *   am start -n com.xadarr.backlight/.MainActivity --es host 192.168.254.29 --ei leds 213 --ez enabled true
 */
class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var toggleBtn: Button
    private lateinit var hostBtn: Button
    private lateinit var ledsBtn: Button
    private lateinit var reverseBtn: Button
    private lateinit var testBtn: Button
    private lateinit var shiftBtn: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        BacklightSettings.load(this)
        applyExtras(intent)

        val dp = resources.displayMetrics.density
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#0B1220"))
            setPadding((48 * dp).toInt(), (32 * dp).toInt(), (48 * dp).toInt(), (32 * dp).toInt())
        }
        root.addView(TextView(this).apply {
            text = "Xadarr Backlight"
            textSize = 32f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        })
        status = TextView(this).apply {
            textSize = 18f
            setTextColor(Color.parseColor("#B8C4D6"))
            gravity = Gravity.CENTER
            setPadding(0, (8 * dp).toInt(), 0, (24 * dp).toInt())
        }
        root.addView(status)
        toggleBtn = button { BacklightCapture.toggle(this); refresh() }
        hostBtn = button { askHost() }
        ledsBtn = button { askLeds() }
        reverseBtn = button { BacklightSettings.setReversed(this, !BacklightSettings.reversed); refresh() }
        testBtn = button {
            BacklightService.testUntil = android.os.SystemClock.uptimeMillis() + 15_000
            status.text = "Test: left side red, top green, right side blue; white LEDs mark both ends of the strip"
        }
        // Left/Right on the remote slide the colours that way along the top (Joe: one-way cycling
        // went the wrong way with no way back). OK puts it back to 0.
        shiftBtn = button { nudgeShift(null) }
        shiftBtn.setOnKeyListener { _, code, ev ->
            if (ev.action != android.view.KeyEvent.ACTION_DOWN) return@setOnKeyListener false
            when (code) {
                android.view.KeyEvent.KEYCODE_DPAD_LEFT -> { nudgeShift(+1); true }
                android.view.KeyEvent.KEYCODE_DPAD_RIGHT -> { nudgeShift(-1); true }
                else -> false
            }
        }
        listOf(toggleBtn, hostBtn, ledsBtn, reverseBtn, shiftBtn, testBtn).forEach { root.addView(it) }
        setContentView(root)
        toggleBtn.requestFocus()
        refresh()
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        applyExtras(intent)
        refresh()
    }

    override fun onResume() {
        super.onResume()
        BacklightCapture.ensure(this)
        status.postDelayed({ refresh() }, 1500)
    }

    private fun applyExtras(i: android.content.Intent?) {
        i ?: return
        i.getStringExtra("host")?.let { BacklightSettings.setHost(this, it) }
        if (i.hasExtra("leds")) BacklightSettings.setLedCount(this, i.getIntExtra("leds", BacklightSettings.ledCount).toString())
        if (i.hasExtra("reversed")) BacklightSettings.setReversed(this, i.getBooleanExtra("reversed", false))
        if (i.hasExtra("darkCorners")) BacklightSettings.setDarkCorners(this, i.getBooleanExtra("darkCorners", false))
        i.getStringExtra("layout")?.let { BacklightSettings.setLayout(this, it) }
        if (i.hasExtra("shift")) BacklightSettings.setShift(this, i.getIntExtra("shift", 0))
        if (i.getBooleanExtra("test", false)) BacklightService.testUntil = android.os.SystemClock.uptimeMillis() + 15_000
        if (i.hasExtra("enabled")) BacklightSettings.setEnabled(this, i.getBooleanExtra("enabled", false))
        if (i.hasExtra("host") || i.hasExtra("leds") || i.hasExtra("layout")) BacklightCapture.reload(this)
        if (!BacklightSettings.enabled) BacklightCapture.stop(this)
    }

    /** [by] null = back to 0. Positive shift moves colours counter-clockwise (leftward along the top). */
    private fun nudgeShift(by: Int?) {
        BacklightSettings.setShift(this, if (by == null) 0 else BacklightSettings.shift + by)
        BacklightService.testUntil = android.os.SystemClock.uptimeMillis() + 15_000
        refresh()
    }

    private fun refresh() {
        status.text = when {
            !BacklightSettings.enabled -> "Off"
            BacklightSettings.host.isBlank() -> "Set the strip's address to start"
            BacklightService.running -> "Running: the strip follows the screen"
            else -> "Starting…"
        }
        toggleBtn.text = if (BacklightSettings.enabled) "Turn off" else "Turn on"
        hostBtn.text = "Address: " + BacklightSettings.host.ifBlank { "not set" }
        ledsBtn.text = "LEDs: ${BacklightSettings.ledCount}" +
            (BacklightSettings.layout?.let { "  (left ${it[0]}, top ${it[2]}, right ${it[4]}, corners ${it[1]}/${it[3]})" } ?: "")
        reverseBtn.text = "Direction: " + if (BacklightSettings.reversed) "starts bottom-right" else "starts bottom-left"
        testBtn.text = "Show test pattern (15 s)"
        shiftBtn.text = "Corner shift: ${-BacklightSettings.shift}   ◀ ▶ slide · OK resets"
    }

    private fun button(onClick: () -> Unit): Button {
        val dp = resources.displayMetrics.density
        return Button(this).apply {
            isAllCaps = false
            textSize = 20f
            setTextColor(Color.WHITE)
            isFocusable = true
            background = GradientDrawable().apply { cornerRadius = 12 * dp; setColor(Color.parseColor("#1B2A44")) }
            setOnFocusChangeListener { v, has ->
                (v.background as GradientDrawable).setColor(Color.parseColor(if (has) "#4F7FB0" else "#1B2A44"))
            }
            layoutParams = LinearLayout.LayoutParams((420 * dp).toInt(), LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                topMargin = (12 * dp).toInt()
            }
            setPadding(0, (14 * dp).toInt(), 0, (14 * dp).toInt())
            setOnClickListener { onClick() }
        }
    }

    private fun ask(title: String, value: String, number: Boolean, save: (String) -> Unit) {
        val input = EditText(this).apply {
            setText(value)
            inputType = if (number) InputType.TYPE_CLASS_NUMBER else InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI
            setSelection(text.length)
        }
        AlertDialog.Builder(this)
            .setTitle(title)
            .setView(input)
            .setPositiveButton("Save") { _, _ -> save(input.text.toString()); BacklightCapture.reload(this); refresh() }
            .setNegativeButton("Cancel", null)
            .show()
        input.visibility = View.VISIBLE
    }

    private fun askHost() = ask("WLED address", BacklightSettings.host, number = false) { BacklightSettings.setHost(this, it) }
    private fun askLeds() = ask("LEDs on the strip", BacklightSettings.ledCount.toString(), number = true) {
        BacklightSettings.setLedCount(this, it)
    }
}
