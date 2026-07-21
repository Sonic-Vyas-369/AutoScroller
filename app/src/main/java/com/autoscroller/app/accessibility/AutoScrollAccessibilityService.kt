package com.autoscroller.app.accessibility

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import com.autoscroller.app.core.constants.AppConstants.LogTags
import com.autoscroller.app.core.event.AppEvent
import com.autoscroller.app.core.event.EventBus
import com.autoscroller.app.core.logging.Logger
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.autoscroller.app.core.constants.AppConstants

/**
 * Android Accessibility Service that provides two core capabilities:
 *
 * 1. **Gesture Dispatch** — Exposes the service instance so [GestureManager]
 *    can call [dispatchGesture] to perform swipe/tap automation.
 *
 * 2. **Foreground App Detection** — Monitors [TYPE_WINDOW_STATE_CHANGED]
 *    events to track which application is currently in the foreground.
 *
 * Since [AccessibilityService] is instantiated by the Android framework
 * (not Hilt), we use [EntryPointAccessors] to access DI-managed dependencies.
 *
 * The service instance is exposed via a companion-object [StateFlow] because
 * the framework controls the service lifecycle — we cannot inject it elsewhere.
 */
class AutoScrollAccessibilityService : AccessibilityService() {

    /**
     * Hilt entry point for accessing DI-managed dependencies from this
     * framework-instantiated service.
     */
    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface AccessibilityEntryPoint {
        fun eventBus(): EventBus
        fun sessionManager(): com.autoscroller.app.session.SessionManager
    }

    companion object {
        private val _instance = MutableStateFlow<AutoScrollAccessibilityService?>(null)
        /** The currently-running service instance, or null if disconnected. */
        val instance: StateFlow<AutoScrollAccessibilityService?> = _instance.asStateFlow()

        private val _isConnected = MutableStateFlow(false)
        /** Whether the accessibility service is currently connected and ready. */
        val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

        private val _currentForegroundPackage = MutableStateFlow<String?>(null)
        /** Package name of the current foreground application. */
        val currentForegroundPackage: StateFlow<String?> = _currentForegroundPackage.asStateFlow()

        /**
         * System UI and transient overlay packages that should NOT be treated
         * as foreground app switches.
         *
         * Includes launchers, system UI, notification shade, incoming call
         * overlays, keyboard, and package installer.
         */
        val SYSTEM_PACKAGES = setOf(
            // Android System UI (notification shade, quick settings, status bar)
            "com.android.systemui",
            // Launchers
            "com.android.launcher",
            "com.android.launcher3",
            "com.google.android.apps.nexuslauncher",
            "com.sec.android.app.launcher",         // Samsung
            "com.miui.home",                          // Xiaomi
            "com.huawei.android.launcher",            // Huawei
            "com.oppo.launcher",                      // OPPO
            "com.vivo.launcher",                      // Vivo
            "com.oneplus.launcher",                   // OnePlus
            // System components
            "com.android.packageinstaller",
            "com.google.android.packageinstaller",
            // Keyboards
            "com.google.android.inputmethod.latin",   // Gboard
            "com.samsung.android.honeyboard",         // Samsung keyboard
            "com.swiftkey.swiftkeyexpress",           // SwiftKey
            // Incoming call / phone UI
            "com.android.incallui",
            "com.samsung.android.incallui",
            "com.android.server.telecom",
            // Volume / power overlays
            "android",
        )
    }

    private var lastContentRecoveryTime = 0L

    private var eventBus: EventBus? = null
    private var sessionManager: com.autoscroller.app.session.SessionManager? = null
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun onServiceConnected() {
        super.onServiceConnected()
        _instance.value = this
        _isConnected.value = true

        // Resolve DI dependencies via Hilt EntryPoint
        try {
            val entryPoint = EntryPointAccessors.fromApplication(
                applicationContext,
                AccessibilityEntryPoint::class.java
            )
            eventBus = entryPoint.eventBus()
            sessionManager = entryPoint.sessionManager()
        } catch (e: Exception) {
            Logger.e(LogTags.ACCESSIBILITY, "Failed to resolve Hilt dependencies", e)
        }

        Logger.i(LogTags.ACCESSIBILITY, "Accessibility service connected")
        eventBus?.tryEmit(AppEvent.ServiceEvent.AccessibilityServiceConnected)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (sessionManager?.sessionData?.value?.state == com.autoscroller.app.domain.model.ScrollState.Stopped) {
            return // Completely passive when stopped
        }

        event ?: return

        val eventTypeName = AccessibilityEvent.eventTypeToString(event.eventType)
        // Omit logging every single content changed event as it floods logcat
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED) {
            Logger.d(LogTags.ACCESSIBILITY, "Event Received: type=$eventTypeName, pkg=${event.packageName}")
        }

