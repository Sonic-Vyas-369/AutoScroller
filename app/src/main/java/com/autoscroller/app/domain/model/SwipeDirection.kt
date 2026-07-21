package com.autoscroller.app.domain.model

import kotlinx.serialization.Serializable

/**
 * Supported swipe directions for gesture execution.
 *
 * Each direction maps to a specific [Gesture] subclass when the
 * [GestureManager] constructs the actual gesture to dispatch.
 */
@Serializable
enum class SwipeDirection {
    UP,
    DOWN,
    LEFT,
    RIGHT
}
