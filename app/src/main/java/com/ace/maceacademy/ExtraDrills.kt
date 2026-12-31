package com.ace.maceacademy

import android.Manifest
import android.content.pm.PackageManager
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object Sfx {
    private var tone: ToneGenerator? = null
    fun play(type: Int) {
        if (!ProgressStore.data.soundOn) return
        try {
            if (tone == null) tone = ToneGenerator(AudioManager.STREAM_MUSIC, 70)
            tone?.startTone(type, 70)
        } catch (e: Exception) { }
    }
    fun release() {
        try { tone?.release() } catch (e: Exception) { }
        tone = null
    }
}

@Composable
private fun ExtraScroll(content: @Composable () -> Unit) {
    Column(Modifier.fillMaxSize().background(Palette.bg).verticalScroll(rememberScrollState()).padding(14.dp)) {
        content()
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun ChoiceList(options: List<String>, correct: Int, picked: Int, onPick: (Int) -> Unit) {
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
private fun ResultPanel(title: String, pct: Int, scoreText: String, bestText: String, onAgain: () -> Unit, onBack: () -> Unit) {
    val grade = Ranks.forPercent(pct)
    PixelPanel(borderColor = Color(grade.color), bracketColor = Color(grade.color)) {
        TitleText(title, size = 18, color = Palette.cyan)
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            RankBlock(grade.key, 56.dp)
            Spacer(Modifier.width(12.dp))
            Column {
                TitleText(grade.label.uppercase(), size = 24, color = Color(grade.color))
                SmallText(scoreText + "  |  " + bestText, size = 11)
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PixelButton("NEW RUN", modifier = Modifier.weight(1f), color = Palette.cyan) { onAgain() }
            PixelButton("BACK", modifier = Modifier.weight(1f), color = Palette.border, onClick = onBack)
        }
    }
}

@Composable
fun CounterTrainer(onBack: () -> Unit) {
    var runKey by remember { mutableStateOf(0) }
    val cues = remember(runKey) { CounterData.all.shuffled().take(8) }
    var idx by remember(runKey) { mutableStateOf(0) }
    var picked by remember(runKey) { mutableStateOf(-1) }
    var correct by remember(runKey) { mutableStateOf(0) }
    var finished by remember(runKey) { mutableStateOf(false) }
    var recorded by remember(runKey) { mutableStateOf(false) }
    LaunchedEffect(finished) {
        if (finished && !recorded) {
            recorded = true
            ProgressStore.recordCounter(if (cues.isNotEmpty()) correct * 100 / cues.size else 0)
        }
    }
    ExtraScroll {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PixelButton("BACK", color = Palette.border, onClick = onBack)
            Spacer(Modifier.width(10.dp))
            TitleText("COUNTER TRAINER", size = 18, color = Palette.cyan)
        }
        Spacer(Modifier.height(4.dp))
        SmallText("Read the move, pick the counter. 8 cues with explanations.", size = 11)
        Spacer(Modifier.height(10.dp))
        if (finished) {
            val pct = if (cues.isNotEmpty()) correct * 100 / cues.size else 0
            ResultPanel("RUN COMPLETE", pct, correct.toString() + "/" + cues.size + " correct (" + pct + "%)", "best " + ProgressStore.data.counterBest + "%", { runKey += 1 }, onBack)
        } else if (idx < cues.size) {
            val c = cues[idx]
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                SmallText("CUE " + (idx + 1) + "/" + cues.size, size = 12, color = Palette.cyan)
                SmallText("CORRECT " + correct, size = 12, color = Palette.gold)
            }
            Spacer(Modifier.height(8.dp))
            PixelPanel {
                BodyText(c.cue, size = 15)
                Spacer(Modifier.height(10.dp))
                ChoiceList(c.options, c.correct, picked) { i -> picked = i; if (i == c.correct) correct += 1 }
                if (picked >= 0) {
                    Spacer(Modifier.height(10.dp))
                    SmallText(if (picked == c.correct) "CORRECT" else "NOT QUITE", size = 12, color = if (picked == c.correct) Palette.green else Palette.red)
                    Spacer(Modifier.height(3.dp))
                    BodyText(c.why, size = 13)
                    Spacer(Modifier.height(10.dp))
                    PixelButton(if (idx == cues.size - 1) "SEE RESULT" else "NEXT CUE", modifier = Modifier.fillMaxWidth(), color = Palette.cyan) {
                        if (idx == cues.size - 1) finished = true else { idx += 1; picked = -1 }
                    }
                }
            }
        }
    }
}

@Composable
fun FinishComboTrainer(onBack: () -> Unit) {
    var runKey by remember { mutableStateOf(0) }
    val questions = remember(runKey) { buildFinishQuestions() }
    var idx by remember(runKey) { mutableStateOf(0) }
    var picked by remember(runKey) { mutableStateOf(-1) }
    var correct by remember(runKey) { mutableStateOf(0) }
    var finished by remember(runKey) { mutableStateOf(false) }
    var recorded by remember(runKey) { mutableStateOf(false) }
    LaunchedEffect(finished) {
        if (finished && !recorded) {
            recorded = true
            ProgressStore.recordFinishCombo(if (questions.isNotEmpty()) correct * 100 / questions.size else 0)
        }
    }
    ExtraScroll {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PixelButton("BACK", color = Palette.border, onClick = onBack)
            Spacer(Modifier.width(10.dp))
            TitleText("FINISH THE COMBO", size = 18, color = Palette.cyan)
        }
        Spacer(Modifier.height(4.dp))
        SmallText("See the combo so far, pick the next move. 8 rounds.", size = 11)
        Spacer(Modifier.height(10.dp))
        if (finished) {
            val pct = if (questions.isNotEmpty()) correct * 100 / questions.size else 0
            ResultPanel("RUN COMPLETE", pct, correct.toString() + "/" + questions.size + " correct (" + pct + "%)", "best " + ProgressStore.data.finishBest + "%", { runKey += 1 }, onBack)
        } else if (idx < questions.size) {
            val q = questions[idx]
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                SmallText("ROUND " + (idx + 1) + "/" + questions.size, size = 12, color = Palette.cyan)
                SmallText("CORRECT " + correct, size = 12, color = Palette.gold)
            }
            Spacer(Modifier.height(8.dp))
            PixelPanel {
                SmallText("COMBO: " + q.comboName, size = 10, color = Palette.gold)
                Spacer(Modifier.height(6.dp))
                for (i in q.shown.indices) {
                    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.width(22.dp).height(22.dp).background(Palette.cyan).border(1.dp, Palette.border), contentAlignment = Alignment.Center) {
                            SmallText((i + 1).toString(), size = 9, color = Palette.bg)
                        }
                        Spacer(Modifier.width(8.dp))
                        BodyText(q.shown[i], size = 13)
                    }
                }
                Spacer(Modifier.height(4.dp))
                TitleText("WHAT IS THE NEXT MOVE?", size = 13, color = Palette.cyan)
                Spacer(Modifier.height(6.dp))
                ChoiceList(q.options, q.correct, picked) { i -> picked = i; if (i == q.correct) correct += 1 }
                if (picked >= 0) {
                    Spacer(Modifier.height(10.dp))
                    SmallText(if (picked == q.correct) "CORRECT" else "THE NEXT MOVE WAS: " + q.answer, size = 12, color = if (picked == q.correct) Palette.green else Palette.red)
                    Spacer(Modifier.height(3.dp))
                    BodyText(q.note, size = 13)
                    Spacer(Modifier.height(10.dp))
                    PixelButton(if (idx == questions.size - 1) "SEE RESULT" else "NEXT ROUND", modifier = Modifier.fillMaxWidth(), color = Palette.cyan) {
                        if (idx == questions.size - 1) finished = true else { idx += 1; picked = -1 }
                    }
                }
            }
        }
    }
}

