package com.autoscroller.app.domain.usecase;

import com.autoscroller.app.session.SessionManager;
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
public final class ObserveSessionUseCase_Factory implements Factory<ObserveSessionUseCase> {
  private final Provider<SessionManager> sessionManagerProvider;

  public ObserveSessionUseCase_Factory(Provider<SessionManager> sessionManagerProvider) {
    this.sessionManagerProvider = sessionManagerProvider;
  }

  @Override
  public ObserveSessionUseCase get() {
    return newInstance(sessionManagerProvider.get());
  }

  public static ObserveSessionUseCase_Factory create(
      Provider<SessionManager> sessionManagerProvider) {
    return new ObserveSessionUseCase_Factory(sessionManagerProvider);
  }

  public static ObserveSessionUseCase newInstance(SessionManager sessionManager) {
    return new ObserveSessionUseCase(sessionManager);
  }
}
