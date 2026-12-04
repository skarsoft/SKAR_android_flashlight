package com.skar.flashlight

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.widget.GridLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.slider.Slider

class OptionsActivity : AppCompatActivity() {
    private lateinit var store: SettingsStore
    private lateinit var preview: View
    private lateinit var redSlider: Slider
    private lateinit var greenSlider: Slider
    private lateinit var blueSlider: Slider
    private lateinit var brightnessSlider: Slider
    private lateinit var brightnessLabel: TextView
    private lateinit var swatchGrid: GridLayout
    private var updatingSliders = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_options)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        store = SettingsStore(this)

        preview = findViewById(R.id.color_preview)
        redSlider = findViewById(R.id.slider_red)
        greenSlider = findViewById(R.id.slider_green)
        blueSlider = findViewById(R.id.slider_blue)
        brightnessSlider = findViewById(R.id.slider_brightness)
        brightnessLabel = findViewById(R.id.brightness_value)
        swatchGrid = findViewById(R.id.swatch_grid)

        buildSwatches()

        val rgbListener = Slider.OnChangeListener { _, _, fromUser ->
            if (fromUser && !updatingSliders) {
                setColor(
                    LightSettings.rgb(
                        redSlider.value.toInt(), greenSlider.value.toInt(), blueSlider.value.toInt()
                    )
                )
            }
        }
        redSlider.addOnChangeListener(rgbListener)
        greenSlider.addOnChangeListener(rgbListener)
        blueSlider.addOnChangeListener(rgbListener)

        brightnessSlider.value = store.brightness.toFloat()
        brightnessLabel.text = getString(R.string.percent, store.brightness)
        brightnessSlider.addOnChangeListener { _, value, _ ->
            store.brightness = value.toInt()
            brightnessLabel.text = getString(R.string.percent, value.toInt())
        }

        findViewById<MaterialButton>(R.id.button_test_screen_light).setOnClickListener {
            startActivity(Intent(this, ScreenLightActivity::class.java))
        }

        showColor(store.color)
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun setColor(color: Int) {
        store.color = color
        showColor(store.color)
    }

    private fun showColor(color: Int) {
        (preview.background.mutate() as? GradientDrawable)?.setColor(color)
        updatingSliders = true
        redSlider.value = LightSettings.red(color).toFloat()
        greenSlider.value = LightSettings.green(color).toFloat()
        blueSlider.value = LightSettings.blue(color).toFloat()
        updatingSliders = false
        for (i in 0 until swatchGrid.childCount) {
            val v = swatchGrid.getChildAt(i)
            styleSwatch(v, v.tag as Int, selected = (v.tag as Int) == color)
        }
    }

    private fun buildSwatches() {
        val size = resources.getDimensionPixelSize(R.dimen.swatch_size)
        val margin = resources.getDimensionPixelSize(R.dimen.swatch_margin)
        for (color in LightSettings.PRESETS) {
            val v = View(this)
            v.tag = color
            v.contentDescription = String.format("#%06X", color and 0xFFFFFF)
            v.layoutParams = GridLayout.LayoutParams().apply {
                width = size
                height = size
                setMargins(margin, margin, margin, margin)
            }
            v.setOnClickListener { setColor(color) }
            swatchGrid.addView(v)
        }
    }

    private fun styleSwatch(v: View, color: Int, selected: Boolean) {
        val density = resources.displayMetrics.density
        v.background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(color)
            if (selected) setStroke((4 * density).toInt(), Color.WHITE)
            else setStroke((1 * density).toInt(), 0x55FFFFFF)
        }
    }
}
