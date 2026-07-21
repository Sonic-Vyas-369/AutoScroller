package com.autoscroller.app.domain.repository

import com.autoscroller.app.domain.model.SwipeConfig
import kotlinx.coroutines.flow.Flow

/**
 * Domain-layer interface for reading and writing user settings.
 *
 * The data layer provides the implementation ([SettingsRepositoryImpl])
 * backed by DataStore. ViewModels and UseCases depend only on this interface.
 */
interface SettingsRepository {

    /** Observable stream of the current swipe configuration. */
    val swipeConfig: Flow<SwipeConfig>

    /** Observable stream of the dark theme preference. */
    val isDarkTheme: Flow<Boolean>

    /** Update the delay between consecutive gestures. */
    suspend fun updateDelay(delayMs: Long)

    /** Update the swipe stroke duration (speed). */
    suspend fun updateSwipeSpeed(speedMs: Long)

    /** Update the swipe distance as a screen-height ratio. */
    suspend fun updateSwipeDistance(distanceRatio: Float)

    /** Toggle dark/light theme preference. */
    suspend fun updateTheme(isDark: Boolean)
}
