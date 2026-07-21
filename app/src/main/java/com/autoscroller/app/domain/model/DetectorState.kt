package com.autoscroller.app.domain.model

/**
 * Represents the current state of the scroll trigger detector.
 *
 * Tracked in [SessionData] and displayed in Developer Mode.
 *
 * - [IDLE]: No detector is active.
 * - [ACTIVE]: A detector is running and timing gestures.
 * - [PAUSED]: A detector exists but is suspended (screen off, unsupported app, safe mode).
 */
enum class DetectorState {
    IDLE,
    ACTIVE,
    PAUSED
}
