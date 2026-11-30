package com.lifequest.app.presentation.rewards

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifequest.app.data.entities.RewardEntity
import com.lifequest.app.data.entities.RewardRedemptionEntity
import com.lifequest.app.data.repositories.LifeQuestRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RewardsUiState(
    val goldBalance: Int = 0,
    val rewards: List<RewardEntity> = emptyList(),
    val redemptions: List<RewardRedemptionEntity> = emptyList()
)

@HiltViewModel
class RewardsViewModel @Inject constructor(
    private val repository: LifeQuestRepository
) : ViewModel() {

    val uiState: StateFlow<RewardsUiState> = combine(
        repository.user,
        repository.rewards,
        repository.redemptions
    ) { user, rewards, redemptions ->
        RewardsUiState(
            goldBalance = user?.gold ?: 0,
            rewards = rewards,
            redemptions = redemptions
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = RewardsUiState()
    )

    fun createReward(title: String, description: String, goldCost: Int) {
        if (title.isBlank() || goldCost <= 0) return
        viewModelScope.launch {
            repository.saveReward(
                RewardEntity(
                    title = title.trim(),
                    description = description.trim(),
                    goldCost = goldCost
                )
            )
        }
    }

    fun deleteReward(reward: RewardEntity) {
        viewModelScope.launch { repository.deleteReward(reward) }
    }

    fun redeemReward(reward: RewardEntity) {
        viewModelScope.launch { repository.redeemReward(reward) }
    }
}
