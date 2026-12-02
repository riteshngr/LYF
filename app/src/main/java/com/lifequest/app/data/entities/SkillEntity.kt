package com.lifequest.app.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "skills")
data class SkillEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val description: String,
    val iconKey: String = "star",
    val colorHex: Long = 0xFF2563EB,
    val level: Int = 1,
    val currentXp: Int = 0,
    val totalXp: Long = 0L,
    val isCoreAttribute: Boolean = false,
    val isCustom: Boolean = false
)
