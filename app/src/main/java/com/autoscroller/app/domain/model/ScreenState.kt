package com.autoscroller.app.domain.model

/**
 * Represents the current state of the device screen.
 *
 * Used by [SessionManager] to determine whether gestures should execute.
 * The lifecycle is deterministic:
 * ```
 * ON ──→ OFF ──→ LOCKED (SCREEN_ON) ──→ ON (USER_PRESENT)
 * ```
 *
 * - [ON]: Screen is on and unlocked. Gestures may execute.
 * - [OFF]: Screen is off. All gestures and detectors must be paused.
 * - [LOCKED]: Screen is on but lock screen is showing. No gestures.
 */
enum class ScreenState {
    ON,
    OFF,
    LOCKED
}
