package com.skar.flashlight

import android.content.Context

/** Persists the screen-light color and brightness. */
class SettingsStore(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("flashlight_settings", Context.MODE_PRIVATE)

    var color: Int
        get() = LightSettings.opaque(prefs.getInt(KEY_COLOR, LightSettings.DEFAULT_COLOR))
        set(value) = prefs.edit().putInt(KEY_COLOR, LightSettings.opaque(value)).apply()

    var brightness: Int
        get() = LightSettings.clampBrightness(prefs.getInt(KEY_BRIGHTNESS, LightSettings.DEFAULT_BRIGHTNESS))
        set(value) = prefs.edit().putInt(KEY_BRIGHTNESS, LightSettings.clampBrightness(value)).apply()

    private companion object {
        const val KEY_COLOR = "screen_color"
        const val KEY_BRIGHTNESS = "screen_brightness"
    }
}
