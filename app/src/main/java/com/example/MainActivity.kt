package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
                )
            }
        }
    }

    private fun openOverlaySettings() {
        try {
            startActivity(RotationController.buildOverlayPermissionIntent(this))
        } catch (_: Exception) {
            // Ignore if settings activity is unavailable
        }
    }
}
