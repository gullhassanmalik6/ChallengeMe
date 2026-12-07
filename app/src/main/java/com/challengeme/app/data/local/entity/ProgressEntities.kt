package com.challengeme.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "xp_transactions",
    indices = [
        Index(value = ["idempotencyKey"], unique = true),
        Index("userId"),
        Index("assignmentId"),
    ],
)
data class XpTransactionEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val amount: Int,
    val reason: String,
    val idempotencyKey: String,
    val assignmentId: String?,
    val createdAtEpochMs: Long,
    val provisional: Boolean,
)

@Entity(tableName = "user_progress")
data class UserProgressEntity(
    @PrimaryKey val userId: String,
    val totalXp: Int,
    val currentStreak: Int,
    val longestStreak: Int,
    val lastCompletedLocalDate: String?,
    val protectionTokens: Int,
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val kind: String,
    val threshold: Int,
    val categoryId: String?,
    val isHidden: Boolean,
)

@Entity(
    tableName = "user_achievements",
    primaryKeys = ["userId", "achievementId"],
    indices = [Index("achievementId")],
)
data class UserAchievementEntity(
    val userId: String,
    val achievementId: String,
    val unlockedAtEpochMs: Long,
)
