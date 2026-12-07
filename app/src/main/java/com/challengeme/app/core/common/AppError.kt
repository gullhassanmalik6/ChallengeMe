package com.challengeme.app.core.common

/**
 * Typed application errors for presentation mapping.
 * Raw exceptions and stack traces must never be shown to users.
 */
sealed class AppError {
    data object Network : AppError()
    data object Timeout : AppError()
    data object Unauthorized : AppError()
    data object Forbidden : AppError()
    data object NotFound : AppError()
    data object RateLimited : AppError()
    data class Validation(val message: String? = null) : AppError()
    data class Server(val code: Int? = null) : AppError()
    data class Unknown(val message: String? = null) : AppError()
}
