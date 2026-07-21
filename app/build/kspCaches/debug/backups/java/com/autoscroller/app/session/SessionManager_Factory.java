package com.autoscroller.app.session;

import com.autoscroller.app.core.event.EventBus;
import com.autoscroller.app.domain.repository.AppRegistry;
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
public final class SessionManager_Factory implements Factory<SessionManager> {
  private final Provider<EventBus> eventBusProvider;

  private final Provider<AppRegistry> appRegistryProvider;

  public SessionManager_Factory(Provider<EventBus> eventBusProvider,
      Provider<AppRegistry> appRegistryProvider) {
    this.eventBusProvider = eventBusProvider;
    this.appRegistryProvider = appRegistryProvider;
  }

  @Override
  public SessionManager get() {
    return newInstance(eventBusProvider.get(), appRegistryProvider.get());
  }

  public static SessionManager_Factory create(Provider<EventBus> eventBusProvider,
      Provider<AppRegistry> appRegistryProvider) {
    return new SessionManager_Factory(eventBusProvider, appRegistryProvider);
  }

  public static SessionManager newInstance(EventBus eventBus, AppRegistry appRegistry) {
    return new SessionManager(eventBus, appRegistry);
  }
}
