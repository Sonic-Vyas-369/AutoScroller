package com.autoscroller.app.ui.screens.home;

import android.content.Context;
import com.autoscroller.app.domain.repository.SettingsRepository;
import com.autoscroller.app.domain.usecase.ObserveSessionUseCase;
import com.autoscroller.app.domain.usecase.StartAutoScrollUseCase;
import com.autoscroller.app.domain.usecase.StopAutoScrollUseCase;
import com.autoscroller.app.domain.usecase.UpdateSwipeConfigUseCase;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class HomeViewModel_Factory implements Factory<HomeViewModel> {
  private final Provider<ObserveSessionUseCase> observeSessionUseCaseProvider;

  private final Provider<StartAutoScrollUseCase> startAutoScrollUseCaseProvider;

  private final Provider<StopAutoScrollUseCase> stopAutoScrollUseCaseProvider;

  private final Provider<UpdateSwipeConfigUseCase> updateSwipeConfigUseCaseProvider;

  private final Provider<SettingsRepository> settingsRepositoryProvider;

  private final Provider<Context> contextProvider;

  public HomeViewModel_Factory(Provider<ObserveSessionUseCase> observeSessionUseCaseProvider,
      Provider<StartAutoScrollUseCase> startAutoScrollUseCaseProvider,
      Provider<StopAutoScrollUseCase> stopAutoScrollUseCaseProvider,
      Provider<UpdateSwipeConfigUseCase> updateSwipeConfigUseCaseProvider,
      Provider<SettingsRepository> settingsRepositoryProvider, Provider<Context> contextProvider) {
    this.observeSessionUseCaseProvider = observeSessionUseCaseProvider;
    this.startAutoScrollUseCaseProvider = startAutoScrollUseCaseProvider;
    this.stopAutoScrollUseCaseProvider = stopAutoScrollUseCaseProvider;
    this.updateSwipeConfigUseCaseProvider = updateSwipeConfigUseCaseProvider;
    this.settingsRepositoryProvider = settingsRepositoryProvider;
    this.contextProvider = contextProvider;
  }

  @Override
  public HomeViewModel get() {
    return newInstance(observeSessionUseCaseProvider.get(), startAutoScrollUseCaseProvider.get(), stopAutoScrollUseCaseProvider.get(), updateSwipeConfigUseCaseProvider.get(), settingsRepositoryProvider.get(), contextProvider.get());
  }

  public static HomeViewModel_Factory create(
      Provider<ObserveSessionUseCase> observeSessionUseCaseProvider,
      Provider<StartAutoScrollUseCase> startAutoScrollUseCaseProvider,
      Provider<StopAutoScrollUseCase> stopAutoScrollUseCaseProvider,
      Provider<UpdateSwipeConfigUseCase> updateSwipeConfigUseCaseProvider,
      Provider<SettingsRepository> settingsRepositoryProvider, Provider<Context> contextProvider) {
    return new HomeViewModel_Factory(observeSessionUseCaseProvider, startAutoScrollUseCaseProvider, stopAutoScrollUseCaseProvider, updateSwipeConfigUseCaseProvider, settingsRepositoryProvider, contextProvider);
  }

  public static HomeViewModel newInstance(ObserveSessionUseCase observeSessionUseCase,
      StartAutoScrollUseCase startAutoScrollUseCase, StopAutoScrollUseCase stopAutoScrollUseCase,
      UpdateSwipeConfigUseCase updateSwipeConfigUseCase, SettingsRepository settingsRepository,
      Context context) {
    return new HomeViewModel(observeSessionUseCase, startAutoScrollUseCase, stopAutoScrollUseCase, updateSwipeConfigUseCase, settingsRepository, context);
  }
}
