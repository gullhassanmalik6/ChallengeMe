package com.challengeme.app.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.challengeme.app.data.local.dao.AchievementDao
import com.challengeme.app.data.local.dao.CategoryDao
import com.challengeme.app.data.local.dao.ChallengeAssignmentDao
import com.challengeme.app.data.local.dao.ChallengeDao
import com.challengeme.app.data.local.dao.ChallengeFeedbackDao
import com.challengeme.app.data.local.dao.SavedChallengeDao
import com.challengeme.app.data.local.dao.UserAchievementDao
import com.challengeme.app.data.local.dao.UserProgressDao
import com.challengeme.app.data.local.dao.XpTransactionDao
import com.challengeme.app.data.local.entity.AchievementEntity
import com.challengeme.app.data.local.entity.CategoryEntity
import com.challengeme.app.data.local.entity.ChallengeAssignmentEntity
import com.challengeme.app.data.local.entity.ChallengeEntity
import com.challengeme.app.data.local.entity.ChallengeFeedbackEntity
import com.challengeme.app.data.local.entity.SavedChallengeEntity
import com.challengeme.app.data.local.entity.UserAchievementEntity
import com.challengeme.app.data.local.entity.UserProgressEntity
import com.challengeme.app.data.local.entity.XpTransactionEntity

@Database(
    entities = [
        CategoryEntity::class,
        ChallengeEntity::class,
        ChallengeAssignmentEntity::class,
        ChallengeFeedbackEntity::class,
        SavedChallengeEntity::class,
        XpTransactionEntity::class,
        UserProgressEntity::class,
        AchievementEntity::class,
        UserAchievementEntity::class,
    ],
    version = 2,
    exportSchema = true,
)
abstract class ChallengeMeDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun challengeDao(): ChallengeDao
    abstract fun assignmentDao(): ChallengeAssignmentDao
    abstract fun feedbackDao(): ChallengeFeedbackDao
    abstract fun savedChallengeDao(): SavedChallengeDao
    abstract fun xpTransactionDao(): XpTransactionDao
    abstract fun userProgressDao(): UserProgressDao
    abstract fun achievementDao(): AchievementDao
    abstract fun userAchievementDao(): UserAchievementDao
}
