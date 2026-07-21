package com.autoscroller.app.domain.usecase

import com.autoscroller.app.domain.model.SessionData
import com.autoscroller.app.session.SessionManager
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

/**
 * Provides a read-only observation point for session data.
 *
 * ViewModels call this use case to observe [SessionData] without
 * directly depending on [SessionManager], maintaining the domain
 * boundary between UI and infrastructure layers.
 */
class ObserveSessionUseCase @Inject constructor(
    private val sessionManager: SessionManager
) {
    /** Returns the observable session state. */
    operator fun invoke(): StateFlow<SessionData> = sessionManager.sessionData
}
