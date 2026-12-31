package com.ace.maceacademy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MaceMathTest {

    @Test
    fun smashNeedsMoreThanOneAndAHalfBlocks() {
        assertFalse(MaceMath.isSmash(1.5))
        assertTrue(MaceMath.isSmash(1.51))
        assertEquals(0.0, MaceMath.smashBonus(1.5), 0.0001)
    }

    @Test
    fun smashBonusUsesThreeTiers() {
        assertEquals(8.0, MaceMath.smashBonus(2.0), 0.0001)
        assertEquals(12.0, MaceMath.smashBonus(3.0), 0.0001)
        assertEquals(22.0, MaceMath.smashBonus(8.0), 0.0001)
        assertEquals(24.0, MaceMath.smashBonus(10.0), 0.0001)
        assertEquals(114.0, MaceMath.smashBonus(100.0), 0.0001)
    }

    @Test
    fun smashDamageMatchesTheKnownTable() {
        assertEquals(14.0, MaceMath.smashDamage(2.0), 0.0001)
        assertEquals(18.0, MaceMath.smashDamage(3.0), 0.0001)
        assertEquals(28.0, MaceMath.smashDamage(8.0), 0.0001)
        assertEquals(30.0, MaceMath.smashDamage(10.0), 0.0001)
        assertEquals(120.0, MaceMath.smashDamage(100.0), 0.0001)
        assertEquals(21.0, MaceMath.smashDamage(2.0, crit = true), 0.0001)
        assertEquals(42.0, MaceMath.smashDamage(8.0, crit = true), 0.0001)
    }

    @Test
    fun densityAddsHalfPerLevelPerBlock() {
        assertEquals(5.0, MaceMath.densityBonus(10.0, 1), 0.0001)
        assertEquals(25.0, MaceMath.densityBonus(10.0, 5), 0.0001)
        assertEquals(55.0, MaceMath.smashDamage(10.0, density = 5), 0.0001)
        assertEquals(82.5, MaceMath.smashDamage(10.0, density = 5, crit = true), 0.0001)
    }

    @Test
    fun breachShavesFifteenPointsPerLevel() {
        val netherite = MaceMath.ARMORS.last()
        val full = MaceMath.armorReductionPercent(10.0, netherite, 0)
        val breached = MaceMath.armorReductionPercent(10.0, netherite, 4)
        assertEquals(maxOf(0.0, full - 60.0), breached, 0.0001)
        val raw = 30.0
        assertTrue(MaceMath.finalDamage(raw, netherite, 4) > MaceMath.finalDamage(raw, netherite, 0))
    }

    @Test
    fun blocksToKillIsLowerWithDensityAndBreach() {
        val none = MaceMath.ARMORS[0]
        val netherite = MaceMath.ARMORS.last()
        // Unarmored: the 2-block crit smash already does 21, so the search floor is 2.
        assertEquals(2, MaceMath.blocksToKill(armor = none, density = 0, breach = 0))
        // Density only shows on an armored target, where there is room above the floor.
        val plain = MaceMath.blocksToKill(armor = netherite, density = 0, breach = 0)
        val dense = MaceMath.blocksToKill(armor = netherite, density = 5, breach = 0)
        assertTrue(dense < plain)
        val breach = MaceMath.blocksToKill(armor = netherite, density = 0, breach = 4)
        val noBreach = MaceMath.blocksToKill(armor = netherite, density = 0, breach = 0)
        assertTrue(breach < noBreach)
    }

    @Test
    fun fallDamageStartsAfterThreeBlocks() {
        assertEquals(0.0, MaceMath.fallDamage(3.0), 0.0001)
        assertEquals(7.0, MaceMath.fallDamage(10.0), 0.0001)
    }
}
