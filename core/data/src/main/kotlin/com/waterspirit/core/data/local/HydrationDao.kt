package com.waterspirit.core.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HydrationDao {

    @Query("SELECT * FROM intake_logs WHERE epochDay = :epochDay ORDER BY timestampMillis DESC")
    fun observeLogsForDay(epochDay: Long): Flow<List<IntakeLogEntity>>

    @Query("SELECT * FROM intake_logs WHERE epochDay = :epochDay ORDER BY timestampMillis DESC")
    suspend fun getLogsForDay(epochDay: Long): List<IntakeLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(entity: IntakeLogEntity): Long

    @Query(
        """
        DELETE FROM intake_logs 
        WHERE id = (
            SELECT id FROM intake_logs 
            WHERE epochDay = :epochDay 
            ORDER BY timestampMillis DESC 
            LIMIT 1
        )
        """
    )
    suspend fun deleteLatestLogForDay(epochDay: Long): Int

    @Query("SELECT * FROM daily_activity_goals WHERE epochDay = :epochDay LIMIT 1")
    fun observeActivityGoalForDay(epochDay: Long): Flow<DailyActivityGoalEntity?>

    @Query("SELECT * FROM daily_activity_goals WHERE epochDay = :epochDay LIMIT 1")
    suspend fun getActivityGoalForDay(epochDay: Long): DailyActivityGoalEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertActivityGoal(entity: DailyActivityGoalEntity)
}

