package com.autoscroller.app.detector

import com.autoscroller.app.domain.model.AppProfile
import com.autoscroller.app.domain.model.DetectorType

/**
 * Strategy interface for determining when to trigger the next scroll gesture.
 *
 * Follows the Strategy Pattern — each implementation encapsulates a different
 * detection algorithm. The detector is selected per [AppProfile] so different
 * apps can use different strategies.
 *
 * Lifecycle:
 * 1. [initialize] — Called once with the active profile before the scroll loop.
 * 2. [shouldScroll] — Called repeatedly; suspends until the detector decides to scroll.
 * 3. [cleanup] — Called when the scroll session ends or the detector is swapped.
 *
 * Implementors should ensure that [shouldScroll] is cancellable (uses
 * suspending functions like `delay` rather than blocking calls).
 */
interface ScrollTriggerDetector {

    /** The type of this detector */
    val type: DetectorType

    /**
     * Initialize the detector with the active application profile.
     * Called once before the scroll loop begins.
     */
    suspend fun initialize(profile: AppProfile)

    /**
     * Suspends until the detector determines it's time to scroll.
     *
     * @return true if a scroll gesture should be dispatched, false to skip.
     */
    suspend fun shouldScroll(): Boolean

    /**
     * Release any resources held by the detector.
     * Called when the scroll session ends or the profile changes.
     */
    suspend fun cleanup()
}
