package com.lifequest.app.presentation.achievements

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifequest.app.data.entities.AchievementEntity
import com.lifequest.app.data.repositories.LifeQuestRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class AchievementsUiState(
    val unlocked: List<AchievementEntity> = emptyList(),
    val locked: List<AchievementEntity> = emptyList()
)

@HiltViewModel
class AchievementsViewModel @Inject constructor(
    repository: LifeQuestRepository
) : ViewModel() {
    val uiState: StateFlow<AchievementsUiState> = repository.achievements.map { list ->
        AchievementsUiState(
            unlocked = list.filter { it.isUnlocked },
            locked = list.filter { !it.isUnlocked }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AchievementsUiState()
    )
}
