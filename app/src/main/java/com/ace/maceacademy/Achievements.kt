package com.ace.maceacademy

data class Achiev(
    val id: String,
    val name: String,
    val desc: String,
    val xp: Int,
    val check: (ProgressData) -> Boolean
)

object Achievements {
    private fun chapterDone(d: ProgressData, chapter: Int): Boolean =
        Lessons.all.filter { it.chapter == chapter }.all { it.id in d.lessons }

    val all: List<Achiev> = listOf(
        Achiev("first_mace", "First Mace", "Finish lesson 1: How to Get a Mace.", 25) { 1 in it.lessons },
        Achiev("basics_done", "Basics Cleared", "Finish every lesson in Basics.", 40) { chapterDone(it, 0) },
        Achiev("skills_done", "Skill Tree", "Finish every lesson in Skills.", 40) { chapterDone(it, 1) },
        Achiev("advanced_done", "Advanced Combat", "Finish every lesson in Advanced.", 40) { chapterDone(it, 2) },
        Achiev("mind_done", "Mind Games", "Finish every lesson in PvP Mind Games.", 50) { chapterDone(it, 3) },
        Achiev("graduate", "Academy Graduate", "Finish all 20 lessons.", 100) { it.lessons.size >= Lessons.all.size },
        Achiev("checks_all", "Open Book", "Answer every lesson check question.", 50) { it.checksDone.size >= Lessons.all.size },
        Achiev("first_timing", "First Swing", "Finish a Timing Trainer run.", 20) { it.timingRuns >= 1 },
        Achiev("perfect_frame", "Perfect Frame", "Land a Perfect rep in the Timing Trainer.", 20) { it.perfectTotal >= 1 },
        Achiev("perfect_10", "Locked In", "Get a 10 perfect streak in one Timing run.", 50) { it.bestPerfectStreak >= 10 },
        Achiev("timing_iron", "Iron Timing", "Score 700+ on any Timing difficulty.", 40) { it.timingBest.values.any { v -> v >= 700 } },
        Achiev("timing_master", "Wemmbu Timing", "Score 700+ on the Wemmbu Timing difficulty.", 80) { (it.timingBest["wemmbu"] ?: 0) >= 700 },
        Achiev("quiz_first", "Quiz Rookie", "Finish a Quiz run.", 20) { it.quizRuns >= 1 },
        Achiev("quiz_sharp", "Sharp Mind", "Score 90% or more in a Quiz run.", 40) { it.quizBest >= 90 },
        Achiev("quiz_scholar", "Quiz Scholar", "Get 100 quiz answers right in total.", 50) { it.quizCorrectTotal >= 100 },
        Achiev("combo_first", "Combo Started", "Finish a combo in the Combo Trainer.", 20) { it.comboRuns >= 1 },
        Achiev("combo_artist", "Combo Artist", "Finish 8 different combos.", 50) { it.combosDone.size >= 8 },
        Achiev("final_skill", "Dive Bomber", "Finish the Ely Stun Slam Dive Bomb combo.", 60) { "ely_stun_slam" in it.combosDone },
        Achiev("scenario_first", "Read the Room", "Finish a Scenario Trainer run.", 20) { it.scenarioRuns >= 1 },
        Achiev("scenario_sharp", "Mind Reader", "Score 85% or more in the Scenario Trainer.", 40) { it.scenarioBest >= 85 },
        Achiev("counter_first", "Counter Ready", "Finish a Counter Trainer run.", 20) { it.counterRuns >= 1 },
        Achiev("counter_sharp", "Perfect Counter", "Score 85% or more in the Counter Trainer.", 40) { it.counterBest >= 85 },
        Achiev("finish_first", "Closer", "Finish a Finish the Combo run.", 20) { it.finishRuns >= 1 },
        Achiev("finish_sharp", "Combo Closer", "Score 90% or more in Finish the Combo.", 40) { it.finishBest >= 90 },
        Achiev("fight_first", "First Fight Logged", "Log a real fight in the Fight Log.", 20) { it.fightLog.isNotEmpty() },
        Achiev("fight_win", "Contender", "Log a win in the Fight Log.", 40) { it.fightLog.any { f -> f.result == "W" } },
        Achiev("loadout_saved", "Loaded Up", "Save a loadout in the Loadout Builder.", 20) { it.loadout.isNotEmpty() },
        Achiev("lab_rat", "Lab Rat", "Use the Smash Lab 10 times.", 20) { it.labUses >= 10 },
        Achiev("glossary_10", "Ten Terms", "Open 10 glossary terms.", 20) { it.glossarySeen.size >= 10 },
        Achiev("glossary_all", "Walking Wiki", "Open every glossary term.", 40) { it.glossarySeen.size >= GlossaryData.all.size },
        Achiev("daily_one", "Daily Grinder", "Complete a daily challenge.", 30) { it.dailyCompleted >= 1 },
        Achiev("daily_7", "Week of Dailies", "Complete 7 daily challenges.", 60) { it.dailyCompleted >= 7 },
        Achiev("streak_7", "Seven Day Streak", "Keep a 7 day practice streak.", 60) { it.streak >= 7 },
        Achiev("timer_10", "Focused Ten", "Practice for 10 minutes with the Practice Timer.", 30) { it.timerSeconds >= 600 },
        Achiev("server_scout", "Server Scout", "Open the JackpotMC server card.", 20) { it.serverViewed },
        Achiev("trial_started", "Trial Begun", "Start the Wemmbu Trial checklist.", 20) { it.trialSteps.isNotEmpty() },
        Achiev("rank_iron", "Iron Rank", "Reach Iron rank.", 30) { it.xp >= Ranks.all[2].minXp },
        Achiev("rank_diamond", "Diamond Rank", "Reach Diamond rank.", 40) { it.xp >= Ranks.all[3].minXp },
        Achiev("rank_netherite", "Netherite Rank", "Reach Netherite rank.", 50) { it.xp >= Ranks.all[4].minXp },
        Achiev("wemmbu", "Wemmbu", "Win a real mace fight on MaceSMP and claim the top rank.", 150) { it.wemmbuEarned }
    )
}
