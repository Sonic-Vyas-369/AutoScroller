package com.autoscroller.app.handler

import com.autoscroller.app.domain.model.AppProfile
import com.autoscroller.app.domain.model.Gesture
import com.autoscroller.app.domain.model.SwipeConfig

/**
 * Strategy interface for application-specific behavior.
 *
 * This allows the core scrolling engine to support different applications
 * that might require unique gestures or custom delay logic without
 * polluting the main loop with if/else statements.
 */
interface AppHandler {
    
    /** The package name this handler is responsible for. */
    val packageName: String
    
    /** 
     * Determines the next gesture to execute for this application based
     * on its profile and the current context.
     *
     * @param profile The current configuration profile for the application.
     * @param config The active global swipe configuration.
     * @return The [Gesture] to execute, or null if no gesture should be executed right now.
     */
    fun buildNextGesture(profile: AppProfile, config: SwipeConfig): Gesture?
}
