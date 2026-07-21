package com.autoscroller.app.core.result

/**
 * A discriminated union that encapsulates either a successful outcome with
 * a value of type [T] or a failure with an error message and optional throwable.
 *
 * Preferred over throwing exceptions for expected failure paths (permission
 * denied, invalid state, etc.) to make error handling explicit at call sites.
 *
 * Usage:
 * ```kotlin
 * fun doWork(): AppResult<Data> {
 *     return try {
 *         AppResult.success(fetchData())
 *     } catch (e: Exception) {
 *         AppResult.error("Failed to fetch", e)
 *     }
 * }
 *
 * when (val result = doWork()) {
 *     is AppResult.Success -> handle(result.data)
 *     is AppResult.Error -> showError(result.message)
 * }
 * ```
 */
sealed class AppResult<out T> {

    data class Success<T>(val data: T) : AppResult<T>()
    data class Error(val message: String, val throwable: Throwable? = null) : AppResult<Nothing>()

    val isSuccess: Boolean get() = this is Success
    val isError: Boolean get() = this is Error

    /** Returns the data if [Success], or null if [Error]. */
    fun getOrNull(): T? = when (this) {
        is Success -> data
        is Error -> null
    }

    /** Transforms the success value, passing errors through unchanged. */
    fun <R> map(transform: (T) -> R): AppResult<R> = when (this) {
        is Success -> Success(transform(data))
        is Error -> this
    }

    /** Chains another result-producing operation on success. */
    suspend fun <R> flatMap(transform: suspend (T) -> AppResult<R>): AppResult<R> = when (this) {
        is Success -> transform(data)
        is Error -> this
    }

    companion object {
        fun <T> success(data: T): AppResult<T> = Success(data)
        fun error(message: String, throwable: Throwable? = null): AppResult<Nothing> =
            Error(message, throwable)
    }
}
