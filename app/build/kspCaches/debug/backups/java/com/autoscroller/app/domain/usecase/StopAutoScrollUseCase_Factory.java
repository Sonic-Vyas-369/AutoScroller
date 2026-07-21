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
public final class StopAutoScrollUseCase_Factory implements Factory<StopAutoScrollUseCase> {
  private final Provider<SessionManager> sessionManagerProvider;

  public StopAutoScrollUseCase_Factory(Provider<SessionManager> sessionManagerProvider) {
    this.sessionManagerProvider = sessionManagerProvider;
  }

  @Override
  public StopAutoScrollUseCase get() {
    return newInstance(sessionManagerProvider.get());
  }

  public static StopAutoScrollUseCase_Factory create(
      Provider<SessionManager> sessionManagerProvider) {
    return new StopAutoScrollUseCase_Factory(sessionManagerProvider);
  }

  public static StopAutoScrollUseCase newInstance(SessionManager sessionManager) {
    return new StopAutoScrollUseCase(sessionManager);
  }
}
