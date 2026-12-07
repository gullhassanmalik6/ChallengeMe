package com.challengeme.app.domain.rules

import com.challengeme.app.domain.model.AchievementDefinition
import com.challengeme.app.domain.model.AchievementKind

data class AchievementEvaluationContext(
    val completedCount: Int,
    val currentStreak: Int,
    val longestStreak: Int,
    val categoriesExplored: Int,
    val completedByCategory: Map<String, Int>,
    val level: Int,
    val alreadyUnlockedIds: Set<String>,
)

object AchievementEvaluator {

    fun newlyUnlocked(
        definitions: List<AchievementDefinition> = AchievementCatalog.definitions,
        context: AchievementEvaluationContext,
    ): List<AchievementDefinition> = definitions.filter { definition ->
        definition.id !in context.alreadyUnlockedIds && meets(definition, context)
    }

    private fun meets(
        definition: AchievementDefinition,
        context: AchievementEvaluationContext,
    ): Boolean = when (definition.kind) {
        AchievementKind.COMPLETIONS -> context.completedCount >= definition.threshold
        AchievementKind.STREAK ->
            context.currentStreak >= definition.threshold ||
                context.longestStreak >= definition.threshold
        AchievementKind.CATEGORIES_EXPLORED ->
            context.categoriesExplored >= definition.threshold
        AchievementKind.CATEGORY_COMPLETION -> {
            val categoryId = definition.categoryId ?: return false
            (context.completedByCategory[categoryId] ?: 0) >= definition.threshold
        }
        AchievementKind.LEVEL -> context.level >= definition.threshold
    }
}
