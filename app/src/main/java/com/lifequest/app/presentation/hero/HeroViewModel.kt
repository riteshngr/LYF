package com.lifequest.app.presentation.hero

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifequest.app.core.utils.DateUtils
import com.lifequest.app.data.entities.DailyActivityEntity
import com.lifequest.app.data.entities.SkillEntity
import com.lifequest.app.data.entities.TaskEntity
import com.lifequest.app.data.entities.UserEntity
import com.lifequest.app.data.remote.AuthState
import com.lifequest.app.data.remote.GoogleAuthManager
import com.lifequest.app.data.repositories.LifeQuestRepository
import com.lifequest.app.domain.usecases.RpgProgressionEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class DayActivityItem(
    val date: LocalDate,
    val label: String,
    val isActive: Boolean,
    val isToday: Boolean
)

data class HeroUiState(
    val isLoading: Boolean = true,
    val user: UserEntity = UserEntity(),
    val rankTitle: String = "E",
    val xpForNextLevel: Int = 100,
    val levelProgress: Float = 0f,
    val attributes: List<SkillEntity> = emptyList(),
    val todayPendingTasks: List<TaskEntity> = emptyList(),
    val todayCompletedTasks: List<TaskEntity> = emptyList(),
    val weeklyActivity: List<DayActivityItem> = emptyList(),
    val authState: AuthState = AuthState.SignedOut
)

@HiltViewModel
class HeroViewModel @Inject constructor(
    private val repository: LifeQuestRepository,
    authManager: GoogleAuthManager
) : ViewModel() {

    val uiState: StateFlow<HeroUiState> = combine(
        repository.user,
        repository.skills,
        repository.tasks,
        repository.dailyActivities,
        authManager.authState
    ) { user, skills, tasks, activities, auth ->
        val safeUser = user ?: UserEntity()
        val xpNeeded = RpgProgressionEngine.xpRequiredForLevel(safeUser.level)
        val progress = (safeUser.currentXp.toFloat() / xpNeeded.toFloat()).coerceIn(0f, 1f)
        val today = DateUtils.today()

        val todayTasks = tasks.filter { task ->
            val due = task.dueDateMillis
            if (due == null) !task.isCompleted
            else {
                val dueDate = DateUtils.epochMillisToLocalDate(due)
                dueDate == today || (!task.isCompleted && dueDate.isBefore(today))
            }
        }

        val activityMap = activities.associateBy { it.epochDay }
        val weekDays = DateUtils.lastNDays(7).map { date ->
            val act = activityMap[date.toEpochDay()]
            DayActivityItem(
                date = date,
                label = DateUtils.formatDayOfWeekShort(date).take(1),
                isActive = act != null && (act.tasksCompleted > 0 || act.habitsCompleted > 0 || act.xpEarned > 0),
                isToday = date == today
            )
        }

        HeroUiState(
            isLoading = user == null,
            user = safeUser,
            rankTitle = RpgProgressionEngine.rankForLevel(safeUser.level),
            xpForNextLevel = xpNeeded,
            levelProgress = progress,
            attributes = skills.filter { it.isCoreAttribute }.take(6),
            todayPendingTasks = todayTasks.filter { !it.isCompleted },
            todayCompletedTasks = todayTasks.filter { it.isCompleted },
            weeklyActivity = weekDays,
            authState = auth
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HeroUiState()
    )

    fun completeTask(taskId: Long) {
        viewModelScope.launch { repository.completeTask(taskId) }
    }

    fun undoTask(taskId: Long) {
        viewModelScope.launch { repository.undoTaskCompletion(taskId) }
    }
}
