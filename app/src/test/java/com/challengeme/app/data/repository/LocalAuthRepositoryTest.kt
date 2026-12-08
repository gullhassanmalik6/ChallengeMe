package com.challengeme.app.data.repository

import com.challengeme.app.core.common.AppError
import com.challengeme.app.core.common.Result
import com.challengeme.app.core.network.AuthInterceptor
import com.challengeme.app.data.security.PasswordHasher
import com.challengeme.app.domain.model.SessionType
import com.challengeme.app.domain.model.UserPreferences
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalAuthRepositoryTest {

    private fun createRepository(): Pair<LocalAuthRepository, InMemoryUserPreferencesRepository> {
        val prefs = InMemoryUserPreferencesRepository()
        val auth = LocalAuthRepository(
            sessionStore = InMemorySessionStore(),
            passwordHasher = PasswordHasher(),
            userPreferencesRepository = prefs,
            libraryRepository = InMemoryLibraryRepository(),
            authInterceptor = AuthInterceptor(),
        )
        return auth to prefs
    }

    @Test
    fun continueAsGuest_createsGuestSession() = runTest {
        val (repository, _) = createRepository()
        val result = repository.continueAsGuest()
        assertTrue(result is Result.Success)
        val session = (result as Result.Success).data
        assertEquals(SessionType.GUEST, session.type)
        assertEquals(session, repository.session.first())
    }

    @Test
    fun registerAndLogin_roundTrip() = runTest {
        val (repository, _) = createRepository()
        assertTrue(repository.register("user@example.com", "Password1", "Alex") is Result.Success)

        repository.logout()
        assertNull(repository.session.first())

        val login = repository.login("user@example.com", "Password1")
        assertTrue(login is Result.Success)
        assertEquals(SessionType.EMAIL, (login as Result.Success).data.type)
    }

    @Test
    fun login_rejectsWrongPassword() = runTest {
        val (repository, _) = createRepository()
        repository.register("user@example.com", "Password1", "Alex")
        repository.logout()

        val login = repository.login("user@example.com", "WrongPass1")
        assertTrue(login is Result.Error)
        assertTrue((login as Result.Error).error is AppError.Validation)
    }

    @Test
    fun convertGuestToRegistered_keepsUserId() = runTest {
        val (repository, _) = createRepository()
        val guest = (repository.continueAsGuest() as Result.Success).data
        val converted = repository.convertGuestToRegistered(
            email = "guest@example.com",
            password = "Password1",
            displayName = "Guest User",
        )
        assertTrue(converted is Result.Success)
        val session = (converted as Result.Success).data
        assertEquals(guest.userId, session.userId)
        assertEquals(SessionType.EMAIL, session.type)
    }

    @Test
    fun deleteAccount_clearsSessionAndPreferences() = runTest {
        val (repository, prefs) = createRepository()
        repository.register("user@example.com", "Password1", "Alex")
        prefs.saveOnboarding(UserPreferences(onboardingCompleted = true, displayName = "Alex"))

        assertTrue(repository.deleteAccount() is Result.Success)
        assertNull(repository.session.first())
        assertFalse(prefs.current().onboardingCompleted)
        assertEquals("", prefs.current().displayName)
    }

    @Test
    fun googleSignIn_returnsNotConfigured() = runTest {
        val (repository, _) = createRepository()
        val result = repository.signInWithGoogle()
        assertTrue(result is Result.Error)
        assertEquals(
            "google_not_configured",
            ((result as Result.Error).error as AppError.Validation).message,
        )
    }
}
