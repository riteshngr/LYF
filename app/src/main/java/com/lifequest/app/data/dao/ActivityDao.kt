package com.lifequest.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.lifequest.app.data.entities.DailyActivityEntity
import com.lifequest.app.data.entities.TaskCompletionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ActivityDao {
    @Query("SELECT * FROM task_completions ORDER BY completedAtMillis DESC")
    fun observeTaskCompletions(): Flow<List<TaskCompletionEntity>>

    @Query("SELECT * FROM task_completions WHERE taskId = :taskId ORDER BY completedAtMillis DESC LIMIT 1")
    suspend fun getLatestCompletionForTask(taskId: Long): TaskCompletionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTaskCompletion(completion: TaskCompletionEntity): Long

    @Query("DELETE FROM task_completions WHERE id = :id")
    suspend fun deleteTaskCompletionById(id: Long)

    @Query("SELECT * FROM daily_activities ORDER BY epochDay ASC")
    fun observeDailyActivities(): Flow<List<DailyActivityEntity>>

    @Query("SELECT * FROM daily_activities WHERE epochDay = :epochDay LIMIT 1")
    suspend fun getDailyActivity(epochDay: Long): DailyActivityEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyActivity(activity: DailyActivityEntity)
}
