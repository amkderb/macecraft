package com.ace.maceacademy

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.time.LocalDate

data class HistoryEntry(val day: String, val mode: String, val score: Int, val label: String)

data class FightEntry(val day: String, val opponent: String, val result: String, val note: String)

data class Daily(val key: String, val title: String, val desc: String, val target: Int, val unit: String)

fun dailyFor(epochDay: Long): Daily = when (((epochDay % 6) + 6).toInt() % 6) {
    0 -> Daily("timing", "Daily: Perfect Landing", "Score 600 or more in any Timing Trainer run.", 1, "run")
    1 -> Daily("lesson", "Daily: Study One", "Complete any lesson.", 1, "lesson")
    2 -> Daily("combo", "Daily: Two Combos", "Finish 2 combos in the Combo Trainer.", 2, "combos")
    3 -> Daily("quiz", "Daily: Quiz Run", "Get 8 or more correct in one Quiz run.", 1, "run")
    4 -> Daily("scenario", "Daily: Read the Fight", "Score 70% or more in a Scenario Trainer run.", 1, "run")
    else -> Daily("timer", "Daily: Focused Five", "Practice for 5 minutes with the Practice Timer.", 5, "min")
}

data class ProgressData(
    val xp: Int = 0,
    val lessons: Set<Int> = emptySet(),
    val checksDone: Set<Int> = emptySet(),
    val timingBest: Map<String, Int> = emptyMap(),
    val timingRuns: Int = 0,
    val perfectTotal: Int = 0,
    val bestPerfectStreak: Int = 0,
    val quizRuns: Int = 0,
    val quizBest: Int = 0,
    val quizCorrectTotal: Int = 0,
    val combosDone: Set<String> = emptySet(),
    val comboRuns: Int = 0,
    val scenarioBest: Int = 0,
    val scenarioRuns: Int = 0,
    val counterRuns: Int = 0,
    val counterBest: Int = 0,
    val finishRuns: Int = 0,
    val finishBest: Int = 0,
    val fightLog: List<FightEntry> = emptyList(),
    val loadout: Set<String> = emptySet(),
    val ach: Set<String> = emptySet(),
    val glossarySeen: Set<String> = emptySet(),
    val streak: Int = 0,
    val lastDay: String = "",
    val dailyDay: String = "",
    val dailyDone: Boolean = false,
    val dailyProgress: Int = 0,
    val dailyCompleted: Int = 0,
    val history: List<HistoryEntry> = emptyList(),
    val timerSeconds: Int = 0,
    val labUses: Int = 0,
    val serverViewed: Boolean = false,
    val trialSteps: Set<String> = emptySet(),
    val wemmbuEarned: Boolean = false,
    val soundOn: Boolean = true,
    val hapticsOn: Boolean = true,
    val theme: String = "ink",
    val notifOn: Boolean = false
)

object ProgressStore {
    private const val PREFS = "mace_academy_progress"
    private var prefs: SharedPreferences? = null
    private var appCtx: Context? = null

    var data by mutableStateOf(ProgressData())
        private set

    private fun today(): String = LocalDate.now().toString()

    fun init(ctx: Context) {
        val app = ctx.applicationContext
        appCtx = app
        val p = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs = p
        val loaded = ProgressData(
            xp = p.getInt("xp", 0),
            lessons = fromIntSet(p.getString("lessons", "")),
            checksDone = fromIntSet(p.getString("checks", "")),
            timingBest = fromMap(p.getString("timingBest", "")),
            timingRuns = p.getInt("timingRuns", 0),
            perfectTotal = p.getInt("perfectTotal", 0),
            bestPerfectStreak = p.getInt("bestPerfectStreak", 0),
            quizRuns = p.getInt("quizRuns", 0),
            quizBest = p.getInt("quizBest", 0),
            quizCorrectTotal = p.getInt("quizCorrectTotal", 0),
            combosDone = fromStrSet(p.getString("combosDone", "")),
            comboRuns = p.getInt("comboRuns", 0),
            scenarioBest = p.getInt("scenarioBest", 0),
            scenarioRuns = p.getInt("scenarioRuns", 0),
            counterRuns = p.getInt("counterRuns", 0),
            counterBest = p.getInt("counterBest", 0),
            finishRuns = p.getInt("finishRuns", 0),
            finishBest = p.getInt("finishBest", 0),
            fightLog = fromFights(p.getString("fightLog", "")),
            loadout = fromStrSet(p.getString("loadout", "")),
            ach = fromStrSet(p.getString("ach", "")),
            glossarySeen = (p.getString("glossarySeen", "") ?: "").split("||").filter { it.isNotEmpty() }.toSet(),
            streak = p.getInt("streak", 0),
            lastDay = p.getString("lastDay", "") ?: "",
            dailyDay = p.getString("dailyDay", "") ?: "",
            dailyDone = p.getBoolean("dailyDone", false),
            dailyProgress = p.getInt("dailyProgress", 0),
            dailyCompleted = p.getInt("dailyCompleted", 0),
            history = fromHistory(p.getString("history", "")),
            timerSeconds = p.getInt("timerSeconds", 0),
            labUses = p.getInt("labUses", 0),
            serverViewed = p.getBoolean("serverViewed", false),
            trialSteps = fromStrSet(p.getString("trialSteps", "")),
            wemmbuEarned = p.getBoolean("wemmbuEarned", false),
            soundOn = p.getBoolean("soundOn", true),
            hapticsOn = p.getBoolean("hapticsOn", true),
            theme = p.getString("theme", "ink") ?: "ink",
            notifOn = p.getBoolean("notifOn", false)
        )
        data = ensureDay(loaded)
        ThemeState.key = data.theme
        save(data)
    }

