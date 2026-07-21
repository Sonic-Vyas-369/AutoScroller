package com.autoscroller.app.data.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.autoscroller.app.core.constants.AppConstants
import com.autoscroller.app.domain.model.SwipeConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Low-level DataStore accessor for user settings.
 *
 * Reads preferences as reactive [Flow]s and writes individual fields
 * with input validation (clamping to valid ranges).
 *
 * This class is consumed by [SettingsRepositoryImpl] — it should not be
 * accessed directly from ViewModels or UseCases.
 */
@Singleton
class SettingsDataStore @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {

    /** Observable swipe configuration assembled from individual preference keys. */
    val swipeConfig: Flow<SwipeConfig> = dataStore.data.map { prefs ->
        SwipeConfig(
            delayMs = prefs[PreferencesKeys.DELAY_MS]
                ?: AppConstants.Defaults.DELAY_MS,
            swipeSpeedMs = prefs[PreferencesKeys.SWIPE_SPEED_MS]
                ?: AppConstants.Defaults.SWIPE_SPEED_MS,
            swipeDistanceRatio = prefs[PreferencesKeys.SWIPE_DISTANCE_RATIO]
                ?: AppConstants.Defaults.SWIPE_DISTANCE_RATIO
        )
    }

    /** Observable dark theme preference. Defaults to true (dark mode). */
    val isDarkTheme: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[PreferencesKeys.IS_DARK_THEME] ?: true
    }

    suspend fun updateDelay(delayMs: Long) {
        dataStore.edit { prefs ->
            prefs[PreferencesKeys.DELAY_MS] = delayMs.coerceIn(
                AppConstants.Defaults.MIN_DELAY_MS,
                AppConstants.Defaults.MAX_DELAY_MS
            )
        }
    }

    suspend fun updateSwipeSpeed(speedMs: Long) {
        dataStore.edit { prefs ->
            prefs[PreferencesKeys.SWIPE_SPEED_MS] = speedMs.coerceIn(
                AppConstants.Defaults.MIN_SWIPE_SPEED_MS,
                AppConstants.Defaults.MAX_SWIPE_SPEED_MS
            )
        }
    }

    suspend fun updateSwipeDistance(distanceRatio: Float) {
        dataStore.edit { prefs ->
            prefs[PreferencesKeys.SWIPE_DISTANCE_RATIO] = distanceRatio.coerceIn(
                AppConstants.Defaults.MIN_DISTANCE_RATIO,
                AppConstants.Defaults.MAX_DISTANCE_RATIO
            )
        }
    }

    suspend fun updateTheme(isDark: Boolean) {
        dataStore.edit { prefs ->
            prefs[PreferencesKeys.IS_DARK_THEME] = isDark
        }
    }
}
