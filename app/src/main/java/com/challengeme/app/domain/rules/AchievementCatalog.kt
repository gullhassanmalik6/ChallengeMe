package com.challengeme.app.domain.rules

import com.challengeme.app.domain.model.AchievementDefinition
import com.challengeme.app.domain.model.AchievementKind

object AchievementCatalog {

    val definitions: List<AchievementDefinition> = listOf(
        AchievementDefinition(
            id = "first_step",
            title = "First Step",
            description = "Complete your first challenge.",
            kind = AchievementKind.COMPLETIONS,
            threshold = 1,
        ),
        AchievementDefinition(
            id = "getting_started",
            title = "Getting Started",
            description = "Complete 5 challenges.",
            kind = AchievementKind.COMPLETIONS,
            threshold = 5,
        ),
        AchievementDefinition(
            id = "on_fire",
            title = "On Fire",
            description = "Reach a 3-day streak.",
            kind = AchievementKind.STREAK,
            threshold = 3,
        ),
        AchievementDefinition(
            id = "unstoppable",
            title = "Unstoppable",
            description = "Reach a 7-day streak.",
            kind = AchievementKind.STREAK,
            threshold = 7,
        ),
        AchievementDefinition(
            id = "explorer",
            title = "Explorer",
            description = "Complete challenges in 3 different categories.",
            kind = AchievementKind.CATEGORIES_EXPLORED,
            threshold = 3,
        ),
        AchievementDefinition(
            id = "kind_heart",
            title = "Kind Heart",
            description = "Complete a kindness challenge.",
            kind = AchievementKind.CATEGORY_COMPLETION,
            threshold = 1,
            categoryId = "kindness",
        ),
        AchievementDefinition(
            id = "creative_mind",
            title = "Creative Mind",
            description = "Complete a creativity challenge.",
            kind = AchievementKind.CATEGORY_COMPLETION,
            threshold = 1,
            categoryId = "creativity",
        ),
        AchievementDefinition(
            id = "level_explorer",
            title = "Rising Explorer",
            description = "Reach level 5.",
            kind = AchievementKind.LEVEL,
            threshold = 5,
        ),
        AchievementDefinition(
            id = "centurion",
            title = "Centurion",
            description = "Complete 100 challenges.",
            kind = AchievementKind.COMPLETIONS,
            threshold = 100,
            isHidden = true,
        ),
    )
}
