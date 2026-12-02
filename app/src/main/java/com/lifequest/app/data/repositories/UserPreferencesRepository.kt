package com.lifequest.app.data.repositories

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "lifequest_prefs")

data class UserPreferences(
    val dailyPlanningReminderEnabled: Boolean = true,
    val dailyReminderHour: Int = 9,
    val dailyReminderMinute: Int = 0,
    val taskRemindersEnabled: Boolean = true,
    val habitRemindersEnabled: Boolean = true,
    val lastCloudSyncMillis: Long = 0L,
    val hasDismissedAuthBanner: Boolean = false
)

@Singleton
class UserPreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val DAILY_REMINDER = booleanPreferencesKey("daily_planning_reminder")
        val DAILY_REMINDER_HOUR = intPreferencesKey("daily_reminder_hour")
        val DAILY_REMINDER_MINUTE = intPreferencesKey("daily_reminder_minute")
        val TASK_REMINDERS = booleanPreferencesKey("task_reminders")
        val HABIT_REMINDERS = booleanPreferencesKey("habit_reminders")
        val LAST_CLOUD_SYNC = longPreferencesKey("last_cloud_sync_millis")
        val DISMISSED_AUTH_BANNER = booleanPreferencesKey("dismissed_auth_banner")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            dailyPlanningReminderEnabled = prefs[Keys.DAILY_REMINDER] ?: true,
            dailyReminderHour = prefs[Keys.DAILY_REMINDER_HOUR] ?: 9,
            dailyReminderMinute = prefs[Keys.DAILY_REMINDER_MINUTE] ?: 0,
            taskRemindersEnabled = prefs[Keys.TASK_REMINDERS] ?: true,
            habitRemindersEnabled = prefs[Keys.HABIT_REMINDERS] ?: true,
            lastCloudSyncMillis = prefs[Keys.LAST_CLOUD_SYNC] ?: 0L,
            hasDismissedAuthBanner = prefs[Keys.DISMISSED_AUTH_BANNER] ?: false
        )
    }

    suspend fun setDailyReminderEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DAILY_REMINDER] = enabled }
    }

    suspend fun setDailyReminderTime(hour: Int, minute: Int) {
        context.dataStore.edit {
            it[Keys.DAILY_REMINDER_HOUR] = hour
            it[Keys.DAILY_REMINDER_MINUTE] = minute
        }
    }

    suspend fun setTaskRemindersEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.TASK_REMINDERS] = enabled }
    }

    suspend fun setHabitRemindersEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HABIT_REMINDERS] = enabled }
    }

    suspend fun setLastCloudSyncMillis(millis: Long) {
        context.dataStore.edit { it[Keys.LAST_CLOUD_SYNC] = millis }
    }

    suspend fun setDismissedAuthBanner(dismissed: Boolean) {
        context.dataStore.edit { it[Keys.DISMISSED_AUTH_BANNER] = dismissed }
    }
}
