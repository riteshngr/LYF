package com.lifequest.app.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_activities")
data class DailyActivityEntity(
    @PrimaryKey val epochDay: Long,
    val xpEarned: Int = 0,
    val goldEarned: Int = 0,
    val tasksCompleted: Int = 0,
    val habitsCompleted: Int = 0
)
