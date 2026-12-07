package com.challengeme.app.domain.repository

import com.challengeme.app.core.common.Result
import com.challengeme.app.domain.model.UserSession
import kotlinx.coroutines.flow.Flow

/**
 * Authentication contract.
 * Phase 2 ships a local DataStore adapter; Firebase/backend will replace it later.
 */
interface AuthRepository {
    val session: Flow<UserSession?>

    suspend fun continueAsGuest(): Result<UserSession>

    suspend fun register(
        email: String,
        password: String,
        displayName: String,
    ): Result<UserSession>

    suspend fun login(
        email: String,
        password: String,
    ): Result<UserSession>

    suspend fun convertGuestToRegistered(
        email: String,
        password: String,
        displayName: String,
    ): Result<UserSession>

    suspend fun logout(): Result<Unit>

    suspend fun deleteAccount(): Result<Unit>

    /**
     * Google Sign-In is not configured in Phase 2.
     * Implementations must return a clear non-success result.
     */
    suspend fun signInWithGoogle(): Result<UserSession>
}
