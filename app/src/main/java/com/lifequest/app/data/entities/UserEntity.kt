package com.lifequest.app.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: Int = 1,
    val username: String = "Adventurer",
    val avatarIndex: Int = 0,
    val level: Int = 1,
    val currentXp: Int = 0,
    val totalXp: Long = 0L,
    val gold: Int = 50,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val lastActiveEpochDay: Long = 0L,
    val createdAtMillis: Long = System.currentTimeMillis()
)
