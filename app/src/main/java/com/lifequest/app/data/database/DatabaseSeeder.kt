package com.lifequest.app.data.database

import com.lifequest.app.core.utils.DateUtils
import com.lifequest.app.data.dao.AchievementDao
import com.lifequest.app.data.dao.HabitDao
import com.lifequest.app.data.dao.RewardDao
import com.lifequest.app.data.dao.SkillDao
import com.lifequest.app.data.dao.TaskDao
import com.lifequest.app.data.dao.UserDao
import com.lifequest.app.data.entities.AchievementEntity
import com.lifequest.app.data.entities.HabitEntity
import com.lifequest.app.data.entities.RewardEntity
import com.lifequest.app.data.entities.SkillEntity
import com.lifequest.app.data.entities.TaskEntity
import com.lifequest.app.data.entities.UserEntity
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DatabaseSeeder @Inject constructor(
    private val userDao: UserDao,
    private val skillDao: SkillDao,
    private val taskDao: TaskDao,
    private val habitDao: HabitDao,
    private val rewardDao: RewardDao,
    private val achievementDao: AchievementDao
) {
    private val mutex = Mutex()

    suspend fun seedIfNeeded() = mutex.withLock {
        if (userDao.getUser() == null) {
            userDao.insertOrReplace(
                UserEntity(
                    id = 1,
                    username = "Adventurer",
                    avatarIndex = 0,
                    level = 1,
                    currentXp = 0,
                    totalXp = 0L,
                    gold = 50,
                    currentStreak = 0,
                    bestStreak = 0,
                    lastActiveEpochDay = 0L
                )
            )
        }

        if (skillDao.getAllSkills().isEmpty()) {
            val defaultSkills = listOf(
                SkillEntity(
                    name = "Strength",
                    description = "Physical power, workouts, and athletic vitality.",
                    iconKey = "fitness",
                    colorHex = 0xFFEF4444,
                    isCoreAttribute = true
                ),
                SkillEntity(
                    name = "Intelligence",
                    description = "Problem solving, coding, research, and deep focus.",
                    iconKey = "brain",
                    colorHex = 0xFF38BDF8,
                    isCoreAttribute = true
                ),
                SkillEntity(
                    name = "Discipline",
                    description = "Consistency, willpower, and conquering procrastination.",
                    iconKey = "shield",
                    colorHex = 0xFF8B5CF6,
                    isCoreAttribute = true
                ),
                SkillEntity(
                    name = "Creativity",
                    description = "Design, writing, music, and original thinking.",
                    iconKey = "palette",
                    colorHex = 0xFFF472B6,
                    isCoreAttribute = true
                ),
                SkillEntity(
                    name = "Endurance",
                    description = "Stamina, long-haul focus, and resilience under pressure.",
                    iconKey = "bolt",
                    colorHex = 0xFFA3E635,
                    isCoreAttribute = true
                ),
                SkillEntity(
                    name = "Communication",
                    description = "Speaking, writing clearly, networking, and leadership.",
                    iconKey = "chat",
                    colorHex = 0xFFFBBF24,
                    isCoreAttribute = true
                ),
                SkillEntity(
                    name = "Health",
                    description = "Sleep, nutrition, hydration, and mindfulness.",
                    iconKey = "heart",
                    colorHex = 0xFF22C55E,
                    isCoreAttribute = false
                ),
                SkillEntity(
                    name = "Learning",
                    description = "Reading, courses, languages, and skill acquisition.",
                    iconKey = "book",
                    colorHex = 0xFFA78BFA,
                    isCoreAttribute = false
                )
            )
            skillDao.insertAll(defaultSkills)

            val seededSkills = skillDao.getAllSkills()
            val byName = seededSkills.associateBy { it.name }
            val todayMillis = DateUtils.startOfDayMillis()

            taskDao.insert(
                TaskEntity(
                    title = "Plan your top 3 priorities",
                    description = "Define what makes today a win before diving into messages.",
                    difficulty = "EASY",
                    priority = "HIGH",
                    category = "Productivity",
                    dueDateMillis = todayMillis,
                    xpReward = 35,
                    goldReward = 15,
                    skillIdsCsv = listOfNotNull(byName["Discipline"]?.id).joinToString(",")
                )
            )
            taskDao.insert(
                TaskEntity(
                    title = "30-minute deep focus sprint",
                    description = "Complete one uninterrupted work block on your main goal.",
                    difficulty = "MEDIUM",
                    priority = "HIGH",
                    category = "Work",
                    dueDateMillis = todayMillis,
                    xpReward = 60,
                    goldReward = 25,
                    skillIdsCsv = listOfNotNull(byName["Intelligence"]?.id, byName["Endurance"]?.id).joinToString(",")
                )
            )
            taskDao.insert(
                TaskEntity(
                    title = "Workout or 20-min brisk walk",
                    description = "Move your body and boost energy for the rest of the day.",
                    difficulty = "MEDIUM",
                    priority = "MEDIUM",
                    category = "Fitness",
                    dueDateMillis = todayMillis,
                    xpReward = 55,
                    goldReward = 20,
                    skillIdsCsv = listOfNotNull(byName["Strength"]?.id, byName["Health"]?.id).joinToString(",")
                )
            )

            habitDao.insert(
                HabitEntity(
                    title = "Drink 2L of water",
                    description = "Stay hydrated throughout the day.",
                    frequency = "DAILY",
                    xpReward = 25,
                    goldReward = 10,
                    skillIdsCsv = listOfNotNull(byName["Health"]?.id).joinToString(",")
                )
            )
            habitDao.insert(
                HabitEntity(
                    title = "Read 15 pages",
                    description = "Compound knowledge one chapter at a time.",
                    frequency = "DAILY",
                    xpReward = 35,
                    goldReward = 15,
                    skillIdsCsv = listOfNotNull(byName["Learning"]?.id, byName["Intelligence"]?.id).joinToString(",")
                )
            )
        }

        if (achievementDao.getAllAchievements().isEmpty()) {
            achievementDao.insertAll(
                listOf(
                    AchievementEntity(
                        key = "first_quest",
                        title = "First Quest",
                        description = "Complete your very first task.",
                        iconKey = "sword",
                        xpReward = 50,
                        goldReward = 25,
                        targetProgress = 1
                    ),
                    AchievementEntity(
                        key = "first_level_up",
                        title = "First Level Up",
                        description = "Reach Hero Level 2.",
                        iconKey = "star",
                        xpReward = 75,
                        goldReward = 40,
                        targetProgress = 2
                    ),
                    AchievementEntity(
                        key = "streak_3",
                        title = "3-Day Streak",
                        description = "Stay active for 3 consecutive days.",
                        iconKey = "fire",
                        xpReward = 100,
                        goldReward = 50,
                        targetProgress = 3
                    ),
                    AchievementEntity(
                        key = "streak_7",
                        title = "7-Day Warrior",
                        description = "Maintain a 7-day activity streak.",
                        iconKey = "shield",
                        xpReward = 250,
                        goldReward = 120,
                        targetProgress = 7
                    ),
                    AchievementEntity(
                        key = "tasks_100",
                        title = "100 Tasks Completed",
                        description = "Complete 100 quests in total.",
                        iconKey = "trophy",
                        xpReward = 500,
                        goldReward = 300,
                        targetProgress = 100
                    ),
                    AchievementEntity(
                        key = "xp_1000",
                        title = "1000 XP Club",
                        description = "Earn 1,000 total XP across your journey.",
                        iconKey = "bolt",
                        xpReward = 150,
                        goldReward = 100,
                        targetProgress = 1000
                    ),
                    AchievementEntity(
                        key = "skill_master",
                        title = "Skill Master",
                        description = "Level any skill up to Level 5.",
                        iconKey = "crown",
                        xpReward = 200,
                        goldReward = 150,
                        targetProgress = 5
                    )
                )
            )
        }

        if (rewardDao.getRewardCount() == 0) {
            rewardDao.insertAllRewards(
                listOf(
                    RewardEntity(
                        id = 1,
                        title = "Watch One Movie",
                        description = "Guilt-free movie night with snacks.",
                        goldCost = 100,
                        iconKey = "movie"
                    ),
                    RewardEntity(
                        id = 2,
                        title = "Buy Something Special",
                        description = "Treat yourself to a small wish-list item.",
                        goldCost = 250,
                        iconKey = "shopping"
                    ),
                    RewardEntity(
                        id = 3,
                        title = "Take a Day Off",
                        description = "Full recharge day with zero guilt.",
                        goldCost = 500,
                        iconKey = "spa"
                    )
                )
            )
        }
    }
}
