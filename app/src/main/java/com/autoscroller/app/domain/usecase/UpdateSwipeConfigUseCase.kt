package com.autoscroller.app.domain.usecase

import com.autoscroller.app.domain.repository.SettingsRepository
import javax.inject.Inject

/**
 * Encapsulates swipe configuration update operations.
 *
 * Centralizes validation and persistence of swipe parameters so that
 * multiple ViewModels or screens can update settings through a single,
 * consistent entry point.
 */
class UpdateSwipeConfigUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository
) {
    /** Update the delay between consecutive gestures. */
    suspend fun updateDelay(delayMs: Long) {
        settingsRepository.updateDelay(delayMs)
    }

    /** Update the swipe stroke duration (speed). */
    suspend fun updateSwipeSpeed(speedMs: Long) {
        settingsRepository.updateSwipeSpeed(speedMs)
    }

    /** Update the swipe distance as a screen-height ratio. */
    suspend fun updateSwipeDistance(distanceRatio: Float) {
        settingsRepository.updateSwipeDistance(distanceRatio)
    }
}
