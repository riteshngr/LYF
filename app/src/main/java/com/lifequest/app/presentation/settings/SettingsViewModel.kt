package com.lifequest.app.presentation.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifequest.app.data.entities.UserEntity
import com.lifequest.app.data.repositories.LifeQuestRepository
import com.lifequest.app.data.repositories.UserPreferences
import com.lifequest.app.data.repositories.UserPreferencesRepository
import com.lifequest.app.notifications.ReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val user: UserEntity = UserEntity(),
    val prefs: UserPreferences = UserPreferences()
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: LifeQuestRepository,
    private val prefsRepo: UserPreferencesRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        repository.user,
        prefsRepo.preferences
    ) { user, prefs ->
        SettingsUiState(
            user = user ?: UserEntity(),
            prefs = prefs
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState()
    )

    fun updateProfile(username: String, avatarIndex: Int) {
        viewModelScope.launch { repository.updateProfile(username, avatarIndex) }
    }

    fun setDailyReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setDailyReminderEnabled(enabled)
            if (enabled) {
                val p = uiState.value.prefs
                ReminderScheduler.scheduleDailyPlanningReminder(context, p.dailyReminderHour, p.dailyReminderMinute)
            } else {
                ReminderScheduler.cancelDailyPlanningReminder(context)
            }
        }
    }

    fun setDailyReminderTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            prefsRepo.setDailyReminderTime(hour, minute)
            if (uiState.value.prefs.dailyPlanningReminderEnabled) {
                ReminderScheduler.scheduleDailyPlanningReminder(context, hour, minute)
            }
        }
    }

    fun setTaskRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setTaskRemindersEnabled(enabled) }
    }

    fun setHabitRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setHabitRemindersEnabled(enabled) }
    }
}
