package com.lifequest.app.data.remote

import androidx.room.withTransaction
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.lifequest.app.data.dao.AchievementDao
import com.lifequest.app.data.dao.ActivityDao
import com.lifequest.app.data.dao.HabitDao
import com.lifequest.app.data.dao.RewardDao
import com.lifequest.app.data.dao.SkillDao
import com.lifequest.app.data.dao.TaskDao
import com.lifequest.app.data.dao.UserDao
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
import com.lifequest.app.data.repositories.UserPreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

data class CloudSyncState(
    val isSyncing: Boolean = false,
    val lastSyncMillis: Long = 0L,
    val lastError: String? = null
)

@Singleton
class FirestoreSyncManager @Inject constructor(
    private val db: LifeQuestDatabase,
    private val authManager: GoogleAuthManager,
    private val prefsRepo: UserPreferencesRepository,
    private val userDao: UserDao,
    private val taskDao: TaskDao,
    private val skillDao: SkillDao,
    private val habitDao: HabitDao,
    private val rewardDao: RewardDao,
    private val achievementDao: AchievementDao,
    private val activityDao: ActivityDao
) {
    private val mutex = Mutex()
    private val _syncState = MutableStateFlow(CloudSyncState())
    val syncState: StateFlow<CloudSyncState> = _syncState.asStateFlow()

    suspend fun syncAfterSignIn(): Result<Unit> = mutex.withLock {
        val uid = authManager.currentUid()
            ?: return Result.failure(IllegalStateException("Not signed in"))
        _syncState.value = _syncState.value.copy(isSyncing = true, lastError = null)

        return try {
            val firestore = FirebaseFirestore.getInstance()
            val userDoc = firestore.collection("users").document(uid)
            val snapshot = userDoc.get().await()

            val localUser = userDao.getUser()
            val localCompleted = taskDao.getCompletedCount()
            val cloudTotalXp = snapshot.getLong("totalXp") ?: 0L
            val localTotalXp = localUser?.totalXp ?: 0L

            if (snapshot.exists() && (cloudTotalXp > localTotalXp || (localTotalXp == 0L && localCompleted == 0))) {
                pullFromCloudInternal(userDoc)
            } else {
                pushToCloudInternal(firestore, userDoc)
            }

            val now = System.currentTimeMillis()
            prefsRepo.setLastCloudSyncMillis(now)
            _syncState.value = CloudSyncState(isSyncing = false, lastSyncMillis = now, lastError = null)
            Result.success(Unit)
        } catch (e: Exception) {
            val msg = e.localizedMessage ?: "Cloud sync failed."
            _syncState.value = _syncState.value.copy(isSyncing = false, lastError = msg)
            Result.failure(e)
        }
    }

    suspend fun pushLocalToCloud(): Result<Unit> = mutex.withLock {
        val uid = authManager.currentUid()
            ?: return Result.failure(IllegalStateException("Not signed in"))
        _syncState.value = _syncState.value.copy(isSyncing = true, lastError = null)

        return try {
            val firestore = FirebaseFirestore.getInstance()
            val userDoc = firestore.collection("users").document(uid)
            pushToCloudInternal(firestore, userDoc)

            val now = System.currentTimeMillis()
            prefsRepo.setLastCloudSyncMillis(now)
            _syncState.value = CloudSyncState(isSyncing = false, lastSyncMillis = now, lastError = null)
            Result.success(Unit)
        } catch (e: Exception) {
            val msg = e.localizedMessage ?: "Cloud upload failed."
            _syncState.value = _syncState.value.copy(isSyncing = false, lastError = msg)
            Result.failure(e)
        }
    }

    suspend fun pullCloudToLocal(): Result<Unit> = mutex.withLock {
        val uid = authManager.currentUid()
            ?: return Result.failure(IllegalStateException("Not signed in"))
        _syncState.value = _syncState.value.copy(isSyncing = true, lastError = null)

        return try {
            val firestore = FirebaseFirestore.getInstance()
            val userDoc = firestore.collection("users").document(uid)
            pullFromCloudInternal(userDoc)

            val now = System.currentTimeMillis()
            prefsRepo.setLastCloudSyncMillis(now)
            _syncState.value = CloudSyncState(isSyncing = false, lastSyncMillis = now, lastError = null)
            Result.success(Unit)
        } catch (e: Exception) {
            val msg = e.localizedMessage ?: "Cloud download failed."
            _syncState.value = _syncState.value.copy(isSyncing = false, lastError = msg)
            Result.failure(e)
        }
    }

    private suspend fun pushToCloudInternal(firestore: FirebaseFirestore, userDoc: DocumentReference) {
        val user = userDao.getUser() ?: UserEntity()
        val tasks = taskDao.getAllTasks()
        val skills = skillDao.getAllSkills()
        val habits = habitDao.getAllHabits()
        val habitCompletions = habitDao.getAllCompletions()
        val rewards = rewardDao.getAllRewards()
        val redemptions = rewardDao.getAllRedemptions()
        val achievements = achievementDao.getAllAchievements()
        val taskCompletions = activityDao.getAllTaskCompletions()
        val dailyActivities = activityDao.getAllDailyActivities()

        val ops = mutableListOf<BatchOp>()

        ops += BatchOp.Set(
            ref = userDoc,
            data = mapOf(
                "username" to user.username,
                "avatarIndex" to user.avatarIndex,
                "level" to user.level,
                "currentXp" to user.currentXp,
                "totalXp" to user.totalXp,
                "gold" to user.gold,
                "currentStreak" to user.currentStreak,
                "bestStreak" to user.bestStreak,
                "lastActiveEpochDay" to user.lastActiveEpochDay,
                "createdAtMillis" to user.createdAtMillis,
                "updatedAtMillis" to System.currentTimeMillis()
            )
        )

        tasks.forEach { t ->
            val data = mutableMapOf<String, Any?>(
                "id" to t.id,
                "title" to t.title,
                "description" to t.description,
                "notes" to t.notes,
                "difficulty" to t.difficulty,
                "priority" to t.priority,
                "category" to t.category,
                "dueDateMillis" to t.dueDateMillis,
                "reminderMillis" to t.reminderMillis,
                "recurrence" to t.recurrence,
                "xpReward" to t.xpReward,
                "goldReward" to t.goldReward,
                "isCompleted" to t.isCompleted,
                "completedAtMillis" to t.completedAtMillis,
                "subtasksSerialized" to t.subtasksSerialized,
                "skillIdsCsv" to t.skillIdsCsv,
                "createdAtMillis" to t.createdAtMillis
            )
            ops += BatchOp.Set(userDoc.collection("tasks").document(t.id.toString()), data)
        }

        skills.forEach { s ->
            ops += BatchOp.Set(
                userDoc.collection("skills").document(s.id.toString()),
                mapOf(
                    "id" to s.id,
                    "name" to s.name,
                    "description" to s.description,
                    "iconKey" to s.iconKey,
                    "colorHex" to s.colorHex,
                    "level" to s.level,
                    "currentXp" to s.currentXp,
                    "totalXp" to s.totalXp,
                    "isCoreAttribute" to s.isCoreAttribute,
                    "isCustom" to s.isCustom
                )
            )
        }

        habits.forEach { h ->
            ops += BatchOp.Set(
                userDoc.collection("habits").document(h.id.toString()),
                mapOf(
                    "id" to h.id,
                    "title" to h.title,
                    "description" to h.description,
                    "frequency" to h.frequency,
                    "customDaysCsv" to h.customDaysCsv,
                    "xpReward" to h.xpReward,
                    "goldReward" to h.goldReward,
                    "skillIdsCsv" to h.skillIdsCsv,
                    "currentStreak" to h.currentStreak,
                    "bestStreak" to h.bestStreak,
                    "lastCompletedEpochDay" to h.lastCompletedEpochDay,
                    "reminderHour" to h.reminderHour,
                    "reminderMinute" to h.reminderMinute,
                    "createdAtMillis" to h.createdAtMillis
                )
            )
        }

        habitCompletions.forEach { hc ->
            val docId = "${hc.habitId}_${hc.epochDay}"
            ops += BatchOp.Set(
                userDoc.collection("habit_completions").document(docId),
                mapOf(
                    "habitId" to hc.habitId,
                    "epochDay" to hc.epochDay,
                    "xpEarned" to hc.xpEarned,
                    "goldEarned" to hc.goldEarned,
                    "completedAtMillis" to hc.completedAtMillis
                )
            )
        }

        rewards.forEach { r ->
            ops += BatchOp.Set(
                userDoc.collection("rewards").document(r.id.toString()),
                mapOf(
                    "id" to r.id,
                    "title" to r.title,
                    "description" to r.description,
                    "goldCost" to r.goldCost,
                    "iconKey" to r.iconKey,
                    "createdAtMillis" to r.createdAtMillis
                )
            )
        }

        redemptions.forEach { rr ->
            ops += BatchOp.Set(
                userDoc.collection("reward_redemptions").document(rr.id.toString()),
                mapOf(
                    "id" to rr.id,
                    "rewardId" to rr.rewardId,
                    "rewardTitle" to rr.rewardTitle,
                    "goldSpent" to rr.goldSpent,
                    "redeemedAtMillis" to rr.redeemedAtMillis
                )
            )
        }

        achievements.forEach { a ->
            ops += BatchOp.Set(
                userDoc.collection("achievements").document(a.key),
                mapOf(
                    "id" to a.id,
                    "key" to a.key,
                    "title" to a.title,
                    "description" to a.description,
                    "iconKey" to a.iconKey,
                    "xpReward" to a.xpReward,
                    "goldReward" to a.goldReward,
                    "targetProgress" to a.targetProgress,
                    "currentProgress" to a.currentProgress,
                    "isUnlocked" to a.isUnlocked,
                    "unlockedAtMillis" to a.unlockedAtMillis
                )
            )
        }

        taskCompletions.forEach { tc ->
            ops += BatchOp.Set(
                userDoc.collection("task_completions").document(tc.id.toString()),
                mapOf(
                    "id" to tc.id,
                    "taskId" to tc.taskId,
                    "taskTitle" to tc.taskTitle,
                    "xpEarned" to tc.xpEarned,
                    "goldEarned" to tc.goldEarned,
                    "skillIdsCsv" to tc.skillIdsCsv,
                    "completedAtMillis" to tc.completedAtMillis,
                    "epochDay" to tc.epochDay
                )
            )
        }

        dailyActivities.forEach { da ->
            ops += BatchOp.Set(
                userDoc.collection("daily_activities").document(da.epochDay.toString()),
                mapOf(
                    "epochDay" to da.epochDay,
                    "xpEarned" to da.xpEarned,
                    "goldEarned" to da.goldEarned,
                    "tasksCompleted" to da.tasksCompleted,
                    "habitsCompleted" to da.habitsCompleted
                )
            )
        }

        // Remove documents deleted locally
        collectStaleDeletes(userDoc, "tasks", tasks.map { it.id.toString() }.toSet(), ops)
        collectStaleDeletes(userDoc, "skills", skills.map { it.id.toString() }.toSet(), ops)
        collectStaleDeletes(userDoc, "habits", habits.map { it.id.toString() }.toSet(), ops)
        collectStaleDeletes(
            userDoc,
            "habit_completions",
            habitCompletions.map { "${it.habitId}_${it.epochDay}" }.toSet(),
            ops
        )
        collectStaleDeletes(userDoc, "rewards", rewards.map { it.id.toString() }.toSet(), ops)
        collectStaleDeletes(
            userDoc,
            "task_completions",
            taskCompletions.map { it.id.toString() }.toSet(),
            ops
        )

        ops.chunked(400).forEach { chunk ->
            val batch = firestore.batch()
            chunk.forEach { op ->
                when (op) {
                    is BatchOp.Set -> batch.set(op.ref, op.data, SetOptions.merge())
                    is BatchOp.Delete -> batch.delete(op.ref)
                }
            }
            batch.commit().await()
        }
    }

    private suspend fun collectStaleDeletes(
        userDoc: DocumentReference,
        collectionName: String,
        keepIds: Set<String>,
        ops: MutableList<BatchOp>
    ) {
        val remoteDocs = userDoc.collection(collectionName).get().await()
        remoteDocs.documents.forEach { doc ->
            if (!keepIds.contains(doc.id)) {
                ops += BatchOp.Delete(doc.reference)
            }
        }
    }

    private suspend fun pullFromCloudInternal(userDoc: DocumentReference) {
        val userSnap = userDoc.get().await()
        if (!userSnap.exists()) return

        val cloudUser = UserEntity(
            id = 1,
            username = userSnap.getString("username") ?: "Adventurer",
            avatarIndex = (userSnap.getLong("avatarIndex") ?: 0L).toInt(),
            level = (userSnap.getLong("level") ?: 1L).toInt(),
            currentXp = (userSnap.getLong("currentXp") ?: 0L).toInt(),
            totalXp = userSnap.getLong("totalXp") ?: 0L,
            gold = (userSnap.getLong("gold") ?: 50L).toInt(),
            currentStreak = (userSnap.getLong("currentStreak") ?: 0L).toInt(),
            bestStreak = (userSnap.getLong("bestStreak") ?: 0L).toInt(),
            lastActiveEpochDay = userSnap.getLong("lastActiveEpochDay") ?: 0L,
            createdAtMillis = userSnap.getLong("createdAtMillis") ?: System.currentTimeMillis()
        )

        val tasksSnap = userDoc.collection("tasks").get().await()
        val tasks = tasksSnap.documents.mapNotNull { doc ->
            val title = doc.getString("title") ?: return@mapNotNull null
            TaskEntity(
                id = doc.getLong("id") ?: doc.id.toLongOrNull() ?: 0L,
                title = title,
                description = doc.getString("description").orEmpty(),
                notes = doc.getString("notes").orEmpty(),
                difficulty = doc.getString("difficulty") ?: "MEDIUM",
                priority = doc.getString("priority") ?: "MEDIUM",
                category = doc.getString("category") ?: "General",
                dueDateMillis = doc.getLong("dueDateMillis"),
                reminderMillis = doc.getLong("reminderMillis"),
                recurrence = doc.getString("recurrence") ?: "NONE",
                xpReward = (doc.getLong("xpReward") ?: 50L).toInt(),
                goldReward = (doc.getLong("goldReward") ?: 20L).toInt(),
                isCompleted = doc.getBoolean("isCompleted") ?: false,
                completedAtMillis = doc.getLong("completedAtMillis"),
                subtasksSerialized = doc.getString("subtasksSerialized").orEmpty(),
                skillIdsCsv = doc.getString("skillIdsCsv").orEmpty(),
                createdAtMillis = doc.getLong("createdAtMillis") ?: System.currentTimeMillis()
            )
        }

        val skillsSnap = userDoc.collection("skills").get().await()
        val skills = skillsSnap.documents.mapNotNull { doc ->
            val name = doc.getString("name") ?: return@mapNotNull null
            SkillEntity(
                id = doc.getLong("id") ?: doc.id.toLongOrNull() ?: 0L,
                name = name,
                description = doc.getString("description").orEmpty(),
                iconKey = doc.getString("iconKey") ?: "star",
                colorHex = doc.getLong("colorHex") ?: 0xFF8B5CF6,
                level = (doc.getLong("level") ?: 1L).toInt(),
                currentXp = (doc.getLong("currentXp") ?: 0L).toInt(),
                totalXp = doc.getLong("totalXp") ?: 0L,
                isCoreAttribute = doc.getBoolean("isCoreAttribute") ?: false,
                isCustom = doc.getBoolean("isCustom") ?: false
            )
        }

        val habitsSnap = userDoc.collection("habits").get().await()
        val habits = habitsSnap.documents.mapNotNull { doc ->
            val title = doc.getString("title") ?: return@mapNotNull null
            HabitEntity(
                id = doc.getLong("id") ?: doc.id.toLongOrNull() ?: 0L,
                title = title,
                description = doc.getString("description").orEmpty(),
                frequency = doc.getString("frequency") ?: "DAILY",
                customDaysCsv = doc.getString("customDaysCsv") ?: "1,2,3,4,5,6,7",
                xpReward = (doc.getLong("xpReward") ?: 30L).toInt(),
                goldReward = (doc.getLong("goldReward") ?: 15L).toInt(),
                skillIdsCsv = doc.getString("skillIdsCsv").orEmpty(),
                currentStreak = (doc.getLong("currentStreak") ?: 0L).toInt(),
                bestStreak = (doc.getLong("bestStreak") ?: 0L).toInt(),
                lastCompletedEpochDay = doc.getLong("lastCompletedEpochDay") ?: 0L,
                reminderHour = doc.getLong("reminderHour")?.toInt(),
                reminderMinute = doc.getLong("reminderMinute")?.toInt(),
                createdAtMillis = doc.getLong("createdAtMillis") ?: System.currentTimeMillis()
            )
        }

        val habitCompSnap = userDoc.collection("habit_completions").get().await()
        val habitCompletions = habitCompSnap.documents.mapNotNull { doc ->
            val habitId = doc.getLong("habitId") ?: return@mapNotNull null
            val epochDay = doc.getLong("epochDay") ?: return@mapNotNull null
            HabitCompletionEntity(
                habitId = habitId,
                epochDay = epochDay,
                xpEarned = (doc.getLong("xpEarned") ?: 0L).toInt(),
                goldEarned = (doc.getLong("goldEarned") ?: 0L).toInt(),
                completedAtMillis = doc.getLong("completedAtMillis") ?: System.currentTimeMillis()
            )
        }

        val rewardsSnap = userDoc.collection("rewards").get().await()
        val rewards = rewardsSnap.documents.mapNotNull { doc ->
            val title = doc.getString("title") ?: return@mapNotNull null
            RewardEntity(
                id = doc.getLong("id") ?: doc.id.toLongOrNull() ?: 0L,
                title = title,
                description = doc.getString("description").orEmpty(),
                goldCost = (doc.getLong("goldCost") ?: 100L).toInt(),
                iconKey = doc.getString("iconKey") ?: "gift",
                createdAtMillis = doc.getLong("createdAtMillis") ?: System.currentTimeMillis()
            )
        }

        val redemptionsSnap = userDoc.collection("reward_redemptions").get().await()
        val redemptions = redemptionsSnap.documents.mapNotNull { doc ->
            val title = doc.getString("rewardTitle") ?: return@mapNotNull null
            RewardRedemptionEntity(
                id = doc.getLong("id") ?: doc.id.toLongOrNull() ?: 0L,
                rewardId = doc.getLong("rewardId") ?: 0L,
                rewardTitle = title,
                goldSpent = (doc.getLong("goldSpent") ?: 0L).toInt(),
                redeemedAtMillis = doc.getLong("redeemedAtMillis") ?: System.currentTimeMillis()
            )
        }

        val achSnap = userDoc.collection("achievements").get().await()
        val achievements = achSnap.documents.mapNotNull { doc ->
            val key = doc.getString("key") ?: doc.id
            val title = doc.getString("title") ?: return@mapNotNull null
            AchievementEntity(
                id = doc.getLong("id") ?: 0L,
                key = key,
                title = title,
                description = doc.getString("description").orEmpty(),
                iconKey = doc.getString("iconKey") ?: "trophy",
                xpReward = (doc.getLong("xpReward") ?: 50L).toInt(),
                goldReward = (doc.getLong("goldReward") ?: 25L).toInt(),
                targetProgress = (doc.getLong("targetProgress") ?: 1L).toInt(),
                currentProgress = (doc.getLong("currentProgress") ?: 0L).toInt(),
                isUnlocked = doc.getBoolean("isUnlocked") ?: false,
                unlockedAtMillis = doc.getLong("unlockedAtMillis")
            )
        }

        val tcSnap = userDoc.collection("task_completions").get().await()
        val taskCompletions = tcSnap.documents.mapNotNull { doc ->
            val title = doc.getString("taskTitle") ?: return@mapNotNull null
            TaskCompletionEntity(
                id = doc.getLong("id") ?: doc.id.toLongOrNull() ?: 0L,
                taskId = doc.getLong("taskId") ?: 0L,
                taskTitle = title,
                xpEarned = (doc.getLong("xpEarned") ?: 0L).toInt(),
                goldEarned = (doc.getLong("goldEarned") ?: 0L).toInt(),
                skillIdsCsv = doc.getString("skillIdsCsv").orEmpty(),
                completedAtMillis = doc.getLong("completedAtMillis") ?: System.currentTimeMillis(),
                epochDay = doc.getLong("epochDay") ?: 0L
            )
        }

        val daSnap = userDoc.collection("daily_activities").get().await()
        val dailyActivities = daSnap.documents.mapNotNull { doc ->
            val day = doc.getLong("epochDay") ?: doc.id.toLongOrNull() ?: return@mapNotNull null
            DailyActivityEntity(
                epochDay = day,
                xpEarned = (doc.getLong("xpEarned") ?: 0L).toInt(),
                goldEarned = (doc.getLong("goldEarned") ?: 0L).toInt(),
                tasksCompleted = (doc.getLong("tasksCompleted") ?: 0L).toInt(),
                habitsCompleted = (doc.getLong("habitsCompleted") ?: 0L).toInt()
            )
        }

        db.withTransaction {
            userDao.insertOrReplace(cloudUser)
            if (tasks.isNotEmpty() || tasksSnap.isEmpty) {
                taskDao.deleteAll()
                if (tasks.isNotEmpty()) taskDao.insertAll(tasks)
            }
            if (skills.isNotEmpty()) {
                skillDao.deleteAll()
                skillDao.upsertAll(skills)
            }
            if (habits.isNotEmpty() || habitsSnap.isEmpty) {
                habitDao.deleteAllHabits()
                if (habits.isNotEmpty()) habitDao.insertAllHabits(habits)
            }
            habitDao.deleteAllCompletions()
            if (habitCompletions.isNotEmpty()) habitDao.insertAllCompletions(habitCompletions)

            if (rewards.isNotEmpty() || rewardsSnap.isEmpty) {
                rewardDao.deleteAllRewards()
                if (rewards.isNotEmpty()) rewardDao.upsertAllRewards(rewards)
            }
            rewardDao.deleteAllRedemptions()
            if (redemptions.isNotEmpty()) rewardDao.insertAllRedemptions(redemptions)

            if (achievements.isNotEmpty()) {
                achievementDao.upsertAll(achievements)
            }

            activityDao.deleteAllTaskCompletions()
            if (taskCompletions.isNotEmpty()) activityDao.insertAllTaskCompletions(taskCompletions)

            activityDao.deleteAllDailyActivities()
            if (dailyActivities.isNotEmpty()) activityDao.upsertAllDailyActivities(dailyActivities)
        }
    }

    private sealed interface BatchOp {
        data class Set(val ref: DocumentReference, val data: Map<String, Any?>) : BatchOp
        data class Delete(val ref: DocumentReference) : BatchOp
    }
}
