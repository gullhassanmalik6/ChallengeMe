package com.challengeme.app.domain.model

data class ChallengeFeedback(
    val assignmentId: String,
    val enjoymentRating: Int,
    val difficultyRating: Int,
    val reflection: String?,
    val createdAtEpochMs: Long,
)
