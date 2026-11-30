package com.lifequest.app.presentation.skills

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifequest.app.core.utils.SubtaskSerializer
import com.lifequest.app.data.entities.SkillEntity
import com.lifequest.app.data.entities.TaskCompletionEntity
import com.lifequest.app.data.repositories.LifeQuestRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SkillWithHistory(
    val skill: SkillEntity,
    val recentCompletions: List<TaskCompletionEntity>
)

data class SkillsUiState(
    val skills: List<SkillWithHistory> = emptyList()
)

@HiltViewModel
class SkillsViewModel @Inject constructor(
    private val repository: LifeQuestRepository
) : ViewModel() {

    val uiState: StateFlow<SkillsUiState> = combine(
        repository.skills,
        repository.taskCompletions
    ) { skills, completions ->
        val mapped = skills.map { skill ->
            val history = completions.filter { comp ->
                SubtaskSerializer.parseCsvIds(comp.skillIdsCsv).contains(skill.id)
            }.take(5)
            SkillWithHistory(skill = skill, recentCompletions = history)
        }
        SkillsUiState(skills = mapped)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SkillsUiState()
    )

    fun createCustomSkill(name: String, description: String, colorHex: Long) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.saveSkill(
                SkillEntity(
                    name = name.trim(),
                    description = description.trim().ifEmpty { "Custom hero skill." },
                    iconKey = "star",
                    colorHex = colorHex,
                    isCoreAttribute = false,
                    isCustom = true
                )
            )
        }
    }

    fun deleteSkill(skill: SkillEntity) {
        viewModelScope.launch { repository.deleteSkill(skill) }
    }
}
