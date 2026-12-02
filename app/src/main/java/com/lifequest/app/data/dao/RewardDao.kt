package com.lifequest.app.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.lifequest.app.data.entities.RewardEntity
import com.lifequest.app.data.entities.RewardRedemptionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RewardDao {
    @Query("SELECT * FROM rewards ORDER BY goldCost ASC, id ASC")
    fun observeAllRewards(): Flow<List<RewardEntity>>

    @Query("SELECT * FROM rewards")
    suspend fun getAllRewards(): List<RewardEntity>

    @Query("SELECT COUNT(*) FROM rewards")
    suspend fun getRewardCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReward(reward: RewardEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllRewards(rewards: List<RewardEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAllRewards(rewards: List<RewardEntity>)

    @Update
    suspend fun updateReward(reward: RewardEntity)

    @Delete
    suspend fun deleteReward(reward: RewardEntity)

    @Query("DELETE FROM rewards")
    suspend fun deleteAllRewards()

    @Query("SELECT * FROM reward_redemptions ORDER BY redeemedAtMillis DESC")
    fun observeAllRedemptions(): Flow<List<RewardRedemptionEntity>>

    @Query("SELECT * FROM reward_redemptions")
    suspend fun getAllRedemptions(): List<RewardRedemptionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRedemption(redemption: RewardRedemptionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllRedemptions(redemptions: List<RewardRedemptionEntity>)

    @Query("DELETE FROM reward_redemptions")
    suspend fun deleteAllRedemptions()
}
