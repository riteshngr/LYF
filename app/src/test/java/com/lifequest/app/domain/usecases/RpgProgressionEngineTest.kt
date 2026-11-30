package com.lifequest.app.domain.usecases

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RpgProgressionEngineTest {

    @Test
    fun `applyHeroXp carries over XP and levels up`() {
        val req1 = RpgProgressionEngine.xpRequiredForLevel(1)
        val result = RpgProgressionEngine.applyHeroXp(currentLevel = 1, currentXp = 80, deltaXp = 50)
        assertTrue(result.leveledUp)
        assertEquals(2, result.newLevel)
        assertEquals(80 + 50 - req1, result.newCurrentXp)
    }

    @Test
    fun `reverseHeroXp de-levels accurately on undo`() {
        val req1 = RpgProgressionEngine.xpRequiredForLevel(1)
        val after = RpgProgressionEngine.applyHeroXp(1, 80, 50)
        val reversed = RpgProgressionEngine.reverseHeroXp(after.newLevel, after.newCurrentXp, 50)
        assertFalse(reversed.leveledUp)
        assertEquals(1, reversed.newLevel)
        assertEquals(80, reversed.newCurrentXp)
        assertTrue(req1 > 0)
    }

    @Test
    fun `rankForLevel returns expected progression titles`() {
        assertEquals("Novice Squire", RpgProgressionEngine.rankForLevel(1))
        assertEquals("Quest Seeker", RpgProgressionEngine.rankForLevel(4))
        assertEquals("Shadow Ranger", RpgProgressionEngine.rankForLevel(7))
        assertEquals("Mythic Legend", RpgProgressionEngine.rankForLevel(25))
    }
}
