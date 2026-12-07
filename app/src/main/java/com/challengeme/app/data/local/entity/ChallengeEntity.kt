package com.challengeme.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "challenges",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("categoryId"), Index("difficulty"), Index("estimatedMinutes")],
)
data class ChallengeEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val instructions: String,
    val categoryId: String,
    val difficulty: String,
    val estimatedMinutes: Int,
    val xpReward: Int,
    val completionMethod: String,
    val environment: String,
    val cost: String,
    val safetyInfo: String,
    val minAge: Int,
    val checklistStepsCsv: String,
    val isActive: Boolean,
)
