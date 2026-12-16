package com.example.rotation

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.service.quicksettings.TileService
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Coordinates 180-degree reverse-portrait orientation state between the
 * Quick Settings tile, the foreground overlay service, and the companion UI.
 */
object RotationController {

    private val _isFlipped = MutableStateFlow(false)
    val isFlipped: StateFlow<Boolean> = _isFlipped.asStateFlow()

    fun hasOverlayPermission(context: Context): Boolean {
        return Settings.canDrawOverlays(context)
    }

    fun buildOverlayPermissionIntent(context: Context): Intent {
        return Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}"),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    /**
     * Toggles 180-degree rotation. Returns true if the toggle action was dispatched,
     * or false if the overlay permission has not been granted yet.
     */
    fun toggle(context: Context): Boolean {
        return if (_isFlipped.value) {
            disable(context)
            true
        } else {
            enable(context)
        }
    }

    fun enable(context: Context): Boolean {
        if (!hasOverlayPermission(context)) {
            return false
        }
        val appContext = context.applicationContext
        val intent = Intent(appContext, RotationOverlayService::class.java).apply {
            action = RotationOverlayService.ACTION_ENABLE
        }
        ContextCompat.startForegroundService(appContext, intent)
        markActive(appContext, true)
        return true
    }

    fun disable(context: Context) {
        val appContext = context.applicationContext
        val intent = Intent(appContext, RotationOverlayService::class.java).apply {
            action = RotationOverlayService.ACTION_DISABLE
        }
        try {
            appContext.stopService(intent)
        } catch (_: Exception) {
            // Service may already be stopped
        }
        markActive(appContext, false)
    }

    internal fun markActive(context: Context, active: Boolean) {
        val changed = _isFlipped.value != active
        _isFlipped.value = active
        if (changed) {
            requestTileSync(context)
        }
    }

    fun requestTileSync(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            try {
                TileService.requestListeningState(
                    context.applicationContext,
                    ComponentName(context.applicationContext, Flip180TileService::class.java),
                )
            } catch (_: Exception) {
                // Ignore if system UI is unavailable in unit test environment
            }
        }
    }
}