        when (event.eventType) {
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> {
                val packageName = event.packageName?.toString()
                if (packageName != null) {
                    if (packageName != _currentForegroundPackage.value) {
                        _currentForegroundPackage.value = packageName
                        Logger.d(LogTags.ACCESSIBILITY, "Foreground app (Window State): $packageName")
                        eventBus?.tryEmit(
                            AppEvent.AppDetectionEvent.ForegroundAppChanged(packageName)
                        )
                    } else if (SYSTEM_PACKAGES.contains(packageName) || packageName == AppConstants.UNKNOWN_PACKAGE) {
                        // The package is the same, and it's a system package or unknown.
                        // This indicates an overlay (shade, keyboard) state change, like closing.
                        Logger.d(LogTags.ACCESSIBILITY, "Overlay state changed: $packageName")
                        eventBus?.tryEmit(AppEvent.AppDetectionEvent.OverlayStateChanged)
                    }
                }
            }
            AccessibilityEvent.TYPE_WINDOWS_CHANGED -> {
                serviceScope.launch {
                    refreshForegroundPackage()
                }
            }
            AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED -> {
                val packageName = event.packageName?.toString() ?: return
                val currentForeground = _currentForegroundPackage.value
                val isSystemOrUnknown = SYSTEM_PACKAGES.contains(currentForeground) || currentForeground == AppConstants.UNKNOWN_PACKAGE
                
                // Heuristic: If we are stuck on an overlay (system UI) but receiving content updates from a real app,
                // the overlay may have silently dismissed (e.g. Samsung Volume Panel).
                if (isSystemOrUnknown && !SYSTEM_PACKAGES.contains(packageName) && packageName != AppConstants.UNKNOWN_PACKAGE) {
                    val now = android.os.SystemClock.elapsedRealtime()
                    if (now - lastContentRecoveryTime > 1500L) {
                        lastContentRecoveryTime = now
                        Logger.d(LogTags.ACCESSIBILITY, "Silent overlay dismissal heuristic triggered for: $packageName")
                        eventBus?.tryEmit(AppEvent.AppDetectionEvent.OverlayStateChanged)
                    }
                }
            }
        }
    }

    /**
     * On-demand foreground package refresh with event-driven retry strategy.
     *
     * @return The detected foreground package name, or UNKNOWN_PACKAGE if unavailable after retries.
     */
    suspend fun refreshForegroundPackage(): String {
        val startNanos = System.nanoTime()
        var pkg = getPackageFromRoot()

        if (pkg == null || pkg == _currentForegroundPackage.value) {
            Logger.d(LogTags.ACCESSIBILITY, "Foreground unknown or unchanged. Retrying in 100ms...")
            delay(100L)
            pkg = getPackageFromRoot()
        }

        if (pkg == null || pkg == _currentForegroundPackage.value) {
            Logger.d(LogTags.ACCESSIBILITY, "Foreground still unknown/unchanged. Retrying in 250ms...")
            delay(250L)
            pkg = getPackageFromRoot()
        }

        val finalPkg = pkg ?: AppConstants.UNKNOWN_PACKAGE
        
        if (finalPkg != _currentForegroundPackage.value) {
            val latencyMs = (System.nanoTime() - startNanos) / 1_000_000
            _currentForegroundPackage.value = finalPkg
            Logger.d(LogTags.ACCESSIBILITY, "Foreground refreshed: $finalPkg (latency: ${latencyMs}ms)")
            eventBus?.tryEmit(
                AppEvent.AppDetectionEvent.ForegroundAppChanged(finalPkg)
            )
        }
        return finalPkg
    }

    /**
     * Reads the current foreground package directly from [rootInActiveWindow].
     *
     * Exposed as `internal` so [SessionManager] can perform synchronous
     * foreground checks through the service instance while maintaining
     * SessionManager as the single source of truth for session state.
     */
    internal fun getPackageFromRoot(): String? {
        return try {
            // First check if an input method (keyboard) window is active.
            // If the keyboard is visible, we force the package to a system package
            // so the engine remains paused, regardless of what rootInActiveWindow says.
            val windowsList = windows
            if (windowsList != null) {
                for (window in windowsList) {
                    if (window.type == android.view.accessibility.AccessibilityWindowInfo.TYPE_INPUT_METHOD) {
                        return "android" // Generic system package to trigger pause
                    }
                }
            }

            val rootNode = rootInActiveWindow ?: return null
            val pkg = rootNode.packageName?.toString()
            rootNode.recycle()
            pkg
        } catch (e: Exception) {
            null
        }
    }

    override fun onInterrupt() {
        Logger.w(LogTags.ACCESSIBILITY, "Accessibility service interrupted")
    }

    override fun onDestroy() {
        super.onDestroy()
        _instance.value = null
        _isConnected.value = false
        _currentForegroundPackage.value = null
        serviceScope.cancel()
        Logger.i(LogTags.ACCESSIBILITY, "Accessibility service destroyed")
        eventBus?.tryEmit(AppEvent.ServiceEvent.AccessibilityServiceDisconnected)
    }

    /**
     * Filters out Android system UI and transient overlay packages that
     * produce window state change events but don't represent actual app switches.
     */
    private fun isSystemPackage(packageName: String): Boolean {
        return packageName in SYSTEM_PACKAGES
    }
}
