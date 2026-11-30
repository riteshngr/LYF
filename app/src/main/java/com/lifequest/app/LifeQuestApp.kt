package com.lifequest.app

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.lifequest.app.data.repositories.LifeQuestRepository
import com.lifequest.app.data.repositories.UserPreferencesRepository
import com.lifequest.app.notifications.ReminderScheduler
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class LifeQuestApp : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var repository: LifeQuestRepository

    @Inject
    lateinit var preferencesRepository: UserPreferencesRepository

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            repository.ensureSeeded()
            val prefs = preferencesRepository.preferences.first()
            if (prefs.dailyPlanningReminderEnabled) {
                ReminderScheduler.scheduleDailyPlanningReminder(
                    this@LifeQuestApp,
                    prefs.dailyReminderHour,
                    prefs.dailyReminderMinute
                )
            }
        }
    }
}
