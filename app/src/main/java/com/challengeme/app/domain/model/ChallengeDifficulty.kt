package com.challengeme.app.domain.model

enum class ChallengeDifficulty {
    MICRO,
    EASY,
    MEDIUM,
    HARD,
    EXPERT,
}

fun ChallengeDifficulty.defaultXp(): Int = when (this) {
    ChallengeDifficulty.MICRO -> 10
    ChallengeDifficulty.EASY -> 20
    ChallengeDifficulty.MEDIUM -> 35
    ChallengeDifficulty.HARD -> 50
    ChallengeDifficulty.EXPERT -> 75
}
