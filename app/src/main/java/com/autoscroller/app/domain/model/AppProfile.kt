package com.autoscroller.app.domain.model

import kotlinx.serialization.Serializable

/**
 * Defines a supported application for auto-scroll automation.
 *
 * Users can manage profiles at runtime (add, remove, enable, disable) without
 * modifying source code. This supports official apps, forks, modified clients,
 * and future applications through package-name configuration.
 *
 * @property packageName         Android package name (e.g., "com.google.android.youtube").
 * @property displayName         Human-readable application name for UI display.
 * @property enabled             Whether auto-scroll is active for this application.
 * @property defaultDelayMs      Default delay between gestures for this app (overrides global).
 * @property swipeDirection      Default swipe direction for this app's content feed.
 * @property detectorType        Which detection strategy to use for this app.
 * @property contextDetectorType Phase 4 preparation: which context detector to use
 *                               (e.g., "ALWAYS_ACTIVE", "SHORTS_DETECTOR"). Unused in Phase 2.
 */
@Serializable
data class AppProfile(
    val packageName: String,
    val displayName: String,
    val enabled: Boolean = true,
    val defaultDelayMs: Long = 5000L,
    val swipeDirection: SwipeDirection = SwipeDirection.UP,
    val detectorType: DetectorType = DetectorType.TIMER,
    val contextDetectorType: String = "ALWAYS_ACTIVE"
)
