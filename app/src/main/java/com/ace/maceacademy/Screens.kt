package com.ace.maceacademy

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate

@Composable
fun AppRoot() {
    var tab by remember { mutableStateOf("home") }
    var lessonId by remember { mutableStateOf<Int?>(null) }
    var showGlossary by remember { mutableStateOf(false) }
    var drill by remember { mutableStateOf<String?>(null) }
    var showServers by remember { mutableStateOf(false) }
    var showTrial by remember { mutableStateOf(false) }
    val inSub = lessonId != null || showGlossary || drill != null || showServers || showTrial
    BackHandler(enabled = inSub) {
        when {
            lessonId != null -> lessonId = null
            showGlossary -> showGlossary = false
            drill != null -> drill = null
            showServers -> showServers = false
            showTrial -> showTrial = false
        }
    }
    MaterialTheme(colorScheme = darkColorScheme(background = Palette.bg, surface = Palette.panel, primary = Palette.cyan, onBackground = Palette.text, onSurface = Palette.text)) {
        Column(Modifier.fillMaxSize().background(Palette.bg).statusBarsPadding()) {
            Box(Modifier.weight(1f).fillMaxWidth()) {
                val lid = lessonId
                val d = drill
                when {
                    lid != null -> LessonDetail(lid, { lessonId = null }, { lessonId = it })
                    showGlossary -> GlossaryScreen { showGlossary = false }
                    d != null -> DrillScreen(d) { drill = null }
                    showServers -> ServerScreen(onBack = { showServers = false }, onTrial = { showServers = false; showTrial = true })
                    showTrial -> WemmbuTrialScreen(onBack = { showTrial = false }, onServers = { showTrial = false; showServers = true })
                    else -> when (tab) {
                        "home" -> HomeScreen(onLesson = { lessonId = it }, onTab = { tab = it }, onDrill = { drill = it }, onServers = { showServers = true }, onTrial = { showTrial = true })
                        "learn" -> LearnScreen(onLesson = { lessonId = it }, onGlossary = { showGlossary = true })
                        "drills" -> DrillsHubScreen(onDrill = { drill = it }, onServers = { showServers = true }, onQuiz = { tab = "quiz" })
                        "quiz" -> QuizScreen(onHome = { tab = "home" })
                        "settings" -> SettingsScreen()
                        else -> MeScreen(onServers = { showServers = true }, onTrial = { showTrial = true }, onLesson = { lessonId = it })
                    }
                }
            }
            if (!inSub) BottomBar(tab) { tab = it }
        }
    }
}