@Composable
private fun InputBox(value: String, hint: String, onChange: (String) -> Unit) {
    Box(Modifier.fillMaxWidth().background(Palette.panel2).border(1.5.dp, Palette.border).padding(8.dp)) {
        if (value.isEmpty()) SmallText(hint, size = 12)
        BasicTextField(
            value = value,
            onValueChange = onChange,
            textStyle = TextStyle(color = Palette.text, fontSize = 13.sp, fontFamily = FontFamily.Monospace),
            cursorBrush = SolidColor(Palette.cyan),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun FightLogScreen(onBack: () -> Unit) {
    val data = ProgressStore.data
    var opponent by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("W") }
    val wins = data.fightLog.count { it.result == "W" }
    val losses = data.fightLog.count { it.result == "L" }
    var winStreak = 0
    for (f in data.fightLog.reversed()) { if (f.result == "W") winStreak += 1 else break }
    ExtraScroll {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PixelButton("BACK", color = Palette.border, onClick = onBack)
            Spacer(Modifier.width(10.dp))
            TitleText("FIGHT LOG", size = 18, color = Palette.cyan)
        }
        Spacer(Modifier.height(10.dp))
        PixelPanel {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) { TitleText(wins.toString(), size = 20, color = Palette.green); SmallText("WINS", size = 9) }
                Column(horizontalAlignment = Alignment.CenterHorizontally) { TitleText(losses.toString(), size = 20, color = Palette.red); SmallText("LOSSES", size = 9) }
                Column(horizontalAlignment = Alignment.CenterHorizontally) { TitleText(winStreak.toString(), size = 20, color = Palette.gold); SmallText("WIN STREAK", size = 9) }
                Column(horizontalAlignment = Alignment.CenterHorizontally) { TitleText(data.fightLog.size.toString(), size = 20, color = Palette.cyan); SmallText("TOTAL", size = 9) }
            }
        }
        Spacer(Modifier.height(10.dp))
        PixelPanel {
            SmallText("LOG A REAL FIGHT  (+15 XP)", size = 10, color = Palette.cyan)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PixelButton("WIN", color = if (result == "W") Palette.green else Palette.border) { result = "W" }
                PixelButton("LOSS", color = if (result == "L") Palette.red else Palette.border) { result = "L" }
            }
            Spacer(Modifier.height(6.dp))
            SmallText("OPPONENT", size = 9, color = Palette.textDim)
            InputBox(opponent, "Name or nickname...") { opponent = it }
            Spacer(Modifier.height(6.dp))
            SmallText("NOTES", size = 9, color = Palette.textDim)
            InputBox(note, "What won or lost it...") { note = it }
            Spacer(Modifier.height(8.dp))
            PixelButton("SAVE FIGHT", modifier = Modifier.fillMaxWidth(), color = Palette.cyan, enabled = opponent.trim().isNotEmpty()) {
                ProgressStore.recordFight(opponent.trim(), result, note.trim())
                opponent = ""
                note = ""
            }
        }
        Spacer(Modifier.height(10.dp))
        PixelPanel(padding = 12.dp) {
            SmallText("HISTORY", size = 10, color = Palette.cyan)
            Spacer(Modifier.height(6.dp))
            if (data.fightLog.isEmpty()) {
                SmallText("No fights logged yet. Log your MaceSMP fights and your server bot fights.", size = 11)
            } else {
                for (f in data.fightLog.reversed()) {
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp).background(Palette.bg2).border(1.dp, Palette.border).padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.width(26.dp).height(26.dp).background(if (f.result == "W") Palette.green else Palette.red).border(1.dp, Palette.border), contentAlignment = Alignment.Center) {
                            SmallText(if (f.result == "W") "W" else "L", size = 11, color = Palette.bg)
                        }
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f)) {
                            TitleText(f.opponent.ifEmpty { "Unknown" }, size = 13, color = Palette.text)
                            if (f.note.isNotEmpty()) SmallText(f.note, size = 10)
                        }
                        SmallText(f.day, size = 9)
                    }
                }
            }
        }
    }
}

