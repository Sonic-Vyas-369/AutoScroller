package com.autoscroller.app.gesture

import com.autoscroller.app.domain.model.Gesture

/**
 * Abstraction for gesture execution.
 *
 * Accepts any [Gesture] sealed class subclass and dispatches it through
 * the appropriate Android mechanism. The current implementation uses
 * AccessibilityService gesture dispatch; future implementations could
 * use different mechanisms (e.g., root-based input injection).
 *
 * Design: `execute(Gesture)` pattern allows adding new gesture types
 * (Tap, DoubleTap, CustomPath, etc.) without modifying this interface.
 */
interface GestureManager {

    /**
     * Executes the given [gesture] on the device screen.
     *
     * @param gesture The gesture to execute (swipe, tap, long press, etc.)
     * @return true if the gesture completed successfully, false otherwise.
     */
    suspend fun execute(gesture: Gesture): Boolean
}
