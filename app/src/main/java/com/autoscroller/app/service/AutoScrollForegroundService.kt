package com.autoscroller.app.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.autoscroller.app.MainActivity
import com.autoscroller.app.R
import com.autoscroller.app.core.constants.AppConstants
import com.autoscroller.app.core.constants.AppConstants.LogTags
import com.autoscroller.app.core.event.AppEvent
import com.autoscroller.app.core.event.EventBus
import com.autoscroller.app.core.logging.Logger
import com.autoscroller.app.detector.DetectorFactory
import com.autoscroller.app.detector.ScrollTriggerDetector
import com.autoscroller.app.domain.model.AppProfile
import com.autoscroller.app.domain.model.DetectorState
import com.autoscroller.app.domain.model.ScreenState
import com.autoscroller.app.domain.model.ScrollEngineKey
import com.autoscroller.app.domain.model.ScrollState
import com.autoscroller.app.domain.repository.AppRegistry
import com.autoscroller.app.domain.repository.SettingsRepository
import com.autoscroller.app.gesture.GestureManager
import com.autoscroller.app.session.SessionManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject

/**
 * Foreground service that runs the auto-scroll engine.
 *
 * Phase 2.1 architecture:
 * - **Event-driven**: Collects [SessionManager.scrollEngineKey] via `collectLatest`.
 *   When the foreground app, screen state, scroll state, or active profile changes,
 *   the previous gesture coroutine is automatically cancelled and a new one starts.
 * - **Generation token**: Each gesture coroutine is stamped with a generation number.
 *   Before `dispatchGesture()`, the generation is re-validated to catch stale coroutines
 *   that survived cancellation.
 * - **Stabilization delay**: 200ms delay after foreground transitions to let the
 *   target app's UI settle.
 * - **Safe Mode aware**: If SessionManager activates Safe Mode, the engine pauses.
 * - **Deterministic screen lifecycle**: SCREEN_OFF → OFF, SCREEN_ON → LOCKED,
 *   USER_PRESENT → refresh foreground → ON.
 */
@AndroidEntryPoint
class AutoScrollForegroundService : Service() {

    @Inject lateinit var sessionManager: SessionManager
    @Inject lateinit var eventBus: EventBus
    @Inject lateinit var gestureManager: GestureManager
    @Inject lateinit var detectorFactory: DetectorFactory
    @Inject lateinit var settingsRepository: SettingsRepository
    @Inject lateinit var appRegistry: AppRegistry

    private val serviceScope = CoroutineScope(SupervisorJob())
    private var engineJob: Job? = null
    private var notificationJob: Job? = null
    private var currentDetector: ScrollTriggerDetector? = null
    private val detectorMutex = Mutex()

    companion object {
        const val ACTION_START = "com.autoscroller.ACTION_START"
        const val ACTION_STOP = "com.autoscroller.ACTION_STOP"
        const val ACTION_PAUSE = "com.autoscroller.ACTION_PAUSE"
        const val ACTION_RESUME = "com.autoscroller.ACTION_RESUME"

        /** Stabilization delay after foreground transitions (ms). */
        private const val STABILIZATION_DELAY_MS = 200L
        /** One-shot delay for post-unlock foreground recovery (ms). */
        private const val UNLOCK_RECOVERY_DELAY_MS = 500L
    }

    // ── Screen State Receiver ─────────────────────────────────────────

