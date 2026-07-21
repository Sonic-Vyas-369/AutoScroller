package com.autoscroller.app.domain.model

/**
 * Snapshot of the current auto-scroll session state.
 *
 * [SessionManager] is the single source of truth for this data.
 * All consumers (UI, Overlay, Services) observe this via [StateFlow].
 *
 * @property state              Current scroll automation state.
 * @property currentApp         Package name of the foreground application, if detected.
 * @property elapsedTimeMs      Total session duration in milliseconds.
 * @property remainingDelayMs   Countdown to the next gesture in milliseconds.
 * @property gestureCount       Total gestures dispatched in this session.
 * @property config             Active swipe configuration for this session.
 * @property currentAppProfile  The resolved profile of the foreground app, if supported.
 * @property eventLog           Rolling log of recent runtime events for diagnostics.
 * @property screenState        Current device screen state (ON, OFF, LOCKED).
 * @property detectorState      Current detector lifecycle state.
 * @property lastGestureTimeMs  Timestamp of the last successful gesture dispatch.
 * @property lastCancellationReason Why the last gesture was cancelled or skipped.
 * @property pendingGestureApp  Which app a gesture is currently scheduled for.
 * @property isSafeModeActive   Whether Safe Mode has been triggered.
 * @property safeModeReason     The reason Safe Mode was activated.
 * @property isSystemUIForeground True if the current foreground app is a known system UI package.
 * @property isForegroundUnknown True if the foreground app could not be determined.
 */
data class SessionData(
    val state: ScrollState = ScrollState.Idle,
    val currentApp: String? = null,
    val elapsedTimeMs: Long = 0L,
    val remainingDelayMs: Long = 0L,
    val gestureCount: Int = 0,
    val config: SwipeConfig = SwipeConfig(),
    val currentAppProfile: AppProfile? = null,
    val eventLog: List<String> = emptyList(),
    val screenState: ScreenState = ScreenState.ON,
    val detectorState: DetectorState = DetectorState.IDLE,
    val lastGestureTimeMs: Long = 0L,
    val lastCancellationReason: String? = null,
    val pendingGestureApp: String? = null,
    val isSafeModeActive: Boolean = false,
    val safeModeReason: String? = null,
    val isSystemUIForeground: Boolean = false,
    val isForegroundUnknown: Boolean = false
) {
    /** Derive the [ScrollEngineKey] for selective engine restarts. */
    fun toScrollEngineKey(): ScrollEngineKey = ScrollEngineKey(
        foregroundApp = currentApp,
        screenState = screenState,
        scrollState = state,
        activeProfile = currentAppProfile,
        isSystemUIForeground = isSystemUIForeground,
        isForegroundUnknown = isForegroundUnknown
    )
}
