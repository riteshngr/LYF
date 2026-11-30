package com.lifequest.app.presentation.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifequest.app.core.utils.DateUtils
import com.lifequest.app.data.entities.SkillEntity
import com.lifequest.app.data.repositories.LifeQuestRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

enum class StatsPeriod(val label: String, val days: Int) {
    DAILY("7 Days", 7),
    WEEKLY("4 Weeks", 28),
    MONTHLY("30 Days", 30)
}

data class ChartPoint(
    val label: String,
    val xp: Int,
    val gold: Int,
    val tasks: Int
)

data class StatisticsUiState(
    val period: StatsPeriod = StatsPeriod.DAILY,
    val chartPoints: List<ChartPoint> = emptyList(),
    val totalXpInPeriod: Int = 0,
    val totalGoldInPeriod: Int = 0,
    val totalTasksCompleted: Int = 0,
    val habitCompletionRate: Int = 0,
    val skills: List<SkillEntity> = emptyList(),
    val isUsingSampleTrend: Boolean = false
)

@HiltViewModel
class StatisticsViewModel @Inject constructor(
    repository: LifeQuestRepository
) : ViewModel() {

    private val periodFlow = MutableStateFlow(StatsPeriod.DAILY)

    val uiState: StateFlow<StatisticsUiState> = combine(
        periodFlow,
        repository.dailyActivities,
        repository.tasks,
        repository.habits,
        repository.habitCompletions,
        repository.skills
    ) { values ->
        val period = values[0] as StatsPeriod
        @Suppress("UNCHECKED_CAST")
        val activities = values[1] as List<com.lifequest.app.data.entities.DailyActivityEntity>
        @Suppress("UNCHECKED_CAST")
        val tasks = values[2] as List<com.lifequest.app.data.entities.TaskEntity>
        @Suppress("UNCHECKED_CAST")
        val habits = values[3] as List<com.lifequest.app.data.entities.HabitEntity>
        @Suppress("UNCHECKED_CAST")
        val habitComps = values[4] as List<com.lifequest.app.data.entities.HabitCompletionEntity>
        @Suppress("UNCHECKED_CAST")
        val skills = values[5] as List<SkillEntity>

        val actMap = activities.associateBy { it.epochDay }
        val days = DateUtils.lastNDays(period.days)
        val hasRealData = activities.any { it.xpEarned > 0 || it.tasksCompleted > 0 || it.habitsCompleted > 0 }

        val points = when (period) {
            StatsPeriod.DAILY -> days.map { d ->
                val a = actMap[d.toEpochDay()]
                ChartPoint(
                    label = DateUtils.formatDayOfWeekShort(d),
                    xp = a?.xpEarned ?: 0,
                    gold = a?.goldEarned ?: 0,
                    tasks = a?.tasksCompleted ?: 0
                )
            }
            StatsPeriod.WEEKLY -> days.chunked(7).mapIndexed { idx, chunk ->
                val xp = chunk.sumOf { actMap[it.toEpochDay()]?.xpEarned ?: 0 }
                val gold = chunk.sumOf { actMap[it.toEpochDay()]?.goldEarned ?: 0 }
                val t = chunk.sumOf { actMap[it.toEpochDay()]?.tasksCompleted ?: 0 }
                ChartPoint(label = "W${idx + 1}", xp = xp, gold = gold, tasks = t)
            }
            StatsPeriod.MONTHLY -> days.chunked(5).mapIndexed { idx, chunk ->
                val xp = chunk.sumOf { actMap[it.toEpochDay()]?.xpEarned ?: 0 }
                val gold = chunk.sumOf { actMap[it.toEpochDay()]?.goldEarned ?: 0 }
                val t = chunk.sumOf { actMap[it.toEpochDay()]?.tasksCompleted ?: 0 }
                ChartPoint(label = "D${idx * 5 + 1}", xp = xp, gold = gold, tasks = t)
            }
        }

        val last7Days = DateUtils.lastNDays(7).map { it.toEpochDay() }.toSet()
        val possibleHabits = (habits.size * 7).coerceAtLeast(1)
        val completedLast7 = habitComps.count { last7Days.contains(it.epochDay) }
        val habitRate = ((completedLast7.toFloat() / possibleHabits.toFloat()) * 100).toInt().coerceIn(0, 100)

        StatisticsUiState(
            period = period,
            chartPoints = points,
            totalXpInPeriod = points.sumOf { it.xp },
            totalGoldInPeriod = points.sumOf { it.gold },
            totalTasksCompleted = tasks.count { it.isCompleted },
            habitCompletionRate = if (habits.isEmpty()) 0 else habitRate,
            skills = skills.sortedByDescending { it.totalXp },
            isUsingSampleTrend = !hasRealData
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StatisticsUiState()
    )

    fun setPeriod(period: StatsPeriod) {
        periodFlow.value = period
    }
}
