package com.autoscroller.app.domain.model

/**
 * Represents the current state of the auto-scroll automation.
 *
 * Forms a finite state machine:
 * ```
 * Idle ──→ Running ──→ Paused ──→ Running
 *                  └──→ Stopped ──→ Idle
 * ```
 */
sealed class ScrollState {
    data object Idle : ScrollState()
    data object Running : ScrollState()
    data object Paused : ScrollState()
    data object Stopped : ScrollState()

    /** True when the scroll engine is actively dispatching gestures. */
    val isActive: Boolean get() = this is Running

    /** True when the scroll engine has not been started. */
    val isIdle: Boolean get() = this is Idle

    /** True when the scroll engine is temporarily suspended. */
    val isPaused: Boolean get() = this is Paused
}
