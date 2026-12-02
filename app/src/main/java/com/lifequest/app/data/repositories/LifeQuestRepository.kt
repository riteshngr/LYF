package com.lifequest.app.data.repositories

import android.content.Context
import androidx.room.withTransaction
import com.lifequest.app.core.utils.DateUtils
import com.lifequest.app.core.utils.SubtaskSerializer
import com.lifequest.app.data.dao.AchievementDao
import com.lifequest.app.data.dao.ActivityDao
import com.lifequest.app.data.dao.HabitDao
import com.lifequest.app.data.dao.RewardDao
import com.lifequest.app.data.dao.SkillDao
import com.lifequest.app.data.dao.TaskDao
import com.lifequest.app.data.dao.UserDao
import com.lifequest.app.data.database.DatabaseSeeder
import com.lifequest.app.data.database.LifeQuestDatabase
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
import com.lifequest.app.data.remote.GoogleAuthManager
import com.lifequest.app.domain.models.RecurrenceType
import com.lifequest.app.domain.usecases.RpgProgressionEngine
import com.lifequest.app.notifications.CloudSyncWorker
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.max

sealed interface RpgEvent {
    data class LevelUp(val newLevel: Int, val rankTitle: String) : RpgEvent
    data class AchievementUnlocked(val title: String, val xpReward: Int, val goldReward: Int) : RpgEvent
    data class Message(val text: String) : RpgEvent
}

