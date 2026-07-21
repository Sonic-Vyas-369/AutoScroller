package com.autoscroller.app.detector

/**
 * Result of a context detection query.
 *
 * Instead of a simple Boolean, this enum provides a three-state result
 * that allows detectors to express uncertainty, enabling more conservative
 * gesture behavior in ambiguous situations.
 *
 * - [MATCH]: User is in the target context (e.g., YouTube Shorts). Gestures should execute.
 * - [NOT_MATCH]: User is NOT in the target context (e.g., YouTube Home). Gestures should pause.
 * - [UNKNOWN]: Detector cannot determine the context yet (e.g., page loading).
 *   Gestures should be conservative (pause and retry).
 */
enum class ContextMatch {
    MATCH,
    NOT_MATCH,
    UNKNOWN
}
