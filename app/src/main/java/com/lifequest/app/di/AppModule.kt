package com.lifequest.app.di

import android.content.Context
import androidx.room.Room
import com.lifequest.app.data.dao.AchievementDao
import com.lifequest.app.data.dao.ActivityDao
import com.lifequest.app.data.dao.HabitDao
import com.lifequest.app.data.dao.RewardDao
import com.lifequest.app.data.dao.SkillDao
import com.lifequest.app.data.dao.TaskDao
import com.lifequest.app.data.dao.UserDao
import com.lifequest.app.data.database.LifeQuestDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): LifeQuestDatabase =
        Room.databaseBuilder(
            context,
            LifeQuestDatabase::class.java,
            "lifequest.db"
        ).fallbackToDestructiveMigration().build()

    @Provides fun provideUserDao(db: LifeQuestDatabase): UserDao = db.userDao()
    @Provides fun provideTaskDao(db: LifeQuestDatabase): TaskDao = db.taskDao()
    @Provides fun provideSkillDao(db: LifeQuestDatabase): SkillDao = db.skillDao()
    @Provides fun provideHabitDao(db: LifeQuestDatabase): HabitDao = db.habitDao()
    @Provides fun provideRewardDao(db: LifeQuestDatabase): RewardDao = db.rewardDao()
    @Provides fun provideAchievementDao(db: LifeQuestDatabase): AchievementDao = db.achievementDao()
    @Provides fun provideActivityDao(db: LifeQuestDatabase): ActivityDao = db.activityDao()
}
