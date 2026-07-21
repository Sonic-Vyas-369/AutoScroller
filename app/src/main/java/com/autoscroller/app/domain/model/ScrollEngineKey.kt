package com.autoscroller.app.domain.model

/**
 * Composite key that determines when the scroll engine should restart.
 *
 * The [AutoScrollForegroundService] collects a `StateFlow<ScrollEngineKey>`
 * derived from [SessionData] via `map { ... }.distinctUntilChanged()`.
 * When any field in this key changes, `collectLatest` cancels the previous
 * gesture loop and starts a new one.
 *
 * Fields deliberately excluded (they change frequently but should NOT
 * restart the engine):
 * - `elapsedTimeMs`, `gestureCount`, `remainingDelayMs`, `eventLog`
 */
data class ScrollEngineKey(
    val foregroundApp: String?,
    val screenState: ScreenState,
    val scrollState: ScrollState,
    val activeProfile: AppProfile?,
    val isSystemUIForeground: Boolean,
    val isForegroundUnknown: Boolean
)
