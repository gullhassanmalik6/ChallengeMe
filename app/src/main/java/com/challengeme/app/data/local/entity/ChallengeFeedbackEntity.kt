package com.challengeme.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "challenge_feedback",
    foreignKeys = [
        ForeignKey(
            entity = ChallengeAssignmentEntity::class,
            parentColumns = ["id"],
            childColumns = ["assignmentId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["assignmentId"], unique = true)],
)
data class ChallengeFeedbackEntity(
    @PrimaryKey val assignmentId: String,
    val enjoymentRating: Int,
    val difficultyRating: Int,
    val reflection: String?,
    val createdAtEpochMs: Long,
)