private val LOADOUT_ITEMS = listOf(
    "density" to "Density V", "breach" to "Breach IV", "windburst" to "Wind Burst III",
    "windcharges" to "Wind Charges", "elytra" to "Elytra + Fireworks", "riptide" to "Riptide Trident",
    "axe" to "Axe", "shield" to "Shield", "pearls" to "Ender Pearls",
    "cobweb" to "Cobweb", "water" to "Water Bucket", "boat" to "Boat"
)

private val LOADOUT_PRESETS = linkedMapOf(
    "Dive Bomber" to setOf("density", "windburst", "windcharges", "elytra", "axe", "water", "shield"),
    "Shield Breaker" to setOf("breach", "windcharges", "axe", "shield", "pearls", "cobweb", "water"),
    "Sky Aggro" to setOf("density", "windcharges", "elytra", "axe", "cobweb", "pearls")
)

@Composable
fun LoadoutBuilderScreen(onBack: () -> Unit) {
    var selected by remember { mutableStateOf(ProgressStore.data.loadout) }
    var savedMsg by remember { mutableStateOf("") }
    fun toggle(id: String) {
        selected = if (id in selected) selected - id else {
            val next = selected + id
            when (id) {
                "density" -> next - "breach"
                "breach" -> next - "density"
                else -> next
            }
        }
        savedMsg = ""
    }
    val hasLaunch = "windcharges" in selected || "elytra" in selected || "riptide" in selected
    val hasSafety = "water" in selected || "cobweb" in selected || "boat" in selected || "pearls" in selected
    val hasAxe = "axe" in selected
    val hasShield = "shield" in selected
    val hasWindburst = "windburst" in selected
    val hasOffense = "density" in selected || "breach" in selected
    var score = 20
    if (hasLaunch) score += 20
    if (hasAxe) score += 15
    if (hasSafety) score += 15
    if (hasOffense) score += 15
    if (hasShield) score += 5
    if (hasWindburst) score += 10
    val grade = Ranks.forPercent(score)
    val netherite = MaceMath.ARMORS.last()
    val smash10 = when {
        "density" in selected -> MaceMath.finalDamage(MaceMath.smashDamage(10.0, 5, true), netherite, 0)
        "breach" in selected -> MaceMath.finalDamage(MaceMath.smashDamage(10.0, 0, true), netherite, 4)
        else -> MaceMath.finalDamage(MaceMath.smashDamage(10.0, 0, true), netherite, 0)
    }
    ExtraScroll {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PixelButton("BACK", color = Palette.border, onClick = onBack)
            Spacer(Modifier.width(10.dp))
            TitleText("LOADOUT BUILDER", size = 18, color = Palette.cyan)
        }
        Spacer(Modifier.height(4.dp))
        SmallText("Build a mace fight loadout. Density and Breach lock each other.", size = 11)
        Spacer(Modifier.height(10.dp))
        PixelPanel(padding = 12.dp) {
            SmallText("PRESETS", size = 10, color = Palette.cyan)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for ((name, set) in LOADOUT_PRESETS) {
                    PixelButton(name, color = Palette.border) { selected = set; savedMsg = "" }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        PixelPanel(padding = 12.dp) {
            SmallText("ENCHANTMENT", size = 10, color = Palette.cyan)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (id in listOf("density", "breach", "windburst")) {
                    val label = LOADOUT_ITEMS.first { it.first == id }.second
                    PixelButton(label, color = if (id in selected) Palette.gold else Palette.border) { toggle(id) }
                }
            }
            Spacer(Modifier.height(10.dp))
            SmallText("MOVEMENT", size = 10, color = Palette.cyan)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (id in listOf("windcharges", "elytra", "riptide")) {
                    val label = LOADOUT_ITEMS.first { it.first == id }.second
                    PixelButton(label, color = if (id in selected) Palette.cyan else Palette.border) { toggle(id) }
                }
            }
            Spacer(Modifier.height(10.dp))
            SmallText("DEFENCE AND TOOLS", size = 10, color = Palette.cyan)
            Spacer(Modifier.height(6.dp))
            for (row in listOf(listOf("axe", "shield", "pearls"), listOf("cobweb", "water", "boat"))) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (id in row) {
                        val label = LOADOUT_ITEMS.first { it.first == id }.second
                        PixelButton(label, color = if (id in selected) Palette.cyan else Palette.border) { toggle(id) }
                    }
                }
                Spacer(Modifier.height(6.dp))
            }
        }
        Spacer(Modifier.height(8.dp))
        PixelPanel(borderColor = Color(grade.color), bracketColor = Palette.cyan) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RankBlock(grade.key, 54.dp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    SmallText("LOADOUT RATING", size = 10, color = Palette.cyan)
                    TitleText(grade.label.uppercase() + "  (" + score + "/100)", size = 18, color = Color(grade.color))
                }
            }
            Spacer(Modifier.height(6.dp))
            BodyText("10 block crit smash vs netherite: " + String.format("%.1f", smash10) + " HP (" + String.format("%.1f", smash10 / 2) + " hearts)", size = 12)
            Spacer(Modifier.height(4.dp))
            val notes = mutableListOf<String>()
            if (!hasLaunch) notes.add("No launcher: you cannot create your own smash height.")
            if (!hasAxe) notes.add("No axe: a raised shield blocks your smash with no answer.")
            if (!hasSafety) notes.add("No landing safety: a missed dive is a full fall.")
            if (!hasOffense) notes.add("No Density or Breach: 10 block crit smash drops vs netherite.")
            if (!hasWindburst) notes.add("No Wind Burst: no chained smashes after a hit.")
            if ("density" in selected) notes.add("Density V: raw damage, best on long falls.")
            if ("breach" in selected) notes.add("Breach IV: armor shred, best against full netherite.")
            if (notes.isEmpty()) notes.add("Everything covered: launch, shield break, landing safety, chained smashes.")
            for (n in notes) {
                Row(Modifier.padding(vertical = 2.dp)) {
                    SmallText(">", size = 11, color = Palette.gold, modifier = Modifier.width(14.dp))
                    BodyText(n, size = 12, modifier = Modifier.weight(1f))
                }
            }
            Spacer(Modifier.height(8.dp))
            PixelButton("SAVE LOADOUT", modifier = Modifier.fillMaxWidth(), color = Palette.cyan) {
                ProgressStore.saveLoadout(selected)
                savedMsg = "Loadout saved."
            }
            if (savedMsg.isNotEmpty()) SmallText(savedMsg, size = 11, color = Palette.green)
        }
    }
}

