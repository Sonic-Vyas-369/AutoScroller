package com.autoscroller.app.domain.model

/**
 * Sealed hierarchy of all supported gestures.
 *
 * The [GestureManager] accepts any [Gesture] subclass via `execute(gesture)`,
 * making it straightforward to add new gesture types without modifying
 * existing dispatch logic.
 *
 * Coordinate parameters (x, y) are expressed as **ratios** (0.0–1.0) of
 * screen dimensions, not absolute pixels, ensuring device independence.
 *
 * @property durationMs How long the gesture stroke takes to execute.
 */
sealed class Gesture {
    abstract val durationMs: Long

    /** Vertical swipe from bottom toward top. Primary gesture for scrolling feeds. */
    data class SwipeUp(
        override val durationMs: Long = 300L,
        val distanceRatio: Float = 0.7f
    ) : Gesture()

    /** Vertical swipe from top toward bottom. */
    data class SwipeDown(
        override val durationMs: Long = 300L,
        val distanceRatio: Float = 0.7f
    ) : Gesture()

    /** Horizontal swipe from right toward left. */
    data class SwipeLeft(
        override val durationMs: Long = 300L,
        val distanceRatio: Float = 0.7f
    ) : Gesture()

    /** Horizontal swipe from left toward right. */
    data class SwipeRight(
        override val durationMs: Long = 300L,
        val distanceRatio: Float = 0.7f
    ) : Gesture()

    /** Single tap at a screen position. Coordinates are screen-ratio (0.0–1.0). */
    data class Tap(
        val x: Float = 0.5f,
        val y: Float = 0.5f,
        override val durationMs: Long = 50L
    ) : Gesture()

    /** Double tap at a screen position with configurable interval. */
    data class DoubleTap(
        val x: Float = 0.5f,
        val y: Float = 0.5f,
        override val durationMs: Long = 50L,
        val intervalMs: Long = 100L
    ) : Gesture()

    /** Long press at a screen position. */
    data class LongPress(
        val x: Float = 0.5f,
        val y: Float = 0.5f,
        override val durationMs: Long = 500L
    ) : Gesture()

    /**
     * Arbitrary path gesture defined by a sequence of points.
     * Points are screen-ratio coordinates (0.0–1.0).
     */
    data class CustomPath(
        val points: List<Pair<Float, Float>>,
        override val durationMs: Long = 300L
    ) : Gesture()
}
