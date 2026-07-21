package com.autoscroller.app.core.extensions

import android.content.Context
import android.widget.Toast

/**
 * Extension functions for [Context] and common types used throughout the app.
 */

/** Shows a short [Toast] message. */
fun Context.showToast(message: String, duration: Int = Toast.LENGTH_SHORT) {
    Toast.makeText(this, message, duration).show()
}

/**
 * Formats a duration in milliseconds to a human-readable string.
 *
 * Examples: 62000 → "1:02", 3661000 → "1:01:01", 5000 → "0:05"
 */
fun Long.formatDuration(): String {
    val totalSeconds = this / 1000
    val seconds = totalSeconds % 60
    val minutes = (totalSeconds / 60) % 60
    val hours = totalSeconds / 3600
    return when {
        hours > 0 -> String.format("%d:%02d:%02d", hours, minutes, seconds)
        else -> String.format("%d:%02d", minutes, seconds)
    }
}

/**
 * Formats a delay value in milliseconds to a compact seconds display.
 *
 * Example: 5000 → "5.0s"
 */
fun Long.formatDelay(): String {
    val seconds = this / 1000.0
    return String.format("%.1fs", seconds)
}

/**
 * Formats a speed value in milliseconds to a descriptive label.
 *
 * Example: 300 → "300ms"
 */
fun Long.formatSpeed(): String = "${this}ms"
