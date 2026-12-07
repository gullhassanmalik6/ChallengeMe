package com.challengeme.app.data.local

import com.challengeme.app.domain.model.UserSession
import kotlinx.coroutines.flow.Flow

interface SessionStore {
    val session: Flow<UserSession?>

    suspend fun saveSession(session: UserSession)

    suspend fun clearSession()

    suspend fun saveLocalAccount(account: LocalAccountRecord)

    suspend fun getLocalAccount(): LocalAccountRecord?

    suspend fun clearLocalAccount()
}
