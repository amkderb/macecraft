package com.ace.maceacademy

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

const val SERVER_ADDRESS = "play.jackpotmc.com"

@Composable
fun DrillScreen(drill: String, onBack: () -> Unit) {
    when (drill) {
        "timing" -> TimingTrainer(onBack)
        "combo" -> ComboTrainer(onBack)
        "scenario" -> ScenarioTrainer(onBack)
        "lab" -> SmashLab(onBack)
        "timer" -> PracticeTimer(onBack)
        "counter" -> CounterTrainer(onBack)
        "finish" -> FinishComboTrainer(onBack)
        "fightlog" -> FightLogScreen(onBack)
        "loadout" -> LoadoutBuilderScreen(onBack)
        else -> onBack()
    }
}

@Composable
private fun HubScroll(content: @Composable () -> Unit) {
    Column(Modifier.fillMaxSize().background(Palette.bg).verticalScroll(rememberScrollState()).padding(14.dp)) {
        content()
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun DrillCard(sprite: String, title: String, tag: String, desc: String, stat: String, onClick: () -> Unit) {
    PixelPanel(borderColor = Palette.border, bracketColor = Palette.cyan, padding = 12.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.background(Palette.panel2).border(1.5.dp, Palette.border).padding(7.dp)) { PixelSprite(sprite, 34.dp) }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                SmallText(tag, size = 9, color = Palette.gold)
                TitleText(title, size = 16)
                SmallText(stat, size = 9, color = Palette.cyan)
            }
            PixelButton("OPEN", color = Palette.cyan) { onClick() }
        }
        Spacer(Modifier.height(8.dp))
        BodyText(desc, size = 12, color = Palette.textDim)
    }
}

@Composable
fun DrillsHubScreen(onDrill: (String) -> Unit, onServers: () -> Unit, onQuiz: () -> Unit) {
    val data = ProgressStore.data
    val bestTiming: String = if (data.timingBest.isEmpty()) "-" else data.timingBest.maxByOrNull { it.value }?.let { it.value.toString() + " (" + it.key + ")" } ?: "-"
    HubScroll {
        TitleText("DRILLS", size = 24, color = Palette.cyan)
        SmallText("Tap-timing drills, scenario questions, counters and tools. Works offline.", size = 11)
        Spacer(Modifier.height(10.dp))
        DrillCard("mace", "Timing Trainer", "TAP TIMING", "10 falling maces per run. Tap SMASH at the bottom. Six difficulties from Wood to Wemmbu, with sound cues and haptics.", "Best: " + bestTiming + "  |  Runs: " + data.timingRuns + "  |  Perfects: " + data.perfectTotal) { onDrill("timing") }
        Spacer(Modifier.height(8.dp))
        DrillCard("shield", "Scenario Trainer", "SCENARIO QUESTIONS", "Real fight situations: dodge, shield, axe stun, dive bombs. 8 questions per run with explanations.", "Best: " + data.scenarioBest + "%  |  Runs: " + data.scenarioRuns) { onDrill("scenario") }
        Spacer(Modifier.height(8.dp))
        DrillCard("shield", "Counter Trainer", "RAPID COUNTERS", "8 fast cues: they raise a shield, they dive, they axe you. Pick the right counter.", "Best: " + data.counterBest + "%  |  Runs: " + data.counterRuns) { onDrill("counter") }
        Spacer(Modifier.height(8.dp))
        DrillCard("windCharge", "Combo Trainer", "SEQUENCE DRILL", "12 combos from the Wind Charge Opener to the Ely Stun Slam Dive Bomb. Tap the steps in order.", "Cleared: " + data.combosDone.size + "/" + CombosData.all.size) { onDrill("combo") }
        Spacer(Modifier.height(8.dp))
        DrillCard("windCharge", "Finish the Combo", "PICK THE NEXT MOVE", "See a combo up to the last step and pick the move that finishes it. 8 rounds.", "Best: " + data.finishBest + "%  |  Runs: " + data.finishRuns) { onDrill("finish") }
        Spacer(Modifier.height(8.dp))
        DrillCard("heavyCore", "Damage Calculator", "SMASH LAB", "Change fall height, Density, Breach, crit and armor. Exact Java 1.21 damage and kill height.", "Uses: " + data.labUses) { onDrill("lab") }
        Spacer(Modifier.height(8.dp))
        DrillCard("heavyCore", "Loadout Builder", "GEAR PLANNER", "Pick enchantment, movement and defence. Rate the kit, see the damage and gaps, save it.", "Saved pieces: " + data.loadout.size) { onDrill("loadout") }
        Spacer(Modifier.height(8.dp))
        DrillCard("trophy", "Fight Log", "WINS AND LOSSES", "Log every real fight: opponent, result, notes. Track your win streak.", "Fights: " + data.fightLog.size + "  |  Wins: " + data.fightLog.count { it.result == "W" }) { onDrill("fightlog") }
        Spacer(Modifier.height(8.dp))
        DrillCard("clock", "Practice Timer", "FOCUS", "1 to 10 minute sessions. Counts for the daily challenge and XP.", "Total: " + (data.timerSeconds / 60) + " minutes") { onDrill("timer") }
        Spacer(Modifier.height(8.dp))
        DrillCard("book", "Quiz Bank", "58 QUESTIONS", "Every mechanic from the Heavy Core to Wind Burst, with an explanation after every answer.", "Best: " + data.quizBest + "%  |  Correct: " + data.quizCorrectTotal) { onQuiz() }
        Spacer(Modifier.height(8.dp))
        DrillCard("grass", "JackpotMC Server", "REAL FIGHTS", "The only server in MaceCraft: play.jackpotmc.com. Live status, ping, MaceSMP steps.", "Wemmbu Trial: " + data.trialSteps.size + "/4" + if (data.wemmbuEarned) "  |  EARNED" else "") { onServers() }
    }
}

