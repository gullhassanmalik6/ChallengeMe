package com.challengeme.app.domain.repository

import com.challengeme.app.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

interface UserPreferencesRepository {
    val preferences: Flow<UserPreferences>

    suspend fun saveOnboarding(preferences: UserPreferences)

    suspend fun markOnboardingCompleted()

    suspend fun clearPreferences()
}
