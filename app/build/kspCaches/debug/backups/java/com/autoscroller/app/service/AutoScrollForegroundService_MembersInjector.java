package com.autoscroller.app.service;

import com.autoscroller.app.core.event.EventBus;
import com.autoscroller.app.detector.DetectorFactory;
import com.autoscroller.app.domain.repository.AppRegistry;
import com.autoscroller.app.domain.repository.SettingsRepository;
import com.autoscroller.app.gesture.GestureManager;
import com.autoscroller.app.session.SessionManager;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;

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
public final class AutoScrollForegroundService_MembersInjector implements MembersInjector<AutoScrollForegroundService> {
  private final Provider<SessionManager> sessionManagerProvider;

  private final Provider<EventBus> eventBusProvider;

  private final Provider<GestureManager> gestureManagerProvider;

  private final Provider<DetectorFactory> detectorFactoryProvider;

  private final Provider<SettingsRepository> settingsRepositoryProvider;

  private final Provider<AppRegistry> appRegistryProvider;

  public AutoScrollForegroundService_MembersInjector(
      Provider<SessionManager> sessionManagerProvider, Provider<EventBus> eventBusProvider,
      Provider<GestureManager> gestureManagerProvider,
      Provider<DetectorFactory> detectorFactoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<AppRegistry> appRegistryProvider) {
    this.sessionManagerProvider = sessionManagerProvider;
    this.eventBusProvider = eventBusProvider;
    this.gestureManagerProvider = gestureManagerProvider;
    this.detectorFactoryProvider = detectorFactoryProvider;
    this.settingsRepositoryProvider = settingsRepositoryProvider;
    this.appRegistryProvider = appRegistryProvider;
  }

  public static MembersInjector<AutoScrollForegroundService> create(
      Provider<SessionManager> sessionManagerProvider, Provider<EventBus> eventBusProvider,
      Provider<GestureManager> gestureManagerProvider,
      Provider<DetectorFactory> detectorFactoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<AppRegistry> appRegistryProvider) {
    return new AutoScrollForegroundService_MembersInjector(sessionManagerProvider, eventBusProvider, gestureManagerProvider, detectorFactoryProvider, settingsRepositoryProvider, appRegistryProvider);
  }

  @Override
  public void injectMembers(AutoScrollForegroundService instance) {
    injectSessionManager(instance, sessionManagerProvider.get());
    injectEventBus(instance, eventBusProvider.get());
    injectGestureManager(instance, gestureManagerProvider.get());
    injectDetectorFactory(instance, detectorFactoryProvider.get());
    injectSettingsRepository(instance, settingsRepositoryProvider.get());
    injectAppRegistry(instance, appRegistryProvider.get());
  }

  @InjectedFieldSignature("com.autoscroller.app.service.AutoScrollForegroundService.sessionManager")
  public static void injectSessionManager(AutoScrollForegroundService instance,
      SessionManager sessionManager) {
    instance.sessionManager = sessionManager;
  }

  @InjectedFieldSignature("com.autoscroller.app.service.AutoScrollForegroundService.eventBus")
  public static void injectEventBus(AutoScrollForegroundService instance, EventBus eventBus) {
    instance.eventBus = eventBus;
  }

  @InjectedFieldSignature("com.autoscroller.app.service.AutoScrollForegroundService.gestureManager")
  public static void injectGestureManager(AutoScrollForegroundService instance,
      GestureManager gestureManager) {
    instance.gestureManager = gestureManager;
  }

  @InjectedFieldSignature("com.autoscroller.app.service.AutoScrollForegroundService.detectorFactory")
  public static void injectDetectorFactory(AutoScrollForegroundService instance,
      DetectorFactory detectorFactory) {
    instance.detectorFactory = detectorFactory;
  }

  @InjectedFieldSignature("com.autoscroller.app.service.AutoScrollForegroundService.settingsRepository")
  public static void injectSettingsRepository(AutoScrollForegroundService instance,
      SettingsRepository settingsRepository) {
    instance.settingsRepository = settingsRepository;
  }

  @InjectedFieldSignature("com.autoscroller.app.service.AutoScrollForegroundService.appRegistry")
  public static void injectAppRegistry(AutoScrollForegroundService instance,
      AppRegistry appRegistry) {
    instance.appRegistry = appRegistry;
  }
}