    private val screenStateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_SCREEN_OFF -> {
                    Logger.i(LogTags.SERVICE, "Screen OFF broadcast received")
                    sessionManager.updateScreenState(ScreenState.OFF)
                    eventBus.tryEmit(AppEvent.ScreenEvent.ScreenOff)
                }
                Intent.ACTION_SCREEN_ON -> {
                    Logger.i(LogTags.SERVICE, "Screen ON broadcast received (locked)")
                    sessionManager.updateScreenState(ScreenState.LOCKED)
                    eventBus.tryEmit(AppEvent.ScreenEvent.ScreenOn)
                }
                Intent.ACTION_USER_PRESENT -> {
                    Logger.i(LogTags.SERVICE, "USER_PRESENT broadcast received (unlocked)")
                    eventBus.tryEmit(AppEvent.ScreenEvent.Unlocked)
                    handleUnlock()
                }
            }
        }
    }

    private fun handleUnlock() {
        serviceScope.launch {
            // Immediate foreground refresh through SessionManager (single source of truth)
            sessionManager.refreshForegroundNow()

            // Transition to ON — triggers collectLatest to restart the engine
            sessionManager.updateScreenState(ScreenState.ON)

            // One-shot delayed refresh: rootInActiveWindow may not reflect the
            // true foreground immediately after unlock on some OEM devices.
            // This is NOT polling — it fires exactly once.
            delay(UNLOCK_RECOVERY_DELAY_MS)
            val recoveredPkg = sessionManager.refreshForegroundNow()
            Logger.d(LogTags.SERVICE, "Post-unlock recovery refresh: $recoveredPkg")
        }
    }

    // ── Service Lifecycle ─────────────────────────────────────────────

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(
            AppConstants.NOTIFICATION_ID,
            createNotification(getString(R.string.notification_text_initializing))
        )
        Logger.i(LogTags.SERVICE, "Foreground service created")
        eventBus.tryEmit(AppEvent.ServiceEvent.ForegroundServiceStarted)
        eventBus.tryEmit(AppEvent.NotificationEvent.Created)

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        registerReceiver(screenStateReceiver, filter)

        startNotificationUpdater()
        startEventObserver()
    }

    private var overlayRecoveryJob: Job? = null

    private fun startEventObserver() {
        serviceScope.launch {
            eventBus.events.collect { event ->
                if (event is AppEvent.AppDetectionEvent.OverlayStateChanged) {
                    val state = sessionManager.sessionData.value
                    if (state.state == com.autoscroller.app.domain.model.ScrollState.Stopped) return@collect

                    // If we are currently paused due to system UI or an unknown state,
                    // an overlay closing means the underlying app might now be visible.
                    if (state.isSystemUIForeground || state.isForegroundUnknown) {
                        Logger.d(LogTags.SERVICE, "Overlay state changed while paused. Scheduling recovery refresh...")
                        
                        overlayRecoveryJob?.cancel()
                        overlayRecoveryJob = serviceScope.launch {
                            // Bounded retry to allow UI to settle (e.g. Volume panel animation)
                            delay(250L)
                            if (sessionManager.sessionData.value.state == com.autoscroller.app.domain.model.ScrollState.Stopped) return@launch
                            
                            val pkg1 = sessionManager.refreshForegroundNow()
                            
                            // If rootInActiveWindow still hasn't updated to reflect the underlying app
                            if (pkg1 == null || pkg1 == state.currentApp) {
                                Logger.d(LogTags.SERVICE, "First recovery refresh yielded $pkg1, retrying in 400ms...")
                                delay(400L)
                                if (sessionManager.sessionData.value.state == com.autoscroller.app.domain.model.ScrollState.Stopped) return@launch
                                sessionManager.refreshForegroundNow()
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> startEngine()
            ACTION_STOP -> stopEngine()
            ACTION_PAUSE -> pauseEngine()
            ACTION_RESUME -> resumeEngine()
            else -> startEngine()
        }
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        engineJob?.cancel()
        notificationJob?.cancel()

        serviceScope.launch {
            detectorMutex.withLock {
                currentDetector?.cleanup()
                currentDetector = null
            }
        }

        eventBus.tryEmit(AppEvent.ServiceEvent.ForegroundServiceStopped)
        eventBus.tryEmit(AppEvent.NotificationEvent.Removed)
        serviceScope.cancel()

        try {
            unregisterReceiver(screenStateReceiver)
        } catch (e: IllegalArgumentException) {
            Logger.w(LogTags.SERVICE, "Screen receiver already unregistered")
        }

        Logger.i(LogTags.SERVICE, "Foreground service destroyed")
    }

    // ── Engine Control ────────────────────────────────────────────────

    private fun startEngine() {
        engineJob?.cancel()

        engineJob = serviceScope.launch {
            try {
                // Read current configuration and initialize session
                val config = settingsRepository.swipeConfig.first()
                sessionManager.startSession(config)

                Logger.i(LogTags.SERVICE, "Engine started: delay=${config.delayMs}ms, speed=${config.swipeSpeedMs}ms")
                eventBus.emit(AppEvent.ScrollEvent.Started)

                // Reactive engine: collectLatest cancels the previous block
                // when ScrollEngineKey changes (app switch, screen state, etc.)
                sessionManager.scrollEngineKey.collectLatest { key ->
                    try {
                        Logger.d(LogTags.SERVICE, "Engine key changed: $key")
                        handleEngineKey(key)
                    } catch (e: CancellationException) {
                        Logger.d(LogTags.SERVICE, "collectLatest block CANCELLED for key: $key")
                        throw e
                    }
                }
            } catch (e: CancellationException) {
                Logger.i(LogTags.SERVICE, "Engine cancelled")
            } catch (e: Exception) {
                Logger.e(LogTags.SERVICE, "Engine error", e)
                eventBus.tryEmit(AppEvent.GestureEvent.Failed(e.message ?: "Unknown engine error"))
            }
        }
    }

    private suspend fun handleEngineKey(key: ScrollEngineKey) {
        Logger.d(LogTags.SERVICE, "Evaluating engine key: screen=${key.screenState}, state=${key.scrollState::class.simpleName}, app=${key.foregroundApp}, sysUI=${key.isSystemUIForeground}, unknown=${key.isForegroundUnknown}")
        // Gate 1: Screen must be ON
        if (key.screenState != ScreenState.ON) {
            Logger.d(LogTags.SERVICE, "Engine paused: screen ${key.screenState}")
            cleanupDetector()
            return
        }

        // Gate 2: Must be in Running state
        if (key.scrollState !is ScrollState.Running) {
            Logger.d(LogTags.SERVICE, "Engine idle: state ${key.scrollState::class.simpleName}")
            cleanupDetector()
            return
        }

        // Gate 3: Safe Mode check
        if (sessionManager.sessionData.value.isSafeModeActive) {
            Logger.d(LogTags.SERVICE, "Engine paused: Safe Mode active")
            cleanupDetector()
            return
        }

        // Gate 4: Must have a supported, enabled profile
        val profile = key.activeProfile
        if (profile == null || !profile.enabled) {
            Logger.d(LogTags.SERVICE, "Engine waiting: no supported app (${key.foregroundApp})")
            eventBus.tryEmit(AppEvent.GestureEvent.Skipped(
                "Unsupported application (${key.foregroundApp ?: "none"})"
            ))
            cleanupDetector()
            return
        }

        // Gate 5: Pause if System UI is foreground (e.g., notification shade, recent apps)
        if (key.isSystemUIForeground) {
            Logger.d(LogTags.SERVICE, "Engine paused: System UI is in foreground (${key.foregroundApp})")
            cleanupDetector()
            return
        }

        // Gate 6: Pause if foreground is UNKNOWN
        if (key.isForegroundUnknown) {
            Logger.d(LogTags.SERVICE, "Engine paused: Foreground app is UNKNOWN")
            cleanupDetector()
            return
        }

        // Stabilization delay: let the target app's UI settle
        delay(STABILIZATION_DELAY_MS)

        // Advance generation for this engine key session
        val myGeneration = sessionManager.advanceGeneration()

        // Create or reuse detector
        val detector = ensureDetector(profile)
        eventBus.tryEmit(AppEvent.DetectorEvent.Started(profile.detectorType.displayName))

        // Gesture loop for this specific (app + profile + screen state) combination
        val handler = appRegistry.getHandler(profile.packageName)
        val config = sessionManager.sessionData.value.config

        while (currentCoroutineContext().isActive) {
            // Wait for detector signal
            if (detector.shouldScroll()) {
                val detectorSignalMs = System.currentTimeMillis()
                Logger.d(LogTags.SERVICE, "Detector signaled at T=$detectorSignalMs")

                // Generation check: has another transition invalidated us?
                if (sessionManager.generation != myGeneration) {
                    eventBus.tryEmit(AppEvent.GestureEvent.Cancelled(
                        "Generation mismatch (stale coroutine)"
                    ))
                    return
                }

                // Pre-dispatch foreground validation through SessionManager.
                // This reads rootInActiveWindow *right now* and updates session
                // state if it changed. Catches foreground changes that haven't
                // propagated through the event bus yet (the Morphe race window).
                val livePkg = sessionManager.refreshForegroundNow()
                if (livePkg != profile.packageName) {
                    val cancelMs = System.currentTimeMillis()
                    Logger.d(LogTags.SERVICE, "Pre-dispatch cancel at T=$cancelMs (delta=${cancelMs - detectorSignalMs}ms): live=$livePkg, expected=${profile.packageName}")
                    eventBus.tryEmit(AppEvent.GestureEvent.Cancelled(
                        "Pre-dispatch: foreground is now ${livePkg ?: "unknown"}"
                    ))
                    return
                }

                // All gates passed — execute gesture
                eventBus.tryEmit(AppEvent.GestureEvent.Scheduled(profile.packageName))

                val gesture = handler.buildNextGesture(profile, config)
                if (gesture != null) {
                    val dispatchMs = System.currentTimeMillis()
                    Logger.d(LogTags.SERVICE, "Dispatching gesture at T=$dispatchMs (delta=${dispatchMs - detectorSignalMs}ms)")
                    val success = gestureManager.execute(gesture)
                    sessionManager.incrementGestureCount()
                    sessionManager.clearPendingGesture()

                    eventBus.emit(AppEvent.GestureEvent.Executed(
                        gestureType = gesture::class.simpleName ?: "Unknown",
                        success = success
                    ))

                    if (!success) {
                        Logger.w(LogTags.SERVICE, "Gesture failed — accessibility service may be unavailable")
                    }
                }
            }
        }
    }

    private suspend fun ensureDetector(profile: AppProfile): ScrollTriggerDetector {
        detectorMutex.withLock {
            val existing = currentDetector
            if (existing != null && existing.type == profile.detectorType) {
                return existing
            }

            // Clean up old detector
            existing?.cleanup()

            // Create and initialize new detector
            val newDetector = detectorFactory.create(profile.detectorType)
            newDetector.initialize(profile)
            currentDetector = newDetector
            sessionManager.updateDetectorState(DetectorState.ACTIVE)

            return newDetector
        }
    }

    private suspend fun cleanupDetector() {
        detectorMutex.withLock {
            currentDetector?.cleanup()
            currentDetector = null
            sessionManager.updateDetectorState(DetectorState.IDLE)
        }
    }

    private fun stopEngine() {
        engineJob?.cancel()
        engineJob = null
        overlayRecoveryJob?.cancel()
        overlayRecoveryJob = null
        sessionManager.stopSession()
        serviceScope.launch {
            cleanupDetector()
            eventBus.emit(AppEvent.ScrollEvent.Stopped)
        }
        Logger.i(LogTags.SERVICE, "Engine stopped")
        
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(true)
        }
        
        stopSelf()
    }

    private fun pauseEngine() {
        engineJob?.cancel()
        sessionManager.updateState(ScrollState.Paused)
        serviceScope.launch {
            cleanupDetector()
            eventBus.emit(AppEvent.ScrollEvent.Paused)
        }
        Logger.i(LogTags.SERVICE, "Engine paused")
    }

    private fun resumeEngine() {
        if (sessionManager.sessionData.value.isSafeModeActive) {
            sessionManager.deactivateSafeMode()
        } else {
            sessionManager.updateState(ScrollState.Running)
        }
        serviceScope.launch {
            eventBus.emit(AppEvent.ScrollEvent.Resumed)
        }
        startEngine()
        Logger.i(LogTags.SERVICE, "Engine resumed")
    }

    // ── Notification ──────────────────────────────────────────────────

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            AppConstants.NOTIFICATION_CHANNEL_ID,
            getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = getString(R.string.notification_channel_description)
            setShowBadge(false)
        }
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    private fun createNotification(contentText: String): Notification {
        val openIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = PendingIntent.getService(
            this, 1,
            Intent(this, AutoScrollForegroundService::class.java).apply {
                action = ACTION_STOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, AppConstants.NOTIFICATION_CHANNEL_ID)
            .setContentTitle(getString(R.string.notification_title))
            .setContentText(contentText)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentIntent(openIntent)
            .addAction(0, getString(R.string.action_stop), stopIntent)
            .setOngoing(true)
            .setSilent(true)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .build()
    }

    private fun updateNotification(text: String) {
        val manager = getSystemService(NotificationManager::class.java)
        manager.notify(AppConstants.NOTIFICATION_ID, createNotification(text))
    }

    /**
     * Throttled notification updater.
     * Collects [SessionManager.sessionData] and updates the notification
     * at most every 2 seconds, or immediately on meaningful state changes.
     */
    private fun startNotificationUpdater() {
        notificationJob?.cancel()
        notificationJob = serviceScope.launch {
            var lastText = ""

            sessionManager.sessionData.collect { data ->
                val text = buildNotificationText(data)

                if (text != lastText) {
                    updateNotification(text)
                    eventBus.tryEmit(AppEvent.NotificationEvent.Updated(text))
                    lastText = text
                }

                // Throttle: minimum 2 seconds between updates
                delay(2_000L)
            }
        }
    }

    private fun buildNotificationText(data: com.autoscroller.app.domain.model.SessionData): String {
        if (data.state == ScrollState.Stopped) {
            return "⏹ Stopped"
        }

        if (data.isSafeModeActive) {
            return "⚠ Safe Mode | ${data.safeModeReason ?: "Unstable state"}"
        }

        val stateIcon = when (data.state) {
            is ScrollState.Running -> "▶"
            is ScrollState.Paused -> "⏸"
            else -> "⏳"
        }

        val stateLabel = when (data.state) {
            is ScrollState.Running -> "Running"
            is ScrollState.Paused -> if (data.screenState == ScreenState.OFF) "Paused | Screen Off" else "Paused"
            is ScrollState.Idle -> "Idle"
            else -> "Unknown"
        }

        val appName = data.currentAppProfile?.displayName

        return if (appName != null) {
            val delaySec = data.config.delayMs / 1000.0
            "$stateIcon $stateLabel | $appName | Delay: ${delaySec}s | Gestures: ${data.gestureCount}"
        } else {
            "$stateIcon $stateLabel | Waiting for supported app..."
        }
    }
}
