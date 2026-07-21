package com.autoscroller.app.domain.repository

import com.autoscroller.app.domain.model.AppProfile
import com.autoscroller.app.handler.AppHandler
import kotlinx.coroutines.flow.Flow

interface AppRegistry {
    /** Emits the list of all registered applications. */
    val profiles: Flow<List<AppProfile>>

    /** Suspends until the registry is initialized and returns the current profile for a package name. */
    suspend fun getProfile(packageName: String): AppProfile?

    /** Synchronously returns the current profile for a package name if already loaded. */
    fun getProfileOrNull(packageName: String): AppProfile?

    /** Returns the [AppHandler] mapped to this application, or a default one. */
    fun getHandler(packageName: String): AppHandler

    /** Adds or updates an application profile. */
    suspend fun saveProfile(profile: AppProfile)

    /** Removes an application profile. */
    suspend fun deleteProfile(packageName: String)
}
