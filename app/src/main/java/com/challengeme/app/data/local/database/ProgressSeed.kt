package com.challengeme.app.data.local.database

import com.challengeme.app.data.local.entity.AchievementEntity
import com.challengeme.app.domain.rules.AchievementCatalog

object ProgressSeed {
    val achievements: List<AchievementEntity> = AchievementCatalog.definitions.map { definition ->
        AchievementEntity(
            id = definition.id,
            title = definition.title,
            description = definition.description,
            kind = definition.kind.name,
            threshold = definition.threshold,
            categoryId = definition.categoryId,
            isHidden = definition.isHidden,
        )
    }
}
