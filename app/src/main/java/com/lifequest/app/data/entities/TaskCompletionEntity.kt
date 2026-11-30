package com.lifequest.app.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "task_completions")
data class TaskCompletionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val taskId: Long,
    val taskTitle: String,
    val xpEarned: Int,
    val goldEarned: Int,
    val skillIdsCsv: String,
    val completedAtMillis: Long = System.currentTimeMillis(),
    val epochDay: Long
)
