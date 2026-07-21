package com.autoscroller.app.core.permissions

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import com.autoscroller.app.core.constants.AppConstants.LogTags
import com.autoscroller.app.core.logging.Logger

/**
 * Centralized permission checking and intent building for all app permissions.
 *
 * Provides pure functions — no state, no side effects beyond logging.
 */
object PermissionManager {

    /**
     * Checks whether the specified [AccessibilityService] subclass is currently enabled.
     *
     * Compares the fully-qualified component name against the system's enabled list.
     */
    fun isAccessibilityServiceEnabled(context: Context, serviceClass: Class<*>): Boolean {
        return try {
            val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
            val enabledServices = am.getEnabledAccessibilityServiceList(
                AccessibilityServiceInfo.FEEDBACK_ALL_MASK
            )
            val expectedComponent = "${context.packageName}/${serviceClass.name}"
            enabledServices.any { info ->
                val serviceInfo = info.resolveInfo.serviceInfo
                "${serviceInfo.packageName}/${serviceInfo.name}" == expectedComponent
            }
        } catch (e: Exception) {
            Logger.e(LogTags.ACCESSIBILITY, "Error checking accessibility service status", e)
            false
        }
    }

    /**
     * Returns whether the app has permission to draw overlays (SYSTEM_ALERT_WINDOW).
     */
    fun canDrawOverlays(context: Context): Boolean {
        return Settings.canDrawOverlays(context)
    }

    /**
     * Builds an [Intent] to open the system Accessibility Settings screen.
     */
    fun accessibilitySettingsIntent(): Intent {
        return Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    /**
     * Builds an [Intent] to open the overlay permission screen for this app.
     */
    fun overlaySettingsIntent(context: Context): Intent {
        return Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}")
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }
}
