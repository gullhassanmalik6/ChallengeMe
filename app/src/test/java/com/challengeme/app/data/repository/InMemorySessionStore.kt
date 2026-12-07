package com.challengeme.app.data.repository

import com.challengeme.app.data.local.LocalAccountRecord
import com.challengeme.app.data.local.SessionStore
import com.challengeme.app.domain.model.UserSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class InMemorySessionStore : SessionStore {
    private val sessionState = MutableStateFlow<UserSession?>(null)
    private var account: LocalAccountRecord? = null

    override val session: Flow<UserSession?> = sessionState.asStateFlow()

    override suspend fun saveSession(session: UserSession) {
        sessionState.value = session
    }

    override suspend fun clearSession() {
        sessionState.value = null
    }

    override suspend fun saveLocalAccount(account: LocalAccountRecord) {
        this.account = account
    }

    override suspend fun getLocalAccount(): LocalAccountRecord? = account

    override suspend fun clearLocalAccount() {
        account = null
    }
}
