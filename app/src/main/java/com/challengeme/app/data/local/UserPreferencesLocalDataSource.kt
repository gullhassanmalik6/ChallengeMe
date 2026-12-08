package com.challengeme.app.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.challengeme.app.domain.model.ActivityType
import com.challengeme.app.domain.model.AgeGroup
import com.challengeme.app.domain.model.DifficultyPreference
import com.challengeme.app.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserPreferencesLocalDataSource @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) {

    val preferences: Flow<UserPreferences> = dataStore.data.map { prefs ->
        UserPreferences(
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            displayName = prefs[Keys.DISPLAY_NAME].orEmpty(),
            ageGroup = prefs[Keys.AGE_GROUP]?.let { runCatching { AgeGroup.valueOf(it) }.getOrNull() },
            interests = prefs[Keys.INTERESTS].orEmpty(),
            preferredDifficulty = prefs[Keys.DIFFICULTY]
                ?.let { runCatching { DifficultyPreference.valueOf(it) }.getOrNull() }
                ?: DifficultyPreference.EASY,
            availableDailyMinutes = prefs[Keys.DAILY_MINUTES] ?: DEFAULT_DAILY_MINUTES,
            activityTypes = prefs[Keys.ACTIVITY_TYPES].orEmpty()
                .mapNotNull { runCatching { ActivityType.valueOf(it) }.getOrNull() }
                .toSet(),
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            personalObjectives = prefs[Keys.OBJECTIVES].orEmpty(),
            themeMode = prefs[Keys.THEME_MODE],
        )
    }

    suspend fun saveOnboarding(preferences: UserPreferences) {
        writePreferences(preferences.copy(onboardingCompleted = true))
    }

    suspend fun updatePreferences(preferences: UserPreferences) {
        writePreferences(preferences)
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.NOTIFICATIONS_ENABLED] = enabled
        }
    }

    suspend fun markOnboardingCompleted() {
        dataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = true
        }
    }

    private suspend fun writePreferences(preferences: UserPreferences) {
        dataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = preferences.onboardingCompleted
            prefs[Keys.DISPLAY_NAME] = preferences.displayName
            preferences.ageGroup?.let { prefs[Keys.AGE_GROUP] = it.name }
                ?: prefs.remove(Keys.AGE_GROUP)
            prefs[Keys.INTERESTS] = preferences.interests
            prefs[Keys.DIFFICULTY] = preferences.preferredDifficulty.name
            prefs[Keys.DAILY_MINUTES] = preferences.availableDailyMinutes
            prefs[Keys.ACTIVITY_TYPES] = preferences.activityTypes.map { it.name }.toSet()
            prefs[Keys.NOTIFICATIONS_ENABLED] = preferences.notificationsEnabled
            prefs[Keys.OBJECTIVES] = preferences.personalObjectives
            preferences.themeMode?.let { prefs[Keys.THEME_MODE] = it }
                ?: prefs.remove(Keys.THEME_MODE)
        }
    }

    suspend fun clearPreferences() {
        dataStore.edit { prefs ->
            prefs.remove(Keys.ONBOARDING_COMPLETED)
            prefs.remove(Keys.DISPLAY_NAME)
            prefs.remove(Keys.AGE_GROUP)
            prefs.remove(Keys.INTERESTS)
            prefs.remove(Keys.DIFFICULTY)
            prefs.remove(Keys.DAILY_MINUTES)
            prefs.remove(Keys.ACTIVITY_TYPES)
            prefs.remove(Keys.NOTIFICATIONS_ENABLED)
            prefs.remove(Keys.OBJECTIVES)
            // Keep theme mode across account deletion for device-level preference.
        }
    }

    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val DISPLAY_NAME = stringPreferencesKey("prefs_display_name")
        val AGE_GROUP = stringPreferencesKey("prefs_age_group")
        val INTERESTS = stringSetPreferencesKey("prefs_interests")
        val DIFFICULTY = stringPreferencesKey("prefs_difficulty")
        val DAILY_MINUTES = intPreferencesKey("prefs_daily_minutes")
        val ACTIVITY_TYPES = stringSetPreferencesKey("prefs_activity_types")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("prefs_notifications_enabled")
        val OBJECTIVES = stringSetPreferencesKey("prefs_objectives")
        val THEME_MODE = stringPreferencesKey("theme_mode")
    }

    private companion object {
        const val DEFAULT_DAILY_MINUTES = 15
    }
}
