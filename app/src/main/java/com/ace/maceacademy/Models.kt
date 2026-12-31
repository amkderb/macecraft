package com.ace.maceacademy

sealed class Block {
    data class P(val text: String) : Block()
    data class H(val text: String) : Block()
    data class B(val title: String, val items: List<String>) : Block()
    data class Key(val text: String) : Block()
    data class T(val headers: List<String>, val rows: List<List<String>>) : Block()
    data class Demo(val kind: String) : Block()
}

data class Check(val q: String, val options: List<String>, val correct: Int, val why: String)

data class Lesson(
    val id: Int,
    val chapter: Int,
    val title: String,
    val tagline: String,
    val xp: Int,
    val blocks: List<Block>,
    val check: Check
)

data class QuizQ(
    val id: Int,
    val cat: String,
    val diff: Int,
    val q: String,
    val options: List<String>,
    val correct: Int,
    val why: String
)

data class Combo(
    val id: String,
    val name: String,
    val tagline: String,
    val steps: List<String>,
    val note: String
)

data class Scenario(
    val q: String,
    val options: List<String>,
    val correct: Int,
    val why: String
)

data class GlossaryTerm(val term: String, val def: String)

data class RankInfo(val key: String, val label: String, val minXp: Int, val color: Long, val blurb: String)

object Ranks {
    val all = listOf(
        RankInfo("wood", "Wood", 0, 0xFFA0743F, "Fresh off the crafting table. Learn the smash."),
        RankInfo("stone", "Stone", 250, 0xFF9AA0A6, "You can land a smash off a wind charge."),
        RankInfo("iron", "Iron", 650, 0xFFD8D8D8, "Clean crits, shield stuns and spacing."),
        RankInfo("diamond", "Diamond", 1250, 0xFF4AEDD9, "Wind Burst chains and dive bombs."),
        RankInfo("netherite", "Netherite", 2100, 0xFF8D7569, "Reads the fight two moves ahead."),
        RankInfo("wemmbu", "Wemmbu", 3300, 0xFFFFD54A, "The top rank. Every fall is a threat.")
    )

    fun forXp(xp: Int): RankInfo = all.lastOrNull { it.key != "wemmbu" && xp >= it.minXp } ?: all.first()

    fun next(xp: Int): RankInfo? {
        val cur = forXp(xp)
        val i = all.indexOf(cur)
        return all.getOrNull(i + 1)
    }

    val wemmbu: RankInfo = all.last()

    fun forPercent(pct: Int): RankInfo = when {
        pct >= 93 -> all[5]
        pct >= 84 -> all[4]
        pct >= 72 -> all[3]
        pct >= 58 -> all[2]
        pct >= 42 -> all[1]
        else -> all[0]
    }
}

object Chapters {
    val names = listOf("BASICS", "SKILLS", "ADVANCED", "PVP MIND GAMES")
    val subtitles = listOf(
        "From zero to your first smash",
        "Enchantments and the movement kit",
        "Crits, shields, timing, spacing",
        "Out-think them, then the dive bomb"
    )
}
