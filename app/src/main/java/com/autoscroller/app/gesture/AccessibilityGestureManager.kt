package com.autoscroller.app.gesture

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import com.autoscroller.app.accessibility.AutoScrollAccessibilityService
import com.autoscroller.app.core.constants.AppConstants.LogTags
import com.autoscroller.app.core.logging.Logger
import com.autoscroller.app.domain.model.Gesture
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

/**
 * [GestureManager] implementation using [AccessibilityService.dispatchGesture].
 *
 * Converts each [Gesture] sealed class subclass into an Android
 * [GestureDescription] with the appropriate [Path] and stroke timing,
 * then dispatches it through the running [AutoScrollAccessibilityService].
 *
 * All coordinate inputs are screen-ratio values (0.0–1.0), converted to
 * absolute pixels using the device's display metrics at execution time.
 */
@Singleton
class AccessibilityGestureManager @Inject constructor() : GestureManager {

    override suspend fun execute(gesture: Gesture): Boolean {
        val service = AutoScrollAccessibilityService.instance.value
        if (service == null) {
            Logger.w(LogTags.GESTURE, "Cannot execute gesture — accessibility service not available")
            return false
        }

        val displayMetrics = service.resources.displayMetrics
        val screenWidth = displayMetrics.widthPixels.toFloat()
        val screenHeight = displayMetrics.heightPixels.toFloat()

        val description = buildGestureDescription(gesture, screenWidth, screenHeight)
        if (description == null) {
            Logger.w(LogTags.GESTURE, "Failed to build gesture description for ${gesture::class.simpleName}")
            return false
        }

        return dispatchAndAwait(service, description, gesture)
    }

    // ── Gesture Description Builders ──────────────────────────────────

    private fun buildGestureDescription(
        gesture: Gesture,
        screenWidth: Float,
        screenHeight: Float
    ): GestureDescription? {
        return when (gesture) {
            is Gesture.SwipeUp -> {
                val centerX = screenWidth / 2f
                val startY = screenHeight * 0.75f
                val endY = screenHeight * (0.75f - gesture.distanceRatio * 0.5f)
                buildSwipe(centerX, startY, centerX, endY, gesture.durationMs)
            }

            is Gesture.SwipeDown -> {
                val centerX = screenWidth / 2f
                val startY = screenHeight * 0.25f
                val endY = screenHeight * (0.25f + gesture.distanceRatio * 0.5f)
                buildSwipe(centerX, startY, centerX, endY, gesture.durationMs)
            }

            is Gesture.SwipeLeft -> {
                val centerY = screenHeight / 2f
                val startX = screenWidth * 0.75f
                val endX = screenWidth * (0.75f - gesture.distanceRatio * 0.5f)
                buildSwipe(startX, centerY, endX, centerY, gesture.durationMs)
            }

            is Gesture.SwipeRight -> {
                val centerY = screenHeight / 2f
                val startX = screenWidth * 0.25f
                val endX = screenWidth * (0.25f + gesture.distanceRatio * 0.5f)
                buildSwipe(startX, centerY, endX, centerY, gesture.durationMs)
            }

            is Gesture.Tap -> {
                buildTap(
                    x = screenWidth * gesture.x,
                    y = screenHeight * gesture.y,
                    durationMs = gesture.durationMs
                )
            }

            is Gesture.DoubleTap -> {
                // Simplified: dispatches a single tap; proper double-tap
                // requires two sequential GestureDescriptions (Phase 4+)
                buildTap(
                    x = screenWidth * gesture.x,
                    y = screenHeight * gesture.y,
                    durationMs = gesture.durationMs
                )
            }

            is Gesture.LongPress -> {
                buildTap(
                    x = screenWidth * gesture.x,
                    y = screenHeight * gesture.y,
                    durationMs = gesture.durationMs
                )
            }

            is Gesture.CustomPath -> {
                if (gesture.points.size < 2) return null
                buildCustomPath(gesture.points, screenWidth, screenHeight, gesture.durationMs)
            }
        }
    }

    private fun buildSwipe(
        startX: Float, startY: Float,
        endX: Float, endY: Float,
        durationMs: Long
    ): GestureDescription {
        val path = Path().apply {
            moveTo(startX, startY)
            lineTo(endX, endY)
        }
        return GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, durationMs))
            .build()
    }

    private fun buildTap(x: Float, y: Float, durationMs: Long): GestureDescription {
        val path = Path().apply {
            moveTo(x, y)
            lineTo(x, y)
        }
        return GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, durationMs))
            .build()
    }

    private fun buildCustomPath(
        points: List<Pair<Float, Float>>,
        screenWidth: Float,
        screenHeight: Float,
        durationMs: Long
    ): GestureDescription {
        val path = Path().apply {
            val first = points.first()
            moveTo(first.first * screenWidth, first.second * screenHeight)
            for (i in 1 until points.size) {
                val (px, py) = points[i]
                lineTo(px * screenWidth, py * screenHeight)
            }
        }
        return GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, durationMs))
            .build()
    }

    // ── Dispatch ──────────────────────────────────────────────────────

    private suspend fun dispatchAndAwait(
        service: AccessibilityService,
        description: GestureDescription,
        gesture: Gesture
    ): Boolean = suspendCancellableCoroutine { continuation ->
        val dispatched = service.dispatchGesture(
            description,
            object : AccessibilityService.GestureResultCallback() {
                override fun onCompleted(gestureDescription: GestureDescription) {
                    Logger.d(LogTags.GESTURE, "Gesture completed: ${gesture::class.simpleName}")
                    if (continuation.isActive) continuation.resume(true)
                }

                override fun onCancelled(gestureDescription: GestureDescription) {
                    Logger.w(LogTags.GESTURE, "Gesture cancelled: ${gesture::class.simpleName}")
                    if (continuation.isActive) continuation.resume(false)
                }
            },
            null
        )

        if (!dispatched) {
            Logger.w(LogTags.GESTURE, "Gesture dispatch rejected: ${gesture::class.simpleName}")
            if (continuation.isActive) continuation.resume(false)
        }
    }
}
