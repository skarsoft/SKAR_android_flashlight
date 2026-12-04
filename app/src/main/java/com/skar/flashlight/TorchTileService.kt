package com.skar.flashlight

import android.graphics.drawable.Icon
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

/** Quick Settings tile (pull-down shade) that toggles the rear LED. */
class TorchTileService : TileService() {
    private var torch: TorchController? = null

    override fun onStartListening() {
        super.onStartListening()
        val t = torch ?: TorchController(this).also { torch = it }
        t.register { updateTile() }
        updateTile()
    }

    override fun onStopListening() {
        torch?.unregister()
        super.onStopListening()
    }

    override fun onClick() {
        super.onClick()
        val t = torch ?: TorchController(this).also { torch = it }
        if (t.isAvailable) t.toggle()
        updateTile()
    }

    private fun updateTile() {
        val tile = qsTile ?: return
        val t = torch ?: return
        tile.state = when {
            !t.isAvailable -> Tile.STATE_UNAVAILABLE
            t.isOn -> Tile.STATE_ACTIVE
            else -> Tile.STATE_INACTIVE
        }
        tile.label = getString(R.string.tile_label)
        tile.icon = Icon.createWithResource(
            this, if (t.isOn) R.drawable.ic_flashlight_on else R.drawable.ic_flashlight_off
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = getString(if (t.isOn) R.string.state_on else R.string.state_off)
        }
        tile.updateTile()
    }
}
