package com.autoscroller.app.detector

import com.autoscroller.app.core.constants.AppConstants.LogTags
import com.autoscroller.app.core.logging.Logger
import com.autoscroller.app.domain.model.DetectorType
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Factory for creating [ScrollTriggerDetector] instances based on [DetectorType].
 *
 * Follows the Factory Pattern to decouple detector creation from usage.
 * Adding a new detector type requires:
 * 1. Adding a variant to [DetectorType].
 * 2. Implementing [ScrollTriggerDetector].
 * 3. Adding a case to [create].
 *
 * No existing code needs modification — Open/Closed Principle.
 */
@Singleton
class DetectorFactory @Inject constructor() {

    /**
     * Creates a new detector instance for the given [type].
     *
     * Each call returns a **new** instance to ensure clean state per session.
     */
    fun create(type: DetectorType): ScrollTriggerDetector {
        Logger.d(LogTags.DETECTOR, "Creating detector: ${type.displayName}")
        return when (type) {
            DetectorType.TIMER -> TimerDetector()
            // Future:
            // DetectorType.PROGRESS_BAR -> ProgressBarDetector()
            // DetectorType.OCR -> OcrDetector()
            // DetectorType.MEDIA_SESSION -> MediaSessionDetector()
            // DetectorType.PIXEL_CHANGE -> PixelChangeDetector()
            // DetectorType.AI -> AiDetector()
        }
    }
}