    private fun fromIntSet(s: String?): Set<Int> =
        (s ?: "").split(",").filter { it.isNotEmpty() }.mapNotNull { it.toIntOrNull() }.toSet()

    private fun fromStrSet(s: String?): Set<String> =
        (s ?: "").split(",").filter { it.isNotEmpty() }.toSet()

    private fun fromMap(s: String?): Map<String, Int> {
        val out = mutableMapOf<String, Int>()
        (s ?: "").split(";").forEach { pair ->
            val i = pair.indexOf('=')
            if (i > 0) {
                val k = pair.substring(0, i)
                val v = pair.substring(i + 1).toIntOrNull()
                if (v != null) out[k] = v
            }
        }
        return out
    }

    private fun mapToString(m: Map<String, Int>): String =
        m.entries.joinToString(";") { it.key + "=" + it.value }

    private fun historyToString(h: List<HistoryEntry>): String =
        h.takeLast(40).joinToString("\n") { it.day + "|" + it.mode + "|" + it.score + "|" + it.label }

    private fun fromHistory(s: String?): List<HistoryEntry> {
        if (s.isNullOrEmpty()) return emptyList()
        return s.split("\n").mapNotNull { line ->
            val parts = line.split("|")
            if (parts.size >= 4) HistoryEntry(parts[0], parts[1], parts[2].toIntOrNull() ?: 0, parts[3]) else null
        }
    }

    private fun sanitize(s: String): String = s.replace("|", "/").replace("\n", " ").trim()

    private fun fightsToString(f: List<FightEntry>): String =
        f.takeLast(60).joinToString("\n") { it.day + "|" + sanitize(it.opponent) + "|" + it.result + "|" + sanitize(it.note) }

    private fun fromFights(s: String?): List<FightEntry> {
        if (s.isNullOrEmpty()) return emptyList()
        return s.split("\n").mapNotNull { line ->
            val parts = line.split("|")
            if (parts.size >= 4) FightEntry(parts[0], parts[1], parts[2], parts[3]) else null
        }
    }

    private fun save(d: ProgressData) {
        val p = prefs ?: return
        p.edit()
            .putInt("xp", d.xp)
            .putString("lessons", d.lessons.joinToString(","))
            .putString("checks", d.checksDone.joinToString(","))
            .putString("timingBest", mapToString(d.timingBest))
            .putInt("timingRuns", d.timingRuns)
            .putInt("perfectTotal", d.perfectTotal)
            .putInt("bestPerfectStreak", d.bestPerfectStreak)
            .putInt("quizRuns", d.quizRuns)
            .putInt("quizBest", d.quizBest)
            .putInt("quizCorrectTotal", d.quizCorrectTotal)
            .putString("combosDone", d.combosDone.joinToString(","))
            .putInt("comboRuns", d.comboRuns)
            .putInt("scenarioBest", d.scenarioBest)
            .putInt("scenarioRuns", d.scenarioRuns)
            .putInt("counterRuns", d.counterRuns)
            .putInt("counterBest", d.counterBest)
            .putInt("finishRuns", d.finishRuns)
            .putInt("finishBest", d.finishBest)
            .putString("fightLog", fightsToString(d.fightLog))
            .putString("loadout", d.loadout.joinToString(","))
            .putString("ach", d.ach.joinToString(","))
            .putString("glossarySeen", d.glossarySeen.joinToString("||"))
            .putInt("streak", d.streak)
            .putString("lastDay", d.lastDay)
            .putString("dailyDay", d.dailyDay)
            .putBoolean("dailyDone", d.dailyDone)
            .putInt("dailyProgress", d.dailyProgress)
            .putInt("dailyCompleted", d.dailyCompleted)
            .putString("history", historyToString(d.history))
            .putInt("timerSeconds", d.timerSeconds)
            .putInt("labUses", d.labUses)
            .putBoolean("serverViewed", d.serverViewed)
            .putString("trialSteps", d.trialSteps.joinToString(","))
            .putBoolean("wemmbuEarned", d.wemmbuEarned)
            .putBoolean("soundOn", d.soundOn)
            .putBoolean("hapticsOn", d.hapticsOn)
            .putString("theme", d.theme)
            .putBoolean("notifOn", d.notifOn)
            .apply()
        appCtx?.let { WidgetUpdater.updateAll(it, d) }
    }