@Composable
private fun BottomBar(current: String, onPick: (String) -> Unit) {
    val items = listOf(
        Triple("home", "grass", "HOME"), Triple("learn", "book", "LEARN"), Triple("drills", "mace", "DRILLS"),
        Triple("quiz", "trophy", "QUIZ"), Triple("me", "crown", "ME"), Triple("settings", "clock", "SETTINGS")
    )
    Row(Modifier.fillMaxWidth().background(Palette.panel).border(2.dp, Palette.border).navigationBarsPadding()) {
        for ((key, sprite, label) in items) {
            val active = key == current
            Column(
                Modifier.weight(1f).clickable { onPick(key) }.background(if (active) Palette.panel2 else Palette.panel).padding(vertical = 7.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PixelSprite(sprite, 24.dp)
                Spacer(Modifier.height(2.dp))
                SmallText(label, size = 8, color = if (active) Palette.cyan else Palette.textDim)
            }
        }
    }
}

@Composable
private fun ScreenScroll(content: @Composable () -> Unit) {
    Column(Modifier.fillMaxSize().background(Palette.bg).verticalScroll(rememberScrollState()).padding(14.dp)) {
        content()
        Spacer(Modifier.height(24.dp))
    }
}

private data class HotbarItem(val sprite: String, val name: String, val tip: String)

private val HOTBAR = listOf(
    HotbarItem("mace", "Mace", "6 DMG, 0.6 speed, 3 reach. Smash after falling more than 1.5 blocks."),
    HotbarItem("windCharge", "Wind Charge", "1 Breeze Rod = 4 charges. Aim at your feet for a ~6 block launch."),
    HotbarItem("elytra", "Elytra", "Dive to build fall distance. In Java, exit the glide before the smash."),
    HotbarItem("firework", "Firework", "Boosts elytra flight. Climb before an Ely Stun Slam Dive Bomb."),
    HotbarItem("axe", "Axe", "Hit a raised shield: 5 second crushing blow, no damage."),
    HotbarItem("shield", "Shield", "Blocks melee from the front after 0.25 s. Not fall damage."),
    HotbarItem("pearl", "Ender Pearl", "Teleport rotate. Costs 5 HP on landing."),
    HotbarItem("cobweb", "Cobweb", "Cancels fall damage and falling still counts for crits."),
    HotbarItem("water", "Water Bucket", "Any water cancels fall damage. The classic clutch.")
)

@Composable
fun HomeScreen(onLesson: (Int) -> Unit, onTab: (String) -> Unit, onDrill: (String) -> Unit, onServers: () -> Unit, onTrial: () -> Unit) {
    val data = ProgressStore.data
    val rank = ProgressStore.currentRank()
    val next = Ranks.next(data.xp)
    val progress: Float = if (rank.key == "wemmbu") 1f else {
        val max = next?.minXp ?: (rank.minXp + 1)
        ((data.xp - rank.minXp).toFloat() / (max - rank.minXp).coerceAtLeast(1)).coerceIn(0f, 1f)
    }
    var hotbarIdx by remember { mutableStateOf(0) }
    val daily = dailyFor(LocalDate.now().toEpochDay())
    ScreenScroll {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PixelSprite("grass", 30.dp)
                    Spacer(Modifier.width(8.dp))
                    TitleText("MACECRAFT", size = 26, color = Palette.gold)
                }
                Spacer(Modifier.height(3.dp))
                SmallText("JAVA 1.21+ MACE PVP ACADEMY", size = 10, color = Palette.cyan)
            }
            PixelSprite("mace", 52.dp)
        }
        Spacer(Modifier.height(12.dp))
        PixelPanel {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RankBlock(rank.key, 62.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    SmallText("RANK", size = 10, color = Palette.cyan)
                    TitleText(rank.label.uppercase(), size = 26, color = Color(rank.color))
                    SmallText(rank.blurb, size = 11)
                }
                Column(horizontalAlignment = Alignment.End) {
                    TitleText(data.xp.toString(), size = 18, color = Palette.gold)
                    SmallText("XP", size = 10)
                }
            }
            Spacer(Modifier.height(8.dp))
            HeartsRow(progress)
            Spacer(Modifier.height(6.dp))
            XpBar(progress = progress, level = data.xp / 100 + 1)
            Spacer(Modifier.height(4.dp))
            val line = when {
                rank.key == "wemmbu" -> "Top rank earned. Share the card and defend the title."
                data.xp >= Ranks.wemmbu.minXp && !data.wemmbuEarned -> "XP maxed. Beat the Wemmbu Trial: win a real fight on MaceSMP."
                next != null -> (next.minXp - data.xp).toString() + " XP to " + next.label + (if (next.key == "wemmbu") " (plus the MaceSMP fight)" else "")
                else -> ""
            }
            SmallText(line, size = 10)
        }
        Spacer(Modifier.height(10.dp))
        PixelPanel(padding = 10.dp) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                for (i in HOTBAR.indices) {
                    val it = HOTBAR[i]
                    Box(
                        Modifier.size(34.dp).background(if (i == hotbarIdx) Palette.panel2 else Palette.bg2).border(if (i == hotbarIdx) 2.dp else 1.dp, if (i == hotbarIdx) Palette.gold else Palette.border).clickable { hotbarIdx = i },
                        contentAlignment = Alignment.Center
                    ) { PixelSprite(it.sprite, 26.dp) }
                }
            }
            Spacer(Modifier.height(6.dp))
            TitleText(HOTBAR[hotbarIdx].name, size = 13, color = Palette.gold)
            BodyText(HOTBAR[hotbarIdx].tip, size = 12)
        }
        Spacer(Modifier.height(10.dp))
        PixelPanel(borderColor = if (data.dailyDone) Palette.cyan else Palette.border) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    SmallText("DAILY CHALLENGE", size = 10, color = Palette.cyan)
                    TitleText(daily.title, size = 15, color = if (data.dailyDone) Palette.cyan else Palette.gold)
                    BodyText(daily.desc, size = 12)
                }
                Column(horizontalAlignment = Alignment.End) {
                    TitleText(if (data.dailyDone) "DONE" else minOf(data.dailyProgress, daily.target).toString() + "/" + daily.target, size = 16, color = if (data.dailyDone) Palette.cyan else Palette.gold)
                    SmallText(if (data.dailyDone) "+120 XP" else daily.unit, size = 10)
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        val nextLesson = Lessons.nextUnfinished(data.lessons)
        PixelButton("CONTINUE: LESSON " + nextLesson.id + " - " + nextLesson.title, Modifier.fillMaxWidth(), Palette.cyan) { onLesson(nextLesson.id) }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PixelButton("TIMING DRILL", Modifier.weight(1f), Palette.border) { onDrill("timing") }
            PixelButton("SCENARIOS", Modifier.weight(1f), Palette.border) { onDrill("scenario") }
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PixelButton("SERVER: JACKPOTMC", Modifier.weight(1f), Palette.gold) { onServers() }
            PixelButton("WEMMBU TRIAL", Modifier.weight(1f), Palette.border) { onTrial() }
        }
        Spacer(Modifier.height(10.dp))
        PixelPanel(padding = 12.dp) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) { TitleText(data.streak.toString() + "d", size = 16, color = Palette.cyan); SmallText("STREAK", size = 8) }
                Column(horizontalAlignment = Alignment.CenterHorizontally) { TitleText(data.lessons.size.toString() + "/" + Lessons.all.size, size = 16, color = Palette.cyan); SmallText("LESSONS", size = 8) }
                Column(horizontalAlignment = Alignment.CenterHorizontally) { TitleText(data.ach.size.toString() + "/" + Achievements.all.size, size = 16, color = Palette.cyan); SmallText("ACHIEVEMENTS", size = 8) }
                Column(horizontalAlignment = Alignment.CenterHorizontally) { TitleText(data.quizBest.toString() + "%", size = 16, color = Palette.cyan); SmallText("QUIZ BEST", size = 8) }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PixelButton("LIBRARY", Modifier.weight(1f), Palette.border) { onTab("learn") }
            PixelButton("QUIZ", Modifier.weight(1f), Palette.border) { onTab("quiz") }
            PixelButton("COMBO DRILL", Modifier.weight(1f), Palette.border) { onDrill("combo") }
        }
    }
}

