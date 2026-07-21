package com.autoscroller.app.core.event

import com.autoscroller.app.domain.model.ScrollState

/**
 * Sealed hierarchy representing all application events.
 *
 * Components communicate through these events via [EventBus] instead of
 * direct references, improving modularity and testability.
 *
 * ```
 * AccessibilityService ──→ EventBus ──→ ForegroundService
 *                                   ──→ Overlay
 *                                   ──→ Statistics
 *                                   ──→ UI
 * ```
 */
sealed class AppEvent {

    // ── Scroll Lifecycle ──────────────────────────────────────────────

    /** Events related to the scroll automation lifecycle. */
    sealed class ScrollEvent : AppEvent() {
        data object Started : ScrollEvent()
        data object Stopped : ScrollEvent()
        data object Paused : ScrollEvent()
        data object Resumed : ScrollEvent()
        data class StateChanged(val state: ScrollState) : ScrollEvent()
    }

    // ── Gesture Execution ─────────────────────────────────────────────

    /** Events emitted during the gesture lifecycle. */
    sealed class GestureEvent : AppEvent() {
        /** A gesture has been scheduled for the given app. */
        data class Scheduled(val app: String) : GestureEvent()
        /** A scheduled gesture was cancelled before execution. */
        data class Cancelled(val reason: String) : GestureEvent()
        /** A gesture was skipped entirely (e.g., unsupported app). */
        data class Skipped(val reason: String) : GestureEvent()
        /** A gesture was dispatched. */
        data class Executed(val gestureType: String, val success: Boolean) : GestureEvent()
        /** A gesture dispatch failed. */
        data class Failed(val reason: String) : GestureEvent()
    }

    // ── App Detection ─────────────────────────────────────────────────

    /** Events related to foreground application detection. */
    sealed class AppDetectionEvent : AppEvent() {
        data class ForegroundAppChanged(
            val packageName: String,
            val timestampNanos: Long = System.nanoTime()
        ) : AppDetectionEvent()
        data class SupportedAppDetected(val packageName: String) : AppDetectionEvent()
        data class UnsupportedAppDetected(val packageName: String) : AppDetectionEvent()
        data object OverlayStateChanged : AppDetectionEvent()
    }

    // ── Detector Lifecycle ────────────────────────────────────────────

    /** Events tracking detector state changes. */
    sealed class DetectorEvent : AppEvent() {
        data class Started(val type: String) : DetectorEvent()
        data object Paused : DetectorEvent()
        data object Resumed : DetectorEvent()
        data class Restarted(val reason: String) : DetectorEvent()
    }

    // ── Screen State ──────────────────────────────────────────────────

    /** Events tracking device screen lifecycle. */
    sealed class ScreenEvent : AppEvent() {
        data object ScreenOff : ScreenEvent()
        data object ScreenOn : ScreenEvent()
        data object Unlocked : ScreenEvent()
    }

    // ── Timer Lifecycle ───────────────────────────────────────────────

    /** Events tracking timer state. */
    sealed class TimerEvent : AppEvent() {
        data object Restarted : TimerEvent()
        data object Cancelled : TimerEvent()
    }

    // ── Service Lifecycle ─────────────────────────────────────────────

    /** Events tracking Android service lifecycle changes. */
    sealed class ServiceEvent : AppEvent() {
        data object ForegroundServiceStarted : ServiceEvent()
        data object ForegroundServiceStopped : ServiceEvent()
        data object AccessibilityServiceConnected : ServiceEvent()
        data object AccessibilityServiceDisconnected : ServiceEvent()
    }

    // ── Notification Lifecycle ────────────────────────────────────────

    /** Events tracking foreground notification changes. */
    sealed class NotificationEvent : AppEvent() {
        data object Created : NotificationEvent()
        data class Updated(val content: String) : NotificationEvent()
        data object Removed : NotificationEvent()
    }

    // ── Safe Mode ─────────────────────────────────────────────────────

    /** Events related to the automatic Safe Mode protection. */
    sealed class SafeModeEvent : AppEvent() {
        data class Activated(val reason: String) : SafeModeEvent()
        data object Deactivated : SafeModeEvent()
    }
}
