package com.autoscroller.app.detector

/**
 * Phase 4 preparation: determines whether the user is in the correct
 * sub-context within a supported application.
 *
 * Examples:
 * - YouTube: Is the user in Shorts (MATCH) or on the Home tab (NOT_MATCH)?
 * - Instagram: Is the user in Reels (MATCH) or the Feed (NOT_MATCH)?
 *
 * Phase 2 uses [AlwaysActiveContextDetector] which returns [ContextMatch.MATCH]
 * for all queries, preserving the current behavior where any screen within
 * a supported app triggers gestures.
 *
 * Phase 4 will introduce app-specific implementations (e.g., ShortsContextDetector)
 * that inspect accessibility node trees or screen content to determine context.
 */
interface ContextDetector {

    /**
     * Query whether the current UI context matches the target for gesture execution.
     *
     * @return [ContextMatch.MATCH] if gestures should execute,
     *         [ContextMatch.NOT_MATCH] if gestures should pause,
     *         [ContextMatch.UNKNOWN] if the context cannot be determined.
     */
    suspend fun detectContext(): ContextMatch
}
