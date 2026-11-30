package com.lifequest.app.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val description: String = "",
    val notes: String = "",
    val difficulty: String = "MEDIUM",
    val priority: String = "MEDIUM",
    val category: String = "General",
    val dueDateMillis: Long? = null,
    val reminderMillis: Long? = null,
    val recurrence: String = "NONE",
    val xpReward: Int = 50,
    val goldReward: Int = 20,
    val isCompleted: Boolean = false,
    val completedAtMillis: Long? = null,
    val subtasksSerialized: String = "",
    val skillIdsCsv: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)
