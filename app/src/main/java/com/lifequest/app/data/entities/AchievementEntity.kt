package com.lifequest.app.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val key: String,
    val title: String,
    val description: String,
    val iconKey: String,
    val xpReward: Int,
    val goldReward: Int,
    val targetProgress: Int,
    val currentProgress: Int = 0,
    val isUnlocked: Boolean = false,
    val unlockedAtMillis: Long? = null
)
