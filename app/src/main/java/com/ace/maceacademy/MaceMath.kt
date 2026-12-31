package com.ace.maceacademy

import kotlin.math.max
import kotlin.math.min

/**
 * Java Edition 1.21+ mace numbers. Pure Kotlin so the unit tests can check them.
 */
object MaceMath {
    const val BASE_DAMAGE = 6.0
    const val SMASH_MIN_FALL = 1.5
    const val ATTACK_SPEED = 0.6
    const val COOLDOWN_SECONDS = 1.0 / ATTACK_SPEED
    const val CRIT_READY_FRACTION = 0.848
    const val REACH = 3.0
    const val SMASH_KNOCKBACK_RADIUS = 2.5
    const val DURABILITY = 500
    const val WIND_BURST_BLOCKS_PER_LEVEL = 8.0
    const val MAX_FALL_CALC = 400

    fun isSmash(fallBlocks: Double): Boolean = fallBlocks > SMASH_MIN_FALL

    /** Bonus damage from fall distance alone: +4/block for the first 3, +2 for the next 5, +1 after. */
    fun smashBonus(fallBlocks: Double): Double {
        if (!isSmash(fallBlocks)) return 0.0
        val first = min(fallBlocks, 3.0) * 4.0
        val second = min(max(fallBlocks - 3.0, 0.0), 5.0) * 2.0
        val third = max(fallBlocks - 8.0, 0.0) * 1.0
        return first + second + third
    }

    /** Density adds 0.5 damage per level for every block fallen, smash attacks only. */
    fun densityBonus(fallBlocks: Double, level: Int): Double {
        if (!isSmash(fallBlocks) || level <= 0) return 0.0
        return 0.5 * level * fallBlocks
    }

    /** Raw smash hit before armor. Crit multiplies the base and the smash bonus by 1.5. */
    fun smashDamage(fallBlocks: Double, density: Int = 0, crit: Boolean = false): Double {
        val raw = BASE_DAMAGE + smashBonus(fallBlocks) + densityBonus(fallBlocks, density)
        return if (crit && isSmash(fallBlocks)) raw * 1.5 else raw
    }

    data class Armor(val name: String, val points: Double, val toughness: Double)

    val ARMORS = listOf(
        Armor("None", 0.0, 0.0),
        Armor("Leather", 7.0, 0.0),
        Armor("Gold", 11.0, 0.0),
        Armor("Chainmail", 12.0, 0.0),
        Armor("Iron", 15.0, 0.0),
        Armor("Diamond", 20.0, 8.0),
        Armor("Netherite", 20.0, 12.0)
    )

    /** Armor damage reduction in percentage points, with Breach removing 15 points per level. */
    fun armorReductionPercent(damage: Double, armor: Armor, breachLevel: Int): Double {
        if (armor.points <= 0.0) return 0.0
        val fromFormula = armor.points - damage / (2.0 + armor.toughness / 4.0)
        val effective = min(20.0, max(armor.points / 5.0, fromFormula))
        val percent = effective / 25.0 * 100.0
        return max(0.0, percent - 15.0 * breachLevel)
    }

    /** Damage after armor and Breach. Protection enchantments are not included. */
    fun finalDamage(raw: Double, armor: Armor, breachLevel: Int): Double {
        val reduction = armorReductionPercent(raw, armor, breachLevel)
        return raw * (1.0 - reduction / 100.0)
    }

    /** Fall damage in health points: 1 per block after the first 3 free blocks. */
    fun fallDamage(blocks: Double): Double = max(0.0, blocks - 3.0)

    /** Smallest whole-block fall that deals at least [health] after armor (crit smash). */
    fun blocksToKill(
        health: Double = 20.0,
        density: Int = 0,
        breach: Int = 0,
        armor: Armor = ARMORS[0],
        crit: Boolean = true
    ): Int {
        var blocks = 2
        while (blocks <= MAX_FALL_CALC) {
            val raw = smashDamage(blocks.toDouble(), density, crit)
            if (finalDamage(raw, armor, breach) >= health) return blocks
            blocks++
        }
        return -1
    }

    /** Blocks fallen so far during a timing rep, from progress 0..1. */
    fun fallBlocksForProgress(progress: Float, totalBlocks: Double): Double {
        val p = progress.coerceIn(0f, 1f)
        return totalBlocks * p
    }
}
