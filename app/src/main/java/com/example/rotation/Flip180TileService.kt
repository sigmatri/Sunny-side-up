package com.example.rotation

import android.app.PendingIntent
import android.content.Intent
import android.graphics.drawable.Icon
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.example.MainActivity
import com.example.R

/**
 * Custom Quick Settings Tile ("Putar 180°") for Samsung Control Panel / Android Quick Settings.
 * One tap toggles 180-degree reverse-portrait orientation on or off.
 */
class Flip180TileService : TileService() {

    override fun onTileAdded() {
        super.onTileAdded()
        syncTile(RotationController.isFlipped.value)
    }

    override fun onStartListening() {
        super.onStartListening()
        syncTile(RotationController.isFlipped.value)
    }

    override fun onClick() {
        super.onClick()
        if (!RotationController.hasOverlayPermission(this)) {
            openSetupScreen()
            return
        }

        val targetActive = !RotationController.isFlipped.value
        val success = RotationController.toggle(this)
        syncTile(if (success) targetActive else false)
    }

    private fun syncTile(isFlipped: Boolean) {
        val tile = qsTile ?: return
        val hasPermission = RotationController.hasOverlayPermission(this)

        tile.label = getString(R.string.tile_label)
        tile.contentDescription = getString(R.string.tile_content_description)
        tile.icon = Icon.createWithResource(this, R.drawable.ic_tile_flip_180)
        tile.state = if (isFlipped) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = when {
                isFlipped -> getString(R.string.tile_subtitle_active)
                !hasPermission -> getString(R.string.badge_required)
                else -> getString(R.string.tile_subtitle_inactive)
            }
        }
        tile.updateTile()
    }

    private fun openSetupScreen() {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val pendingIntent = PendingIntent.getActivity(
                this,
                REQUEST_CODE_OPEN_SETUP,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            startActivityAndCollapse(pendingIntent)
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(intent)
        }
    }

    companion object {
        private const val REQUEST_CODE_OPEN_SETUP = 1803
    }
}
