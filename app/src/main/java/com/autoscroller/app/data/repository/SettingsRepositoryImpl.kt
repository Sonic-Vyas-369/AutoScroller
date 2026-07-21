package com.autoscroller.app.data.repository

import com.autoscroller.app.data.datastore.SettingsDataStore
import com.autoscroller.app.domain.model.SwipeConfig
import com.autoscroller.app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Concrete [SettingsRepository] implementation backed by [SettingsDataStore].
 *
 * Currently a thin delegation layer. As the app grows, this class may add:
 * - In-memory caching
 * - Settings migration logic
 * - Cross-repository coordination (e.g., resetting stats on config change)
 */
@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val settingsDataStore: SettingsDataStore
) : SettingsRepository {

    override val swipeConfig: Flow<SwipeConfig> = settingsDataStore.swipeConfig

    override val isDarkTheme: Flow<Boolean> = settingsDataStore.isDarkTheme

    override suspend fun updateDelay(delayMs: Long) {
        settingsDataStore.updateDelay(delayMs)
    }

    override suspend fun updateSwipeSpeed(speedMs: Long) {
        settingsDataStore.updateSwipeSpeed(speedMs)
    }

    override suspend fun updateSwipeDistance(distanceRatio: Float) {
        settingsDataStore.updateSwipeDistance(distanceRatio)
    }

    override suspend fun updateTheme(isDark: Boolean) {
        settingsDataStore.updateTheme(isDark)
    }
}
