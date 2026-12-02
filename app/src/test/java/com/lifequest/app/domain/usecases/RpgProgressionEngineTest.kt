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
        assertEquals("E", RpgProgressionEngine.rankForLevel(1))
        assertEquals("D", RpgProgressionEngine.rankForLevel(3))
        assertEquals("C", RpgProgressionEngine.rankForLevel(6))
        assertEquals("B", RpgProgressionEngine.rankForLevel(10))
        assertEquals("A", RpgProgressionEngine.rankForLevel(15))
        assertEquals("S", RpgProgressionEngine.rankForLevel(21))
        assertEquals("SS", RpgProgressionEngine.rankForLevel(28))
        assertEquals("SSS", RpgProgressionEngine.rankForLevel(36))
        assertEquals("GOD", RpgProgressionEngine.rankForLevel(45))
    }
}