@Composable
fun SettingsScreen() {
    val ctx = LocalContext.current
    val data = ProgressStore.data
    var confirmReset by remember { mutableStateOf(false) }
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            ProgressStore.setNotif(true)
            DailyQuestion.schedule(ctx)
        }
    }
    ExtraScroll {
        TitleText("SETTINGS", size = 24, color = Palette.cyan)
        Spacer(Modifier.height(10.dp))
        PixelPanel {
            SmallText("FEEDBACK", size = 10, color = Palette.cyan)
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    TitleText("Sound cues", size = 14)
                    SmallText("Beeps in the Timing Trainer: start, get ready, hit.", size = 10)
                }
                PixelButton(if (data.soundOn) "ON" else "OFF", color = if (data.soundOn) Palette.cyan else Palette.border) { ProgressStore.setSound(!data.soundOn) }
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    TitleText("Haptics", size = 14)
                    SmallText("Vibrate on timing taps.", size = 10)
                }
                PixelButton(if (data.hapticsOn) "ON" else "OFF", color = if (data.hapticsOn) Palette.cyan else Palette.border) { ProgressStore.setHaptics(!data.hapticsOn) }
            }
        }
        Spacer(Modifier.height(8.dp))
        PixelPanel {
            SmallText("THEME", size = 10, color = Palette.cyan)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for ((key, label) in listOf("ink" to "INK", "emerald" to "EMERALD", "amethyst" to "AMETHYST")) {
                    PixelButton(label, color = if (data.theme == key) Palette.gold else Palette.border) { ProgressStore.setTheme(key) }
                }
            }
            Spacer(Modifier.height(6.dp))
            SmallText("Theme changes panel and accent colours. Pixel art stays the same.", size = 10)
        }
        Spacer(Modifier.height(8.dp))
        PixelPanel {
            SmallText("DAILY QUESTION NOTIFICATION", size = 10, color = Palette.cyan)
            Spacer(Modifier.height(6.dp))
            BodyText("One quiz question at 19:00 every day. Tap the notification to open the Quiz tab.", size = 12)
            Spacer(Modifier.height(8.dp))
            PixelButton(if (data.notifOn) "TURN OFF REMINDER" else "TURN ON REMINDER", color = if (data.notifOn) Palette.border else Palette.cyan) {
                if (data.notifOn) {
                    ProgressStore.setNotif(false)
                    DailyQuestion.cancel(ctx)
                } else {
                    val needsPerm = Build.VERSION.SDK_INT >= 33 && ctx.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                    if (needsPerm) permLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    else { ProgressStore.setNotif(true); DailyQuestion.schedule(ctx) }
                }
            }
            Spacer(Modifier.height(4.dp))
            SmallText(if (data.notifOn) "Reminder is on for 19:00 local time." else "Reminder is off.", size = 10)
        }
        Spacer(Modifier.height(8.dp))
        PixelPanel {
            SmallText("HOME SCREEN WIDGET", size = 10, color = Palette.cyan)
            Spacer(Modifier.height(6.dp))
            BodyText("Long-press your home screen > Widgets > MaceCraft to add the rank and streak widget. It updates when you earn XP.", size = 12)
        }
        Spacer(Modifier.height(8.dp))
        PixelPanel {
            SmallText("DATA", size = 10, color = Palette.cyan)
            Spacer(Modifier.height(6.dp))
            BodyText("Everything is stored on this phone. No account, works offline (only the server ping and the daily notification need network / alarm).", size = 12)
            Spacer(Modifier.height(8.dp))
            PixelButton(if (confirmReset) "TAP AGAIN TO WIPE ALL PROGRESS" else "RESET PROGRESS", modifier = Modifier.fillMaxWidth(), color = if (confirmReset) Palette.red else Palette.border) {
                if (confirmReset) { ProgressStore.resetAll(); confirmReset = false } else confirmReset = true
            }
        }
        Spacer(Modifier.height(8.dp))
        SmallText("MaceCraft 1.0  |  Java 1.21+ Mace PvP  |  Offline-first", size = 10, color = Palette.textDim, modifier = Modifier.fillMaxWidth(), align = TextAlign.Center)
    }
}