@Composable
fun LearnScreen(onLesson: (Int) -> Unit, onGlossary: () -> Unit) {
    val data = ProgressStore.data
    ScreenScroll {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                TitleText("LEARN", size = 24, color = Palette.cyan)
                SmallText("BASICS > SKILLS > ADVANCED > PVP MIND GAMES", size = 10)
            }
            PixelButton("GLOSSARY " + data.glossarySeen.size + "/" + GlossaryData.all.size, color = Palette.gold) { onGlossary() }
        }
        Spacer(Modifier.height(10.dp))
        PixelPanel(padding = 12.dp) {
            SmallText("COURSE PROGRESS", size = 10, color = Palette.cyan)
            TitleText(data.lessons.size.toString() + " / " + Lessons.all.size + " lessons complete", size = 16)
            XpBar(progress = data.lessons.size.toFloat() / Lessons.all.size, level = data.lessons.size)
        }
        Spacer(Modifier.height(10.dp))
        for (chapter in 0..3) {
            val lessons = Lessons.all.filter { it.chapter == chapter }
            val done = lessons.count { it.id in data.lessons }
            PixelPanel(borderColor = Palette.border, bracketColor = if (done == lessons.size) Palette.gold else Palette.cyan) {
                TitleText((chapter + 1).toString() + ". " + Chapters.names[chapter], size = 17, color = Palette.gold)
                SmallText(Chapters.subtitles[chapter], size = 11)
                SmallText(done.toString() + "/" + lessons.size + " done", size = 10, color = Palette.cyan)
                Spacer(Modifier.height(6.dp))
                for (l in lessons) {
                    val isDone = l.id in data.lessons
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 3.dp).background(Palette.bg2).border(1.dp, if (isDone) Palette.cyanDim else Palette.border).clickable { onLesson(l.id) }.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(28.dp).background(if (isDone) Palette.cyan else Palette.panel2).border(1.dp, Palette.border), contentAlignment = Alignment.Center) {
                            SmallText(if (isDone) "OK" else l.id.toString(), size = 9, color = if (isDone) Palette.bg else Palette.textDim)
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            TitleText(l.title, size = 14, color = if (isDone) Palette.cyan else Palette.text)
                            SmallText(l.tagline, size = 10)
                        }
                        SmallText("+" + l.xp, size = 10, color = Palette.gold)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
fun LessonDetail(lessonId: Int, onBack: () -> Unit, onNext: (Int) -> Unit) {
    val lesson = Lessons.byId(lessonId)
    val data = ProgressStore.data
    val isDone = lesson.id in data.lessons
    var picked by remember(lesson.id) { mutableStateOf(-1) }
    ScreenScroll {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PixelButton("BACK", color = Palette.border, onClick = onBack)
            Spacer(Modifier.width(10.dp))
            Column {
                SmallText("CHAPTER " + (lesson.chapter + 1) + " - " + Chapters.names[lesson.chapter], size = 10, color = Palette.cyan)
                SmallText("LESSON " + lesson.id + " OF " + Lessons.all.size, size = 10)
            }
        }
        Spacer(Modifier.height(8.dp))
        TitleText(lesson.title, size = 24, color = Palette.gold)
        Spacer(Modifier.height(4.dp))
        BodyText(lesson.tagline, size = 13, color = Palette.textDim)
        Spacer(Modifier.height(12.dp))
        for (block in lesson.blocks) {
            when (block) {
                is Block.P -> { BodyText(block.text, size = 14); Spacer(Modifier.height(10.dp)) }
                is Block.H -> { TitleText(block.text, size = 17, color = Palette.cyan); Spacer(Modifier.height(6.dp)) }
                is Block.B -> {
                    SmallText(block.title.uppercase(), size = 10, color = Palette.gold)
                    for (item in block.items) {
                        Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                            SmallText(">", size = 12, color = Palette.cyan, modifier = Modifier.width(16.dp))
                            BodyText(item, size = 13, modifier = Modifier.weight(1f))
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }
                is Block.Key -> {
                    PixelPanel(borderColor = Palette.goldDim, bracketColor = Palette.gold, padding = 12.dp) {
                        SmallText("KEY IDEA", size = 9, color = Palette.gold)
                        BodyText(block.text, size = 13, color = Palette.gold)
                    }
                    Spacer(Modifier.height(10.dp))
                }
                is Block.T -> {
                    PixelPanel(padding = 10.dp) {
                        Row(Modifier.fillMaxWidth()) { for (h in block.headers) SmallText(h.uppercase(), size = 9, color = Palette.cyan, modifier = Modifier.weight(1f)) }
                        Spacer(Modifier.height(4.dp))
                        for (row in block.rows) {
                            Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) { for (cell in row) BodyText(cell, size = 12, modifier = Modifier.weight(1f)) }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }
                is Block.Demo -> { DemoBox(block.kind); Spacer(Modifier.height(10.dp)) }
            }
        }
        PixelPanel(borderColor = Palette.cyanDim, bracketColor = Palette.cyan) {
            SmallText("QUICK CHECK  (+10 XP)", size = 10, color = Palette.cyan)
            Spacer(Modifier.height(6.dp))
            BodyText(lesson.check.q, size = 14)
            Spacer(Modifier.height(8.dp))
            for (i in lesson.check.options.indices) {
                val isPicked = picked == i
                val isCorrect = picked >= 0 && i == lesson.check.correct
                val border = when { isCorrect -> Palette.green; isPicked -> Palette.red; else -> Palette.border }
                Spacer(Modifier.height(5.dp))
                Box(Modifier.fillMaxWidth().background(Palette.panel2).border(2.dp, border).clickable(enabled = picked < 0) {
                    picked = i
                    if (i == lesson.check.correct) ProgressStore.completeCheck(lesson.id)
                }.padding(10.dp)) { BodyText(("ABCD")[i].toString() + ".  " + lesson.check.options[i], size = 13) }
            }
            if (picked >= 0) {
                Spacer(Modifier.height(8.dp))
                SmallText(if (picked == lesson.check.correct) "CORRECT" else "NOT QUITE", size = 12, color = if (picked == lesson.check.correct) Palette.green else Palette.red)
                BodyText(lesson.check.why, size = 13)
            }
        }
        Spacer(Modifier.height(10.dp))
        PixelButton(if (isDone) "COMPLETED" else "COMPLETE LESSON  +" + lesson.xp + " XP", Modifier.fillMaxWidth(), if (isDone) Palette.border else Palette.cyan, !isDone) {
            ProgressStore.completeLesson(lesson.id, lesson.xp)
        }
        Spacer(Modifier.height(8.dp))
        val nextLesson = Lessons.all.getOrNull(Lessons.all.indexOf(lesson) + 1)
        if (nextLesson != null) PixelButton("NEXT: LESSON " + nextLesson.id + " - " + nextLesson.title, Modifier.fillMaxWidth(), Palette.border) { onNext(nextLesson.id) }
    }
}

@Composable
fun GlossaryScreen(onBack: () -> Unit) {
    var query by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf<String?>(null) }
    val data = ProgressStore.data
    val filtered = GlossaryData.all.filter { query.isBlank() || it.term.contains(query, true) || it.def.contains(query, true) }
    ScreenScroll {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PixelButton("BACK", color = Palette.border, onClick = onBack)
            Spacer(Modifier.width(10.dp))
            Column {
                TitleText("GLOSSARY", size = 20, color = Palette.cyan)
                SmallText(data.glossarySeen.size.toString() + "/" + GlossaryData.all.size + " terms opened", size = 10)
            }
        }
        Spacer(Modifier.height(10.dp))
        Box(Modifier.fillMaxWidth().background(Palette.panel2).border(2.dp, Palette.border).padding(10.dp)) {
            if (query.isEmpty()) SmallText("Search terms...", size = 13)
            BasicTextField(value = query, onValueChange = { query = it }, textStyle = TextStyle(color = Palette.text, fontSize = 14.sp, fontFamily = FontFamily.Monospace), cursorBrush = SolidColor(Palette.cyan), modifier = Modifier.fillMaxWidth())
        }
        Spacer(Modifier.height(10.dp))
        for (term in filtered) {
            val open = expanded == term.term
            Column(
                Modifier.fillMaxWidth().padding(vertical = 3.dp).background(Palette.panel).border(1.5.dp, if (open) Palette.cyan else Palette.border).clickable {
                    if (open) expanded = null else { expanded = term.term; ProgressStore.recordGlossary(term.term) }
                }.padding(10.dp)
            ) {
                TitleText(term.term, size = 14, color = Palette.gold)
                if (open) { Spacer(Modifier.height(4.dp)); BodyText(term.def, size = 13) }
            }
        }
        if (filtered.isEmpty()) { Spacer(Modifier.height(10.dp)); SmallText("No terms match that search.", size = 12) }
    }
}
