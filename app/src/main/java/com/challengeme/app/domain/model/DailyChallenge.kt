package com.challengeme.app.domain.model

data class DailyChallenge(
    val assignment: ChallengeAssignment,
    val challenge: Challenge,
    val category: Category?,
    val replacementsRemaining: Int,
)
