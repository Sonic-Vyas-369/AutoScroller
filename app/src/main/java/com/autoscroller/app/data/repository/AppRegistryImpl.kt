package com.autoscroller.app.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.autoscroller.app.core.constants.AppConstants.LogTags
import com.autoscroller.app.core.logging.Logger
import com.autoscroller.app.data.datastore.PreferencesKeys
import com.autoscroller.app.domain.model.AppProfile
import com.autoscroller.app.domain.model.DetectorType
import com.autoscroller.app.domain.model.SwipeDirection
import com.autoscroller.app.domain.repository.AppRegistry
import com.autoscroller.app.handler.AppHandler
import com.autoscroller.app.handler.DefaultAppHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppRegistryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>,
    private val defaultAppHandler: DefaultAppHandler
) : AppRegistry {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _profiles = MutableStateFlow<List<AppProfile>>(emptyList())
    override val profiles: Flow<List<AppProfile>> = _profiles.asStateFlow()

    private var isInitialized = false

    init {
        scope.launch {
            initializeRegistry()
        }
    }

    private suspend fun initializeRegistry() {
        val prefs = dataStore.data.first()
        val jsonStr = prefs[PreferencesKeys.APP_PROFILES_JSON]

        if (jsonStr.isNullOrEmpty()) {
            Logger.i(LogTags.DETECTOR, "No saved profiles found. Seeding default apps.")
            _profiles.value = seedDefaultProfiles()
            saveToDataStore(_profiles.value)
        } else {
            try {
                val loadedProfiles = Json.decodeFromString<List<AppProfile>>(jsonStr)
                val migratedProfiles = migrateProfiles(loadedProfiles)
                _profiles.value = migratedProfiles
                if (migratedProfiles !== loadedProfiles) {
                    saveToDataStore(migratedProfiles)
                    Logger.i(LogTags.DETECTOR, "Migrated ${migratedProfiles.size} profiles (Morphe package updated).")
                } else {
                    Logger.i(LogTags.DETECTOR, "Loaded ${loadedProfiles.size} profiles from DataStore.")
                }
            } catch (e: Exception) {
                Logger.e(LogTags.DETECTOR, "Failed to parse profiles from JSON. Seeding defaults.", e)
                _profiles.value = seedDefaultProfiles()
                saveToDataStore(_profiles.value)
            }
        }
        isInitialized = true
    }

    override suspend fun getProfile(packageName: String): AppProfile? {
        if (!isInitialized) {
            initializeRegistry()
        }
        return _profiles.value.find { it.packageName == packageName }
    }

    override fun getProfileOrNull(packageName: String): AppProfile? {
        return _profiles.value.find { it.packageName == packageName }
    }

    override fun getHandler(packageName: String): AppHandler {
        // In the future, we could have a map of specific handlers injected here.
        // For Phase 2, everyone gets the default handler.
        return defaultAppHandler
    }

    override suspend fun saveProfile(profile: AppProfile) {
        val currentList = _profiles.value.toMutableList()
        val index = currentList.indexOfFirst { it.packageName == profile.packageName }
        
        if (index >= 0) {
            currentList[index] = profile
        } else {
            currentList.add(profile)
        }
        
        _profiles.value = currentList
        saveToDataStore(currentList)
        Logger.d(LogTags.DETECTOR, "Saved profile: ${profile.packageName} (Enabled=${profile.enabled})")
    }

    override suspend fun deleteProfile(packageName: String) {
        val currentList = _profiles.value.toMutableList()
        val wasRemoved = currentList.removeAll { it.packageName == packageName }
        
        if (wasRemoved) {
            _profiles.value = currentList
            saveToDataStore(currentList)
            Logger.d(LogTags.DETECTOR, "Deleted profile: $packageName")
        }
    }

    private suspend fun saveToDataStore(list: List<AppProfile>) {
        try {
            val jsonStr = Json.encodeToString(list)
            dataStore.edit { prefs ->
                prefs[PreferencesKeys.APP_PROFILES_JSON] = jsonStr
            }
        } catch (e: Exception) {
            Logger.e(LogTags.DETECTOR, "Failed to save profiles to DataStore.", e)
        }
    }

    private fun seedDefaultProfiles(): List<AppProfile> {
        return listOf(
            AppProfile(
                packageName = "com.google.android.youtube",
                displayName = "YouTube",
                enabled = true,
                detectorType = DetectorType.TIMER
            ),
            AppProfile(
                packageName = "com.zhiliaoapp.musically",
                displayName = "TikTok",
                enabled = true,
                detectorType = DetectorType.TIMER
            ),
            AppProfile(
                packageName = "com.instagram.android",
                displayName = "Instagram",
                enabled = true,
                detectorType = DetectorType.TIMER
            ),
            AppProfile(
                packageName = "com.facebook.katana",
                displayName = "Facebook",
                enabled = true,
                detectorType = DetectorType.TIMER
            ),
            AppProfile(
                packageName = "com.twitter.android",
                displayName = "X (Twitter)",
                enabled = true,
                detectorType = DetectorType.TIMER
            ),
            AppProfile(
                packageName = "com.snapchat.android",
                displayName = "Snapchat",
                enabled = true,
                detectorType = DetectorType.TIMER
            ),
            AppProfile(
                packageName = "app.revanced.android.youtube",
                displayName = "YouTube ReVanced",
                enabled = true,
                detectorType = DetectorType.TIMER
            ),
            AppProfile(
                packageName = "app.morphe.android.youtube",
                displayName = "YouTube Morphe",
                enabled = true,
                detectorType = DetectorType.TIMER
            )
        )
    }

    /**
     * One-time migration for existing DataStore profiles.
     * Replaces obsolete Morphe package name with the confirmed one.
     */
    private fun migrateProfiles(profiles: List<AppProfile>): List<AppProfile> {
        val oldPkg = "com.youtubemorphe.android"
        val newPkg = "app.morphe.android.youtube"

        if (profiles.any { it.packageName == oldPkg } && profiles.none { it.packageName == newPkg }) {
            return profiles.map { profile ->
                if (profile.packageName == oldPkg) {
                    profile.copy(packageName = newPkg, displayName = "YouTube Morphe")
                } else profile
            }
        }
        return profiles
    }
}
