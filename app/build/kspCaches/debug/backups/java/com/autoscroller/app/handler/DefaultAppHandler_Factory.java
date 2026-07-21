package com.autoscroller.app.handler;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class DefaultAppHandler_Factory implements Factory<DefaultAppHandler> {
  @Override
  public DefaultAppHandler get() {
    return newInstance();
  }

  public static DefaultAppHandler_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static DefaultAppHandler newInstance() {
    return new DefaultAppHandler();
  }

  private static final class InstanceHolder {
    static final DefaultAppHandler_Factory INSTANCE = new DefaultAppHandler_Factory();
  }
}
