package com.autoscroller.app.domain.usecase;

import com.autoscroller.app.domain.repository.SettingsRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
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
public final class UpdateSwipeConfigUseCase_Factory implements Factory<UpdateSwipeConfigUseCase> {
  private final Provider<SettingsRepository> settingsRepositoryProvider;

  public UpdateSwipeConfigUseCase_Factory(Provider<SettingsRepository> settingsRepositoryProvider) {
    this.settingsRepositoryProvider = settingsRepositoryProvider;
  }

  @Override
  public UpdateSwipeConfigUseCase get() {
    return newInstance(settingsRepositoryProvider.get());
  }

  public static UpdateSwipeConfigUseCase_Factory create(
      Provider<SettingsRepository> settingsRepositoryProvider) {
    return new UpdateSwipeConfigUseCase_Factory(settingsRepositoryProvider);
  }

  public static UpdateSwipeConfigUseCase newInstance(SettingsRepository settingsRepository) {
    return new UpdateSwipeConfigUseCase(settingsRepository);
  }
}
