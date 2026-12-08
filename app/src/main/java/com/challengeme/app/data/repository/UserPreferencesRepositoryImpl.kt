package com.challengeme.app.data.repository

import com.challengeme.app.data.local.UserPreferencesLocalDataSource
import com.challengeme.app.domain.model.UserPreferences
import com.challengeme.app.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserPreferencesRepositoryImpl @Inject constructor(
    private val localDataSource: UserPreferencesLocalDataSource,
) : UserPreferencesRepository {

    override val preferences: Flow<UserPreferences> = localDataSource.preferences

    override suspend fun saveOnboarding(preferences: UserPreferences) {
        localDataSource.saveOnboarding(preferences.copy(onboardingCompleted = true))
    }

    override suspend fun updatePreferences(preferences: UserPreferences) {
        localDataSource.updatePreferences(preferences)
    }

    override suspend fun setNotificationsEnabled(enabled: Boolean) {
        localDataSource.setNotificationsEnabled(enabled)
    }

    override suspend fun markOnboardingCompleted() {
        localDataSource.markOnboardingCompleted()
    }

    override suspend fun clearPreferences() {
        localDataSource.clearPreferences()
    }
}
