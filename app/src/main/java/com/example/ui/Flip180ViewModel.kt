package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.rotation.RotationController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class Flip180UiState(
    val hasOverlayPermission: Boolean = false,
    val isFlipped: Boolean = false,
    val tileFeedbackMessage: String? = null,
)

class Flip180ViewModel(application: Application) : AndroidViewModel(application) {

    private val _hasPermission = MutableStateFlow(
        RotationController.hasOverlayPermission(application),
    )
    private val _tileFeedback = MutableStateFlow<String?>(null)

    val uiState: StateFlow<Flip180UiState> = combine(
        _hasPermission,
        RotationController.isFlipped,
        _tileFeedback,
    ) { hasPermission, isFlipped, feedback ->
        Flip180UiState(
            hasOverlayPermission = hasPermission,
            isFlipped = isFlipped,
            tileFeedbackMessage = feedback,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = Flip180UiState(
            hasOverlayPermission = _hasPermission.value,
            isFlipped = RotationController.isFlipped.value,
        ),
    )

    fun refreshPermissionState() {
        val context = getApplication<Application>()
        val granted = RotationController.hasOverlayPermission(context)
        _hasPermission.value = granted
        if (!granted && RotationController.isFlipped.value) {
            RotationController.disable(context)
        } else {
            RotationController.requestTileSync(context)
        }
    }

    /**
     * Toggles 180-degree rotation. Returns false if overlay permission is still required.
     */
    fun onToggleFlip(): Boolean {
        val context = getApplication<Application>()
        val granted = RotationController.hasOverlayPermission(context)
        _hasPermission.value = granted
        if (!granted) {
            return false
        }
        return RotationController.toggle(context)
    }

    fun onTileAddFeedback(message: String) {
        _tileFeedback.value = message
    }

    fun dismissFeedback() {
        _tileFeedback.value = null
    }
}
