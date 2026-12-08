package com.challengeme.app.data.repository

import com.challengeme.app.domain.model.UserPreferences
import com.challengeme.app.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class InMemoryUserPreferencesRepository : UserPreferencesRepository {
    private val state = MutableStateFlow(UserPreferences())

    override val preferences: Flow<UserPreferences> = state.asStateFlow()

    override suspend fun saveOnboarding(preferences: UserPreferences) {
        state.value = preferences.copy(onboardingCompleted = true)
    }

    override suspend fun updatePreferences(preferences: UserPreferences) {
        state.value = preferences
    }

    override suspend fun setNotificationsEnabled(enabled: Boolean) {
        state.value = state.value.copy(notificationsEnabled = enabled)
    }

    override suspend fun markOnboardingCompleted() {
        state.value = state.value.copy(onboardingCompleted = true)
    }

    override suspend fun clearPreferences() {
        state.value = UserPreferences(themeMode = state.value.themeMode)
    }

    fun current(): UserPreferences = state.value
}
