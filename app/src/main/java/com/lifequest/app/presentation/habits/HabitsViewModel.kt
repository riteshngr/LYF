package com.lifequest.app.presentation.habits

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifequest.app.core.utils.DateUtils
import com.lifequest.app.data.entities.HabitEntity
import com.lifequest.app.data.entities.SkillEntity
import com.lifequest.app.data.repositories.LifeQuestRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HabitUiItem(
    val habit: HabitEntity,
    val isCompletedToday: Boolean,
    val last14DaysCompleted: List<Boolean>,
    val completionRatePercent: Int
)

data class HabitsUiState(
    val habits: List<HabitUiItem> = emptyList(),
    val skills: List<SkillEntity> = emptyList(),
    val overallCompletionRate: Int = 0
)

@HiltViewModel
class HabitsViewModel @Inject constructor(
    private val repository: LifeQuestRepository
) : ViewModel() {

    val uiState: StateFlow<HabitsUiState> = combine(
        repository.habits,
        repository.habitCompletions,
        repository.skills
    ) { habits, completions, skills ->
        val today = DateUtils.todayEpochDay()
        val last14 = DateUtils.lastNDays(14).map { it.toEpochDay() }
        val compByHabit = completions.groupBy { it.habitId }

        val items = habits.map { habit ->
            val daysSet = compByHabit[habit.id]?.map { it.epochDay }?.toSet() ?: emptySet()
            val history14 = last14.map { daysSet.contains(it) }
            val rate = ((history14.count { it }.toFloat() / 14f) * 100).toInt()
            HabitUiItem(
                habit = habit,
                isCompletedToday = daysSet.contains(today),
                last14DaysCompleted = history14,
                completionRatePercent = rate
            )
        }
        val avgRate = if (items.isEmpty()) 0 else items.sumOf { it.completionRatePercent } / items.size

        HabitsUiState(
            habits = items,
            skills = skills,
            overallCompletionRate = avgRate
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HabitsUiState()
    )

    fun toggleHabitToday(habitId: Long) {
        viewModelScope.launch { repository.toggleHabitForToday(habitId) }
    }

    fun saveHabit(habit: HabitEntity) {
        viewModelScope.launch { repository.saveHabit(habit) }
    }

    fun deleteHabit(habit: HabitEntity) {
        viewModelScope.launch { repository.deleteHabit(habit) }
    }
}
