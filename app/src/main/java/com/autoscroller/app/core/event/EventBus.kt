package com.autoscroller.app.core.event

import com.autoscroller.app.core.constants.AppConstants.LogTags
import com.autoscroller.app.core.logging.Logger
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Centralized event bus for inter-component communication.
 *
 * Uses [SharedFlow] so multiple collectors can observe events concurrently.
 * The buffer prevents dropped events when collectors are temporarily slow.
 *
 * Components should prefer emitting events over holding direct references
 * to other components, following the Observer pattern.
 *
 * Usage:
 * ```kotlin
 * // Emit
 * eventBus.emit(AppEvent.ScrollEvent.Started)
 *
 * // Observe
 * eventBus.events.filterIsInstance<AppEvent.ScrollEvent>().collect { ... }
 * ```
 */
@Singleton
class EventBus @Inject constructor() {

    private val _events = MutableSharedFlow<AppEvent>(
        replay = 0,
        extraBufferCapacity = 64
    )

    /** Observable stream of all application events. */
    val events: SharedFlow<AppEvent> = _events.asSharedFlow()

    /** Suspending emit — use from coroutines. */
    suspend fun emit(event: AppEvent) {
        Logger.d(LogTags.EVENT, "Event emitted: ${event::class.simpleName}")
        _events.emit(event)
    }

    /** Non-suspending emit — use from callbacks or non-coroutine contexts. Returns false if buffer is full. */
    fun tryEmit(event: AppEvent): Boolean {
        Logger.d(LogTags.EVENT, "Event tryEmit: ${event::class.simpleName}")
        return _events.tryEmit(event)
    }
}
