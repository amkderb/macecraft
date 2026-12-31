package com.ace.maceacademy

import android.media.ToneGenerator
import androidx.compose.foundation.Canvas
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
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

data class TimingMode(val key: String, val label: String, val blocks: Double, val durationMs: Int, val perfectMs: Int, val goodMs: Int)

val TIMING_MODES = listOf(
    TimingMode("wood", "Wood", 4.0, 1700, 110, 260),
    TimingMode("stone", "Stone", 6.0, 1350, 90, 220),
    TimingMode("iron", "Iron", 8.0, 1050, 75, 180),
    TimingMode("diamond", "Diamond", 10.0, 800, 60, 150),
    TimingMode("netherite", "Netherite", 14.0, 600, 45, 115),
    TimingMode("wemmbu", "Wemmbu", 20.0, 430, 32, 85)
)

private fun Long.toColor(): Color = Color(this)

@Composable
fun TimingTrainer(onBack: () -> Unit) {
    var modeIdx by remember { mutableStateOf(0) }
    var started by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    var recorded by remember { mutableStateOf(false) }
    var attempt by remember { mutableStateOf(0) }
    var score by remember { mutableStateOf(0) }
    var perfects by remember { mutableStateOf(0) }
    var goods by remember { mutableStateOf(0) }
    var misses by remember { mutableStateOf(0) }
    var streak by remember { mutableStateOf(0) }
    var bestStreak by remember { mutableStateOf(0) }
    var elapsed by remember { mutableStateOf(0f) }
    var answered by remember { mutableStateOf(false) }
    var lastLabel by remember { mutableStateOf("") }
    var lastColor by remember { mutableStateOf(Palette.text) }
    val mode = TIMING_MODES[modeIdx]
    val haptic = LocalHapticFeedback.current

    fun resetRun() {
        attempt = 0; score = 0; perfects = 0; goods = 0; misses = 0; streak = 0; bestStreak = 0
        elapsed = 0f; answered = false; lastLabel = ""; finished = false; recorded = false; started = true
    }

    fun gradeTap() {
        if (!started || finished || answered) return
        answered = true
        if (ProgressStore.data.hapticsOn) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        Sfx.play(ToneGenerator.TONE_PROP_ACK)
        val delta = (elapsed - mode.durationMs).toInt()
        val a = abs(delta)
        if (a <= mode.perfectMs) {
            score += 100; perfects += 1; streak += 1; bestStreak = max(bestStreak, streak)
            lastLabel = "PERFECT  (" + (if (delta >= 0) "+" else "") + delta + " ms)"; lastColor = Palette.cyan
        } else if (a <= mode.goodMs) {
            score += 60; goods += 1; streak += 1; bestStreak = max(bestStreak, streak)
            lastLabel = "GOOD  (" + (if (delta >= 0) "+" else "") + delta + " ms)"; lastColor = Palette.gold
        } else {
            misses += 1; streak = 0
            lastLabel = (if (delta < 0) "EARLY  (" else "LATE  (") + (if (delta >= 0) "+" else "") + delta + " ms)"; lastColor = Palette.red
        }
    }

    LaunchedEffect(attempt, started) {
        if (!started) return@LaunchedEffect
        answered = false; elapsed = 0f; lastLabel = ""
        val startNanos = System.nanoTime()
        Sfx.play(ToneGenerator.TONE_PROP_BEEP)
        var cued = false
        while (started && !answered) {
            withFrameNanos { }
            elapsed = (System.nanoTime() - startNanos) / 1_000_000f
            if (!cued && elapsed > mode.durationMs * 0.72f) {
                cued = true
                Sfx.play(ToneGenerator.TONE_PROP_BEEP2)
            }
            if (elapsed > mode.durationMs + 320) {
                answered = true; misses += 1; streak = 0
                lastLabel = "MISS  (no swing)"; lastColor = Palette.red
                Sfx.play(ToneGenerator.TONE_PROP_NACK)
            }
        }
        if (started) {
            delay(820)
            if (attempt >= 9) { finished = true; started = false } else attempt += 1
        }
    }

    LaunchedEffect(finished) {
        if (finished && !recorded) {
            recorded = true
            ProgressStore.recordTiming(mode.key, score, perfects, bestStreak)
        }
    }

    Column(Modifier.fillMaxSize().background(Palette.bg).verticalScroll(rememberScrollState()).padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PixelButton("BACK", color = Palette.border, onClick = onBack)
            Spacer(Modifier.width(10.dp))
            TitleText("TIMING TRAINER", size = 18, color = Palette.cyan)
        }
        Spacer(Modifier.height(10.dp))
        if (!started && !finished) {
            PixelPanel {
                TitleText("TAP WHEN THE MACE REACHES THE TARGET", size = 14, color = Palette.gold)
                Spacer(Modifier.height(6.dp))
                BodyText("Each rep is a falling mace. Tap SMASH at the bottom of the fall. 10 reps per run. Difficulty changes fall height and speed. Sound cues: one at the start, one when the last stretch begins.")
                Spacer(Modifier.height(10.dp))
                SmallText("DIFFICULTY", size = 10, color = Palette.cyan)
                for (i in TIMING_MODES.indices) {
                    val m = TIMING_MODES[i]
                    Spacer(Modifier.height(4.dp))
                    PixelButton(m.label.uppercase() + "  |  " + m.blocks.toInt() + " blocks  |  " + m.durationMs + " ms" + if (i == modeIdx) "  <" else "", Modifier.fillMaxWidth(), if (i == modeIdx) Palette.gold else Palette.border) { modeIdx = i }
                }
                Spacer(Modifier.height(8.dp))
                SmallText("Perfect +/-" + mode.perfectMs + " ms   Good +/-" + mode.goodMs + " ms", size = 11)
                Spacer(Modifier.height(8.dp))
                PixelButton("START 10 REPS", Modifier.fillMaxWidth(), Palette.cyan) { resetRun() }
            }
        } else if (started) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                PixelChip(mode.label.uppercase())
                Spacer(Modifier.width(8.dp))
                SmallText("REP " + (attempt + 1) + "/10", size = 12)
                Spacer(Modifier.width(8.dp))
                SmallText("SCORE " + score, size = 12, color = Palette.gold)
                Spacer(Modifier.width(8.dp))
                SmallText("STREAK " + streak, size = 12, color = Palette.cyan)
            }
            Spacer(Modifier.height(8.dp))
            PixelPanel(padding = 10.dp) {
                Box(Modifier.fillMaxWidth()) {
                    Canvas(Modifier.fillMaxWidth().height(330.dp)) {
                        val w = size.width
                        val h = size.height
                        val groundY = h - 46f
                        drawRect(Color(0xFF0B1220))
                        for (i in 1..4) {
                            val gy = 12f + (groundY - 40f) * i / 4f
                            drawLine(Color(0xFF1A2A44), Offset(0f, gy), Offset(w, gy), 2f)
                            drawLine(Color(0xFF2B3F63), Offset(0f, gy), Offset(24f, gy), 2f)
                        }
                        drawRect(Color(0xFF1A2436), Offset(0f, groundY), Size(w, h - groundY))
                        drawLine(Palette.border, Offset(0f, groundY), Offset(w, groundY), 3f)
                        val tx = w / 2f
                        val sy = groundY - 40f
                        drawRect(Color(0xFF0B0F1A), Offset(tx - 24f, sy), Size(48f, 40f))
                        drawRect(Palette.red, Offset(tx - 20f, sy + 4f), Size(40f, 32f))
                        drawRect(Color(0xFF7A1E22), Offset(tx - 12f, sy + 10f), Size(7f, 7f))
                        drawRect(Color(0xFF7A1E22), Offset(tx + 5f, sy + 10f), Size(7f, 7f))
                        val by = groundY - 44f
                        drawLine(Palette.cyan, Offset(tx - 44f, by), Offset(tx - 30f, by), 3f)
                        drawLine(Palette.cyan, Offset(tx + 30f, by), Offset(tx + 44f, by), 3f)
                        val p = (elapsed / mode.durationMs).coerceIn(0f, 1.08f)
                        val my = 14f + (groundY - 82f) * p
                        drawRect(Color(0xFF7A5B3B), Offset(tx - 5f, my + 16f), Size(10f, 44f))
                        drawRect(Color(0xFF0B0F1A), Offset(tx - 22f, my - 6f), Size(44f, 28f))
                        drawRect(Color(0xFF9AA6B8), Offset(tx - 19f, my - 3f), Size(38f, 22f))
                        drawRect(Palette.cyan, Offset(tx - 9f, my + 2f), Size(18f, 10f))
                        if (answered && lastLabel.startsWith("PERFECT")) drawCircle(Palette.cyan, radius = 26f, center = Offset(tx, sy - 10f), style = Stroke(4f))
                        drawRect(Palette.border, size = size, style = Stroke(2f))
                    }
                    Column(Modifier.fillMaxSize().padding(8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            SmallText("FALL " + (mode.blocks * min(1f, elapsed / mode.durationMs)).roundToInt() + " blocks", size = 11, color = Palette.cyan)
                            SmallText("FULL DAMAGE: " + MaceMath.smashDamage(mode.blocks, 0, true).roundToInt() + " (crit)", size = 10)
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                TitleText(if (lastLabel.isEmpty()) "TAP AT THE BOTTOM OF THE FALL" else lastLabel, size = 16, color = if (lastLabel.isEmpty()) Palette.textDim else lastColor, modifier = Modifier.fillMaxWidth(), align = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                PixelButton("SMASH", Modifier.fillMaxWidth().height(62.dp), if (answered) Palette.border else Palette.cyan, !answered) { gradeTap() }
            }
            Spacer(Modifier.height(8.dp))
            SmallText("Perfect +100  |  Good +60  |  Miss 0", size = 11, modifier = Modifier.fillMaxWidth(), align = TextAlign.Center)
        } else {
            val pct = score / 10
            val grade = Ranks.forPercent(pct)
            PixelPanel(borderColor = grade.color.toColor(), bracketColor = grade.color.toColor()) {
                TitleText("RUN COMPLETE", size = 18, color = Palette.cyan)
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RankBlock(grade.key, 64.dp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        TitleText(grade.label.uppercase(), size = 26, color = grade.color.toColor())
                        SmallText("Timing " + mode.label, size = 11)
                    }
                }
                Spacer(Modifier.height(10.dp))
                TitleText(score.toString() + " / 1000   (" + pct + "%)", size = 20, color = Palette.gold)
                Spacer(Modifier.height(8.dp))
                BodyText("Perfect: " + perfects + "   Good: " + goods + "   Miss: " + misses)
                BodyText("Best streak: " + bestStreak)
                SmallText("Best on " + mode.label + ": " + (ProgressStore.data.timingBest[mode.key] ?: 0), size = 11)
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PixelButton("RETRY", Modifier.weight(1f), Palette.cyan) { resetRun() }
                    PixelButton("DIFFICULTY", Modifier.weight(1f), Palette.border) { finished = false }
                    PixelButton("BACK", Modifier.weight(1f), Palette.border, onClick = onBack)
                }
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
fun ComboTrainer(onBack: () -> Unit) {
    var comboId by remember { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxSize().background(Palette.bg).verticalScroll(rememberScrollState()).padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PixelButton("BACK", color = Palette.border, onClick = onBack)
            Spacer(Modifier.width(10.dp))
            TitleText("COMBO TRAINER", size = 18, color = Palette.cyan)
        }
        Spacer(Modifier.height(10.dp))
        val selected = comboId
        if (selected == null) {
            BodyText("Pick a combo. Its steps are shuffled; tap them in the right order.")
            Spacer(Modifier.height(10.dp))
            for (c in CombosData.all) {
                val done = c.id in ProgressStore.data.combosDone
                Spacer(Modifier.height(8.dp))
                PixelPanel(borderColor = if (done) Palette.cyanDim else Palette.border, padding = 12.dp) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            TitleText(c.name, size = 15, color = if (c.id == "ely_stun_slam") Palette.gold else Palette.text)
                            SmallText(c.tagline, size = 11)
                            SmallText(c.steps.size.toString() + " steps" + if (done) "  |  CLEARED" else "", size = 10, color = if (done) Palette.cyan else Palette.textDim)
                        }
                        PixelButton("PRACTICE", color = if (done) Palette.cyanDim else Palette.cyan) { comboId = c.id }
                    }
                }
            }
        } else {
            ComboPractice(CombosData.all.first { it.id == selected }) { comboId = null }
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun ComboPractice(combo: Combo, onLibrary: () -> Unit) {
    var shuffled by remember(combo.id) { mutableStateOf(combo.steps.shuffled()) }
    var built by remember(combo.id) { mutableStateOf(0) }
    var errors by remember(combo.id) { mutableStateOf(0) }
    var seconds by remember(combo.id) { mutableStateOf(0) }
    var done by remember(combo.id) { mutableStateOf(false) }
    var recorded by remember(combo.id) { mutableStateOf(false) }
    var feedback by remember(combo.id) { mutableStateOf("") }
    var finalScore by remember(combo.id) { mutableStateOf(0) }
    LaunchedEffect(combo.id, done) {
        if (!done && built == 0 && errors == 0) {
            while (!done) { delay(1000); seconds += 1 }
        }
    }
    fun tapStep(step: String) {
        if (done) return
        if (step == combo.steps[built]) {
            built += 1
            feedback = "OK: " + step
            if (built >= combo.steps.size) {
                done = true
                val sc = (100 - errors * 20 - max(0, seconds - combo.steps.size * 2) * 3).coerceIn(10, 100)
                finalScore = sc
                if (!recorded) { recorded = true; ProgressStore.recordCombo(combo.id, sc) }
            }
        } else {
            errors += 1
            feedback = "Wrong step. Next one is step " + (built + 1)
        }
    }
    fun restart() {
        shuffled = combo.steps.shuffled(); built = 0; errors = 0; seconds = 0
        done = false; recorded = false; feedback = ""; finalScore = 0
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        PixelButton("< LIBRARY", color = Palette.border, onClick = onLibrary)
        Spacer(Modifier.width(10.dp))
        TitleText(combo.name, size = 16, color = Palette.gold)
    }
    Spacer(Modifier.height(8.dp))
    SmallText(combo.tagline, size = 12)
    Spacer(Modifier.height(10.dp))
    PixelPanel(padding = 12.dp) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            SmallText("STEP " + (built + 1).coerceAtMost(combo.steps.size) + "/" + combo.steps.size, size = 12, color = Palette.cyan)
            SmallText("TIME " + seconds + "s   ERRORS " + errors, size = 12, color = if (errors == 0) Palette.gold else Palette.red)
        }
        Spacer(Modifier.height(8.dp))
        for (i in combo.steps.indices) {
            val reached = i < built
            val current = i == built && !done
            Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.width(22.dp).height(22.dp).background(if (reached) Palette.cyan else Palette.panel2).border(1.5.dp, if (current) Palette.gold else Palette.border), contentAlignment = Alignment.Center) {
                    SmallText((i + 1).toString(), size = 10, color = if (reached) Palette.bg else Palette.textDim)
                }
                Spacer(Modifier.width(8.dp))
                BodyText(if (reached) combo.steps[i] else if (current) "??? tap the next step" else "locked", size = 13, color = if (reached) Palette.text else if (current) Palette.gold else Palette.textDim)
            }
        }
        if (feedback.isNotEmpty()) SmallText(feedback, size = 11, color = if (feedback.startsWith("Wrong")) Palette.red else Palette.cyan)
    }
    Spacer(Modifier.height(10.dp))
    if (!done) {
        SmallText("TAP IN ORDER", size = 11, color = Palette.cyan)
        for (step in shuffled) {
            val used = combo.steps.indexOf(step) < built
            Spacer(Modifier.height(5.dp))
            PixelButton(step, Modifier.fillMaxWidth(), if (used) Palette.border else Palette.cyan, !used) { tapStep(step) }
        }
    } else {
        val grade = Ranks.forPercent(finalScore)
        PixelPanel(borderColor = grade.color.toColor(), bracketColor = grade.color.toColor()) {
            TitleText("COMBO CLEARED", size = 18, color = Palette.cyan)
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                RankBlock(grade.key, 54.dp)
                Spacer(Modifier.width(10.dp))
                Column {
                    TitleText(grade.label.uppercase(), size = 22, color = grade.color.toColor())
                    SmallText("Score " + finalScore + "  |  " + errors + " errors  |  " + seconds + "s", size = 11)
                }
            }
            Spacer(Modifier.height(8.dp))
            BodyText(combo.note)
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PixelButton("RETRY", Modifier.weight(1f), Palette.cyan) { restart() }
                PixelButton("LIBRARY", Modifier.weight(1f), Palette.border, onClick = onLibrary)
            }
        }
    }
}

