package com.challengeme.app.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.challengeme.app.domain.model.SessionType
import com.challengeme.app.domain.model.UserSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionLocalDataSource @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : SessionStore {

    override val session: Flow<UserSession?> = dataStore.data.map { prefs ->
        val userId = prefs[Keys.SESSION_USER_ID] ?: return@map null
        val typeName = prefs[Keys.SESSION_TYPE] ?: return@map null
        val type = runCatching { SessionType.valueOf(typeName) }.getOrNull() ?: return@map null
        UserSession(
            userId = userId,
            type = type,
            email = prefs[Keys.SESSION_EMAIL],
            displayName = prefs[Keys.SESSION_DISPLAY_NAME],
        )
    }

    override suspend fun saveSession(session: UserSession) {
        dataStore.edit { prefs ->
            prefs[Keys.SESSION_USER_ID] = session.userId
            prefs[Keys.SESSION_TYPE] = session.type.name
            if (session.email.isNullOrBlank()) {
                prefs.remove(Keys.SESSION_EMAIL)
            } else {
                prefs[Keys.SESSION_EMAIL] = session.email
            }
            if (session.displayName.isNullOrBlank()) {
                prefs.remove(Keys.SESSION_DISPLAY_NAME)
            } else {
                prefs[Keys.SESSION_DISPLAY_NAME] = session.displayName
            }
        }
    }

    override suspend fun clearSession() {
        dataStore.edit { prefs ->
            prefs.remove(Keys.SESSION_USER_ID)
            prefs.remove(Keys.SESSION_TYPE)
            prefs.remove(Keys.SESSION_EMAIL)
            prefs.remove(Keys.SESSION_DISPLAY_NAME)
        }
    }

    override suspend fun saveLocalAccount(account: LocalAccountRecord) {
        dataStore.edit { prefs ->
            prefs[Keys.ACCOUNT_USER_ID] = account.userId
            prefs[Keys.ACCOUNT_EMAIL] = account.email.lowercase()
            prefs[Keys.ACCOUNT_DISPLAY_NAME] = account.displayName
            prefs[Keys.ACCOUNT_PASSWORD_SALT] = account.passwordSalt
            prefs[Keys.ACCOUNT_PASSWORD_HASH] = account.passwordHash
        }
    }

    override suspend fun getLocalAccount(): LocalAccountRecord? {
        val prefs = dataStore.data.first()
        val userId = prefs[Keys.ACCOUNT_USER_ID] ?: return null
        val email = prefs[Keys.ACCOUNT_EMAIL] ?: return null
        val displayName = prefs[Keys.ACCOUNT_DISPLAY_NAME] ?: return null
        val salt = prefs[Keys.ACCOUNT_PASSWORD_SALT] ?: return null
        val hash = prefs[Keys.ACCOUNT_PASSWORD_HASH] ?: return null
        return LocalAccountRecord(
            userId = userId,
            email = email,
            displayName = displayName,
            passwordSalt = salt,
            passwordHash = hash,
        )
    }

    override suspend fun clearLocalAccount() {
        dataStore.edit { prefs ->
            prefs.remove(Keys.ACCOUNT_USER_ID)
            prefs.remove(Keys.ACCOUNT_EMAIL)
            prefs.remove(Keys.ACCOUNT_DISPLAY_NAME)
            prefs.remove(Keys.ACCOUNT_PASSWORD_SALT)
            prefs.remove(Keys.ACCOUNT_PASSWORD_HASH)
        }
    }

    private object Keys {
        val SESSION_USER_ID = stringPreferencesKey("session_user_id")
        val SESSION_TYPE = stringPreferencesKey("session_type")
        val SESSION_EMAIL = stringPreferencesKey("session_email")
        val SESSION_DISPLAY_NAME = stringPreferencesKey("session_display_name")
        val ACCOUNT_USER_ID = stringPreferencesKey("account_user_id")
        val ACCOUNT_EMAIL = stringPreferencesKey("account_email")
        val ACCOUNT_DISPLAY_NAME = stringPreferencesKey("account_display_name")
        val ACCOUNT_PASSWORD_SALT = stringPreferencesKey("account_password_salt")
        val ACCOUNT_PASSWORD_HASH = stringPreferencesKey("account_password_hash")
    }
}
