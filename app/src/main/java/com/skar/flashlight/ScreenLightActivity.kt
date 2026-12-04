package com.skar.flashlight

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

/** Fills the whole screen with the chosen color at the chosen brightness. Tap to close. */
class ScreenLightActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_screen_light)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        val root = findViewById<View>(R.id.screen_light_root)
        root.setOnClickListener { finish() }

        val hint = findViewById<TextView>(R.id.screen_light_hint)
        hint.animate().alpha(0f).setStartDelay(2000).setDuration(600).start()
    }

    override fun onResume() {
        super.onResume()
        val store = SettingsStore(this)
        val color = store.color
        findViewById<View>(R.id.screen_light_root).setBackgroundColor(color)
        window.statusBarColor = color
        window.navigationBarColor = color

        val hint = findViewById<TextView>(R.id.screen_light_hint)
        hint.setTextColor(if (isLight(color)) Color.BLACK else Color.WHITE)

        window.attributes = window.attributes.apply {
            screenBrightness = LightSettings.brightnessToWindow(store.brightness)
        }
        hideSystemBars()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }

    private fun hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }

    private fun isLight(color: Int): Boolean {
        val r = LightSettings.red(color)
        val g = LightSettings.green(color)
        val b = LightSettings.blue(color)
        return (0.299 * r + 0.587 * g + 0.114 * b) > 150
    }
}