@Composable
fun ScenarioTrainer(onBack: () -> Unit) {
    var runKey by remember { mutableStateOf(0) }
    val questions = remember(runKey) { ScenarioData.all.shuffled().take(8) }
    var idx by remember(runKey) { mutableStateOf(0) }
    var picked by remember(runKey) { mutableStateOf(-1) }
    var correctCount by remember(runKey) { mutableStateOf(0) }
    var finished by remember(runKey) { mutableStateOf(false) }
    var recorded by remember(runKey) { mutableStateOf(false) }
    LaunchedEffect(finished) {
        if (finished && !recorded) {
            recorded = true
            ProgressStore.recordScenario(if (questions.isNotEmpty()) correctCount * 100 / questions.size else 0)
        }
    }
    Column(Modifier.fillMaxSize().background(Palette.bg).verticalScroll(rememberScrollState()).padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PixelButton("BACK", color = Palette.border, onClick = onBack)
            Spacer(Modifier.width(10.dp))
            TitleText("SCENARIOS", size = 18, color = Palette.cyan)
        }
        Spacer(Modifier.height(10.dp))
        if (finished) {
            val pct = if (questions.isNotEmpty()) correctCount * 100 / questions.size else 0
            val grade = Ranks.forPercent(pct)
            PixelPanel(borderColor = grade.color.toColor(), bracketColor = grade.color.toColor()) {
                TitleText("RUN COMPLETE", size = 18, color = Palette.cyan)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RankBlock(grade.key, 60.dp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        TitleText(grade.label.uppercase(), size = 24, color = grade.color.toColor())
                        SmallText(correctCount.toString() + "/" + questions.size + " correct  (" + pct + "%)  |  best " + ProgressStore.data.scenarioBest + "%", size = 11)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PixelButton("NEW RUN", Modifier.weight(1f), Palette.cyan) { runKey += 1 }
                    PixelButton("BACK", Modifier.weight(1f), Palette.border, onClick = onBack)
                }
            }
        } else if (idx < questions.size) {
            val q = questions[idx]
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                SmallText("SCENARIO " + (idx + 1) + "/" + questions.size, size = 12, color = Palette.cyan)
                SmallText("CORRECT " + correctCount, size = 12, color = Palette.gold)
            }
            Spacer(Modifier.height(8.dp))
            PixelPanel {
                BodyText(q.q, size = 15)
                Spacer(Modifier.height(10.dp))
                for (i in q.options.indices) {
                    val isPicked = picked == i
                    val isCorrect = picked >= 0 && i == q.correct
                    val border = when { isCorrect -> Palette.green; isPicked -> Palette.red; else -> Palette.border }
                    Spacer(Modifier.height(6.dp))
                    Box(Modifier.fillMaxWidth().background(Palette.panel2).border(2.dp, border).clickable(enabled = picked < 0) { picked = i; if (i == q.correct) correctCount += 1 }.padding(10.dp)) {
                        BodyText(("ABCD")[i].toString() + ".  " + q.options[i], size = 13)
                    }
                }
                if (picked >= 0) {
                    Spacer(Modifier.height(10.dp))
                    SmallText(if (picked == q.correct) "CORRECT" else "NOT QUITE", size = 12, color = if (picked == q.correct) Palette.green else Palette.red)
                    Spacer(Modifier.height(4.dp))
                    BodyText(q.why, size = 13)
                    Spacer(Modifier.height(10.dp))
                    PixelButton(if (idx == questions.size - 1) "SEE RESULT" else "NEXT SCENARIO", Modifier.fillMaxWidth(), Palette.cyan) {
                        if (idx == questions.size - 1) finished = true else { idx += 1; picked = -1 }
                    }
                }
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
fun SmashLab(onBack: () -> Unit) {
    var blocks by remember { mutableStateOf(8) }
    var density by remember { mutableStateOf(0) }
    var breach by remember { mutableStateOf(0) }
    var crit by remember { mutableStateOf(true) }
    var armorIdx by remember { mutableStateOf(0) }
    var logged by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { if (!logged) { logged = true; ProgressStore.recordLab() } }
    val armor = MaceMath.ARMORS[armorIdx]
    val smash = MaceMath.isSmash(blocks.toDouble())
    val raw = MaceMath.smashDamage(blocks.toDouble(), density, crit)
    val final = MaceMath.finalDamage(raw, armor, breach)
    val killBlocks = MaceMath.blocksToKill(20.0, density, breach, armor, true)
    Column(Modifier.fillMaxSize().background(Palette.bg).verticalScroll(rememberScrollState()).padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PixelButton("BACK", color = Palette.border, onClick = onBack)
            Spacer(Modifier.width(10.dp))
            TitleText("DAMAGE CALCULATOR", size = 18, color = Palette.cyan)
        }
        Spacer(Modifier.height(4.dp))
        SmallText("Smash Lab: fall height to smash damage against armor and enchants. Java 1.21+.", size = 11)
        Spacer(Modifier.height(10.dp))
        PixelPanel {
            SmallText("FALL DISTANCE", size = 10, color = Palette.cyan)
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                PixelButton("-5", color = Palette.border) { blocks = max(1, blocks - 5) }
                Spacer(Modifier.width(4.dp))
                PixelButton("-1", color = Palette.border) { blocks = max(1, blocks - 1) }
                TitleText(blocks.toString() + " blocks", size = 18, modifier = Modifier.width(110.dp), align = TextAlign.Center)
                PixelButton("+1", color = Palette.border) { blocks = min(100, blocks + 1) }
                Spacer(Modifier.width(4.dp))
                PixelButton("+5", color = Palette.border) { blocks = min(100, blocks + 5) }
            }
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                for (v in listOf(3, 8, 10, 20, 30)) PixelButton(v.toString(), color = Palette.border) { blocks = v }
            }
        }
        Spacer(Modifier.height(8.dp))
        PixelPanel {
            SmallText("ENCHANTMENTS (Density and Breach are incompatible)", size = 10, color = Palette.cyan)
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                SmallText("Density", size = 12, modifier = Modifier.width(66.dp))
                PixelButton("-", color = Palette.border) { density = max(0, density - 1) }
                TitleText(density.toString(), size = 16, modifier = Modifier.width(28.dp), align = TextAlign.Center)
                PixelButton("+", color = Palette.border) { density = min(5, density + 1); if (density > 0) breach = 0 }
            }
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                SmallText("Breach", size = 12, modifier = Modifier.width(66.dp))
                PixelButton("-", color = Palette.border) { breach = max(0, breach - 1) }
                TitleText(breach.toString(), size = 16, modifier = Modifier.width(28.dp), align = TextAlign.Center)
                PixelButton("+", color = Palette.border) { breach = min(4, breach + 1); if (breach > 0) density = 0 }
            }
            Spacer(Modifier.height(6.dp))
            PixelButton(if (crit) "CRIT: ON (x1.5)" else "CRIT: OFF", color = if (crit) Palette.gold else Palette.border) { crit = !crit }
        }
        Spacer(Modifier.height(8.dp))
        PixelPanel {
            SmallText("TARGET ARMOR", size = 10, color = Palette.cyan)
            Spacer(Modifier.height(6.dp))
            val rows = MaceMath.ARMORS.chunked(4)
            for ((ri, row) in rows.withIndex()) {
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    for ((i, a) in row.withIndex()) {
                        val realIdx = ri * 4 + i
                        PixelButton(a.name, color = if (realIdx == armorIdx) Palette.gold else Palette.border) { armorIdx = realIdx }
                    }
                }
                Spacer(Modifier.height(5.dp))
            }
            SmallText("Armor points " + armor.points.toInt() + ", toughness " + armor.toughness.toInt() + ". Prot IV adds more reduction.", size = 10)
        }
        Spacer(Modifier.height(8.dp))
        PixelPanel(borderColor = if (final >= 20) Palette.gold else Palette.border, bracketColor = Palette.cyan) {
            TitleText("RESULT", size = 13, color = Palette.cyan)
            Spacer(Modifier.height(6.dp))
            if (!smash) {
                BodyText("Fall more than 1.5 blocks: no smash attack yet. Normal hit: " + (if (crit) 9 else 6) + " HP before armor.")
            } else {
                TitleText(String.format("%.1f", raw) + " raw  ->  " + String.format("%.1f", final) + " after armor", size = 16)
                Spacer(Modifier.height(4.dp))
                BodyText("That is " + String.format("%.1f", final / 2) + " hearts. " + armor.name + " blocks " + String.format("%.0f", MaceMath.armorReductionPercent(raw, armor, breach)) + "% of it.")
                Spacer(Modifier.height(4.dp))
                TitleText(if (final >= 20) "KILLS a 20 HP player" else "Does not kill a 20 HP player", size = 14, color = if (final >= 20) Palette.gold else Palette.textDim)
                Spacer(Modifier.height(4.dp))
                SmallText("Crit smash at " + (if (killBlocks > 0) killBlocks.toString() else "400+") + " blocks kills this target", size = 11, color = Palette.cyan)
                SmallText("Crit ready at " + String.format("%.2f", MaceMath.COOLDOWN_SECONDS * MaceMath.CRIT_READY_FRACTION) + " s after a swing (cooldown " + String.format("%.2f", MaceMath.COOLDOWN_SECONDS) + " s)", size = 10)
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
fun PracticeTimer(onBack: () -> Unit) {
    var preset by remember { mutableStateOf(5) }
    var remaining by remember { mutableStateOf(5 * 60) }
    var running by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    var recordedByTimer by remember { mutableStateOf(false) }
    LaunchedEffect(running) {
        if (running) {
            while (running && remaining > 0) { delay(1000); remaining -= 1 }
            if (remaining <= 0) { running = false; finished = true }
        }
    }
    LaunchedEffect(finished) {
        if (finished && !recordedByTimer) { recordedByTimer = true; ProgressStore.recordTimer(preset * 60) }
    }
    fun setPreset(minutes: Int) {
        preset = minutes; remaining = minutes * 60; running = false; finished = false; recordedByTimer = false
    }
    Column(Modifier.fillMaxSize().background(Palette.bg).verticalScroll(rememberScrollState()).padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PixelButton("BACK", color = Palette.border, onClick = onBack)
            Spacer(Modifier.width(10.dp))
            TitleText("PRACTICE TIMER", size = 18, color = Palette.cyan)
        }
        Spacer(Modifier.height(10.dp))
        PixelPanel {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                PixelSprite("clock", 56.dp)
                Spacer(Modifier.height(8.dp))
                TitleText(String.format("%02d:%02d", remaining / 60, remaining % 60), size = 40, color = if (remaining <= 10 && running) Palette.gold else Palette.text)
                Spacer(Modifier.height(6.dp))
                SmallText(if (finished) "SESSION COMPLETE  +" + preset * 5 + " XP" else if (running) "Stay in the app while it counts" else "Pick a length and start", size = 11, color = Palette.cyan)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (m in listOf(1, 3, 5, 10)) PixelButton(m.toString() + "m", color = if (preset == m) Palette.gold else Palette.border, enabled = !running) { setPreset(m) }
                }
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PixelButton(if (running) "PAUSE" else "START", Modifier.weight(1f), Palette.cyan, remaining > 0) { running = !running }
                    PixelButton("RESET", Modifier.weight(1f), Palette.border) { setPreset(preset) }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        PixelPanel {
            SmallText("TOTAL PRACTICE TIME", size = 10, color = Palette.cyan)
            Spacer(Modifier.height(4.dp))
            TitleText((ProgressStore.data.timerSeconds / 60).toString() + " minutes", size = 18)
            Spacer(Modifier.height(4.dp))
            SmallText("Completed sessions count for the daily challenge and XP.", size = 11)
        }
        Spacer(Modifier.height(20.dp))
    }
}
