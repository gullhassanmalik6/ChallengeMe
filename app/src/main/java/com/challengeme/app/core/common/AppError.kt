package com.challengeme.app.core.common

/**
 * Typed application errors for presentation mapping.
 * Raw exceptions and stack traces must never be shown to users.
 * ChallengeMe is fully offline, so there are no network error types.
 */
sealed class AppError {
    data object NotFound : AppError()
    data class Validation(val message: String? = null) : AppError()
    data class Unknown(val message: String? = null) : AppError()
}
