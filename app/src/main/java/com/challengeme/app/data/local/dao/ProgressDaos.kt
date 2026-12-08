package com.challengeme.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.challengeme.app.data.local.entity.AchievementEntity
import com.challengeme.app.data.local.entity.UserAchievementEntity
import com.challengeme.app.data.local.entity.UserProgressEntity
import com.challengeme.app.data.local.entity.XpTransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface XpTransactionDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(transaction: XpTransactionEntity): Long

    @Query("SELECT EXISTS(SELECT 1 FROM xp_transactions WHERE idempotencyKey = :key)")
    suspend fun exists(key: String): Boolean

    @Query("SELECT COALESCE(SUM(amount), 0) FROM xp_transactions WHERE userId = :userId")
    fun observeTotalXp(userId: String): Flow<Int>

    @Query("SELECT COALESCE(SUM(amount), 0) FROM xp_transactions WHERE userId = :userId")
    suspend fun totalXp(userId: String): Int

    @Query(
        """
        SELECT COUNT(*) FROM xp_transactions
        WHERE userId = :userId AND provisional = 1
        """,
    )
    fun observeProvisionalCount(userId: String): Flow<Int>

    @Query("SELECT * FROM xp_transactions WHERE userId = :userId ORDER BY createdAtEpochMs DESC")
    suspend fun listForUser(userId: String): List<XpTransactionEntity>

    @Query("DELETE FROM xp_transactions WHERE userId = :userId")
    suspend fun deleteForUser(userId: String)
}

@Dao
interface UserProgressDao {
    @Query("SELECT * FROM user_progress WHERE userId = :userId LIMIT 1")
    fun observe(userId: String): Flow<UserProgressEntity?>

    @Query("SELECT * FROM user_progress WHERE userId = :userId LIMIT 1")
    suspend fun get(userId: String): UserProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(progress: UserProgressEntity)

    @Update
    suspend fun update(progress: UserProgressEntity)

    @Query("DELETE FROM user_progress WHERE userId = :userId")
    suspend fun deleteForUser(userId: String)
}

@Dao
interface AchievementDao {
    @Query("SELECT * FROM achievements ORDER BY title ASC")
    fun observeAll(): Flow<List<AchievementEntity>>

    @Query("SELECT * FROM achievements")
    suspend fun getAll(): List<AchievementEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(achievements: List<AchievementEntity>)

    @Query("SELECT COUNT(*) FROM achievements")
    suspend fun count(): Int
}

@Dao
interface UserAchievementDao {
    @Query("SELECT * FROM user_achievements WHERE userId = :userId")
    fun observeForUser(userId: String): Flow<List<UserAchievementEntity>>

    @Query("SELECT achievementId FROM user_achievements WHERE userId = :userId")
    suspend fun unlockedIds(userId: String): List<String>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(entity: UserAchievementEntity): Long

    @Query("SELECT COUNT(*) FROM user_achievements WHERE userId = :userId")
    fun observeCount(userId: String): Flow<Int>

    @Query("DELETE FROM user_achievements WHERE userId = :userId")
    suspend fun deleteForUser(userId: String)
}
