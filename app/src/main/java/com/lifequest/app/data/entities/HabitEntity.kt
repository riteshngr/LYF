package com.lifequest.app.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val description: String = "",
    val frequency: String = "DAILY",
    val customDaysCsv: String = "1,2,3,4,5,6,7",
    val xpReward: Int = 30,
    val goldReward: Int = 15,
    val skillIdsCsv: String = "",
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val lastCompletedEpochDay: Long = 0L,
    val reminderHour: Int? = null,
    val reminderMinute: Int? = null,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "habit_completions", primaryKeys = ["habitId", "epochDay"])
data class HabitCompletionEntity(
    val habitId: Long,
    val epochDay: Long,
    val xpEarned: Int,
    val goldEarned: Int,
    val completedAtMillis: Long = System.currentTimeMillis()
)
