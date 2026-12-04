package com.skar.flashlight

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LightSettingsTest {
    @Test
    fun clampBrightness_keepsWithin1to100() {
        assertEquals(1, LightSettings.clampBrightness(0))
        assertEquals(1, LightSettings.clampBrightness(-20))
        assertEquals(100, LightSettings.clampBrightness(150))
        assertEquals(55, LightSettings.clampBrightness(55))
    }

    @Test
    fun brightnessToWindow_mapsPercentToFraction() {
        assertEquals(1f, LightSettings.brightnessToWindow(100), 0.0001f)
        assertEquals(0.01f, LightSettings.brightnessToWindow(1), 0.0001f)
        assertEquals(0.01f, LightSettings.brightnessToWindow(0), 0.0001f)
        assertEquals(0.5f, LightSettings.brightnessToWindow(50), 0.0001f)
    }

    @Test
    fun opaque_forcesFullAlpha() {
        assertEquals(0xFF123456.toInt(), LightSettings.opaque(0x00123456))
        assertEquals(0xFFABCDEF.toInt(), LightSettings.opaque(0x80ABCDEF.toInt()))
    }

    @Test
    fun rgbComponents_roundTrip() {
        val c = LightSettings.rgb(18, 52, 86)
        assertEquals(0xFF123456.toInt(), c)
        assertEquals(18, LightSettings.red(c))
        assertEquals(52, LightSettings.green(c))
        assertEquals(86, LightSettings.blue(c))
    }

    @Test
    fun presets_areTwelveOpaqueColors() {
        assertEquals(12, LightSettings.PRESETS.size)
        assertTrue(LightSettings.PRESETS.all { (it ushr 24) == 0xFF })
    }

    @Test
    fun defaults_areWhiteAndFullBrightness() {
        assertEquals(0xFFFFFFFF.toInt(), LightSettings.DEFAULT_COLOR)
        assertEquals(100, LightSettings.DEFAULT_BRIGHTNESS)
    }
}