@Composable
private fun ScoreChoice(options: List<String>, correct: Int, picked: Int, onPick: (Int) -> Unit) {
    for (i in options.indices) {
        val isPicked = picked == i
        val isCorrect = picked >= 0 && i == correct
        val border = when { isCorrect -> Palette.green; isPicked -> Palette.red; else -> Palette.border }
        Spacer(Modifier.height(6.dp))
        Box(Modifier.fillMaxWidth().background(Palette.panel2).border(2.dp, border).clickable(enabled = picked < 0) { onPick(i) }.padding(10.dp)) {
            BodyText(("ABCD")[i].toString() + ".  " + options[i], size = 13)
        }
    }
}

@Composable
fun QuizScreen(onHome: () -> Unit) {
    var cat by remember { mutableStateOf("All") }
    var started by remember { mutableStateOf(false) }
    var questions by remember { mutableStateOf(listOf<QuizQ>()) }
    var idx by remember { mutableStateOf(0) }
    var picked by remember { mutableStateOf(-1) }
    var correct by remember { mutableStateOf(0) }
    var finished by remember { mutableStateOf(false) }
    var recorded by remember { mutableStateOf(false) }
    var wrongList by remember { mutableStateOf(listOf<QuizQ>()) }
    val data = ProgressStore.data
    fun startQuiz() {
        val pool = QuizData.all.filter { cat == "All" || it.cat == cat }
        questions = pool.shuffled().take(minOf(10, pool.size))
        idx = 0; picked = -1; correct = 0; finished = false; recorded = false; wrongList = emptyList(); started = true
    }
    LaunchedEffect(finished) {
        if (finished && !recorded) { recorded = true; ProgressStore.recordQuiz(correct, questions.size) }
    }
    HubScroll {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                TitleText("QUIZ", size = 24, color = Palette.cyan)
                SmallText("Mace mechanics, Java 1.21+, with explanations", size = 11)
            }
            PixelSprite("trophy", 40.dp)
        }
        Spacer(Modifier.height(10.dp))
        if (!started) {
            PixelPanel {
                SmallText("CATEGORY", size = 10, color = Palette.cyan)
                Spacer(Modifier.height(6.dp))
                for (row in QuizData.categories.chunked(3)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (c in row) PixelButton(c, color = if (cat == c) Palette.gold else Palette.border) { cat = c }
                    }
                    Spacer(Modifier.height(6.dp))
                }
                SmallText("10 questions per run, random order, from " + QuizData.all.size + " questions.", size = 11)
                Spacer(Modifier.height(10.dp))
                PixelButton("START QUIZ", Modifier.fillMaxWidth(), Palette.cyan) { startQuiz() }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) { TitleText(data.quizBest.toString() + "%", size = 16, color = Palette.cyan); SmallText("BEST", size = 9) }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) { TitleText(data.quizRuns.toString(), size = 16, color = Palette.cyan); SmallText("RUNS", size = 9) }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) { TitleText(data.quizCorrectTotal.toString(), size = 16, color = Palette.cyan); SmallText("CORRECT", size = 9) }
                }
            }
        } else if (finished) {
            val pct = if (questions.isNotEmpty()) correct * 100 / questions.size else 0
            val grade = Ranks.forPercent(pct)
            PixelPanel(borderColor = Color(grade.color), bracketColor = Color(grade.color)) {
                TitleText("QUIZ COMPLETE", size = 18, color = Palette.cyan)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RankBlock(grade.key, 60.dp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        TitleText(grade.label.uppercase(), size = 24, color = Color(grade.color))
                        SmallText(correct.toString() + "/" + questions.size + "  (" + pct + "%)", size = 12)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PixelButton("NEW QUIZ", Modifier.weight(1f), Palette.cyan) { started = false }
                    PixelButton("HOME", Modifier.weight(1f), Palette.border, onClick = onHome)
                }
            }
            if (wrongList.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                SmallText("REVIEW THE ONES YOU MISSED", size = 10, color = Palette.gold)
                for (q in wrongList) {
                    Spacer(Modifier.height(6.dp))
                    PixelPanel(padding = 10.dp) {
                        BodyText(q.q, size = 13)
                        SmallText("Answer: " + q.options[q.correct], size = 11, color = Palette.green)
                        SmallText(q.why, size = 11)
                    }
                }
            }
        } else if (idx < questions.size) {
            val q = questions[idx]
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                SmallText("QUESTION " + (idx + 1) + "/" + questions.size, size = 12, color = Palette.cyan)
                SmallText("CORRECT " + correct, size = 12, color = Palette.gold)
            }
            Spacer(Modifier.height(8.dp))
            PixelPanel {
                SmallText(q.cat.uppercase() + "  |  DIFFICULTY " + q.diff, size = 9, color = Palette.textDim)
                Spacer(Modifier.height(4.dp))
                BodyText(q.q, size = 15)
                Spacer(Modifier.height(10.dp))
                ScoreChoice(q.options, q.correct, picked) { i -> picked = i; if (i == q.correct) correct += 1 else wrongList = wrongList + q }
                if (picked >= 0) {
                    Spacer(Modifier.height(10.dp))
                    SmallText(if (picked == q.correct) "CORRECT" else "WRONG", size = 12, color = if (picked == q.correct) Palette.green else Palette.red)
                    Spacer(Modifier.height(3.dp))
                    BodyText(q.why, size = 13)
                    Spacer(Modifier.height(10.dp))
                    PixelButton(if (idx == questions.size - 1) "SEE RESULT" else "NEXT QUESTION", Modifier.fillMaxWidth(), Palette.cyan) {
                        if (idx == questions.size - 1) finished = true else { idx += 1; picked = -1 }
                    }
                }
            }
        }
    }
}

