package com.lifequest.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.lifequest.app.core.theme.LifeQuestTheme
import com.lifequest.app.data.repositories.LifeQuestRepository
import com.lifequest.app.data.repositories.RpgEvent
import com.lifequest.app.navigation.LifeQuestNavHost
import com.lifequest.app.presentation.components.LevelUpCelebrationDialog
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var repository: LifeQuestRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LifeQuestTheme {
                val snackbarHostState = remember { SnackbarHostState() }
                var levelUpEvent by remember { mutableStateOf<RpgEvent.LevelUp?>(null) }

                LaunchedEffect(Unit) {
                    repository.ensureSeeded()
                    repository.events.collect { event ->
                        when (event) {
                            is RpgEvent.LevelUp -> levelUpEvent = event
                            is RpgEvent.AchievementUnlocked -> {
                                snackbarHostState.showSnackbar(
                                    "Achievement Unlocked: ${event.title} (+${event.xpReward} XP, +${event.goldReward} Gold)"
                                )
                            }
                            is RpgEvent.Message -> {
                                snackbarHostState.showSnackbar(event.text)
                            }
                        }
                    }
                }

                LifeQuestNavHost(snackbarHostState = snackbarHostState)

                levelUpEvent?.let { evt ->
                    LevelUpCelebrationDialog(
                        newLevel = evt.newLevel,
                        rankTitle = evt.rankTitle,
                        onDismiss = { levelUpEvent = null }
                    )
                }
            }
        }
    }
}
