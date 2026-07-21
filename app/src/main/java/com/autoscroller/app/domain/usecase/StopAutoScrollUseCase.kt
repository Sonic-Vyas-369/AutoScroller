package com.autoscroller.app.domain.usecase

import com.autoscroller.app.core.result.AppResult
import com.autoscroller.app.domain.model.ScrollState
import com.autoscroller.app.session.SessionManager
import javax.inject.Inject

/**
 * Validates preconditions for stopping auto-scroll.
 *
 * The ViewModel sends the stop intent to the ForegroundService after
 * this use case confirms the operation is valid. The service handles
 * the actual shutdown sequence.
 */
class StopAutoScrollUseCase @Inject constructor(
    private val sessionManager: SessionManager
) {
    operator fun invoke(): AppResult<Unit> {
        val currentState = sessionManager.sessionData.value.state
        if (currentState.isIdle) {
            return AppResult.error("Auto scroll is not running")
        }
        return AppResult.success(Unit)
    }
}