@Composable
fun MeScreen(onServers: () -> Unit, onTrial: () -> Unit, onLesson: (Int) -> Unit) {
    val ctx = LocalContext.current
    val data = ProgressStore.data
    val rank = ProgressStore.currentRank()
    var confirmReset by remember { mutableStateOf(false) }
    HubScroll {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TitleText("ME", size = 24, color = Palette.cyan, modifier = Modifier.weight(1f))
            PixelButton("SHARE RANK CARD", color = Palette.gold) {
                try { RankCard.share(ctx, ProgressStore.data, ProgressStore.currentRank()) }
                catch (e: Exception) { Toast.makeText(ctx, "Could not open the share sheet", Toast.LENGTH_SHORT).show() }
            }
        }
        Spacer(Modifier.height(10.dp))
        PixelPanel(borderColor = Color(rank.color), bracketColor = Palette.cyan) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RankBlock(rank.key, 70.dp)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    SmallText("CURRENT RANK", size = 10, color = Palette.cyan)
                    TitleText(rank.label.uppercase(), size = 28, color = Color(rank.color))
                    SmallText(rank.blurb, size = 11)
                }
                Column(horizontalAlignment = Alignment.End) {
                    TitleText(data.xp.toString(), size = 20, color = Palette.gold)
                    SmallText("XP", size = 10)
                }
            }
            Spacer(Modifier.height(8.dp))
            val next = Ranks.next(data.xp)
            val progress = if (rank.key == "wemmbu") 1f else {
                val max = next?.minXp ?: (rank.minXp + 1)
                ((data.xp - rank.minXp).toFloat() / (max - rank.minXp).coerceAtLeast(1)).coerceIn(0f, 1f)
            }
            HeartsRow(progress)
            Spacer(Modifier.height(6.dp))
            XpBar(progress, level = data.xp / 100 + 1)
            Spacer(Modifier.height(5.dp))
            SmallText(
                if (rank.key == "wemmbu") "Wemmbu. Earned on MaceSMP."
                else if (data.xp >= Ranks.wemmbu.minXp) "XP done. Win the Wemmbu Trial fight on MaceSMP to claim the top rank."
                else "Next rank: " + (next?.label ?: "") + " at " + (next?.minXp ?: data.xp) + " XP",
                size = 10
            )
            Spacer(Modifier.height(8.dp))
            PixelButton("OPEN WEMMBU TRIAL", Modifier.fillMaxWidth(), Palette.gold) { onTrial() }
        }
        Spacer(Modifier.height(10.dp))
        PixelPanel(padding = 12.dp) {
            SmallText("RANK LADDER", size = 10, color = Palette.cyan)
            Spacer(Modifier.height(6.dp))
            for (r in Ranks.all) {
                val unlocked = data.xp >= r.minXp && (r.key != "wemmbu" || data.wemmbuEarned)
                val current = rank.key == r.key
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 3.dp).background(if (current) Palette.panel2 else Palette.panel).border(if (current) 2.dp else 1.dp, if (current) Color(r.color) else Palette.border).padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RankBlock(r.key, 30.dp)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        TitleText(r.label.uppercase(), size = 13, color = if (unlocked) Color(r.color) else Palette.textDim)
                        SmallText(r.blurb, size = 9)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        SmallText(r.minXp.toString() + " XP", size = 10, color = Palette.gold)
                        SmallText(when { current -> "CURRENT"; r.key == "wemmbu" && !unlocked -> "XP + MaceSMP fight"; unlocked -> "UNLOCKED"; else -> "LOCKED" }, size = 8, color = if (unlocked) Palette.cyan else Palette.textDim)
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        PixelPanel(padding = 12.dp) {
            SmallText("STATS", size = 10, color = Palette.cyan)
            Spacer(Modifier.height(6.dp))
            val lines = listOf(
                "XP" to data.xp.toString(),
                "Day streak" to data.streak.toString(),
                "Lessons" to data.lessons.size.toString() + "/" + Lessons.all.size,
                "Timing" to data.timingRuns.toString() + " runs  |  " + data.perfectTotal + " perfects",
                "Quiz" to "best " + data.quizBest + "%  |  " + data.quizCorrectTotal + " correct",
                "Combos" to data.combosDone.size.toString() + "/" + CombosData.all.size,
                "Scenarios" to "best " + data.scenarioBest + "%",
                "Counters" to "best " + data.counterBest + "%",
                "Finish combo" to "best " + data.finishBest + "%",
                "Fights logged" to data.fightLog.size.toString() + "  (" + data.fightLog.count { it.result == "W" } + " wins)",
                "Practice timer" to (data.timerSeconds / 60).toString() + " minutes",
                "Daily challenges" to data.dailyCompleted.toString(),
                "Achievements" to data.ach.size.toString() + "/" + Achievements.all.size
            )
            for ((label, value) in lines) {
                Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                    SmallText(label, size = 11, modifier = Modifier.width(120.dp))
                    BodyText(value, size = 12, modifier = Modifier.weight(1f))
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        PixelPanel(padding = 12.dp) {
            SmallText("ACHIEVEMENTS", size = 10, color = Palette.cyan)
            Spacer(Modifier.height(6.dp))
            for (a in Achievements.all) {
                val got = a.id in data.ach
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 3.dp).background(if (got) Palette.panel2 else Palette.panel).border(1.dp, if (got) Palette.goldDim else Palette.border).padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.width(22.dp).height(22.dp).background(if (got) Palette.gold else Palette.bg2).border(1.dp, Palette.border), contentAlignment = Alignment.Center) {
                        SmallText(if (got) "*" else "", size = 12, color = Palette.bg)
                    }
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        TitleText(a.name, size = 12, color = if (got) Palette.gold else Palette.textDim)
                        SmallText(a.desc, size = 9)
                    }
                    SmallText("+" + a.xp, size = 9, color = if (got) Palette.cyan else Palette.textDim)
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        PixelPanel(padding = 12.dp) {
            SmallText("RECENT HISTORY", size = 10, color = Palette.cyan)
            Spacer(Modifier.height(6.dp))
            if (data.history.isEmpty()) SmallText("No runs yet. Finish a lesson or a drill and it shows here.", size = 11)
            else for (h in data.history.reversed().take(15)) {
                Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                    SmallText(h.day, size = 10, modifier = Modifier.width(86.dp))
                    BodyText(h.mode, size = 11, modifier = Modifier.weight(1f))
                    SmallText(h.score.toString() + " " + h.label, size = 10, color = Palette.gold)
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PixelButton("OPEN SERVER CARD", Modifier.weight(1f), Palette.gold) { onServers() }
            PixelButton("RESET PROGRESS", Modifier.weight(1f), if (confirmReset) Palette.red else Palette.border) {
                if (confirmReset) { ProgressStore.resetAll(); confirmReset = false } else confirmReset = true
            }
        }
    }
}

@Composable
fun ServerScreen(onBack: () -> Unit, onTrial: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf<ServerStatus?>(null) }
    var checking by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        ProgressStore.recordServerViewed()
        checking = true
        status = McPing.ping(SERVER_ADDRESS)
        checking = false
    }
    HubScroll {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PixelButton("BACK", color = Palette.border, onClick = onBack)
            Spacer(Modifier.width(10.dp))
            TitleText("SERVER", size = 20, color = Palette.cyan)
        }
        Spacer(Modifier.height(10.dp))
        PixelPanel(borderColor = Palette.goldDim, bracketColor = Palette.gold) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PixelSprite("grass", 40.dp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    TitleText("JACKPOTMC", size = 22, color = Palette.gold)
                    SmallText("MaceSMP is JackpotMC's mace-only mode", size = 11)
                }
            }
            Spacer(Modifier.height(8.dp))
            Box(Modifier.fillMaxWidth().background(Palette.panel2).border(2.dp, Palette.border).padding(10.dp)) {
                TitleText(SERVER_ADDRESS, size = 18, color = Palette.cyan)
            }
            Spacer(Modifier.height(8.dp))
            val s = status
            if (checking || s == null) {
                SmallText("Checking Java server status...", size = 12)
            } else if (s.online) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.width(10.dp).height(10.dp).background(Palette.green))
                    Spacer(Modifier.width(6.dp))
                    TitleText("ONLINE", size = 14, color = Palette.green)
                    Spacer(Modifier.width(8.dp))
                    SmallText(s.players.toString() + "/" + s.maxPlayers + " players  |  " + s.pingMs + " ms", size = 11, color = Palette.text)
                }
                SmallText("Version: " + s.version, size = 10)
                if (s.motd.isNotEmpty()) SmallText("MOTD: " + s.motd, size = 10)
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.width(10.dp).height(10.dp).background(Palette.red))
                    Spacer(Modifier.width(6.dp))
                    TitleText("OFFLINE OR UNREACHABLE", size = 13, color = Palette.red)
                }
                SmallText(s.error + ". Check your internet, or try again.", size = 10)
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PixelButton("PING AGAIN", Modifier.weight(1f), Palette.cyan, !checking) {
                    scope.launch { checking = true; status = McPing.ping(SERVER_ADDRESS); checking = false }
                }
                PixelButton("COPY ADDRESS", Modifier.weight(1f), Palette.gold) {
                    try {
                        val cm = ctx.getSystemService(ClipboardManager::class.java)
                        cm.setPrimaryClip(ClipData.newPlainText("JackpotMC server address", SERVER_ADDRESS))
                        Toast.makeText(ctx, "Copied " + SERVER_ADDRESS, Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) { Toast.makeText(ctx, "Could not copy", Toast.LENGTH_SHORT).show() }
                }
            }
            Spacer(Modifier.height(8.dp))
            PixelButton("COPY AND OPEN GAME", Modifier.fillMaxWidth(), Palette.cyan) {
                try {
                    val cm = ctx.getSystemService(ClipboardManager::class.java)
                    cm.setPrimaryClip(ClipData.newPlainText("JackpotMC server address", SERVER_ADDRESS))
                } catch (e: Exception) { }
                var opened = false
                for (pkg in listOf("net.kdt.pojavlaunch", "com.tungsten.fcl", "com.movtery.zalithlauncher")) {
                    try {
                        val i = ctx.packageManager.getLaunchIntentForPackage(pkg)
                        if (i != null) { i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); ctx.startActivity(i); opened = true; break }
                    } catch (e: Exception) { }
                }
                if (!opened) Toast.makeText(ctx, "Address copied. Java Minecraft: Multiplayer > Add Server, paste, Join.", Toast.LENGTH_LONG).show()
            }
        }
        Spacer(Modifier.height(10.dp))
        PixelPanel(padding = 12.dp) {
            SmallText("HOW TO JOIN AND FIGHT", size = 10, color = Palette.cyan)
            Spacer(Modifier.height(6.dp))
            val steps = listOf(
                "Launch Minecraft Java Edition (1.21+ is best for mace fights).",
                "Multiplayer > Add Server > Server Address: play.jackpotmc.com > Done > Join.",
                "On JackpotMC, go to the MaceSMP mode (the mace-only mode).",
                "Ask another player for a real mace fight. Pick someone who knows how to fight.",
                "Win the fight, then open the Wemmbu Trial and mark it done."
            )
            for ((i, text) in steps.withIndex()) {
                Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                    Box(Modifier.width(22.dp).height(22.dp).background(Palette.panel2).border(1.5.dp, Palette.gold), contentAlignment = Alignment.Center) {
                        SmallText((i + 1).toString(), size = 10, color = Palette.gold)
                    }
                    Spacer(Modifier.width(8.dp))
                    BodyText(text, size = 12, modifier = Modifier.weight(1f))
                }
            }
            Spacer(Modifier.height(8.dp))
            PixelButton("OPEN WEMMBU TRIAL", Modifier.fillMaxWidth(), Palette.gold) { onTrial() }
        }
        Spacer(Modifier.height(10.dp))
        PixelPanel(padding = 12.dp) {
            SmallText("GOOD TO KNOW", size = 10, color = Palette.cyan)
            BodyText("JackpotMC is a public third-party server. MaceCraft only pings it and shows the address; it cannot host or control the server. The only server listed here is play.jackpotmc.com.", size = 12)
        }
    }
}

