package com.challengeme.app.domain.model

enum class XpReason {
    CHALLENGE_COMPLETION,
    FIRST_CHALLENGE_BONUS,
    FIRST_CATEGORY_BONUS,
    STREAK_7_BONUS,
    STREAK_30_BONUS,
}

data class XpTransaction(
    val id: String,
    val userId: String,
    val amount: Int,
    val reason: XpReason,
    val idempotencyKey: String,
    val assignmentId: String?,
    val createdAtEpochMs: Long,
    val provisional: Boolean = true,
)

data class LevelProgress(
    val level: Int,
    val title: String,
    val totalXp: Int,
    val xpIntoLevel: Int,
    val xpForNextLevel: Int,
) {
    val progressFraction: Float
        get() = if (xpForNextLevel <= 0) {
            1f
        } else {
            (xpIntoLevel.toFloat() / xpForNextLevel.toFloat()).coerceIn(0f, 1f)
        }
}

data class StreakState(
    val current: Int = 0,
    val longest: Int = 0,
    val lastCompletedLocalDate: String? = null,
    val protectionTokens: Int = 0,
)

data class UserProgress(
    val userId: String,
    val totalXp: Int = 0,
    val level: LevelProgress = LevelProgress(1, "Beginner", 0, 0, 100),
    val streak: StreakState = StreakState(),
)

enum class AchievementKind {
    COMPLETIONS,
    STREAK,
    CATEGORIES_EXPLORED,
    CATEGORY_COMPLETION,
    LEVEL,
}

data class AchievementDefinition(
    val id: String,
    val title: String,
    val description: String,
    val kind: AchievementKind,
    val threshold: Int,
    val categoryId: String? = null,
    val isHidden: Boolean = false,
)

data class AchievementStatus(
    val definition: AchievementDefinition,
    val unlocked: Boolean,
    val unlockedAtEpochMs: Long?,
)

data class UserStats(
    val totalXp: Int,
    val level: LevelProgress,
    val completedChallenges: Int,
    val categoriesExplored: Int,
    val currentStreak: Int,
    val longestStreak: Int,
    val unlockedAchievements: Int,
    val totalAchievements: Int,
)

data class RewardSummary(
    val baseXp: Int,
    val bonusXp: Int,
    val totalXp: Int,
    val newLevel: LevelProgress,
    val streak: StreakState,
    val newlyUnlockedAchievements: List<AchievementDefinition>,
)
