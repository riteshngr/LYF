package com.lifequest.app.presentation.tasks

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.lifequest.app.core.utils.DateUtils
import com.lifequest.app.data.entities.SkillEntity
import com.lifequest.app.data.entities.TaskEntity
import com.lifequest.app.data.repositories.LifeQuestRepository
import com.lifequest.app.notifications.ReminderWorker
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

enum class TaskFilter(val label: String) {
    ALL("All"),
    PENDING("Pending"),
    COMPLETED("Completed"),
    OVERDUE("Overdue")
}

data class TasksUiState(
    val tasks: List<TaskEntity> = emptyList(),
    val skills: List<SkillEntity> = emptyList(),
    val filter: TaskFilter = TaskFilter.PENDING,
    val selectedCategory: String = "All",
    val categories: List<String> = listOf("All"),
    val searchQuery: String = ""
)

@HiltViewModel
class TasksViewModel @Inject constructor(
    private val repository: LifeQuestRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val filterFlow = MutableStateFlow(TaskFilter.PENDING)
    private val categoryFlow = MutableStateFlow("All")
    private val queryFlow = MutableStateFlow("")

    val uiState: StateFlow<TasksUiState> = combine(
        repository.tasks,
        repository.skills,
        filterFlow,
        categoryFlow,
        queryFlow
    ) { allTasks, skills, filter, category, query ->
        val categories = listOf("All") + allTasks.map { it.category }.distinct().sorted()
        val filtered = allTasks.filter { task ->
            val matchesFilter = when (filter) {
                TaskFilter.ALL -> true
                TaskFilter.PENDING -> !task.isCompleted
                TaskFilter.COMPLETED -> task.isCompleted
                TaskFilter.OVERDUE -> !task.isCompleted && DateUtils.isOverdue(task.dueDateMillis)
            }
            val matchesCategory = category == "All" || task.category == category
            val matchesQuery = query.isBlank() ||
                task.title.contains(query, ignoreCase = true) ||
                task.description.contains(query, ignoreCase = true)
            matchesFilter && matchesCategory && matchesQuery
        }

        TasksUiState(
            tasks = filtered,
            skills = skills,
            filter = filter,
            selectedCategory = category,
            categories = categories,
            searchQuery = query
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TasksUiState()
    )

    fun setFilter(filter: TaskFilter) {
        filterFlow.value = filter
    }

    fun setCategory(category: String) {
        categoryFlow.value = category
    }

    fun setSearchQuery(query: String) {
        queryFlow.value = query
    }

    fun saveTask(task: TaskEntity) {
        viewModelScope.launch {
            val savedId = repository.saveTask(task)
            val reminderAt = task.reminderMillis
            if (reminderAt != null && reminderAt > System.currentTimeMillis() && !task.isCompleted) {
                scheduleTaskReminder(savedId, task.title, reminderAt)
            }
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            repository.deleteTask(task)
            WorkManager.getInstance(context).cancelUniqueWork("task_reminder_${task.id}")
        }
    }

    fun completeTask(taskId: Long) {
        viewModelScope.launch {
            repository.completeTask(taskId)
            WorkManager.getInstance(context).cancelUniqueWork("task_reminder_$taskId")
        }
    }

    fun undoTask(taskId: Long) {
        viewModelScope.launch { repository.undoTaskCompletion(taskId) }
    }

    fun toggleSubtask(task: TaskEntity, subtaskId: String) {
        viewModelScope.launch { repository.toggleSubtask(task, subtaskId) }
    }

    private fun scheduleTaskReminder(taskId: Long, title: String, triggerMillis: Long) {
        val delay = (triggerMillis - System.currentTimeMillis()).coerceAtLeast(1_000L)
        val input = Data.Builder()
            .putString(ReminderWorker.KEY_TITLE, "Quest Reminder")
            .putString(ReminderWorker.KEY_MESSAGE, "Time to tackle: $title")
            .putInt(ReminderWorker.KEY_NOTIFICATION_ID, (1000 + taskId).toInt())
            .build()
        val req = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(input)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            "task_reminder_$taskId",
            ExistingWorkPolicy.REPLACE,
            req
        )
    }
}
