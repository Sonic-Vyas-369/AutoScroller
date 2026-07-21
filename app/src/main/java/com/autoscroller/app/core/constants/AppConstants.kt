package com.autoscroller.app.core.constants

/**
 * Application-wide constants organized by concern.
 *
 * Centralizes magic numbers, IDs, and configuration defaults to prevent
 * duplication and ensure consistency across the codebase.
 */
object AppConstants {

    const val APP_NAME = "AutoScroller"

    /** Notification configuration */
    const val NOTIFICATION_CHANNEL_ID = "auto_scroll_channel"
    const val NOTIFICATION_ID = 1001

    /** Used when the foreground package cannot be determined */
    const val UNKNOWN_PACKAGE = "com.autoscroller.unknown"

    /** Default values for swipe configuration */
    object Defaults {
        const val DELAY_MS = 5000L
        const val SWIPE_SPEED_MS = 300L
        const val SWIPE_DISTANCE_RATIO = 0.7f

        const val MIN_DELAY_MS = 1000L
        const val MAX_DELAY_MS = 30000L
        const val MIN_SWIPE_SPEED_MS = 100L
        const val MAX_SWIPE_SPEED_MS = 1000L
        const val MIN_DISTANCE_RATIO = 0.3f
        const val MAX_DISTANCE_RATIO = 1.0f
    }

    /** Consistent Logcat tags for structured logging */
    object LogTags {
        const val ACCESSIBILITY = "AS_Accessibility"
        const val GESTURE = "AS_Gesture"
        const val SERVICE = "AS_Service"
        const val DETECTOR = "AS_Detector"
        const val OVERLAY = "AS_Overlay"
        const val SESSION = "AS_Session"
        const val EVENT = "AS_Event"
        const val APP_REGISTRY = "AS_AppRegistry"
        const val SETTINGS = "AS_Settings"
        const val UI = "AS_UI"
    }
}
