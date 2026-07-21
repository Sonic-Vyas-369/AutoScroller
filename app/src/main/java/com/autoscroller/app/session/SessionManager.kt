package com.autoscroller.app.session

import com.autoscroller.app.core.constants.AppConstants
import com.autoscroller.app.core.constants.AppConstants.LogTags
import com.autoscroller.app.accessibility.AutoScrollAccessibilityService
import com.autoscroller.app.core.logging.Logger
import com.autoscroller.app.domain.model.DetectorState
import com.autoscroller.app.domain.model.ScreenState
import com.autoscroller.app.domain.model.ScrollEngineKey
import com.autoscroller.app.domain.model.ScrollState
import com.autoscroller.app.domain.model.SessionData
import com.autoscroller.app.domain.model.SwipeConfig
import com.autoscroller.app.core.event.EventBus
import com.autoscroller.app.core.event.AppEvent
import com.autoscroller.app.domain.repository.AppRegistry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicLong
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Single source of truth for all runtime session state.
 *
 * All consumers (UI, Overlay, ForegroundService, Accessibility) observe
 * [sessionData] instead of maintaining their own copies, eliminating
 * state synchronization bugs.
 *
 * Phase 2.1 additions:
 * - [scrollEngineKey]: Derived StateFlow for selective engine restarts.
 * - [generation]: Monotonically increasing token to invalidate stale coroutines.
 * - Safe Mode: Automatic pause on unstable foreground states.
 * - Rich event logging with cancellation reasons and transition latency.
 */
