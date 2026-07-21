# AutoScroller ProGuard Rules

# Hilt
-keepattributes *Annotation*
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
-keep class * extends dagger.hilt.android.internal.managers.ViewComponentManager$FragmentContextWrapper { *; }

# Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}

# Compose
-keep class androidx.compose.** { *; }

# Keep AccessibilityService (critical — framework instantiates via reflection)
-keep class com.autoscroller.app.accessibility.AutoScrollAccessibilityService { *; }

# Keep ForegroundService
-keep class com.autoscroller.app.service.AutoScrollForegroundService { *; }