    private fun ensureDay(d: ProgressData): ProgressData {
        val day = today()
        return if (d.dailyDay != day) d.copy(dailyDay = day, dailyDone = false, dailyProgress = 0) else d
    }

    private fun touchStreak(d: ProgressData): ProgressData {
        val day = today()
        if (d.lastDay == day) return d
        val y = LocalDate.now().minusDays(1).toString()
        val newStreak = if (d.lastDay == y) d.streak + 1 else 1
        return d.copy(lastDay = day, streak = newStreak)
    }

    private fun applyAchievements(d: ProgressData): ProgressData {
        var cur = d
        while (true) {
            val newAch = mutableSetOf<String>()
            var xp = cur.xp
            for (a in Achievements.all) {
                if (a.id !in cur.ach) {
                    val ok = try { a.check(cur) } catch (e: Exception) { false }
                    if (ok) {
                        newAch.add(a.id)
                        xp += a.xp
                    }
                }
            }
            if (newAch.isEmpty()) return cur
            cur = cur.copy(ach = cur.ach + newAch, xp = xp)
        }
    }

    private fun update(block: (ProgressData) -> ProgressData) {
        var d = ensureDay(data)
        d = block(d)
        d = touchStreak(d)
        d = applyAchievements(d)
        data = d
        save(d)
    }

    private fun addHistory(d: ProgressData, mode: String, score: Int, label: String): ProgressData =
        d.copy(history = (d.history + HistoryEntry(today(), mode, score, label)).takeLast(40))

    private fun bumpDaily(d: ProgressData, key: String, amount: Int): ProgressData {
        val daily = dailyFor(LocalDate.now().toEpochDay())
        if (daily.key != key || d.dailyDone) return d
        val np = d.dailyProgress + amount
        return if (np >= daily.target) {
            d.copy(dailyProgress = np, dailyDone = true, dailyCompleted = d.dailyCompleted + 1, xp = d.xp + 120)
        } else {
            d.copy(dailyProgress = np)
        }
    }

    fun completeLesson(id: Int, xp: Int) {
        if (id in data.lessons) return
        update { d ->
            bumpDaily(addHistory(d.copy(xp = d.xp + xp, lessons = d.lessons + id), "Lesson", id, "Done"), "lesson", 1)
        }
    }

    fun completeCheck(lessonId: Int) {
        if (lessonId in data.checksDone) return
        update { d -> d.copy(xp = d.xp + 10, checksDone = d.checksDone + lessonId) }
    }

    fun recordTiming(modeKey: String, score: Int, perfects: Int, bestStreak: Int) {
        val pct = score / 10
        val grade = Ranks.forPercent(pct).label
        update { d ->
            val oldBest = d.timingBest[modeKey] ?: 0
            var nd = d.copy(
                xp = d.xp + maxOf(10, score / 10) + (if (score >= 900) 20 else 0),
                timingRuns = d.timingRuns + 1,
                perfectTotal = d.perfectTotal + perfects,
                bestPerfectStreak = maxOf(d.bestPerfectStreak, bestStreak),
                timingBest = d.timingBest + (modeKey to maxOf(oldBest, score))
            )
            nd = addHistory(nd, "Timing " + modeKey, score, grade)
            if (score >= 600) nd = bumpDaily(nd, "timing", 1)
            nd
        }
    }

    fun recordQuiz(correct: Int, total: Int) {
        val pct = if (total > 0) correct * 100 / total else 0
        val grade = Ranks.forPercent(pct).label
        update { d ->
            var nd = d.copy(
                xp = d.xp + correct * 3 + (if (pct >= 80) 15 else 0),
                quizRuns = d.quizRuns + 1,
                quizCorrectTotal = d.quizCorrectTotal + correct,
                quizBest = maxOf(d.quizBest, pct)
            )
            nd = addHistory(nd, "Quiz", pct, grade)
            if (correct >= 8) nd = bumpDaily(nd, "quiz", 1)
            nd
        }
    }

