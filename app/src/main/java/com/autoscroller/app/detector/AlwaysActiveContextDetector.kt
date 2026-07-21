package com.autoscroller.app.detector

/**
 * Default [ContextDetector] for Phase 2.
 *
 * Always returns [ContextMatch.MATCH], meaning gestures will execute on
 * any screen within a supported application. This preserves the current
 * Phase 2 behavior where YouTube Home, Shorts, Profile, etc. all trigger
 * gestures equally.
 *
 * Phase 4 will replace this with app-specific detectors that inspect the
 * accessibility tree or screen content.
 */
class AlwaysActiveContextDetector : ContextDetector {
    override suspend fun detectContext(): ContextMatch = ContextMatch.MATCH
}
