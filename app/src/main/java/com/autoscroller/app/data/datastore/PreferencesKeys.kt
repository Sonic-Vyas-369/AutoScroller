package com.autoscroller.app.data.datastore

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

/**
 * Centralized DataStore preference keys.
 *
 * All keys are defined here to prevent typo-related bugs and to make
 * it easy to see the complete set of persisted preferences at a glance.
 */
object PreferencesKeys {

    // ── Swipe Configuration ───────────────────────────────────────────
    val DELAY_MS = longPreferencesKey("delay_ms")
    val SWIPE_SPEED_MS = longPreferencesKey("swipe_speed_ms")
    val SWIPE_DISTANCE_RATIO = floatPreferencesKey("swipe_distance_ratio")

    // ── Appearance ────────────────────────────────────────────────────
    val IS_DARK_THEME = booleanPreferencesKey("is_dark_theme")

    // ── App State ─────────────────────────────────────────────────────
    val IS_FIRST_LAUNCH = booleanPreferencesKey("is_first_launch")
    val APP_PROFILES_JSON = stringPreferencesKey("app_profiles_json")
}