    fun recordCombo(id: String, score: Int) {
        val grade = Ranks.forPercent(score).label
        val first = id !in data.combosDone
        update { d ->
            var nd = d.copy(xp = d.xp + if (first) 15 else 5, comboRuns = d.comboRuns + 1, combosDone = d.combosDone + id)
            nd = addHistory(nd, "Combo", score, grade)
            nd = bumpDaily(nd, "combo", 1)
            nd
        }
    }

    fun recordScenario(pct: Int) {
        val grade = Ranks.forPercent(pct).label
        update { d ->
            var nd = d.copy(xp = d.xp + maxOf(5, pct / 2), scenarioRuns = d.scenarioRuns + 1, scenarioBest = maxOf(d.scenarioBest, pct))
            nd = addHistory(nd, "Scenario", pct, grade)
            if (pct >= 70) nd = bumpDaily(nd, "scenario", 1)
            nd
        }
    }

    fun recordCounter(pct: Int) {
        val grade = Ranks.forPercent(pct).label
        update { d ->
            var nd = d.copy(xp = d.xp + maxOf(5, pct / 2), counterRuns = d.counterRuns + 1, counterBest = maxOf(d.counterBest, pct))
            nd = addHistory(nd, "Counter", pct, grade)
            nd
        }
    }

    fun recordFinishCombo(pct: Int) {
        val grade = Ranks.forPercent(pct).label
        update { d ->
            var nd = d.copy(xp = d.xp + maxOf(5, pct / 2), finishRuns = d.finishRuns + 1, finishBest = maxOf(d.finishBest, pct))
            nd = addHistory(nd, "Finish the combo", pct, grade)
            nd
        }
    }

    fun recordFight(opponent: String, result: String, note: String) {
        update { d ->
            val entry = FightEntry(today(), sanitize(opponent), result, sanitize(note))
            addHistory(d.copy(xp = d.xp + 15, fightLog = d.fightLog + entry), "Fight " + result, 1, sanitize(opponent))
        }
    }

    fun saveLoadout(items: Set<String>) {
        update { d -> d.copy(loadout = items) }
    }

    fun recordLab() {
        update { d -> d.copy(labUses = d.labUses + 1) }
    }

    fun recordGlossary(term: String) {
        if (term in data.glossarySeen) return
        update { d -> d.copy(glossarySeen = d.glossarySeen + term) }
    }

    fun recordTimer(seconds: Int) {
        val minutes = seconds / 60
        update { d ->
            var nd = d.copy(xp = d.xp + minutes * 5, timerSeconds = d.timerSeconds + seconds)
            nd = addHistory(nd, "Practice timer", minutes, minutes.toString() + " min")
            if (minutes > 0) nd = bumpDaily(nd, "timer", minutes)
            nd
        }
    }

    fun recordServerViewed() {
        if (data.serverViewed) return
        update { d -> d.copy(serverViewed = true) }
    }

    fun markTrialStep(step: String) {
        update { d -> d.copy(trialSteps = d.trialSteps + step) }
    }

    fun canClaimWemmbu(): Boolean =
        data.xp >= Ranks.wemmbu.minXp && data.trialSteps.containsAll(listOf("join", "macesmp", "ask", "win"))

    fun claimWemmbu() {
        if (!canClaimWemmbu() || data.wemmbuEarned) return
        update { d -> addHistory(d.copy(wemmbuEarned = true), "Wemmbu", 100, "Earned") }
    }

    fun currentRank(): RankInfo = if (data.wemmbuEarned) Ranks.wemmbu else Ranks.forXp(data.xp)

    fun setSound(on: Boolean) {
        update { d -> d.copy(soundOn = on) }
    }

    fun setHaptics(on: Boolean) {
        update { d -> d.copy(hapticsOn = on) }
    }

    fun setTheme(key: String) {
        ThemeState.key = key
        update { d -> d.copy(theme = key) }
    }

    fun setNotif(on: Boolean) {
        update { d -> d.copy(notifOn = on) }
    }

    fun resetAll() {
        val theme = data.theme
        val sound = data.soundOn
        val haptics = data.hapticsOn
        prefs?.edit()?.clear()?.apply()
        data = ProgressData(theme = theme, soundOn = sound, hapticsOn = haptics)
        ThemeState.key = theme
        save(data)
    }
}
