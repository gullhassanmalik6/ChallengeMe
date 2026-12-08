package com.challengeme.app.data.repository

import com.challengeme.app.core.common.AppError
import com.challengeme.app.core.common.Result
import com.challengeme.app.core.network.AuthInterceptor
import com.challengeme.app.data.local.LocalAccountRecord
import com.challengeme.app.data.local.SessionStore
import com.challengeme.app.data.security.PasswordHasher
import com.challengeme.app.domain.model.SessionType
import com.challengeme.app.domain.model.UserSession
import com.challengeme.app.domain.repository.AuthRepository
import com.challengeme.app.domain.repository.LibraryRepository
import com.challengeme.app.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Development/local authentication adapter.
 * Not a production Firebase integration.
 */
@Singleton
class LocalAuthRepository @Inject constructor(
    private val sessionStore: SessionStore,
    private val passwordHasher: PasswordHasher,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val libraryRepository: LibraryRepository,
    private val authInterceptor: AuthInterceptor,
) : AuthRepository {

    override val session: Flow<UserSession?> = sessionStore.session

    override suspend fun continueAsGuest(): Result<UserSession> {
        val guest = UserSession(
            userId = UUID.randomUUID().toString(),
            type = SessionType.GUEST,
            displayName = null,
        )
        sessionStore.saveSession(guest)
        return Result.success(guest)
    }

    override suspend fun register(
        email: String,
        password: String,
        displayName: String,
    ): Result<UserSession> {
        val normalizedEmail = email.trim().lowercase()
        val validationError = validateCredentials(normalizedEmail, password, displayName)
        if (validationError != null) return Result.error(validationError)

        val existing = sessionStore.getLocalAccount()
        if (existing != null && existing.email == normalizedEmail) {
            return Result.error(AppError.Validation(MESSAGE_ACCOUNT_EXISTS))
        }
        if (existing != null && existing.email != normalizedEmail) {
            return Result.error(AppError.Validation(MESSAGE_SINGLE_LOCAL_ACCOUNT))
        }

        val current = sessionStore.session.first()
        if (current?.type == SessionType.GUEST) {
            return convertGuestToRegistered(normalizedEmail, password, displayName.trim())
        }

        return createEmailSession(normalizedEmail, password, displayName.trim())
    }

    override suspend fun login(
        email: String,
        password: String,
    ): Result<UserSession> {
        val normalizedEmail = email.trim().lowercase()
        if (normalizedEmail.isBlank() || password.isBlank()) {
            return Result.error(AppError.Validation(MESSAGE_CREDENTIALS_REQUIRED))
        }
        if (!EMAIL_REGEX.matches(normalizedEmail)) {
            return Result.error(AppError.Validation(MESSAGE_INVALID_EMAIL))
        }

        val account = sessionStore.getLocalAccount()
            ?: return Result.error(AppError.Validation(MESSAGE_ACCOUNT_NOT_FOUND))

        if (account.email != normalizedEmail) {
            return Result.error(AppError.Validation(MESSAGE_ACCOUNT_NOT_FOUND))
        }
        if (!passwordHasher.verify(password, account.passwordSalt, account.passwordHash)) {
            return Result.error(AppError.Validation(MESSAGE_INVALID_CREDENTIALS))
        }

        val session = UserSession(
            userId = account.userId,
            type = SessionType.EMAIL,
            email = account.email,
            displayName = account.displayName,
        )
        sessionStore.saveSession(session)
        return Result.success(session)
    }

    override suspend fun convertGuestToRegistered(
        email: String,
        password: String,
        displayName: String,
    ): Result<UserSession> {
        val current = sessionStore.session.first()
            ?: return Result.error(AppError.Validation(MESSAGE_NO_GUEST_SESSION))
        if (current.type != SessionType.GUEST) {
            return Result.error(AppError.Validation(MESSAGE_NOT_GUEST))
        }
        return createEmailSession(
            email = email.trim().lowercase(),
            password = password,
            displayName = displayName.trim(),
            userId = current.userId,
        )
    }

    override suspend fun logout(): Result<Unit> {
        authInterceptor.updateToken(null)
        sessionStore.clearSession()
        return Result.success(Unit)
    }

    override suspend fun deleteAccount(): Result<Unit> {
        val userId = sessionStore.session.first()?.userId
        if (userId != null) {
            libraryRepository.clearUserData(userId)
        }
        authInterceptor.updateToken(null)
        sessionStore.clearSession()
        sessionStore.clearLocalAccount()
        userPreferencesRepository.clearPreferences()
        return Result.success(Unit)
    }

    override suspend fun signInWithGoogle(): Result<UserSession> {
        return Result.error(AppError.Validation(MESSAGE_GOOGLE_NOT_CONFIGURED))
    }

    private suspend fun createEmailSession(
        email: String,
        password: String,
        displayName: String,
        userId: String = UUID.randomUUID().toString(),
    ): Result<UserSession> {
        val validationError = validateCredentials(email, password, displayName)
        if (validationError != null) return Result.error(validationError)

        val salt = passwordHasher.generateSalt()
        val hash = passwordHasher.hash(password, salt)
        sessionStore.saveLocalAccount(
            LocalAccountRecord(
                userId = userId,
                email = email,
                displayName = displayName,
                passwordSalt = salt,
                passwordHash = hash,
            ),
        )
        val session = UserSession(
            userId = userId,
            type = SessionType.EMAIL,
            email = email,
            displayName = displayName,
        )
        sessionStore.saveSession(session)
        return Result.success(session)
    }

    private fun validateCredentials(
        email: String,
        password: String,
        displayName: String,
    ): AppError? {
        if (displayName.isBlank()) return AppError.Validation(MESSAGE_DISPLAY_NAME_REQUIRED)
        if (email.isBlank() || password.isBlank()) return AppError.Validation(MESSAGE_CREDENTIALS_REQUIRED)
        if (!EMAIL_REGEX.matches(email)) return AppError.Validation(MESSAGE_INVALID_EMAIL)
        if (password.length < MIN_PASSWORD_LENGTH) return AppError.Validation(MESSAGE_PASSWORD_TOO_SHORT)
        return null
    }

    private companion object {
        val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
        const val MIN_PASSWORD_LENGTH = 8
        const val MESSAGE_DISPLAY_NAME_REQUIRED = "display_name_required"
        const val MESSAGE_CREDENTIALS_REQUIRED = "credentials_required"
        const val MESSAGE_INVALID_EMAIL = "invalid_email"
        const val MESSAGE_PASSWORD_TOO_SHORT = "password_too_short"
        const val MESSAGE_ACCOUNT_EXISTS = "account_exists"
        const val MESSAGE_SINGLE_LOCAL_ACCOUNT = "single_local_account"
        const val MESSAGE_ACCOUNT_NOT_FOUND = "account_not_found"
        const val MESSAGE_INVALID_CREDENTIALS = "invalid_credentials"
        const val MESSAGE_NO_GUEST_SESSION = "no_guest_session"
        const val MESSAGE_NOT_GUEST = "not_guest"
        const val MESSAGE_GOOGLE_NOT_CONFIGURED = "google_not_configured"
    }
}
