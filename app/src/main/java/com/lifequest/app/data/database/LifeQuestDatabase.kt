package com.lifequest.app.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.lifequest.app.data.dao.AchievementDao
import com.lifequest.app.data.dao.ActivityDao
import com.lifequest.app.data.dao.HabitDao
import com.lifequest.app.data.dao.RewardDao
import com.lifequest.app.data.dao.SkillDao
import com.lifequest.app.data.dao.TaskDao
import com.lifequest.app.data.dao.UserDao
import com.lifequest.app.data.entities.AchievementEntity
import com.lifequest.app.data.entities.DailyActivityEntity
import com.lifequest.app.data.entities.HabitCompletionEntity
import com.lifequest.app.data.entities.HabitEntity
import com.lifequest.app.data.entities.RewardEntity
import com.lifequest.app.data.entities.RewardRedemptionEntity
import com.lifequest.app.data.entities.SkillEntity
import com.lifequest.app.data.entities.TaskCompletionEntity
import com.lifequest.app.data.entities.TaskEntity
import com.lifequest.app.data.entities.UserEntity

@Database(
    entities = [
        UserEntity::class,
        TaskEntity::class,
        SkillEntity::class,
        HabitEntity::class,
        HabitCompletionEntity::class,
        AchievementEntity::class,
        RewardEntity::class,
        RewardRedemptionEntity::class,
        TaskCompletionEntity::class,
        DailyActivityEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class LifeQuestDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun taskDao(): TaskDao
    abstract fun skillDao(): SkillDao
    abstract fun habitDao(): HabitDao
    abstract fun rewardDao(): RewardDao
    abstract fun achievementDao(): AchievementDao
    abstract fun activityDao(): ActivityDao
}
