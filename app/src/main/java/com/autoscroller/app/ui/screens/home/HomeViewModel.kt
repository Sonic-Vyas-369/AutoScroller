package com.autoscroller.app.ui.screens.home

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.autoscroller.app.accessibility.AutoScrollAccessibilityService
import com.autoscroller.app.core.permissions.PermissionManager
import com.autoscroller.app.core.result.AppResult
import com.autoscroller.app.domain.model.SessionData
import com.autoscroller.app.domain.model.SwipeConfig
import com.autoscroller.app.domain.usecase.ObserveSessionUseCase
import com.autoscroller.app.domain.usecase.StartAutoScrollUseCase
import com.autoscroller.app.domain.usecase.StopAutoScrollUseCase
import com.autoscroller.app.domain.usecase.UpdateSwipeConfigUseCase
import com.autoscroller.app.domain.repository.SettingsRepository
import com.autoscroller.app.service.AutoScrollForegroundService
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the Home screen.
 *
 * Responsibilities:
 * - Observe [SessionData] from [SessionManager] via [ObserveSessionUseCase]
 * - Observe swipe configuration from [SettingsRepository]
 * - Validate start/stop operations via domain use cases
 * - Start/stop the [AutoScrollForegroundService]
 * - Track accessibility service connection status
 * - Emit one-shot UI events (errors, permission prompts)
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val observeSessionUseCase: ObserveSessionUseCase,
    private val startAutoScrollUseCase: StartAutoScrollUseCase,
    private val stopAutoScrollUseCase: StopAutoScrollUseCase,
    private val updateSwipeConfigUseCase: UpdateSwipeConfigUseCase,
    settingsRepository: SettingsRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    /** Current session state (running, paused, gesture count, elapsed time, etc.) */
    val sessionData: StateFlow<SessionData> = observeSessionUseCase()

    /** Current swipe configuration (delay, speed, distance). */
    val swipeConfig: StateFlow<SwipeConfig> = settingsRepository.swipeConfig
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SwipeConfig()
        )

    private val _isAccessibilityEnabled = MutableStateFlow(false)
    /** Whether the accessibility service is connected and ready. */
    val isAccessibilityEnabled: StateFlow<Boolean> = _isAccessibilityEnabled.asStateFlow()

    private val _uiEvent = MutableSharedFlow<UiEvent>()
    /** One-shot UI events (errors, permission prompts). */
    val uiEvent: SharedFlow<UiEvent> = _uiEvent.asSharedFlow()

    init {
        observeAccessibilityStatus()
    }

    /** Monitors the accessibility service connection state in real-time. */
    private fun observeAccessibilityStatus() {
        viewModelScope.launch {
            AutoScrollAccessibilityService.isConnected.collect { connected ->
                _isAccessibilityEnabled.value = connected
            }
        }
    }

    // ── User Actions ──────────────────────────────────────────────────

    /** Validate and start auto-scrolling. Starts the foreground service on success. */
    fun startAutoScroll() {
        viewModelScope.launch {
            // Check Android-level permission first
            if (!_isAccessibilityEnabled.value) {
                _uiEvent.emit(UiEvent.ShowPermissionRequired(
                    "Please enable the AutoScroller accessibility service to start"
                ))
                return@launch
            }

            // Validate business rules
            when (val result = startAutoScrollUseCase()) {
                is AppResult.Success -> {
                    val intent = Intent(context, AutoScrollForegroundService::class.java).apply {
                        action = AutoScrollForegroundService.ACTION_START
                    }
                    context.startForegroundService(intent)
                }
                is AppResult.Error -> {
                    _uiEvent.emit(UiEvent.ShowError(result.message))
                }
            }
        }
    }

    /** Stop auto-scrolling and shut down the foreground service. */
    fun stopAutoScroll() {
        viewModelScope.launch {
            stopAutoScrollUseCase()
            val intent = Intent(context, AutoScrollForegroundService::class.java).apply {
                action = AutoScrollForegroundService.ACTION_STOP
            }
            context.startService(intent)
        }
    }

    /** Update the delay between gestures. */
    fun updateDelay(delayMs: Long) {
        viewModelScope.launch {
            updateSwipeConfigUseCase.updateDelay(delayMs)
        }
    }

    /** Update the swipe stroke speed. */
    fun updateSwipeSpeed(speedMs: Long) {
        viewModelScope.launch {
            updateSwipeConfigUseCase.updateSwipeSpeed(speedMs)
        }
    }

    // ── UI Events ─────────────────────────────────────────────────────

    /** One-shot events consumed by the UI layer. */
    sealed class UiEvent {
        data class ShowError(val message: String) : UiEvent()
        data class ShowPermissionRequired(val message: String) : UiEvent()
    }
}
