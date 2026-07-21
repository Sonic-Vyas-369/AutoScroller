package com.autoscroller.app.ui.screens.developer

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.autoscroller.app.accessibility.AutoScrollAccessibilityService
import com.autoscroller.app.domain.model.SessionData
import com.autoscroller.app.domain.usecase.ObserveSessionUseCase
import com.autoscroller.app.gesture.GestureManager
import com.autoscroller.app.domain.model.Gesture
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DeveloperViewModel @Inject constructor(
    observeSessionUseCase: ObserveSessionUseCase,
    private val gestureManager: GestureManager,
    @ApplicationContext private val context: Context
) : ViewModel() {

    val sessionData: StateFlow<SessionData> = observeSessionUseCase()

    private val _isAccessibilityEnabled = MutableStateFlow(false)
    val isAccessibilityEnabled: StateFlow<Boolean> = _isAccessibilityEnabled.asStateFlow()

    init {
        viewModelScope.launch {
            AutoScrollAccessibilityService.isConnected.collect { connected ->
                _isAccessibilityEnabled.value = connected
            }
        }
    }

    fun copyPackageName(packageName: String?) {
        if (packageName == null) return
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Package Name", packageName)
        clipboard.setPrimaryClip(clip)
    }

    fun testSwipe() {
        viewModelScope.launch {
            if (_isAccessibilityEnabled.value) {
                gestureManager.execute(Gesture.SwipeUp(300, 0.6f))
            }
        }
    }
}
