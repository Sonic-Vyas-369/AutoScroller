package com.autoscroller.app.detector;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class DetectorFactory_Factory implements Factory<DetectorFactory> {
  @Override
  public DetectorFactory get() {
    return newInstance();
  }

  public static DetectorFactory_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static DetectorFactory newInstance() {
    return new DetectorFactory();
  }

  private static final class InstanceHolder {
    static final DetectorFactory_Factory INSTANCE = new DetectorFactory_Factory();
  }
}
