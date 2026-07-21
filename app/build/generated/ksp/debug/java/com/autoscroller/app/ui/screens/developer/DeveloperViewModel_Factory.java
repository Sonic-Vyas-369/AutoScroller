package com.autoscroller.app.ui.screens.developer;

import android.content.Context;
import com.autoscroller.app.domain.usecase.ObserveSessionUseCase;
import com.autoscroller.app.gesture.GestureManager;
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
public final class DeveloperViewModel_Factory implements Factory<DeveloperViewModel> {
  private final Provider<ObserveSessionUseCase> observeSessionUseCaseProvider;

  private final Provider<GestureManager> gestureManagerProvider;

  private final Provider<Context> contextProvider;

  public DeveloperViewModel_Factory(Provider<ObserveSessionUseCase> observeSessionUseCaseProvider,
      Provider<GestureManager> gestureManagerProvider, Provider<Context> contextProvider) {
    this.observeSessionUseCaseProvider = observeSessionUseCaseProvider;
    this.gestureManagerProvider = gestureManagerProvider;
    this.contextProvider = contextProvider;
  }

  @Override
  public DeveloperViewModel get() {
    return newInstance(observeSessionUseCaseProvider.get(), gestureManagerProvider.get(), contextProvider.get());
  }

  public static DeveloperViewModel_Factory create(
      Provider<ObserveSessionUseCase> observeSessionUseCaseProvider,
      Provider<GestureManager> gestureManagerProvider, Provider<Context> contextProvider) {
    return new DeveloperViewModel_Factory(observeSessionUseCaseProvider, gestureManagerProvider, contextProvider);
  }

  public static DeveloperViewModel newInstance(ObserveSessionUseCase observeSessionUseCase,
      GestureManager gestureManager, Context context) {
    return new DeveloperViewModel(observeSessionUseCase, gestureManager, context);
  }
}
