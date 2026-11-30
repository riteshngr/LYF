package com.lifequest.app.notifications

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

object ReminderScheduler {
    private const val DAILY_WORK_NAME = "lifequest_daily_planning"

    fun scheduleDailyPlanningReminder(context: Context, hour: Int, minute: Int) {
        val now = LocalDateTime.now()
        var next = now.withHour(hour).withMinute(minute).withSecond(0)
        if (!next.isAfter(now)) {
            next = next.plusDays(1)
        }
        val initialDelayMinutes = Duration.between(now, next).toMinutes().coerceAtLeast(1)

        val data = Data.Builder()
            .putString(ReminderWorker.KEY_TITLE, "Daily Quest Planning")
            .putString(ReminderWorker.KEY_MESSAGE, "Plan your quests and keep your streak alive!")
            .putInt(ReminderWorker.KEY_NOTIFICATION_ID, 9001)
            .build()

        val request = PeriodicWorkRequestBuilder<ReminderWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(initialDelayMinutes, TimeUnit.MINUTES)
            .setInputData(data)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            DAILY_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    fun cancelDailyPlanningReminder(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(DAILY_WORK_NAME)
    }
}
