package com.challengeme.app.data.local.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object ChallengeMeMigrations {

    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `xp_transactions` (
                    `id` TEXT NOT NULL,
                    `userId` TEXT NOT NULL,
                    `amount` INTEGER NOT NULL,
                    `reason` TEXT NOT NULL,
                    `idempotencyKey` TEXT NOT NULL,
                    `assignmentId` TEXT,
                    `createdAtEpochMs` INTEGER NOT NULL,
                    `provisional` INTEGER NOT NULL,
                    PRIMARY KEY(`id`)
                )
                """.trimIndent(),
            )
            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS `index_xp_transactions_idempotencyKey` ON `xp_transactions` (`idempotencyKey`)",
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_xp_transactions_userId` ON `xp_transactions` (`userId`)",
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_xp_transactions_assignmentId` ON `xp_transactions` (`assignmentId`)",
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `user_progress` (
                    `userId` TEXT NOT NULL,
                    `totalXp` INTEGER NOT NULL,
                    `currentStreak` INTEGER NOT NULL,
                    `longestStreak` INTEGER NOT NULL,
                    `lastCompletedLocalDate` TEXT,
                    `protectionTokens` INTEGER NOT NULL,
                    PRIMARY KEY(`userId`)
                )
                """.trimIndent(),
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `achievements` (
                    `id` TEXT NOT NULL,
                    `title` TEXT NOT NULL,
                    `description` TEXT NOT NULL,
                    `kind` TEXT NOT NULL,
                    `threshold` INTEGER NOT NULL,
                    `categoryId` TEXT,
                    `isHidden` INTEGER NOT NULL,
                    PRIMARY KEY(`id`)
                )
                """.trimIndent(),
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `user_achievements` (
                    `userId` TEXT NOT NULL,
                    `achievementId` TEXT NOT NULL,
                    `unlockedAtEpochMs` INTEGER NOT NULL,
                    PRIMARY KEY(`userId`, `achievementId`)
                )
                """.trimIndent(),
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_user_achievements_achievementId` ON `user_achievements` (`achievementId`)",
            )
        }
    }
}
