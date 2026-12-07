package com.challengeme.app.di

import android.content.Context
import androidx.room.Room
import com.challengeme.app.data.local.dao.AchievementDao
import com.challengeme.app.data.local.dao.CategoryDao
import com.challengeme.app.data.local.dao.ChallengeAssignmentDao
import com.challengeme.app.data.local.dao.ChallengeDao
import com.challengeme.app.data.local.dao.ChallengeFeedbackDao
import com.challengeme.app.data.local.dao.SavedChallengeDao
import com.challengeme.app.data.local.dao.UserAchievementDao
import com.challengeme.app.data.local.dao.UserProgressDao
import com.challengeme.app.data.local.dao.XpTransactionDao
import com.challengeme.app.data.local.database.ChallengeMeDatabase
import com.challengeme.app.data.local.database.ChallengeMeMigrations
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
    ): ChallengeMeDatabase = Room.databaseBuilder(
        context,
        ChallengeMeDatabase::class.java,
        "challenge_me.db",
    )
        .addMigrations(ChallengeMeMigrations.MIGRATION_1_2)
        .build()

    @Provides
    fun provideCategoryDao(database: ChallengeMeDatabase): CategoryDao = database.categoryDao()

    @Provides
    fun provideChallengeDao(database: ChallengeMeDatabase): ChallengeDao = database.challengeDao()

    @Provides
    fun provideAssignmentDao(database: ChallengeMeDatabase): ChallengeAssignmentDao =
        database.assignmentDao()

    @Provides
    fun provideFeedbackDao(database: ChallengeMeDatabase): ChallengeFeedbackDao =
        database.feedbackDao()

    @Provides
    fun provideSavedChallengeDao(database: ChallengeMeDatabase): SavedChallengeDao =
        database.savedChallengeDao()

    @Provides
    fun provideXpTransactionDao(database: ChallengeMeDatabase): XpTransactionDao =
        database.xpTransactionDao()

    @Provides
    fun provideUserProgressDao(database: ChallengeMeDatabase): UserProgressDao =
        database.userProgressDao()

    @Provides
    fun provideAchievementDao(database: ChallengeMeDatabase): AchievementDao =
        database.achievementDao()

    @Provides
    fun provideUserAchievementDao(database: ChallengeMeDatabase): UserAchievementDao =
        database.userAchievementDao()
}
