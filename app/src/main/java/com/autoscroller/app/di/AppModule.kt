package com.autoscroller.app.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import com.autoscroller.app.core.dispatchers.DefaultDispatcherProvider
import com.autoscroller.app.core.dispatchers.DispatcherProvider
import com.autoscroller.app.data.repository.SettingsRepositoryImpl
import com.autoscroller.app.domain.repository.SettingsRepository
import com.autoscroller.app.data.repository.AppRegistryImpl
import com.autoscroller.app.domain.repository.AppRegistry
import com.autoscroller.app.gesture.AccessibilityGestureManager
import com.autoscroller.app.gesture.GestureManager
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt dependency injection module for the application.
 *
 * Provides:
 * - [DataStore] instance for settings persistence
 * - Interface-to-implementation bindings for the domain layer
 *
 * Components with `@Inject constructor` (EventBus, SessionManager,
 * DetectorFactory, SettingsDataStore, all UseCases) are auto-discovered
 * by Hilt and don't need explicit module entries.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {

    /** Bind [SettingsRepository] interface to its DataStore-backed implementation. */
    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository

    /** Bind [AppRegistry] interface to its DataStore-backed implementation. */
    @Binds
    @Singleton
    abstract fun bindAppRegistry(impl: AppRegistryImpl): AppRegistry

    /** Bind [GestureManager] interface to the Accessibility-based implementation. */
    @Binds
    @Singleton
    abstract fun bindGestureManager(impl: AccessibilityGestureManager): GestureManager

    /** Bind [DispatcherProvider] interface to the default Android dispatchers. */
    @Binds
    @Singleton
    abstract fun bindDispatcherProvider(impl: DefaultDispatcherProvider): DispatcherProvider

    companion object {
        private const val DATASTORE_NAME = "autoscroller_settings"

        /**
         * Provides the singleton [DataStore] instance for user preferences.
         *
         * IMPORTANT: Only one DataStore instance per file should exist in the
         * process. Hilt's @Singleton scope guarantees this.
         */
        @Provides
        @Singleton
        fun provideDataStore(
            @ApplicationContext context: Context
        ): DataStore<Preferences> {
            return PreferenceDataStoreFactory.create(
                produceFile = {
                    context.preferencesDataStoreFile(DATASTORE_NAME)
                }
            )
        }
    }
}
