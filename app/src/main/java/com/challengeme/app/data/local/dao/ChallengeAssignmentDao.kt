package com.challengeme.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.challengeme.app.data.local.entity.ChallengeAssignmentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ChallengeAssignmentDao {
    @Query(
        """
        SELECT * FROM challenge_assignments
        WHERE userId = :userId AND localDate = :localDate AND isPrimaryDaily = 1
        LIMIT 1
        """,
    )
    fun observePrimaryDaily(userId: String, localDate: String): Flow<ChallengeAssignmentEntity?>

    @Query(
        """
        SELECT * FROM challenge_assignments
        WHERE userId = :userId AND localDate = :localDate AND isPrimaryDaily = 1
        LIMIT 1
        """,
    )
    suspend fun getPrimaryDaily(userId: String, localDate: String): ChallengeAssignmentEntity?

    @Query("SELECT * FROM challenge_assignments WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ChallengeAssignmentEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(assignment: ChallengeAssignmentEntity)

    @Update
    suspend fun update(assignment: ChallengeAssignmentEntity)

    @Query(
        """
        SELECT challengeId FROM challenge_assignments
        WHERE userId = :userId
          AND status = 'COMPLETED'
          AND completedAtEpochMs >= :sinceEpochMs
        """,
    )
    suspend fun recentCompletedChallengeIds(userId: String, sinceEpochMs: Long): List<String>

    @Query(
        """
        SELECT COUNT(*) FROM challenge_assignments
        WHERE userId = :userId AND status = 'COMPLETED'
        """,
    )
    fun observeCompletedCount(userId: String): Flow<Int>

    @Query(
        """
        SELECT COUNT(*) FROM challenge_assignments
        WHERE userId = :userId AND status = 'COMPLETED'
        """,
    )
    suspend fun completedCount(userId: String): Int

    @Query(
        """
        SELECT DISTINCT c.categoryId FROM challenge_assignments a
        INNER JOIN challenges c ON c.id = a.challengeId
        WHERE a.userId = :userId AND a.status = 'COMPLETED'
        """,
    )
    suspend fun completedCategoryIds(userId: String): List<String>

    @Query(
        """
        SELECT c.categoryId FROM challenge_assignments a
        INNER JOIN challenges c ON c.id = a.challengeId
        WHERE a.userId = :userId AND a.status = 'COMPLETED'
        """,
    )
    suspend fun completedCategoryIdRows(userId: String): List<String>

    @Query(
        """
        SELECT COUNT(DISTINCT c.categoryId) FROM challenge_assignments a
        INNER JOIN challenges c ON c.id = a.challengeId
        WHERE a.userId = :userId AND a.status = 'COMPLETED'
        """,
    )
    fun observeCategoriesExploredCount(userId: String): Flow<Int>

    @Query(
        """
        SELECT COUNT(*) FROM challenge_assignments a
        INNER JOIN challenges c ON c.id = a.challengeId
        WHERE a.userId = :userId
          AND a.status = 'COMPLETED'
          AND c.categoryId = :categoryId
        """,
    )
    suspend fun completedCountInCategory(userId: String, categoryId: String): Int

    @Query(
        """
        SELECT * FROM challenge_assignments
        WHERE userId = :userId
        ORDER BY updatedAtEpochMs DESC
        """,
    )
    fun observeHistory(userId: String): Flow<List<ChallengeAssignmentEntity>>

    @Query(
        """
        SELECT * FROM challenge_assignments
        WHERE userId = :userId AND status = 'COMPLETED'
        ORDER BY completedAtEpochMs DESC
        """,
    )
    fun observeCompleted(userId: String): Flow<List<ChallengeAssignmentEntity>>

    @Query("DELETE FROM challenge_assignments WHERE userId = :userId")
    suspend fun deleteForUser(userId: String)
}
