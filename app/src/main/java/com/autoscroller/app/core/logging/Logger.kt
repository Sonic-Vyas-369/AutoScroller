package com.autoscroller.app.core.logging

import android.util.Log

/**
 * Structured logging wrapper providing consistent output across the application.
 *
 * All log calls flow through this object so logging behavior (e.g., debug
 * suppression in release builds) can be controlled from a single point.
 */
object Logger {

    /** Set to false in release builds to suppress debug logs. */
    var isDebugEnabled: Boolean = true

    fun d(tag: String, message: String) {
        if (isDebugEnabled) Log.d(tag, message)
    }

    fun i(tag: String, message: String) {
        Log.i(tag, message)
    }

    fun w(tag: String, message: String, throwable: Throwable? = null) {
        if (throwable != null) {
            Log.w(tag, message, throwable)
        } else {
            Log.w(tag, message)
        }
    }

    fun e(tag: String, message: String, throwable: Throwable? = null) {
        if (throwable != null) {
            Log.e(tag, message, throwable)
        } else {
            Log.e(tag, message)
        }
    }
}
