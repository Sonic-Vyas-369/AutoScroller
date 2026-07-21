package com.autoscroller.app.data.repository;

import androidx.datastore.core.DataStore;
import androidx.datastore.preferences.core.Preferences;
import com.autoscroller.app.handler.DefaultAppHandler;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast",
    "deprecation",
    "nullness:initialization.field.uninitialized"
})
public final class AppRegistryImpl_Factory implements Factory<AppRegistryImpl> {
  private final Provider<DataStore<Preferences>> dataStoreProvider;

  private final Provider<DefaultAppHandler> defaultAppHandlerProvider;

  public AppRegistryImpl_Factory(Provider<DataStore<Preferences>> dataStoreProvider,
      Provider<DefaultAppHandler> defaultAppHandlerProvider) {
    this.dataStoreProvider = dataStoreProvider;
    this.defaultAppHandlerProvider = defaultAppHandlerProvider;
  }

  @Override
  public AppRegistryImpl get() {
    return newInstance(dataStoreProvider.get(), defaultAppHandlerProvider.get());
  }

  public static AppRegistryImpl_Factory create(Provider<DataStore<Preferences>> dataStoreProvider,
      Provider<DefaultAppHandler> defaultAppHandlerProvider) {
    return new AppRegistryImpl_Factory(dataStoreProvider, defaultAppHandlerProvider);
  }

  public static AppRegistryImpl newInstance(DataStore<Preferences> dataStore,
      DefaultAppHandler defaultAppHandler) {
    return new AppRegistryImpl(dataStore, defaultAppHandler);
  }
}