@Singleton
class LifeQuestRepository @Inject constructor(
    @ApplicationContext private val appContext: Context,
    private val authManager: GoogleAuthManager,
    private val db: LifeQuestDatabase,
    private val seeder: DatabaseSeeder,
    private val userDao: UserDao,
    private val taskDao: TaskDao,
    private val skillDao: SkillDao,
    private val habitDao: HabitDao,
    private val rewardDao: RewardDao,
    private val achievementDao: AchievementDao,
    private val activityDao: ActivityDao
) {
    private val _events = MutableSharedFlow<RpgEvent>(extraBufferCapacity = 16)
    val events: SharedFlow<RpgEvent> = _events.asSharedFlow()

    val user: Flow<UserEntity?> = userDao.observeUser()
    val tasks: Flow<List<TaskEntity>> = taskDao.observeAllTasks()
    val skills: Flow<List<SkillEntity>> = skillDao.observeAllSkills()
    val habits: Flow<List<HabitEntity>> = habitDao.observeAllHabits()
    val habitCompletions: Flow<List<HabitCompletionEntity>> = habitDao.observeAllCompletions()
    val rewards: Flow<List<RewardEntity>> = rewardDao.observeAllRewards()
    val redemptions: Flow<List<RewardRedemptionEntity>> = rewardDao.observeAllRedemptions()
    val achievements: Flow<List<AchievementEntity>> = achievementDao.observeAllAchievements()
    val taskCompletions: Flow<List<TaskCompletionEntity>> = activityDao.observeTaskCompletions()
    val dailyActivities: Flow<List<DailyActivityEntity>> = activityDao.observeDailyActivities()

    suspend fun ensureSeeded() {
        seeder.seedIfNeeded()
    }

    private fun scheduleCloudSync() {
        if (authManager.currentUid() != null) {
            CloudSyncWorker.enqueue(appContext)
        }
    }

    suspend fun updateProfile(username: String, avatarIndex: Int) {
        val current = userDao.getUser() ?: return
        val trimmed = username.trim().ifEmpty { "Adventurer" }
        userDao.update(current.copy(username = trimmed, avatarIndex = avatarIndex))
        scheduleCloudSync()
    }

    suspend fun saveTask(task: TaskEntity): Long {
        val id = if (task.id == 0L) {
            taskDao.insert(task)
        } else {
            taskDao.update(task)
            task.id
        }
        scheduleCloudSync()
        return id
    }

    suspend fun deleteTask(task: TaskEntity) {
        taskDao.delete(task)
        scheduleCloudSync()
    }

    suspend fun toggleSubtask(task: TaskEntity, subtaskId: String) {
        val list = SubtaskSerializer.deserialize(task.subtasksSerialized)
        val updated = list.map {
            if (it.id == subtaskId) it.copy(isDone = !it.isDone) else it
        }
        taskDao.update(task.copy(subtasksSerialized = SubtaskSerializer.serialize(updated)))
        scheduleCloudSync()
    }

    suspend fun completeTask(taskId: Long) {
        db.withTransaction {
            val task = taskDao.getTaskById(taskId) ?: return@withTransaction
            if (task.isCompleted) return@withTransaction

            val now = System.currentTimeMillis()
            val today = DateUtils.todayEpochDay()

            taskDao.update(task.copy(isCompleted = true, completedAtMillis = now))

            val recurrence = runCatching { RecurrenceType.valueOf(task.recurrence) }
                .getOrDefault(RecurrenceType.NONE)
            if (recurrence != RecurrenceType.NONE) {
                val baseDate = task.dueDateMillis?.let { DateUtils.epochMillisToLocalDate(it) }
                    ?: DateUtils.today()
                val nextDate = when (recurrence) {
                    RecurrenceType.DAILY -> baseDate.plusDays(1)
                    RecurrenceType.WEEKLY -> baseDate.plusWeeks(1)
                    RecurrenceType.MONTHLY -> baseDate.plusMonths(1)
                    RecurrenceType.NONE -> baseDate
                }
                taskDao.insert(
                    task.copy(
                        id = 0L,
                        isCompleted = false,
                        completedAtMillis = null,
                        dueDateMillis = DateUtils.localDateToEpochMillis(nextDate),
                        createdAtMillis = now
                    )
                )
            }

            activityDao.insertTaskCompletion(
                TaskCompletionEntity(
                    taskId = task.id,
                    taskTitle = task.title,
                    xpEarned = task.xpReward,
                    goldEarned = task.goldReward,
                    skillIdsCsv = task.skillIdsCsv,
                    completedAtMillis = now,
                    epochDay = today
                )
            )

            val currentDaily = activityDao.getDailyActivity(today) ?: DailyActivityEntity(epochDay = today)
            activityDao.upsertDailyActivity(
                currentDaily.copy(
                    xpEarned = currentDaily.xpEarned + task.xpReward,
                    goldEarned = currentDaily.goldEarned + task.goldReward,
                    tasksCompleted = currentDaily.tasksCompleted + 1
                )
            )

            awardUserRewards(xpDelta = task.xpReward, goldDelta = task.goldReward, today = today)

            val skillIds = SubtaskSerializer.parseCsvIds(task.skillIdsCsv)
            if (skillIds.isNotEmpty()) {
                val perSkillXp = max(15, task.xpReward / skillIds.size)
                val skills = skillDao.getSkillsByIds(skillIds)
                skills.forEach { skill ->
                    val res = RpgProgressionEngine.applySkillXp(skill.level, skill.currentXp, perSkillXp)
                    skillDao.update(
                        skill.copy(
                            level = res.newLevel,
                            currentXp = res.newCurrentXp,
                            totalXp = skill.totalXp + perSkillXp
                        )
                    )
                }
            }

            evaluateAchievements()
        }
        scheduleCloudSync()
    }

    suspend fun undoTaskCompletion(taskId: Long) {
        db.withTransaction {
            val task = taskDao.getTaskById(taskId) ?: return@withTransaction
            if (!task.isCompleted) return@withTransaction

            val completion = activityDao.getLatestCompletionForTask(taskId)
            taskDao.update(task.copy(isCompleted = false, completedAtMillis = null))

            if (completion != null) {
                activityDao.deleteTaskCompletionById(completion.id)

                val user = userDao.getUser()
                if (user != null) {
                    val reversed = RpgProgressionEngine.reverseHeroXp(
                        user.level,
                        user.currentXp,
                        completion.xpEarned
                    )
                    userDao.update(
                        user.copy(
                            level = reversed.newLevel,
                            currentXp = reversed.newCurrentXp,
                            totalXp = max(0L, user.totalXp - completion.xpEarned),
                            gold = max(0, user.gold - completion.goldEarned)
                        )
                    )
                }

                val daily = activityDao.getDailyActivity(completion.epochDay)
                if (daily != null) {
                    activityDao.upsertDailyActivity(
                        daily.copy(
                            xpEarned = max(0, daily.xpEarned - completion.xpEarned),
                            goldEarned = max(0, daily.goldEarned - completion.goldEarned),
                            tasksCompleted = max(0, daily.tasksCompleted - 1)
                        )
                    )
                }

                val skillIds = SubtaskSerializer.parseCsvIds(completion.skillIdsCsv)
                if (skillIds.isNotEmpty()) {
                    val perSkillXp = max(15, completion.xpEarned / skillIds.size)
                    val skills = skillDao.getSkillsByIds(skillIds)
                    skills.forEach { skill ->
                        val res = RpgProgressionEngine.reverseSkillXp(
                            skill.level,
                            skill.currentXp,
                            perSkillXp
                        )
                        skillDao.update(
                            skill.copy(
                                level = res.newLevel,
                                currentXp = res.newCurrentXp,
                                totalXp = max(0L, skill.totalXp - perSkillXp)
                            )
                        )
                    }
                }
            }
        }
        scheduleCloudSync()
    }

    suspend fun saveSkill(skill: SkillEntity): Long {
        val id = if (skill.id == 0L) skillDao.insert(skill) else {
            skillDao.update(skill)
            skill.id
        }
        scheduleCloudSync()
        return id
    }

    suspend fun deleteSkill(skill: SkillEntity) {
        if (!skill.isCoreAttribute) {
            skillDao.delete(skill)
            scheduleCloudSync()
        }
    }

    suspend fun saveHabit(habit: HabitEntity): Long {
        val id = if (habit.id == 0L) habitDao.insert(habit) else {
            habitDao.update(habit)
            habit.id
        }
        scheduleCloudSync()
        return id
    }

    suspend fun deleteHabit(habit: HabitEntity) {
        habitDao.delete(habit)
        scheduleCloudSync()
    }

    suspend fun toggleHabitForToday(habitId: Long) {
        val today = DateUtils.todayEpochDay()
        db.withTransaction {
            val habit = habitDao.getHabitById(habitId) ?: return@withTransaction
            val existing = habitDao.getCompletion(habitId, today)

            if (existing == null) {
                habitDao.insertCompletion(
                    HabitCompletionEntity(
                        habitId = habitId,
                        epochDay = today,
                        xpEarned = habit.xpReward,
                        goldEarned = habit.goldReward
                    )
                )
                val newStreak = if (habit.lastCompletedEpochDay == today - 1L) {
                    habit.currentStreak + 1
                } else {
                    max(1, if (habit.lastCompletedEpochDay == today) habit.currentStreak else 1)
                }
                habitDao.update(
                    habit.copy(
                        currentStreak = newStreak,
                        bestStreak = max(habit.bestStreak, newStreak),
                        lastCompletedEpochDay = today
                    )
                )

                val daily = activityDao.getDailyActivity(today) ?: DailyActivityEntity(epochDay = today)
                activityDao.upsertDailyActivity(
                    daily.copy(
                        xpEarned = daily.xpEarned + habit.xpReward,
                        goldEarned = daily.goldEarned + habit.goldReward,
                        habitsCompleted = daily.habitsCompleted + 1
                    )
                )

                awardUserRewards(habit.xpReward, habit.goldReward, today)

                val skillIds = SubtaskSerializer.parseCsvIds(habit.skillIdsCsv)
                if (skillIds.isNotEmpty()) {
                    val perSkillXp = max(10, habit.xpReward / skillIds.size)
                    skillDao.getSkillsByIds(skillIds).forEach { skill ->
                        val res = RpgProgressionEngine.applySkillXp(skill.level, skill.currentXp, perSkillXp)
                        skillDao.update(
                            skill.copy(
                                level = res.newLevel,
                                currentXp = res.newCurrentXp,
                                totalXp = skill.totalXp + perSkillXp
                            )
                        )
                    }
                }
                evaluateAchievements()
            } else {
                habitDao.deleteCompletion(habitId, today)
                val revertedStreak = max(0, habit.currentStreak - 1)
                habitDao.update(
                    habit.copy(
                        currentStreak = revertedStreak,
                        lastCompletedEpochDay = if (revertedStreak > 0) today - 1L else 0L
                    )
                )
                val user = userDao.getUser()
                if (user != null) {
                    val reversed = RpgProgressionEngine.reverseHeroXp(user.level, user.currentXp, existing.xpEarned)
                    userDao.update(
                        user.copy(
                            level = reversed.newLevel,
                            currentXp = reversed.newCurrentXp,
                            totalXp = max(0L, user.totalXp - existing.xpEarned),
                            gold = max(0, user.gold - existing.goldEarned)
                        )
                    )
                }
                val daily = activityDao.getDailyActivity(today)
                if (daily != null) {
                    activityDao.upsertDailyActivity(
                        daily.copy(
                            xpEarned = max(0, daily.xpEarned - existing.xpEarned),
                            goldEarned = max(0, daily.goldEarned - existing.goldEarned),
                            habitsCompleted = max(0, daily.habitsCompleted - 1)
                        )
                    )
                }

                val skillIds = SubtaskSerializer.parseCsvIds(habit.skillIdsCsv)
                if (skillIds.isNotEmpty()) {
                    val perSkillXp = max(10, existing.xpEarned / skillIds.size)
                    skillDao.getSkillsByIds(skillIds).forEach { skill ->
                        val res = RpgProgressionEngine.reverseSkillXp(skill.level, skill.currentXp, perSkillXp)
                        skillDao.update(
                            skill.copy(
                                level = res.newLevel,
                                currentXp = res.newCurrentXp,
                                totalXp = max(0L, skill.totalXp - perSkillXp)
                            )
                        )
                    }
                }
            }
        }
        scheduleCloudSync()
    }

    suspend fun saveReward(reward: RewardEntity): Long {
        val id = if (reward.id == 0L) rewardDao.insertReward(reward) else {
            rewardDao.updateReward(reward)
            reward.id
        }
        scheduleCloudSync()
        return id
    }

    suspend fun deleteReward(reward: RewardEntity) {
        rewardDao.deleteReward(reward)
        scheduleCloudSync()
    }

    suspend fun redeemReward(reward: RewardEntity): Boolean {
        var success = false
        db.withTransaction {
            val user = userDao.getUser() ?: return@withTransaction
            if (user.gold < reward.goldCost) return@withTransaction
            userDao.update(user.copy(gold = user.gold - reward.goldCost))
            rewardDao.insertRedemption(
                RewardRedemptionEntity(
                    rewardId = reward.id,
                    rewardTitle = reward.title,
                    goldSpent = reward.goldCost
                )
            )
            success = true
        }
        if (success) {
            _events.tryEmit(RpgEvent.Message("Redeemed \"${reward.title}\" for ${reward.goldCost} Gold!"))
            scheduleCloudSync()
        } else {
            _events.tryEmit(RpgEvent.Message("Not enough Gold to redeem \"${reward.title}\"."))
        }
        return success
    }

    private suspend fun awardUserRewards(xpDelta: Int, goldDelta: Int, today: Long) {
        val user = userDao.getUser() ?: return
        val xpRes = RpgProgressionEngine.applyHeroXp(user.level, user.currentXp, xpDelta)

        val newStreak = when {
            user.lastActiveEpochDay == today -> max(1, user.currentStreak)
            user.lastActiveEpochDay == today - 1L -> user.currentStreak + 1
            else -> 1
        }
        val bestStreak = max(user.bestStreak, newStreak)

        userDao.update(
            user.copy(
                level = xpRes.newLevel,
                currentXp = xpRes.newCurrentXp,
                totalXp = user.totalXp + xpDelta,
                gold = user.gold + goldDelta,
                currentStreak = newStreak,
                bestStreak = bestStreak,
                lastActiveEpochDay = today
            )
        )

        if (xpRes.leveledUp) {
            _events.tryEmit(
                RpgEvent.LevelUp(
                    newLevel = xpRes.newLevel,
                    rankTitle = RpgProgressionEngine.rankForLevel(xpRes.newLevel)
                )
            )
        }
    }

    private suspend fun evaluateAchievements() {
        val user = userDao.getUser() ?: return
        val completedTasks = taskDao.getCompletedCount()
        val maxSkillLevel = skillDao.getAllSkills().maxOfOrNull { it.level } ?: 1
        val achievements = achievementDao.getAllAchievements()

        achievements.forEach { ach ->
            val progress = when (ach.key) {
                "first_quest" -> completedTasks
                "first_level_up" -> user.level
                "streak_3" -> user.bestStreak
                "streak_7" -> user.bestStreak
                "tasks_100" -> completedTasks
                "xp_1000" -> user.totalXp.toInt()
                "skill_master" -> maxSkillLevel
                else -> ach.currentProgress
            }
            val nowUnlocked = !ach.isUnlocked && progress >= ach.targetProgress
            if (progress != ach.currentProgress || nowUnlocked) {
                achievementDao.update(
                    ach.copy(
                        currentProgress = progress.coerceAtMost(ach.targetProgress),
                        isUnlocked = ach.isUnlocked || nowUnlocked,
                        unlockedAtMillis = if (nowUnlocked) System.currentTimeMillis() else ach.unlockedAtMillis
                    )
                )
            }
            if (nowUnlocked) {
                _events.tryEmit(
                    RpgEvent.AchievementUnlocked(
                        title = ach.title,
                        xpReward = ach.xpReward,
                        goldReward = ach.goldReward
                    )
                )
                val latestUser = userDao.getUser()
                if (latestUser != null) {
                    val bonusRes = RpgProgressionEngine.applyHeroXp(
                        latestUser.level,
                        latestUser.currentXp,
                        ach.xpReward
                    )
                    userDao.update(
                        latestUser.copy(
                            level = bonusRes.newLevel,
                            currentXp = bonusRes.newCurrentXp,
                            totalXp = latestUser.totalXp + ach.xpReward,
                            gold = latestUser.gold + ach.goldReward
                        )
                    )
                }
            }
        }
    }
}
