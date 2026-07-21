package com.autoscroller.app.detector

import com.autoscroller.app.core.constants.AppConstants
import com.autoscroller.app.core.constants.AppConstants.LogTags
import com.autoscroller.app.core.logging.Logger
import com.autoscroller.app.domain.model.AppProfile
import com.autoscroller.app.domain.model.DetectorType
import kotlinx.coroutines.delay

/**
 * Fixed-interval timer detector.
 *
 * The simplest detection strategy: waits for a configurable delay, then
 * signals that a scroll gesture should be dispatched. The delay is read
 * from the [AppProfile.defaultDelayMs] during [initialize].
 *
 * This is the default detector used when no application-specific strategy
 * is configured.
 */
class TimerDetector : ScrollTriggerDetector {

    override val type: DetectorType = DetectorType.TIMER

    private var delayMs: Long = AppConstants.Defaults.DELAY_MS

    override suspend fun initialize(profile: AppProfile) {
        delayMs = profile.defaultDelayMs
        Logger.d(LogTags.DETECTOR, "TimerDetector initialized: delay=${delayMs}ms")
    }

    /**
     * Suspends for [delayMs] milliseconds, then returns true.
     *
     * This is cancellation-safe: if the coroutine is cancelled during the
     * delay (e.g., user stops auto-scroll), it will throw [CancellationException]
     * and exit cleanly.
     */
    override suspend fun shouldScroll(): Boolean {
        delay(delayMs)
        return true
    }

    override suspend fun cleanup() {
        Logger.d(LogTags.DETECTOR, "TimerDetector cleaned up")
        // Timer holds no resources; nothing to release.
    }
}
