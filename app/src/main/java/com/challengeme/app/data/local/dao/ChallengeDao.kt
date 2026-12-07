package com.challengeme.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.challengeme.app.data.local.entity.ChallengeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ChallengeDao {
    @Query("SELECT * FROM challenges WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ChallengeEntity?

    @Query("SELECT * FROM challenges WHERE isActive = 1 ORDER BY title ASC")
    fun observeActive(): Flow<List<ChallengeEntity>>

    @Query(
        """
        SELECT * FROM challenges
        WHERE isActive = 1
          AND (:categoryId IS NULL OR categoryId = :categoryId)
          AND (:maxMinutes IS NULL OR estimatedMinutes <= :maxMinutes)
          AND (:difficulty IS NULL OR difficulty = :difficulty)
          AND (
            :query IS NULL OR :query = '' OR
            title LIKE '%' || :query || '%' OR
            description LIKE '%' || :query || '%'
          )
        ORDER BY title ASC
        """,
    )
    fun observeFiltered(
        categoryId: String?,
        maxMinutes: Int?,
        difficulty: String?,
        query: String?,
    ): Flow<List<ChallengeEntity>>

    @Query("SELECT * FROM challenges WHERE isActive = 1")
    suspend fun getActive(): List<ChallengeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(challenges: List<ChallengeEntity>)

    @Query("SELECT COUNT(*) FROM challenges")
    suspend fun count(): Int
}
