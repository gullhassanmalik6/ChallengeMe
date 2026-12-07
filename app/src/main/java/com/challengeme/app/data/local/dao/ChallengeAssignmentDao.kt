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
}
