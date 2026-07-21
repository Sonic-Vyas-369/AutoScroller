package com.autoscroller.app.domain.model

import kotlinx.serialization.Serializable

/**
 * Strategy types for determining when to trigger the next scroll gesture.
 *
 * Each type maps to a [ScrollTriggerDetector] implementation via [DetectorFactory].
 * New detector types can be added here without modifying existing detector code,
 * following the Open/Closed Principle.
 *
 * @property displayName Human-readable label for settings UI.
 */
@Serializable
enum class DetectorType(val displayName: String) {
    /** Fixed-interval timer — scrolls after a configurable delay. */
    TIMER("Timer"),

    // ── Future detector types (uncomment when implemented) ────────────
    // /** Detects video progress bar completion. */
    // PROGRESS_BAR("Progress Bar"),
    //
    // /** Detects on-screen text via OCR. */
    // OCR("OCR"),
    //
    // /** Monitors Android MediaSession for playback state. */
    // MEDIA_SESSION("Media Session"),
    //
    // /** Detects screen content changes via pixel comparison. */
    // PIXEL_CHANGE("Pixel Change"),
    //
    // /** AI-assisted content-aware detection. */
    // AI("AI-Assisted"),
}
