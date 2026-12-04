package com.skar.flashlight

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton

class MainActivity : AppCompatActivity() {
    private lateinit var torch: TorchController
    private lateinit var mainLightButton: MaterialButton
    private lateinit var screenLightButton: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        torch = TorchController(this)

        mainLightButton = findViewById(R.id.button_main_light)
        screenLightButton = findViewById(R.id.button_screen_light)

        mainLightButton.setOnClickListener {
            if (!torch.isAvailable) {
                Toast.makeText(this, R.string.no_flash, Toast.LENGTH_SHORT).show()
            } else if (!torch.toggle()) {
                Toast.makeText(this, R.string.flash_busy, Toast.LENGTH_SHORT).show()
            }
            updateMainLight()
        }
        screenLightButton.setOnClickListener {
            startActivity(Intent(this, ScreenLightActivity::class.java))
        }
        findViewById<MaterialButton>(R.id.button_options).setOnClickListener {
            startActivity(Intent(this, OptionsActivity::class.java))
        }
        updateMainLight()
    }

    override fun onStart() {
        super.onStart()
        torch.register { updateMainLight() }
    }

    override fun onResume() {
        super.onResume()
        // Show the currently chosen color on the screen light button.
        val color = SettingsStore(this).color
        screenLightButton.strokeColor = ColorStateList.valueOf(color)
        screenLightButton.iconTint = ColorStateList.valueOf(color)
    }

    override fun onStop() {
        torch.unregister()
        super.onStop()
    }

    private fun updateMainLight() {
        val on = torch.isOn
        mainLightButton.isEnabled = torch.isAvailable
        mainLightButton.setText(
            when {
                !torch.isAvailable -> R.string.main_light_unavailable
                on -> R.string.main_light_on
                else -> R.string.main_light_off
            }
        )
        mainLightButton.setIconResource(if (on) R.drawable.ic_flashlight_on else R.drawable.ic_flashlight_off)
        val bg = ContextCompat.getColor(this, if (on) R.color.light_on else R.color.button_bg)
        val fg = ContextCompat.getColor(this, if (on) R.color.on_light_on else R.color.text_primary)
        mainLightButton.backgroundTintList = ColorStateList.valueOf(bg)
        mainLightButton.setTextColor(fg)
        mainLightButton.iconTint = ColorStateList.valueOf(fg)
    }
}
