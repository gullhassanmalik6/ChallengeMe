package com.challengeme.app.domain.model

data class UserPreferences(
    val onboardingCompleted: Boolean = false,
    val displayName: String = "",
    val ageGroup: AgeGroup? = null,
    val interests: Set<String> = emptySet(),
    val preferredDifficulty: DifficultyPreference = DifficultyPreference.EASY,
    val availableDailyMinutes: Int = 15,
    val activityTypes: Set<ActivityType> = emptySet(),
    val notificationsEnabled: Boolean = true,
    val personalObjectives: Set<String> = emptySet(),
    val themeMode: String? = null,
)
