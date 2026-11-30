package com.lifequest.app.presentation.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifequest.app.core.utils.DateUtils
import com.lifequest.app.data.entities.HabitEntity
import com.lifequest.app.data.entities.TaskEntity
import com.lifequest.app.data.repositories.LifeQuestRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

enum class CalendarViewMode(val label: String) {
    DAILY("Daily"),
    WEEKLY("Weekly"),
    MONTHLY("Monthly")
}

data class CalendarUiState(
    val selectedDate: LocalDate = DateUtils.today(),
    val viewMode: CalendarViewMode = CalendarViewMode.WEEKLY,
    val tasksForSelectedDate: List<TaskEntity> = emptyList(),
    val overdueTasks: List<TaskEntity> = emptyList(),
    val upcomingTasks: List<TaskEntity> = emptyList(),
    val habitsForSelectedDate: List<HabitEntity> = emptyList(),
    val completedHabitIdsOnDate: Set<Long> = emptySet(),
    val datesWithTasks: Set<LocalDate> = emptySet()
)

@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val repository: LifeQuestRepository
) : ViewModel() {

    private val selectedDateFlow = MutableStateFlow(DateUtils.today())
    private val viewModeFlow = MutableStateFlow(CalendarViewMode.WEEKLY)

    val uiState: StateFlow<CalendarUiState> = combine(
        selectedDateFlow,
        viewModeFlow,
        repository.tasks,
        repository.habits,
        repository.habitCompletions
    ) { selectedDate, mode, tasks, habits, completions ->
        val today = DateUtils.today()
        val selectedEpoch = selectedDate.toEpochDay()

        val tasksOnDate = tasks.filter { task ->
            task.dueDateMillis?.let { DateUtils.epochMillisToLocalDate(it) == selectedDate } ?: false
        }
        val overdue = tasks.filter { !it.isCompleted && DateUtils.isOverdue(it.dueDateMillis) }
        val upcoming = tasks.filter { task ->
            !task.isCompleted && task.dueDateMillis?.let {
                DateUtils.epochMillisToLocalDate(it).isAfter(today)
            } ?: false
        }.take(6)

        val dayOfWeek = selectedDate.dayOfWeek.value
        val scheduledHabits = habits.filter { habit ->
            when (habit.frequency) {
                "DAILY" -> true
                "WEEKLY" -> dayOfWeek == 1
                else -> habit.customDaysCsv.split(",").mapNotNull { it.trim().toIntOrNull() }.contains(dayOfWeek)
            }
        }
        val completedHabitIds = completions.filter { it.epochDay == selectedEpoch }.map { it.habitId }.toSet()
        val datesWithTasks = tasks.mapNotNull { it.dueDateMillis?.let(DateUtils::epochMillisToLocalDate) }.toSet()

        CalendarUiState(
            selectedDate = selectedDate,
            viewMode = mode,
            tasksForSelectedDate = tasksOnDate,
            overdueTasks = overdue,
            upcomingTasks = upcoming,
            habitsForSelectedDate = scheduledHabits,
            completedHabitIdsOnDate = completedHabitIds,
            datesWithTasks = datesWithTasks
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CalendarUiState()
    )

    fun selectDate(date: LocalDate) {
        selectedDateFlow.value = date
    }

    fun setViewMode(mode: CalendarViewMode) {
        viewModeFlow.value = mode
    }

    fun shiftPeriod(delta: Long) {
        selectedDateFlow.value = when (viewModeFlow.value) {
            CalendarViewMode.DAILY -> selectedDateFlow.value.plusDays(delta)
            CalendarViewMode.WEEKLY -> selectedDateFlow.value.plusWeeks(delta)
            CalendarViewMode.MONTHLY -> selectedDateFlow.value.plusMonths(delta)
        }
    }

    fun toggleTask(task: TaskEntity) {
        viewModelScope.launch {
            if (task.isCompleted) repository.undoTaskCompletion(task.id)
            else repository.completeTask(task.id)
        }
    }

    fun toggleHabitIfToday(habitId: Long) {
        if (selectedDateFlow.value == DateUtils.today()) {
            viewModelScope.launch { repository.toggleHabitForToday(habitId) }
        }
    }

    fun monthDays(date: LocalDate): List<LocalDate?> {
        val ym = YearMonth.from(date)
        val firstDayOfWeek = ym.atDay(1).dayOfWeek.value
        val leadingBlanks = List(firstDayOfWeek - 1) { null }
        val days = (1..ym.lengthOfMonth()).map { ym.atDay(it) }
        return leadingBlanks + days
    }
}
