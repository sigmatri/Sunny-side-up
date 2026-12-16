package com.example

import android.app.StatusBarManager
import android.content.ComponentName
import android.graphics.drawable.Icon
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rotation.Flip180TileService
import com.example.rotation.RotationController
import com.example.ui.Flip180Screen
import com.example.ui.Flip180ViewModel
import com.example.ui.theme.Flip180Theme

class MainActivity : ComponentActivity() {

    private val viewModel: Flip180ViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            Flip180Theme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
                    viewModel.refreshPermissionState()
                }

                Flip180Screen(
                    uiState = uiState,
                    onToggleFlip = {
                        if (!viewModel.onToggleFlip()) {
                            openOverlaySettings()
                        }
                    },
                    onOpenOverlaySettings = { openOverlaySettings() },
                    onRequestAddTile = { requestAddQuickSettingsTile() },
                    onFeedbackShown = { viewModel.dismissFeedback() },
                )
            }
        }
    }

    private fun openOverlaySettings() {
        try {
            startActivity(RotationController.buildOverlayPermissionIntent(this))
        } catch (_: Exception) {
            viewModel.onTileAddFeedback(getString(R.string.step_permission_desc))
        }
    }

    private fun requestAddQuickSettingsTile() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            viewModel.onTileAddFeedback(getString(R.string.tile_result_error))
            return
        }

        val statusBarManager = getSystemService(StatusBarManager::class.java)
        if (statusBarManager == null) {
            viewModel.onTileAddFeedback(getString(R.string.tile_result_error))
            return
        }

        statusBarManager.requestAddTileService(
            ComponentName(this, Flip180TileService::class.java),
            getString(R.string.tile_label),
            Icon.createWithResource(this, R.drawable.ic_tile_flip_180),
            ContextCompat.getMainExecutor(this),
        ) { resultCode ->
            val messageRes = when (resultCode) {
                StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED -> R.string.tile_result_added
                StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED -> R.string.tile_result_already_added
                StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_NOT_ADDED -> R.string.tile_result_not_added
                else -> R.string.tile_result_error
            }
            viewModel.onTileAddFeedback(getString(messageRes))
        }
    }
}
