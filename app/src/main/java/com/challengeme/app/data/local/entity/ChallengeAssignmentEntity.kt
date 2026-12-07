package com.challengeme.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "challenge_assignments",
    foreignKeys = [
        ForeignKey(
            entity = ChallengeEntity::class,
            parentColumns = ["id"],
            childColumns = ["challengeId"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [
        Index("challengeId"),
        Index(value = ["userId", "localDate", "isPrimaryDaily"]),
        Index(value = ["userId", "challengeId", "status"]),
    ],
)
data class ChallengeAssignmentEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val challengeId: String,
    val localDate: String,
    val status: String,
    val isPrimaryDaily: Boolean,
    val source: String,
    val replacementsUsed: Int,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
    val completedAtEpochMs: Long?,
    val xpAwarded: Int?,
    val completionNote: String?,
)
