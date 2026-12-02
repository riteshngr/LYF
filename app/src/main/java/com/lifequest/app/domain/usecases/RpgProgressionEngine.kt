package com.lifequest.app.domain.usecases

import kotlin.math.max

data class LevelProgressResult(
    val newLevel: Int,
    val newCurrentXp: Int,
    val leveledUp: Boolean
)

object RpgProgressionEngine {

    fun xpRequiredForLevel(level: Int): Int {
        val safeLevel = max(1, level)
        val n = safeLevel - 1
        return 100 + n * 50 + n * n * 10
    }

    fun skillXpRequiredForLevel(level: Int): Int {
        val safeLevel = max(1, level)
        return 60 + (safeLevel - 1) * 40
    }

    fun applyHeroXp(currentLevel: Int, currentXp: Int, deltaXp: Int): LevelProgressResult {
        var level = max(1, currentLevel)
        var xp = currentXp + deltaXp
        var leveledUp = false

        while (xp >= xpRequiredForLevel(level)) {
            xp -= xpRequiredForLevel(level)
            level += 1
            leveledUp = true
        }
        return LevelProgressResult(level, max(0, xp), leveledUp)
    }

    fun reverseHeroXp(currentLevel: Int, currentXp: Int, deltaXp: Int): LevelProgressResult {
        var level = max(1, currentLevel)
        var xp = currentXp - deltaXp

        while (xp < 0 && level > 1) {
            level -= 1
            xp += xpRequiredForLevel(level)
        }
        return LevelProgressResult(level, max(0, xp), false)
    }

    fun applySkillXp(currentLevel: Int, currentXp: Int, deltaXp: Int): LevelProgressResult {
        var level = max(1, currentLevel)
        var xp = currentXp + deltaXp
        var leveledUp = false

        while (xp >= skillXpRequiredForLevel(level)) {
            xp -= skillXpRequiredForLevel(level)
            level += 1
            leveledUp = true
        }
        return LevelProgressResult(level, max(0, xp), leveledUp)
    }

    fun reverseSkillXp(currentLevel: Int, currentXp: Int, deltaXp: Int): LevelProgressResult {
        var level = max(1, currentLevel)
        var xp = currentXp - deltaXp

        while (xp < 0 && level > 1) {
            level -= 1
            xp += skillXpRequiredForLevel(level)
        }
        return LevelProgressResult(level, max(0, xp), false)
    }

    fun rankForLevel(level: Int): String = when {
        level < 3 -> "E"
        level < 6 -> "D"
        level < 10 -> "C"
        level < 15 -> "B"
        level < 21 -> "A"
        level < 28 -> "S"
        level < 36 -> "SS"
        level < 45 -> "SSS"
        else -> "GOD"
    }
}
