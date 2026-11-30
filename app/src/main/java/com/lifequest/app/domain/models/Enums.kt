package com.lifequest.app.domain.models

enum class TaskDifficulty(
    val label: String,
    val defaultXp: Int,
    val defaultGold: Int
) {
    EASY("Easy", 25, 10),
    MEDIUM("Medium", 50, 20),
    HARD("Hard", 100, 45),
    EPIC("Epic", 200, 100)
}

enum class TaskPriority(val label: String) {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High"),
    CRITICAL("Critical")
}

enum class RecurrenceType(val label: String) {
    NONE("One-time"),
    DAILY("Daily"),
    WEEKLY("Weekly"),
    MONTHLY("Monthly")
}

enum class HabitFrequency(val label: String) {
    DAILY("Daily"),
    WEEKLY("Weekly"),
    CUSTOM("Custom Days")
}

data class SubtaskItem(
    val id: String,
    val title: String,
    val isDone: Boolean = false
)
