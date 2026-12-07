package com.challengeme.app.domain.model

data class ChallengeAssignment(
    val id: String,
    val userId: String,
    val challengeId: String,
    val localDate: String,
    val status: ChallengeStatus,
    val isPrimaryDaily: Boolean,
    val source: AssignmentSource,
    val replacementsUsed: Int = 0,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
    val completedAtEpochMs: Long? = null,
    val xpAwarded: Int? = null,
    val completionNote: String? = null,
)

enum class AssignmentSource {
    DAILY,
    DISCOVERY,
    MYSTERY,
    REPLACEMENT,
}
