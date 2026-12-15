package com.challengeme.app.domain.repository

import com.challengeme.app.core.common.Result
import com.challengeme.app.domain.model.UserSession
import kotlinx.coroutines.flow.Flow

/**
 * Authentication contract.
 * ChallengeMe accounts are local to the device: there is no server account,
 * no email verification, and no password recovery. Guest use is fully
 * supported and needs no account at all.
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
}
