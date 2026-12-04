package com.skar.flashlight

/** Pure helpers for screen-light color and brightness (no Android deps, unit-testable). */
object LightSettings {
    const val DEFAULT_COLOR: Int = 0xFFFFFFFF.toInt()
    const val DEFAULT_BRIGHTNESS: Int = 100
    const val MIN_BRIGHTNESS: Int = 1
    const val MAX_BRIGHTNESS: Int = 100

    val PRESETS: IntArray = intArrayOf(
        0xFFFFFFFF.toInt(), // white
        0xFFFFF4D6.toInt(), // warm white
        0xFFFFD27F.toInt(), // candle
        0xFFFF0000.toInt(), // red
        0xFFFF8000.toInt(), // orange
        0xFFFFFF00.toInt(), // yellow
        0xFF00FF00.toInt(), // green
        0xFF00FFFF.toInt(), // cyan
        0xFF0060FF.toInt(), // blue
        0xFF8000FF.toInt(), // purple
        0xFFFF00FF.toInt(), // magenta
        0xFFFF80C0.toInt(), // pink
    )

    fun clampBrightness(percent: Int): Int = percent.coerceIn(MIN_BRIGHTNESS, MAX_BRIGHTNESS)

    /** Converts a brightness percentage to a WindowManager.LayoutParams.screenBrightness value. */
    fun brightnessToWindow(percent: Int): Float = clampBrightness(percent) / 100f

    fun opaque(color: Int): Int = color or 0xFF000000.toInt()

    fun rgb(r: Int, g: Int, b: Int): Int =
        0xFF000000.toInt() or ((r and 0xFF) shl 16) or ((g and 0xFF) shl 8) or (b and 0xFF)

    fun red(color: Int): Int = (color shr 16) and 0xFF
    fun green(color: Int): Int = (color shr 8) and 0xFF
    fun blue(color: Int): Int = color and 0xFF
}
