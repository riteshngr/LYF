package com.lifequest.app.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "rewards")
data class RewardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val description: String = "",
    val goldCost: Int,
    val iconKey: String = "gift",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "reward_redemptions")
data class RewardRedemptionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val rewardId: Long,
    val rewardTitle: String,
    val goldSpent: Int,
    val redeemedAtMillis: Long = System.currentTimeMillis()
)
