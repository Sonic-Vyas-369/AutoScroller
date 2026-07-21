package com.autoscroller.app.handler

import com.autoscroller.app.domain.model.AppProfile
import com.autoscroller.app.domain.model.Gesture
import com.autoscroller.app.domain.model.SwipeDirection
import com.autoscroller.app.domain.model.SwipeConfig
import javax.inject.Inject

/**
 * Standard implementation of [AppHandler] used for most applications.
 *
 * It generates a basic swipe gesture in the direction configured in the
 * application's profile.
 */
class DefaultAppHandler @Inject constructor() : AppHandler {

    override val packageName: String = "*" // Catch-all

    override fun buildNextGesture(profile: AppProfile, config: SwipeConfig): Gesture? {
        val speedMs = config.swipeSpeedMs
        val distanceRatio = config.swipeDistanceRatio

        return when (profile.swipeDirection) {
            SwipeDirection.UP -> Gesture.SwipeUp(speedMs, distanceRatio)
            SwipeDirection.DOWN -> Gesture.SwipeDown(speedMs, distanceRatio)
            SwipeDirection.LEFT -> Gesture.SwipeLeft(speedMs, distanceRatio)
            SwipeDirection.RIGHT -> Gesture.SwipeRight(speedMs, distanceRatio)
        }
    }
}
