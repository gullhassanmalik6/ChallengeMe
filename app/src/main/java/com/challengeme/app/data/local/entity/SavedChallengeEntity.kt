package com.challengeme.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "saved_challenges",
    primaryKeys = ["userId", "challengeId"],
    foreignKeys = [
        ForeignKey(
            entity = ChallengeEntity::class,
            parentColumns = ["id"],
            childColumns = ["challengeId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("challengeId")],
)
data class SavedChallengeEntity(
    val userId: String,
    val challengeId: String,
    val savedAtEpochMs: Long,
)
