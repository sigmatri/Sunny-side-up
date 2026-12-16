package com.example.rotation

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.example.R

/**
 * Lightweight foreground service that attaches a zero-pixel, non-touchable,
 * invisible overlay window requesting SCREEN_ORIENTATION_REVERSE_PORTRAIT (180°).
 *
 * This works reliably across apps on Samsung One UI / Android 14–16 without
 * intercepting touches or requiring WRITE_SETTINGS / Accessibility permissions.
 */
class RotationOverlayService : Service() {

    private var windowManager: WindowManager? = null
    private var overlayView: View? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_DISABLE) {
            tearDownAndStop()
            return START_NOT_STICKY
        }

        // Must enter foreground promptly when started via startForegroundService
        promoteToForeground()

        if (!Settings.canDrawOverlays(this)) {
            tearDownAndStop()
            return START_NOT_STICKY
        }

        val attached = attachReversePortraitOverlay()
        if (attached) {
            RotationController.markActive(this, true)
        } else {
            tearDownAndStop()
        }

        return START_NOT_STICKY
    }

    override fun onDestroy() {
        removeOverlay()
        RotationController.markActive(this, false)
        super.onDestroy()
    }

    private fun promoteToForeground() {
        ensureNotificationChannel()
        val notification = buildActiveNotification()
        val serviceType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        } else {
            0
        }
        ServiceCompat.startForeground(this, NOTIFICATION_ID, notification, serviceType)
    }

    private fun attachReversePortraitOverlay(): Boolean {
        if (overlayView != null) {
            return true
        }
        val wm = getSystemService(Context.WINDOW_SERVICE) as? WindowManager ?: return false
        val overlayType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            0,
            0,
            overlayType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            screenOrientation = ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT
        }

        val view = View(this)
        return try {
            wm.addView(view, params)
            windowManager = wm
            overlayView = view
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun removeOverlay() {
        val view = overlayView ?: return
        val wm = windowManager ?: (getSystemService(Context.WINDOW_SERVICE) as? WindowManager)
        try {
            wm?.removeViewImmediate(view)
        } catch (_: Exception) {
            // View may already be detached
        } finally {
            overlayView = null
        }
    }

    private fun tearDownAndStop() {
        removeOverlay()
        RotationController.markActive(this, false)
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = getSystemService(NotificationManager::class.java) ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return

        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = getString(R.string.notification_channel_desc)
            setShowBadge(false)
            enableLights(false)
            enableVibration(false)
            setSound(null, null)
        }
        manager.createNotificationChannel(channel)
    }

    private fun buildActiveNotification(): Notification {
        val resetIntent = Intent(this, RotationOverlayService::class.java).apply {
            action = ACTION_DISABLE
        }
        val resetPendingIntent = PendingIntent.getService(
            this,
            REQUEST_CODE_RESET,
            resetIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_tile_flip_180)
            .setContentTitle(getString(R.string.notification_title))
            .setContentText(getString(R.string.notification_text))
            .setContentIntent(resetPendingIntent)
            .addAction(
                R.drawable.ic_tile_flip_180,
                getString(R.string.notification_action_reset),
                resetPendingIntent,
            )
            .setOngoing(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .build()
    }

    companion object {
        const val ACTION_ENABLE = "com.example.rotation.ACTION_ENABLE"
        const val ACTION_DISABLE = "com.example.rotation.ACTION_DISABLE"

        private const val CHANNEL_ID = "flip_180_active"
        private const val NOTIFICATION_ID = 1801
        private const val REQUEST_CODE_RESET = 1802
    }
}