@Singleton
class SessionManager @Inject constructor(
    private val eventBus: EventBus,
    private val appRegistry: AppRegistry
) {

    private val _sessionData = MutableStateFlow(SessionData())

    /** Observable snapshot of the current session. */
    val sessionData: StateFlow<SessionData> = _sessionData.asStateFlow()

    private val scope = CoroutineScope(SupervisorJob())
    private var elapsedTimeJob: Job? = null
    private var unknownForegroundJob: Job? = null

    // ── Generation Token ──────────────────────────────────────────────

    private val _generation = AtomicLong(0)
    /** The current generation token. */
    val generation: Long get() = _generation.get()

    /** Atomically advance the generation and return the new value. */
    fun advanceGeneration(): Long = _generation.incrementAndGet()

    // ── Derived Flow for Engine Restarts ──────────────────────────────

    /**
     * Emits only when fields relevant to the scroll engine change.
     * Used by [AutoScrollForegroundService] with `collectLatest` to
     * avoid restarting the detector on elapsed time / gesture count updates.
     */
    val scrollEngineKey: StateFlow<ScrollEngineKey> = _sessionData
        .map { it.toScrollEngineKey() }
        .distinctUntilChanged()
        .onEach { key ->
            Logger.d(AppConstants.LogTags.SESSION, "ScrollEngineKey EMITTED: sysUI=${key.isSystemUIForeground}, unknown=${key.isForegroundUnknown}, app=${key.foregroundApp}")
        }
        .stateIn(scope, SharingStarted.Eagerly, _sessionData.value.toScrollEngineKey())

    // ── Safe Mode ─────────────────────────────────────────────────────

    private val recentTransitions = mutableListOf<Long>() // timestamps
    private val recentCancellations = mutableListOf<Long>()

    companion object {
        private const val SAFE_MODE_TRANSITION_THRESHOLD = 6 // transitions within window
        private const val SAFE_MODE_CANCELLATION_THRESHOLD = 5
        private const val SAFE_MODE_WINDOW_MS = 3_000L // 3 second window
    }

    init {
        scope.launch {
            eventBus.events.collect { event ->
                handleAppEvent(event)
            }
        }
    }

    private suspend fun handleAppEvent(event: AppEvent) {
        when (event) {
            is AppEvent.AppDetectionEvent.ForegroundAppChanged -> {
                val latencyMs = (System.nanoTime() - event.timestampNanos) / 1_000_000
                val profile = appRegistry.getProfile(event.packageName)
                val previousApp = _sessionData.value.currentApp
                val isUnknown = event.packageName == AppConstants.UNKNOWN_PACKAGE
                val isSystem = AutoScrollAccessibilityService.SYSTEM_PACKAGES.contains(event.packageName)

                _sessionData.update { it.copy(
                    currentApp = event.packageName,
                    currentAppProfile = profile,
                    isSystemUIForeground = isSystem,
                    isForegroundUnknown = isUnknown
                )}

                if (isUnknown) {
                    if (unknownForegroundJob == null) {
                        unknownForegroundJob = scope.launch {
                            delay(2000L)
                            if (_sessionData.value.isForegroundUnknown && !_sessionData.value.isSafeModeActive) {
                                activateSafeMode("Foreground UNKNOWN for > 2 seconds")
                            }
                        }
                    }
                } else {
                    unknownForegroundJob?.cancel()
                    unknownForegroundJob = null
                }

                if (previousApp != null && previousApp != event.packageName) {
                    addEventLog("Foreground transition | $previousApp → ${event.packageName} (latency: ${latencyMs}ms)")
                } else {
                    addEventLog("App detected: ${event.packageName} (latency: ${latencyMs}ms)")
                }

                // Check for Safe Mode: rapid transitions
                checkTransitionSafeMode()
            }
            is AppEvent.AppDetectionEvent.SupportedAppDetected -> {
                addEventLog("Supported app detected: ${event.packageName}")
            }
            is AppEvent.AppDetectionEvent.UnsupportedAppDetected -> {
                addEventLog("Unsupported app: ${event.packageName}")
            }
            is AppEvent.AppDetectionEvent.OverlayStateChanged -> {
                // No state update required.
                // AutoScrollForegroundService performs the bounded recovery.
            }
            is AppEvent.GestureEvent.Scheduled -> {
                _sessionData.update { it.copy(pendingGestureApp = event.app) }
                addEventLog("Gesture scheduled | App: ${event.app}")
            }
            is AppEvent.GestureEvent.Cancelled -> {
                _sessionData.update { it.copy(
                    pendingGestureApp = null,
                    lastCancellationReason = event.reason
                )}
                addEventLog("Gesture cancelled | Reason: ${event.reason}")
                checkCancellationSafeMode()
            }
            is AppEvent.GestureEvent.Skipped -> {
                addEventLog("Gesture skipped | Reason: ${event.reason}")
            }
            is AppEvent.GestureEvent.Executed -> {
                _sessionData.update { it.copy(
                    pendingGestureApp = null,
                    lastGestureTimeMs = System.currentTimeMillis()
                )}
                addEventLog("Gesture executed: ${event.gestureType} (success=${event.success})")
            }
            is AppEvent.GestureEvent.Failed -> {
                _sessionData.update { it.copy(pendingGestureApp = null) }
                addEventLog("Gesture failed: ${event.reason}")
            }
            is AppEvent.DetectorEvent.Started -> {
                _sessionData.update { it.copy(detectorState = DetectorState.ACTIVE) }
                addEventLog("Detector started: ${event.type}")
            }
            is AppEvent.DetectorEvent.Paused -> {
                _sessionData.update { it.copy(detectorState = DetectorState.PAUSED) }
                addEventLog("Detector paused")
            }
            is AppEvent.DetectorEvent.Resumed -> {
                _sessionData.update { it.copy(detectorState = DetectorState.ACTIVE) }
                addEventLog("Detector resumed")
            }
            is AppEvent.DetectorEvent.Restarted -> {
                _sessionData.update { it.copy(detectorState = DetectorState.ACTIVE) }
                addEventLog("Detector restarted | Reason: ${event.reason}")
            }
            is AppEvent.ScreenEvent.ScreenOff -> addEventLog("Screen OFF")
            is AppEvent.ScreenEvent.ScreenOn -> addEventLog("Screen ON (locked)")
            is AppEvent.ScreenEvent.Unlocked -> addEventLog("Screen unlocked")
            is AppEvent.TimerEvent.Restarted -> addEventLog("Timer restarted")
            is AppEvent.TimerEvent.Cancelled -> addEventLog("Timer cancelled")
            is AppEvent.ScrollEvent.Paused -> addEventLog("Scroll paused")
            is AppEvent.ScrollEvent.Resumed -> addEventLog("Scroll resumed")
            is AppEvent.ScrollEvent.Stopped -> addEventLog("Scroll stopped")
            is AppEvent.ScrollEvent.Started -> addEventLog("Scroll started")
            is AppEvent.ScrollEvent.StateChanged -> addEventLog("State: ${event.state::class.simpleName}")
            is AppEvent.ServiceEvent.ForegroundServiceStarted -> addEventLog("Foreground service started")
            is AppEvent.ServiceEvent.ForegroundServiceStopped -> addEventLog("Foreground service stopped")
            is AppEvent.ServiceEvent.AccessibilityServiceConnected -> addEventLog("Accessibility service connected")
            is AppEvent.ServiceEvent.AccessibilityServiceDisconnected -> addEventLog("Accessibility service disconnected")
            is AppEvent.NotificationEvent.Created -> addEventLog("Notification created")
            is AppEvent.NotificationEvent.Updated -> addEventLog("Notification updated | ${event.content}")
            is AppEvent.NotificationEvent.Removed -> addEventLog("Notification removed")
            is AppEvent.SafeModeEvent.Activated -> addEventLog("⚠ SAFE MODE | Reason: ${event.reason}")
            is AppEvent.SafeModeEvent.Deactivated -> addEventLog("Safe mode deactivated")
        }
    }

    // ── Safe Mode Logic ───────────────────────────────────────────────

    private fun checkTransitionSafeMode() {
        val state = _sessionData.value.state
        if (state == ScrollState.Stopped || state == ScrollState.Idle) return

        val now = System.currentTimeMillis()
        recentTransitions.add(now)
        recentTransitions.removeAll { it < now - SAFE_MODE_WINDOW_MS }

        if (recentTransitions.size >= SAFE_MODE_TRANSITION_THRESHOLD && !_sessionData.value.isSafeModeActive) {
            activateSafeMode("Unstable foreground: ${recentTransitions.size} transitions in ${SAFE_MODE_WINDOW_MS / 1000}s")
        }
    }

    private fun checkCancellationSafeMode() {
        val state = _sessionData.value.state
        if (state == ScrollState.Stopped || state == ScrollState.Idle) return

        val now = System.currentTimeMillis()
        recentCancellations.add(now)
        recentCancellations.removeAll { it < now - SAFE_MODE_WINDOW_MS }

        if (recentCancellations.size >= SAFE_MODE_CANCELLATION_THRESHOLD && !_sessionData.value.isSafeModeActive) {
            activateSafeMode("Excessive cancellations: ${recentCancellations.size} in ${SAFE_MODE_WINDOW_MS / 1000}s")
        }
    }

    private fun activateSafeMode(reason: String) {
        val state = _sessionData.value.state
        if (state == ScrollState.Stopped || state == ScrollState.Idle) {
            Logger.d(LogTags.SESSION, "Ignoring Safe Mode trigger because session is ${state::class.simpleName}: $reason")
            return
        }
        Logger.w(LogTags.SESSION, "Safe Mode activated: $reason")
        _sessionData.update { it.copy(
            isSafeModeActive = true,
            safeModeReason = reason,
            state = ScrollState.Paused
        )}
        eventBus.tryEmit(AppEvent.SafeModeEvent.Activated(reason))
    }

    fun deactivateSafeMode() {
        Logger.i(LogTags.SESSION, "Safe Mode deactivated by user")
        recentTransitions.clear()
        recentCancellations.clear()
        _sessionData.update { it.copy(
            isSafeModeActive = false,
            safeModeReason = null,
            state = ScrollState.Running
        )}
        eventBus.tryEmit(AppEvent.SafeModeEvent.Deactivated)
    }

    // ── State Management ──────────────────────────────────────────────

    /** Transition to a new [ScrollState] and manage the elapsed timer accordingly. */
    fun updateState(state: ScrollState) {
        Logger.i(LogTags.SESSION, "State transition: ${_sessionData.value.state::class.simpleName} → ${state::class.simpleName}")
        _sessionData.update { it.copy(state = state) }

        when (state) {
            is ScrollState.Running -> startElapsedTimer()
            is ScrollState.Paused -> stopElapsedTimer()
            is ScrollState.Stopped -> {
                stopElapsedTimer()
            }
            is ScrollState.Idle -> {
                stopElapsedTimer()
                resetSession()
            }
        }
    }

    /** Initialize a new session with the given config and transition to Running. */
    fun startSession(config: SwipeConfig) {
        recentTransitions.clear()
        recentCancellations.clear()
        _sessionData.update { it.copy(
            state = ScrollState.Running,
            config = config,
            elapsedTimeMs = 0L,
            remainingDelayMs = 0L,
            gestureCount = 0,
            lastGestureTimeMs = 0L,
            lastCancellationReason = null,
            pendingGestureApp = null,
            isSafeModeActive = false,
            safeModeReason = null
        )}
        _generation.set(0)
        startElapsedTimer()
        Logger.i(LogTags.SESSION, "Session started: delay=${config.delayMs}ms, speed=${config.swipeSpeedMs}ms")
    }

    /** Stop the current session and transition to Stopped. */
    fun stopSession() {
        recentTransitions.clear()
        recentCancellations.clear()
        _sessionData.update { it.copy(
            state = ScrollState.Stopped,
            isSafeModeActive = false,
            safeModeReason = null
        )}
        stopElapsedTimer()
        Logger.i(LogTags.SESSION, "Session stopped. Gestures: ${_sessionData.value.gestureCount}")
    }

    // ── Live Foreground Refresh ────────────────────────────────────────

    /**
     * Reads the current foreground package from [rootInActiveWindow]
     * and updates session state if it has changed.
     *
     * This is a **targeted, single-shot refresh** — not a polling mechanism.
     * Call sites include:
     * - Pre-dispatch validation: ensures the foreground hasn't changed between
     *   the detector signal and the actual [dispatchGesture] call.
     * - Post-unlock recovery: verifies the foreground after the UI settles.
     *
     * Suspend because [AppRegistry.getProfile] is a suspend function.
     * Both call sites are already in coroutine contexts (the gesture loop
     * and the unlock handler), so this does not introduce any blocking.
     *
     * All state changes flow through [SessionManager], preserving it as the
     * single source of truth. The [AutoScrollForegroundService] never reads
     * the accessibility service directly.
     *
     * @return The detected foreground package, or null if unavailable.
     */
    suspend fun refreshForegroundNow(): String? {
        Logger.d(LogTags.SESSION, "refreshForegroundNow: Invoked")
        val service = AutoScrollAccessibilityService.instance.value ?: return null
        val livePkg = service.getPackageFromRoot()

        if (livePkg == null) {
            // rootInActiveWindow unavailable — mark as unknown if not already
            if (!_sessionData.value.isForegroundUnknown) {
                Logger.d(LogTags.SESSION, "refreshForegroundNow: rootInActiveWindow null → UNKNOWN")
                _sessionData.update { it.copy(
                    currentApp = AppConstants.UNKNOWN_PACKAGE,
                    currentAppProfile = null,
                    isSystemUIForeground = false,
                    isForegroundUnknown = true
                )}
            } else {
                Logger.d(LogTags.SESSION, "refreshForegroundNow: still UNKNOWN")
            }
            return null
        }

        val currentApp = _sessionData.value.currentApp
        val isSystem = AutoScrollAccessibilityService.SYSTEM_PACKAGES.contains(livePkg)
        val isUnknown = livePkg == AppConstants.UNKNOWN_PACKAGE
        
        Logger.d(LogTags.SESSION, "refreshForegroundNow: livePkg=$livePkg (current=$currentApp, sysUI=$isSystem, unknown=$isUnknown)")
        
        if (livePkg != currentApp) {
            val profile = appRegistry.getProfile(livePkg)
            Logger.d(LogTags.SESSION, "refreshForegroundNow: State changed $currentApp → $livePkg")
            _sessionData.update { it.copy(
                currentApp = livePkg,
                currentAppProfile = profile,
                isSystemUIForeground = isSystem,
                isForegroundUnknown = isUnknown
            )}
        }

        return livePkg
    }

    // ── Field Updates ─────────────────────────────────────────────────

    fun updateConfig(config: SwipeConfig) {
        _sessionData.update { it.copy(config = config) }
    }

    fun updateCurrentApp(packageName: String?) {
        _sessionData.update { it.copy(currentApp = packageName) }
    }

    fun updateScreenState(state: ScreenState) {
        Logger.i(LogTags.SESSION, "Screen state: ${state.name}")
        _sessionData.update { it.copy(screenState = state) }
    }

    fun updateDetectorState(state: DetectorState) {
        _sessionData.update { it.copy(detectorState = state) }
    }

    fun incrementGestureCount() {
        _sessionData.update { it.copy(gestureCount = it.gestureCount + 1) }
    }

    fun updateRemainingDelay(remainingMs: Long) {
        _sessionData.update { it.copy(remainingDelayMs = remainingMs) }
    }

    fun recordGestureScheduled(packageName: String) {
        _sessionData.update { it.copy(pendingGestureApp = packageName) }
    }

    fun recordGestureCancelled(reason: String) {
        _sessionData.update { it.copy(
            pendingGestureApp = null,
            lastCancellationReason = reason
        )}
    }

    fun clearPendingGesture() {
        _sessionData.update { it.copy(pendingGestureApp = null) }
    }

    fun addEventLog(message: String) {
        _sessionData.update { data ->
            val timestamp = java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"))
            val newLog = "[$timestamp] $message"
            val updatedLog = (listOf(newLog) + data.eventLog).take(30)
            data.copy(eventLog = updatedLog)
        }
    }

    // ── Internal ──────────────────────────────────────────────────────

    private fun startElapsedTimer() {
        elapsedTimeJob?.cancel()
        elapsedTimeJob = scope.launch {
            while (isActive) {
                delay(1000L)
                _sessionData.update { it.copy(elapsedTimeMs = it.elapsedTimeMs + 1000L) }
            }
        }
    }

    private fun stopElapsedTimer() {
        elapsedTimeJob?.cancel()
        elapsedTimeJob = null
    }

    private fun resetSession() {
        _sessionData.value = SessionData()
        _generation.set(0)
    }
}