@Composable
fun WemmbuTrialScreen(onBack: () -> Unit, onServers: () -> Unit) {
    val ctx = LocalContext.current
    val data = ProgressStore.data
    val steps = listOf(
        Triple("join", "Join JackpotMC", "Connect to play.jackpotmc.com in Minecraft Java."),
        Triple("macesmp", "Go to MaceSMP", "Enter JackpotMC's mace-only mode, MaceSMP."),
        Triple("ask", "Ask for a real mace fight", "Ask another player (someone who knows how to fight) for a mace fight."),
        Triple("win", "Win the fight", "Beat them in the MaceSMP fight. That is the Wemmbu test.")
    )
    val canClaim = ProgressStore.canClaimWemmbu() && !data.wemmbuEarned
    HubScroll {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PixelButton("BACK", color = Palette.border, onClick = onBack)
            Spacer(Modifier.width(10.dp))
            TitleText("WEMMBU TRIAL", size = 20, color = Palette.gold)
        }
        Spacer(Modifier.height(10.dp))
        PixelPanel(borderColor = Palette.gold, bracketColor = Palette.gold) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PixelSprite("crown", 44.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    SmallText("TOP RANK", size = 10, color = Palette.cyan)
                    TitleText("WEMMBU", size = 30, color = Palette.gold)
                    SmallText("The highest rank. Not given for XP alone.", size = 11)
                }
            }
            Spacer(Modifier.height(10.dp))
            BodyText("Wemmbu is earned with a real mace fight: join JackpotMC, go to MaceSMP, ask another player for a real mace fight, and win it. Then claim the rank here.", size = 13)
            Spacer(Modifier.height(10.dp))
            SmallText("XP REQUIREMENT", size = 10, color = Palette.cyan)
            XpBar(progress = (data.xp.toFloat() / Ranks.wemmbu.minXp).coerceIn(0f, 1f), level = data.xp)
            SmallText(
                if (data.xp >= Ranks.wemmbu.minXp) "XP requirement met (" + data.xp + "/" + Ranks.wemmbu.minXp + ")"
                else (Ranks.wemmbu.minXp - data.xp).toString() + " more XP needed (have " + data.xp + "/" + Ranks.wemmbu.minXp + ")",
                size = 11, color = if (data.xp >= Ranks.wemmbu.minXp) Palette.green else Palette.gold
            )
        }
        Spacer(Modifier.height(10.dp))
        PixelPanel(padding = 12.dp) {
            SmallText("CHECKLIST", size = 10, color = Palette.cyan)
            Spacer(Modifier.height(6.dp))
            for ((key, title, desc) in steps) {
                val done = key in data.trialSteps
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 3.dp).background(if (done) Palette.panel2 else Palette.panel).border(1.5.dp, if (done) Palette.cyan else Palette.border).padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.width(24.dp).height(24.dp).background(if (done) Palette.cyan else Palette.bg2).border(1.dp, Palette.border), contentAlignment = Alignment.Center) {
                        SmallText(if (done) "OK" else "", size = 9, color = Palette.bg)
                    }
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        TitleText(title, size = 13, color = if (done) Palette.cyan else Palette.text)
                        SmallText(desc, size = 10)
                    }
                    Spacer(Modifier.width(6.dp))
                    PixelButton(if (done) "DONE" else "MARK", color = if (done) Palette.border else Palette.gold, enabled = !done) { ProgressStore.markTrialStep(key) }
                }
            }
            Spacer(Modifier.height(8.dp))
            PixelButton("OPEN JACKPOTMC SERVER CARD", Modifier.fillMaxWidth(), Palette.gold) { onServers() }
        }
        Spacer(Modifier.height(10.dp))
        if (data.wemmbuEarned) {
            PixelPanel(borderColor = Palette.gold, bracketColor = Palette.gold) {
                TitleText("WEMMBU EARNED", size = 22, color = Palette.gold)
                BodyText("The top rank is yours. Share the rank card.", size = 13)
                Spacer(Modifier.height(8.dp))
                PixelButton("SHARE RANK CARD", Modifier.fillMaxWidth(), Palette.gold) {
                    try { RankCard.share(ctx, ProgressStore.data, ProgressStore.currentRank()) }
                    catch (e: Exception) { Toast.makeText(ctx, "Could not open the share sheet", Toast.LENGTH_SHORT).show() }
                }
            }
        } else {
            PixelPanel(borderColor = if (canClaim) Palette.gold else Palette.border) {
                TitleText(if (canClaim) "ALL REQUIREMENTS MET" else "KEEP GOING", size = 16, color = if (canClaim) Palette.gold else Palette.textDim)
                SmallText(
                    when {
                        data.xp < Ranks.wemmbu.minXp && data.trialSteps.size < 4 -> "Need " + (Ranks.wemmbu.minXp - data.xp) + " XP and " + (4 - data.trialSteps.size) + " checklist steps."
                        data.xp < Ranks.wemmbu.minXp -> "Need " + (Ranks.wemmbu.minXp - data.xp) + " more XP. Checklist done."
                        else -> "Need " + (4 - data.trialSteps.size) + " more checklist steps."
                    }, size = 11
                )
                Spacer(Modifier.height(8.dp))
                PixelButton("CLAIM WEMMBU RANK", Modifier.fillMaxWidth(), Palette.gold, canClaim) { ProgressStore.claimWemmbu() }
            }
        }
        Spacer(Modifier.height(10.dp))
        PixelPanel(padding = 12.dp) {
            SmallText("PRACTICE BOTS (OPTIONAL)", size = 10, color = Palette.cyan)
            BodyText("The Mace Arena server kit (separate repo) runs easy, medium and hard mace bots on a Paper 1.21 server you host yourself with one script. It is for practice only: the Wemmbu rank still needs the real MaceSMP fight on JackpotMC.", size = 12)
        }
    }
}
