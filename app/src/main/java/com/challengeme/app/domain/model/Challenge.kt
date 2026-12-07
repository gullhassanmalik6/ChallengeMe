package com.challengeme.app.domain.model

data class Challenge(
    val id: String,
    val title: String,
    val description: String,
    val instructions: String,
    val categoryId: String,
    val difficulty: ChallengeDifficulty,
    val estimatedMinutes: Int,
    val xpReward: Int,
    val completionMethod: CompletionMethod,
    val environment: String,
    val cost: String,
    val safetyInfo: String,
    val minAge: Int,
    val checklistSteps: List<String> = emptyList(),
    val isActive: Boolean = true,
)
