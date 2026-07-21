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
public final class StartAutoScrollUseCase_Factory implements Factory<StartAutoScrollUseCase> {
  private final Provider<SessionManager> sessionManagerProvider;

  public StartAutoScrollUseCase_Factory(Provider<SessionManager> sessionManagerProvider) {
    this.sessionManagerProvider = sessionManagerProvider;
  }

  @Override
  public StartAutoScrollUseCase get() {
    return newInstance(sessionManagerProvider.get());
  }

  public static StartAutoScrollUseCase_Factory create(
      Provider<SessionManager> sessionManagerProvider) {
    return new StartAutoScrollUseCase_Factory(sessionManagerProvider);
  }

  public static StartAutoScrollUseCase newInstance(SessionManager sessionManager) {
    return new StartAutoScrollUseCase(sessionManager);
  }
}
