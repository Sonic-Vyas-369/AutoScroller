package com.autoscroller.app.domain.model

import com.autoscroller.app.core.constants.AppConstants

/**
 * User-configurable parameters controlling swipe behavior.
 *
 * @property delayMs      Milliseconds between consecutive swipe gestures.
 * @property swipeSpeedMs Duration of the swipe stroke animation in milliseconds.
 * @property swipeDistanceRatio Swipe distance as a ratio of screen height (0.0–1.0).
 */
data class SwipeConfig(
    val delayMs: Long = AppConstants.Defaults.DELAY_MS,
    val swipeSpeedMs: Long = AppConstants.Defaults.SWIPE_SPEED_MS,
    val swipeDistanceRatio: Float = AppConstants.Defaults.SWIPE_DISTANCE_RATIO
)
