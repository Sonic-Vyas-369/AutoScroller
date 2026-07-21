package com.autoscroller.app.domain.usecase

import com.autoscroller.app.core.result.AppResult
import com.autoscroller.app.domain.model.ScrollState
import com.autoscroller.app.session.SessionManager
import javax.inject.Inject

/**
 * Validates preconditions for starting auto-scroll.
 *
 * Business rules checked:
 * - Auto-scroll must not already be running.
 *
 * The ViewModel checks Android-specific preconditions (accessibility permission)
 * before invoking this use case, and handles starting the ForegroundService.
 * This use case owns the pure business validation.
 */
class StartAutoScrollUseCase @Inject constructor(
    private val sessionManager: SessionManager
) {
    operator fun invoke(): AppResult<Unit> {
        val currentState = sessionManager.sessionData.value.state
        if (currentState.isActive) {
            return AppResult.error("Auto scroll is already running")
        }
        if (currentState.isPaused) {
            return AppResult.error("Auto scroll is paused — resume instead of starting")
        }
        return AppResult.success(Unit)
    }
}
