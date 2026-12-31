package com.ace.macecraft.desktop

import com.ace.maceacademy.Block
import com.ace.maceacademy.Chapters
import com.ace.maceacademy.CombosData
import com.ace.maceacademy.CounterData
import com.ace.maceacademy.GlossaryData
import com.ace.maceacademy.Lesson
import com.ace.maceacademy.Lessons
import com.ace.maceacademy.MaceMath
import com.ace.maceacademy.QuizData
import com.ace.maceacademy.Ranks
import com.ace.maceacademy.ScenarioData
import java.awt.BorderLayout
import java.awt.Color
import java.awt.Component
import java.awt.Dimension
import java.awt.FlowLayout
import java.awt.Font
import java.awt.Graphics
import java.awt.Graphics2D
import java.awt.GridLayout
import java.awt.RenderingHints
import java.awt.event.ActionEvent
import java.awt.event.ActionListener
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.Properties
import javax.swing.AbstractAction
import javax.swing.BorderFactory
import javax.swing.Box
import javax.swing.BoxLayout
import javax.swing.JButton
import javax.swing.JCheckBox
import javax.swing.JComboBox
import javax.swing.JComponent
import javax.swing.JFrame
import javax.swing.JLabel
import javax.swing.JOptionPane
import javax.swing.JPanel
import javax.swing.JScrollPane
import javax.swing.JSpinner
import javax.swing.JTabbedPane
import javax.swing.JTextField
import javax.swing.KeyStroke
import javax.swing.SpinnerNumberModel
import javax.swing.SwingUtilities
import javax.swing.Timer
import javax.swing.UIManager
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.random.Random

object Col {
    val bg = Color(0x07, 0x0C, 0x17)
    val bg2 = Color(0x0B, 0x12, 0x20)
    val panel = Color(0x0F, 0x1B, 0x2E)
    val panel2 = Color(0x14, 0x23, 0x3B)
    val border = Color(0x2B, 0x3F, 0x63)
    val cyan = Color(0x4A, 0xED, 0xD9)
    val cyanDim = Color(0x1E, 0x8F, 0xA6)
    val gold = Color(0xFF, 0xD5, 0x4A)
    val text = Color(0xE8, 0xEE, 0xF7)
    val textDim = Color(0x9A, 0xA6, 0xB8)
    val red = Color(0xE5, 0x48, 0x4D)
    val green = Color(0x5D, 0xBB, 0x63)
}

object Save {
    private val dir = File(System.getProperty("user.home"), ".macecraft")
    private val file = File(dir, "progress.properties")

    var xp = 0
    val lessonsDone = mutableSetOf<Int>()
    val combosDone = mutableSetOf<String>()
    var quizRuns = 0
    var quizBest = 0
    var timingRuns = 0
    var timingBest = 0
    var scenarioRuns = 0
    var scenarioBest = 0
    var counterRuns = 0
    var counterBest = 0
    var onChange: () -> Unit = {}

    fun load() {
        if (!file.exists()) return
        val p = Properties()
        try {
            FileInputStream(file).use { p.load(it) }
        } catch (e: Exception) {
            return
        }
        xp = p.getProperty("xp", "0").toIntOrNull() ?: 0
        lessonsDone.clear()
        for (s in p.getProperty("lessons", "").split(",")) {
            val v = s.trim().toIntOrNull()
            if (v != null) lessonsDone.add(v)
        }
        combosDone.clear()
        for (s in p.getProperty("combos", "").split(",")) {
            if (s.isNotEmpty()) combosDone.add(s)
        }
        quizRuns = p.getProperty("quizRuns", "0").toIntOrNull() ?: 0
        quizBest = p.getProperty("quizBest", "0").toIntOrNull() ?: 0
        timingRuns = p.getProperty("timingRuns", "0").toIntOrNull() ?: 0
        timingBest = p.getProperty("timingBest", "0").toIntOrNull() ?: 0
        scenarioRuns = p.getProperty("scenarioRuns", "0").toIntOrNull() ?: 0
        scenarioBest = p.getProperty("scenarioBest", "0").toIntOrNull() ?: 0
        counterRuns = p.getProperty("counterRuns", "0").toIntOrNull() ?: 0
        counterBest = p.getProperty("counterBest", "0").toIntOrNull() ?: 0
    }

    fun save() {
        try {
            dir.mkdirs()
            val p = Properties()
            p.setProperty("xp", xp.toString())
            p.setProperty("lessons", lessonsDone.joinToString(","))
            p.setProperty("combos", combosDone.joinToString(","))
            p.setProperty("quizRuns", quizRuns.toString())
            p.setProperty("quizBest", quizBest.toString())
            p.setProperty("timingRuns", timingRuns.toString())
            p.setProperty("timingBest", timingBest.toString())
            p.setProperty("scenarioRuns", scenarioRuns.toString())
            p.setProperty("scenarioBest", scenarioBest.toString())
            p.setProperty("counterRuns", counterRuns.toString())
            p.setProperty("counterBest", counterBest.toString())
            FileOutputStream(file).use { p.store(it, "MaceCraft desktop progress") }
        } catch (e: Exception) {
            // A failed save never blocks practice.
        }
    }

    fun addXp(n: Int) {
        if (n > 0) {
            xp += n
            save()
            onChange()
        }
    }

    fun reset() {
        xp = 0
        lessonsDone.clear()
        combosDone.clear()
        quizRuns = 0
        quizBest = 0
        timingRuns = 0
        timingBest = 0
        scenarioRuns = 0
        scenarioBest = 0
        counterRuns = 0
        counterBest = 0
        save()
        onChange()
    }
}

fun esc(s: String): String = s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")

fun fmt(x: Double): String = ((x * 10.0).roundToInt() / 10.0).toString()

fun lbl(text: String, size: Int = 13, color: Color = Col.text, bold: Boolean = false): JLabel {
    val l = JLabel(text)
    l.font = Font("Monospaced", if (bold) Font.BOLD else Font.PLAIN, size)
    l.foreground = color
    return l
}

fun html(raw: String, width: Int = 620, size: Int = 13, color: Color = Col.text, bold: Boolean = false): JLabel {
    val l = JLabel("<html><body style='width:" + width + "px'>" + raw + "</body></html>")
    l.font = Font("Monospaced", if (bold) Font.BOLD else Font.PLAIN, size)
    l.foreground = color
    return l
}

fun paras(text: String, width: Int = 620, size: Int = 13, color: Color = Col.text): JLabel = html(esc(text), width, size, color)

fun btn(text: String, accent: Color = Col.cyan, onClick: () -> Unit): JButton {
    val b = JButton(text)
    b.font = Font("Monospaced", Font.BOLD, 12)
    b.background = Col.panel2
    b.foreground = Col.text
    b.isFocusPainted = false
    b.horizontalAlignment = JButton.LEFT
    b.border = BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(accent),
        BorderFactory.createEmptyBorder(6, 12, 6, 12)
    )
    b.addActionListener { _ -> onClick() }
    return b
}

fun scroll(c: Component): JScrollPane {
    val sp = JScrollPane(c)
    sp.background = Col.bg
    sp.viewport.background = Col.bg
    sp.border = BorderFactory.createEmptyBorder()
    sp.verticalScrollBar.unitIncrement = 16
    return sp
}

class VStack : JPanel() {
    init {
        layout = BoxLayout(this, BoxLayout.Y_AXIS)
        background = Col.bg
        border = BorderFactory.createEmptyBorder(14, 16, 14, 16)
    }

    fun addRow(c: Component, gap: Int = 8) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT)
        add(c)
        val s = Box.createVerticalStrut(gap)
        s.setAlignmentX(Component.LEFT_ALIGNMENT)
        add(s)
    }
}

fun cardBox(title: String, body: JComponent, action: JComponent? = null): JPanel {
    val p = JPanel()
    p.layout = BoxLayout(p, BoxLayout.Y_AXIS)
    p.background = Col.panel
    p.border = BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(Col.border),
        BorderFactory.createEmptyBorder(10, 12, 10, 12)
    )
    val t = lbl(title, 13, Col.cyan, true)
    t.alignmentX = Component.LEFT_ALIGNMENT
    p.add(t)
    p.add(Box.createVerticalStrut(6))
    body.alignmentX = Component.LEFT_ALIGNMENT
    p.add(body)
    if (action != null) {
        p.add(Box.createVerticalStrut(8))
        action.alignmentX = Component.LEFT_ALIGNMENT
        p.add(action)
    }
    return p
}

class McqPanel(
    question: String,
    options: List<String>,
    private val correct: Int,
    private val why: String,
    private val onAnswered: (Boolean) -> Unit
) : JPanel() {
    private val buttons = ArrayList<JButton>()
    private val feedback = lbl(" ", 12, Col.textDim)
    private var answered = false

    init {
        layout = BoxLayout(this, BoxLayout.Y_AXIS)
        background = Col.bg
        val q = html("<b>" + esc(question) + "</b>", 600, 14)
        q.alignmentX = Component.LEFT_ALIGNMENT
        add(q)
        add(Box.createVerticalStrut(8))
        val letters = "ABCDEF"
        for (i in options.indices) {
            val letter = if (i < letters.length) letters[i].toString() else "?"
            val b = btn(letter + ") " + options[i], Col.border) { pick(i) }
            b.alignmentX = Component.LEFT_ALIGNMENT
            buttons.add(b)
            add(b)
            add(Box.createVerticalStrut(6))
        }
        feedback.alignmentX = Component.LEFT_ALIGNMENT
        add(feedback)
    }

    private fun pick(i: Int) {
        if (answered) return
        answered = true
        for (j in buttons.indices) {
            if (j == correct) buttons[j].background = Col.green.darker()
            else if (j == i) buttons[j].background = Col.red.darker()
        }
        val ok = i == correct
        val head = if (ok) "Correct." else "Not quite."
        feedback.foreground = if (ok) Col.green else Col.red
        feedback.text = "<html><body style='width:600px'><b>" + head + "</b> " + esc(why) + "</body></html>"
        onAnswered(ok)
    }
}

class XpBar : JComponent() {
    var progress: Float = 0f
        set(v) {
            field = v
            repaint()
        }

    override fun getPreferredSize(): Dimension = Dimension(400, 14)

    override fun paintComponent(g: Graphics) {
        val g2 = g.create() as Graphics2D
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        g2.color = Col.panel2
        g2.fillRect(0, 0, width, height)
        val segs = 30
        val gap = 3
        val sw = (width - gap * (segs - 1)) / segs
        if (sw > 0) {
            for (i in 0 until segs) {
                val filled = (i + 0.5f) / segs <= progress
                g2.color = if (filled) Col.cyan else Col.border.darker()
                g2.fillRect(i * (sw + gap), 2, sw, height - 4)
            }
        }
        g2.color = Col.border
        g2.drawRect(0, 0, width - 1, height - 1)
        g2.dispose()
    }
}

data class McqItem(val tag: String, val q: String, val options: List<String>, val correct: Int, val why: String)

class RunPanel(
    title: String,
    intro: String,
    controls: JComponent?,
    private val build: () -> List<McqItem>,
    private val onFinish: (Int, Int) -> String
) : JPanel(BorderLayout()) {
    private val holder = JPanel(BorderLayout())
    private val counter = lbl(" ", 11, Col.textDim)
    private var queue: List<McqItem> = emptyList()
    private var idx = 0
    private var correctCount = 0

    init {
        background = Col.bg
        holder.background = Col.bg
        val top = VStack()
        top.addRow(lbl(title, 18, Col.cyan, true), 4)
        top.addRow(paras(intro, 620, 12, Col.textDim), 6)
        if (controls != null) top.addRow(controls, 6)
        top.addRow(btn("Start", Col.gold) { start() }, 4)
        top.addRow(counter, 4)
        add(top, BorderLayout.NORTH)
        add(holder, BorderLayout.CENTER)
    }

    private fun start() {
        queue = build()
        idx = 0
        correctCount = 0
        if (queue.isEmpty()) {
            counter.text = "No questions for that choice."
            return
        }
        showQuestion()
    }

    private fun showQuestion() {
        if (idx >= queue.size) {
            showResult()
            return
        }
        val q = queue[idx]
        counter.text = "Question " + (idx + 1) + " of " + queue.size + (if (q.tag.isEmpty()) "" else "  ·  " + q.tag)
        val v = VStack()
        val mcq = McqPanel(q.q, q.options, q.correct, q.why) { ok ->
            if (ok) correctCount++
            val next = btn(if (idx + 1 < queue.size) "Next question →" else "See result", Col.cyan) {
                idx++
                showQuestion()
            }
            v.addRow(next, 6)
            v.revalidate()
            v.repaint()
        }
        v.addRow(mcq, 6)
        holder.removeAll()
        holder.add(scroll(v), BorderLayout.CENTER)
        holder.revalidate()
        holder.repaint()
    }

    private fun showResult() {
        val pct = if (queue.isEmpty()) 0 else correctCount * 100 / queue.size
        val grade = Ranks.forPercent(pct)
        val xpLine = onFinish(correctCount, queue.size)
        val v = VStack()
        v.addRow(lbl("Result: " + correctCount + " / " + queue.size + "  =  " + pct + "%", 16, Col.gold, true), 4)
        v.addRow(lbl("Grade: " + grade.label, 14, Col.cyan, true), 4)
        v.addRow(paras(grade.blurb, 620, 12, Col.textDim), 6)
        v.addRow(paras(xpLine, 620, 13, Col.green), 10)
        v.addRow(btn("Go again", Col.cyan) { start() }, 6)
        holder.removeAll()
        holder.add(scroll(v), BorderLayout.CENTER)
        holder.revalidate()
        holder.repaint()
    }
}

class TimingBar : JComponent() {
    var pos = 0f
    var zoneCenter = 0.5f
    var zoneHalf = 0.08f

    override fun getPreferredSize(): Dimension = Dimension(640, 70)

    override fun paintComponent(g: Graphics) {
        val g2 = g.create() as Graphics2D
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        val w = width
        val h = height
        g2.color = Col.panel
        g2.fillRect(0, 0, w, h)
        val zx = ((zoneCenter - zoneHalf).coerceIn(0f, 1f) * w).toInt()
        val zw = ((zoneHalf * 2f) * w).toInt()
        g2.color = Col.cyanDim
        g2.fillRect(zx, 8, zw, h - 16)
        g2.color = Col.cyan
        val cx = (zoneCenter * w).toInt()
        g2.fillRect(cx - 1, 4, 3, h - 8)
        val mx = (pos * w).toInt()
        g2.color = Col.text
        g2.fillRect(mx - 4, 2, 8, h - 4)
        g2.color = Col.border
        g2.drawRect(0, 0, w - 1, h - 1)
        g2.dispose()
    }
}

class TimingPanel : JPanel(BorderLayout()) {
    private val bar = TimingBar()
    private val info = lbl("Press SPACE or STRIKE when the marker is inside the cyan zone.", 13, Col.text)
    private val score = lbl(" ", 13, Col.gold)
    private val levelBox = JComboBox(arrayOf("Easy", "Normal", "Hard", "Insane"))
    private var timer: Timer? = null
    private var dir = 1f
    private var speed = 0.82f
    private var reps = 0
    private var total = 0
    private var hits = 0
    private var active = false

    init {
        background = Col.bg
        val v = VStack()
        v.addRow(lbl("TIMING DRILL", 16, Col.cyan, true), 4)
        v.addRow(
            paras(
                "Ten reps. Hit STRIKE (or SPACE) when the marker crosses the bright line inside the cyan landing zone. " +
                    "The closer to the line, the further the fall and the bigger the smash damage.",
                640, 12, Col.textDim
            ), 8
        )
        val row = JPanel(FlowLayout(FlowLayout.LEFT, 8, 0))
        row.background = Col.bg
        row.add(lbl("Speed:", 12, Col.textDim))
        row.add(levelBox)
        row.add(btn("Start", Col.gold) { start() })
        row.add(btn("STRIKE", Col.cyan) { strike() })
        v.addRow(row, 8)
        v.addRow(bar, 8)
        v.addRow(info, 6)
        v.addRow(score, 6)
        add(scroll(v), BorderLayout.CENTER)

        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("SPACE"), "strike")
        actionMap.put("strike", object : AbstractAction() {
            override fun actionPerformed(e: ActionEvent?) {
                strike()
            }
        })
    }

    override fun removeNotify() {
        timer?.stop()
        active = false
        super.removeNotify()
    }

    private fun start() {
        val lvl = levelBox.selectedIndex
        speed = when (lvl) {
            0 -> 0.55f
            1 -> 0.82f
            2 -> 1.15f
            else -> 1.5f
        }
        bar.zoneHalf = when (lvl) {
            0 -> 0.10f
            1 -> 0.075f
            2 -> 0.05f
            else -> 0.035f
        }
        reps = 0
        total = 0
        hits = 0
        active = true
        newZone()
        bar.pos = 0f
        dir = 1f
        info.text = "Rep 1 of 10 — strike when the marker hits the line."
        score.text = " "
        timer?.stop()
        timer = Timer(16, ActionListener { tick() })
        timer?.start()
    }

    private fun newZone() {
        bar.zoneCenter = 0.2f + Random.nextFloat() * 0.6f
    }

    private fun tick() {
        if (!active) return
        bar.pos += dir * speed * 0.016f
        if (bar.pos >= 1f) {
            bar.pos = 1f
            dir = -1f
        }
        if (bar.pos <= 0f) {
            bar.pos = 0f
            dir = 1f
        }
        bar.repaint()
    }

    private fun strike() {
        if (!active) return
        val d = abs(bar.pos - bar.zoneCenter)
        val acc = if (d <= bar.zoneHalf) 1f - d / bar.zoneHalf else 0f
        val pts = (acc * 100f).roundToInt()
        if (pts > 0) hits++
        total += pts
        reps++
        val blocks = max(2, (acc * 24f).roundToInt())
        val dmg = MaceMath.smashDamage(blocks.toDouble(), 0, crit = true)
        if (reps >= 10) {
            info.text = if (pts > 0) "Last hit: " + pts + "/100 · " + blocks + " blocks" else "Last rep missed."
            active = false
            timer?.stop()
            finish()
            return
        }
        info.text = if (pts > 0) {
            "Hit! " + pts + "/100 · " + blocks + " blocks · crit smash " + fmt(dmg) + " HP  ·  Rep " + (reps + 1) + " of 10"
        } else {
            "Miss. The marker was outside the zone.  ·  Rep " + (reps + 1) + " of 10"
        }
        newZone()
        bar.pos = 0f
        dir = 1f
    }

    private fun finish() {
        val pct = total / 10
        val grade = Ranks.forPercent(pct)
        Save.timingRuns += 1
        if (pct > Save.timingBest) Save.timingBest = pct
        val xp = max(5, pct / 10)
        Save.addXp(xp)
        Save.save()
        score.text = "<html><body style='width:620px'><b>Run over: " + pct + "% · " + grade.label +
            " grade · " + hits + "/10 hits</b><br>" + esc(grade.blurb) + "<br>+" + xp +
            " XP. Best timing run: " + Save.timingBest + "%.</body></html>"
    }
}

class MainFrame : JFrame("MaceCraft") {
    private val content = JPanel(BorderLayout())
    private val rankLabel = lbl(" ", 13, Col.gold, true)
    private val xpLabel = lbl(" ", 12, Col.textDim)
    private val xpBar = XpBar()

    init {
        defaultCloseOperation = EXIT_ON_CLOSE
        minimumSize = Dimension(900, 600)
        size = Dimension(1060, 740)
        setLocationRelativeTo(null)

        val root = JPanel(BorderLayout())
        root.background = Col.bg
        content.background = Col.bg

        val head = JPanel()
        head.layout = BoxLayout(head, BoxLayout.Y_AXIS)
        head.background = Col.bg2
        head.border = BorderFactory.createEmptyBorder(12, 16, 10, 16)
        val titleRow = JPanel(FlowLayout(FlowLayout.LEFT, 12, 0))
        titleRow.background = Col.bg2
        titleRow.add(lbl("MACECRAFT", 22, Col.cyan, true))
        titleRow.add(rankLabel)
        titleRow.add(xpLabel)
        titleRow.alignmentX = Component.LEFT_ALIGNMENT
        head.add(titleRow)
        head.add(Box.createVerticalStrut(8))
        xpBar.alignmentX = Component.LEFT_ALIGNMENT
        xpBar.maximumSize = Dimension(2000, 14)
        head.add(xpBar)

        val side = JPanel()
        side.layout = BoxLayout(side, BoxLayout.Y_AXIS)
        side.background = Col.bg2
        side.border = BorderFactory.createEmptyBorder(12, 8, 12, 8)
        val items = listOf(
            "home" to "Home", "learn" to "Learn", "drills" to "Drills", "quiz" to "Quiz",
            "combos" to "Combos", "scenarios" to "Scenarios", "glossary" to "Glossary", "progress" to "Progress"
        )
        for (item in items) {
            val b = btn(item.second, Col.border) { show(item.first) }
            b.alignmentX = Component.LEFT_ALIGNMENT
            b.maximumSize = Dimension(160, 34)
            side.add(b)
            side.add(Box.createVerticalStrut(6))
        }
        side.add(Box.createVerticalGlue())

        val foot = JPanel(FlowLayout(FlowLayout.LEFT, 12, 4))
        foot.background = Col.bg2
        foot.add(lbl("MaceCraft desktop · Java Edition 1.21+ mace trainer · progress saved to " + File(System.getProperty("user.home"), ".macecraft").path, 11, Col.textDim))

        root.add(head, BorderLayout.NORTH)
        root.add(side, BorderLayout.WEST)
        root.add(content, BorderLayout.CENTER)
        root.add(foot, BorderLayout.SOUTH)
        contentPane = root

        Save.onChange = { refreshHeader() }
        refreshHeader()
        show("home")
    }

    private fun setView(c: JComponent) {
        content.removeAll()
        content.add(c, BorderLayout.CENTER)
        content.revalidate()
        content.repaint()
    }

    private fun show(key: String) {
        when (key) {
            "home" -> setView(scroll(buildHome()))
            "learn" -> setView(scroll(buildLearn()))
            "drills" -> setView(buildDrills())
            "quiz" -> setView(buildQuizScreen())
            "combos" -> setView(scroll(buildCombos()))
            "scenarios" -> setView(buildScenarioScreen())
            "glossary" -> setView(scroll(buildGlossary()))
            "progress" -> setView(scroll(buildProgress()))
        }
        refreshHeader()
    }

    private fun showLesson(lesson: Lesson) {
        setView(scroll(buildLessonPanel(lesson) { show("learn") }))
        refreshHeader()
    }

    private fun refreshHeader() {
        val rank = Ranks.forXp(Save.xp)
        val next = Ranks.next(Save.xp)
        rankLabel.text = "Rank: " + rank.label
        rankLabel.foreground = Color(rank.color.toInt())
        xpLabel.text = "XP: " + Save.xp + (if (next != null) "  ·  next: " + next.label + " at " + next.minXp else "  ·  top rank")
        val lo = rank.minXp.toFloat()
        val hi = (if (next != null) next.minXp.toFloat() else (rank.minXp + 1).toFloat())
        xpBar.progress = (Save.xp.toFloat() - lo) / (hi - lo)
    }

    private fun buildHome(): JComponent {
        val v = VStack()
        val rank = Ranks.forXp(Save.xp)
        v.addRow(lbl("WELCOME BACK" + (if (Save.xp > 0) ", " + rank.label.uppercase() + " RANK" else ""), 18, Col.cyan, true), 4)
        v.addRow(
            paras(
                "MaceCraft desktop teaches Minecraft Java Edition 1.21+ mace PvP: " + Lessons.all.size + " lessons, " +
                    QuizData.all.size + " quiz questions, " + CombosData.all.size + " combos, " + ScenarioData.all.size +
                    " scenarios, " + CounterData.all.size + " counter cues and " + GlossaryData.all.size +
                    " glossary terms. Everything is offline and the same content as the phone app.",
                640, 13, Col.textDim
            ), 14
        )
        val nextLesson = Lessons.nextUnfinished(Save.lessonsDone)
        val openBtn = btn("Open lesson " + nextLesson.id + ": " + nextLesson.title, Col.gold) { showLesson(nextLesson) }
        v.addRow(cardBox("NEXT LESSON", paras(nextLesson.tagline + "  (" + nextLesson.xp + " XP)", 600, 12), openBtn), 12)
        v.addRow(cardBox("QUICK QUIZ", paras("10 random questions from the bank, each answer explained.", 600, 12), btn("Start a quiz", Col.cyan) { show("quiz") }), 12)
        v.addRow(cardBox("TIMING DRILL", paras("Ten reps on the falling-marker bar. Beat your best percentage.", 600, 12), btn("Open drills", Col.cyan) { show("drills") }), 12)
        v.addRow(cardBox("PROGRESS", paras("Lessons done: " + Save.lessonsDone.size + " / " + Lessons.all.size + "  ·  Best quiz: " + Save.quizBest + "%", 600, 12), btn("See progress", Col.cyan) { show("progress") }), 12)
        return v
    }

    private fun buildLearn(): JComponent {
        val v = VStack()
        v.addRow(lbl("LEARN", 18, Col.cyan, true), 4)
        v.addRow(paras(Lessons.all.size.toString() + " lessons in " + Chapters.names.size + " chapters. " + Save.lessonsDone.size + " done.", 640, 12, Col.textDim), 10)
        for (ch in Chapters.names.indices) {
            v.addRow(lbl(Chapters.names[ch] + "  ·  " + Chapters.subtitles[ch], 13, Col.gold, true), 4)
            val inChapter = Lessons.all.filter { it.chapter == ch }
            for (l in inChapter) {
                val done = l.id in Save.lessonsDone
                val row = JPanel()
                row.layout = BoxLayout(row, BoxLayout.X_AXIS)
                row.background = Col.bg
                val t = lbl((if (done) "✓ " else "  ") + l.id.toString().padStart(2, '0') + "  " + l.title, 13, if (done) Col.green else Col.text)
                t.preferredSize = Dimension(380, 26)
                t.minimumSize = Dimension(380, 26)
                row.add(t)
                row.add(Box.createHorizontalStrut(8))
                row.add(btn(if (done) "Review" else "Open", Col.cyan) { showLesson(l) })
                row.add(Box.createHorizontalGlue())
                row.alignmentX = Component.LEFT_ALIGNMENT
                row.maximumSize = Dimension(760, 34)
                v.addRow(row, 4)
            }
            v.addRow(Box.createVerticalStrut(6), 2)
        }
        return v
    }

    private fun buildLessonPanel(lesson: Lesson, back: () -> Unit): JPanel {
        val root = VStack()
        root.addRow(btn("← Back to lessons", Col.border) { back() }, 12)
        root.addRow(lbl("Lesson " + lesson.id + "  ·  " + lesson.title, 18, Col.cyan, true), 4)
        val chapterName = if (lesson.chapter < Chapters.names.size) Chapters.names[lesson.chapter] else ""
        root.addRow(lbl(chapterName + "  ·  " + lesson.xp + " XP", 11, Col.textDim), 12)
        root.addRow(paras(lesson.tagline, 640, 13, Col.textDim), 14)
        for (b in lesson.blocks) {
            when (b) {
                is Block.P -> root.addRow(paras(b.text, 640), 10)
                is Block.H -> root.addRow(lbl(b.text.uppercase(), 13, Col.gold, true), 6)
                is Block.B -> {
                    val sb = StringBuilder()
                    sb.append("<b>").append(esc(b.title)).append("</b><br><br>")
                    for (item in b.items) {
                        sb.append("• ").append(esc(item)).append("<br><br>")
                    }
                    root.addRow(html(sb.toString(), 640), 10)
                }
                is Block.Key -> root.addRow(html("<b>KEY: </b>" + esc(b.text), 620, 13, Col.gold), 10)
                is Block.T -> root.addRow(tablePanel(b.headers, b.rows), 10)
                is Block.Demo -> root.addRow(lbl("[ demo: " + b.kind + " — the animated version is in the phone app ]", 11, Col.textDim), 8)
            }
        }
        root.addRow(lbl("CHECK YOURSELF", 13, Col.cyan, true), 4)
        root.addRow(McqPanel(lesson.check.q, lesson.check.options, lesson.check.correct, lesson.check.why) { }, 10)

        val alreadyDone = lesson.id in Save.lessonsDone
        var markRef: JButton? = null
        val mark = btn(if (alreadyDone) "Lesson complete ✓" else "Mark lesson complete (+" + lesson.xp + " XP)", Col.green) {
            if (lesson.id !in Save.lessonsDone) {
                Save.lessonsDone.add(lesson.id)
                Save.addXp(lesson.xp)
            }
            markRef?.text = "Lesson complete ✓"
            markRef?.isEnabled = false
        }
        markRef = mark
        mark.isEnabled = !alreadyDone
        root.addRow(mark, 10)
        return root
    }

    private fun tablePanel(headers: List<String>, rows: List<List<String>>): JPanel {
        val cols = max(1, headers.size)
        val p = JPanel(GridLayout(0, cols, 4, 4))
        p.background = Col.bg
        for (h in headers) {
            val l = html("<b>" + esc(h) + "</b>", 170, 11, Col.gold)
            l.verticalAlignment = JLabel.TOP
            l.border = BorderFactory.createLineBorder(Col.border)
            p.add(l)
        }
        for (r in rows) {
            for (c in r) {
                val l = html(esc(c), 170, 11)
                l.verticalAlignment = JLabel.TOP
                l.border = BorderFactory.createLineBorder(Col.border)
                p.add(l)
            }
        }
        return p
    }

    private fun buildDrills(): JComponent {
        val tabs = JTabbedPane()
        tabs.font = Font("Monospaced", Font.BOLD, 12)
        tabs.background = Col.bg2
        tabs.foreground = Col.text
        tabs.addTab("Smash Lab", scroll(buildSmashLab()))
        tabs.addTab("Timing Drill", scroll(TimingPanel()))
        tabs.addTab("Counter Trainer", buildCounterScreen())
        val wrap = JPanel(BorderLayout())
        wrap.background = Col.bg
        wrap.border = BorderFactory.createEmptyBorder(6, 6, 6, 6)
        wrap.add(tabs, BorderLayout.CENTER)
        return wrap
    }

    private fun buildSmashLab(): JPanel {
        val v = VStack()
        v.addRow(lbl("SMASH LAB", 16, Col.cyan, true), 4)
        v.addRow(paras("Work out any smash with the same Java 1.21 numbers the phone app uses. Change a value and the answer updates.", 640, 12, Col.textDim), 10)

        val blocks = JSpinner(SpinnerNumberModel(10, 2, 100, 1))
        val density = JSpinner(SpinnerNumberModel(0, 0, 5, 1))
        val breach = JSpinner(SpinnerNumberModel(0, 0, 4, 1))
        val armor = JComboBox(MaceMath.ARMORS.map { it.name }.toTypedArray())
        val crit = JCheckBox("Critical hit", true)
        crit.background = Col.bg
        crit.foreground = Col.text
        crit.font = Font("Monospaced", Font.PLAIN, 12)

        val out = html(" ", 620, 13, Col.gold)

        fun update() {
            val b = (blocks.value as Int).toDouble()
            val den = density.value as Int
            val br = breach.value as Int
            val arm = MaceMath.ARMORS[armor.selectedIndex]
            val raw = MaceMath.smashDamage(b, den, crit.isSelected)
            val fin = MaceMath.finalDamage(raw, arm, br)
            val kill = MaceMath.blocksToKill(20.0, den, br, arm, crit.isSelected)
            val fall = MaceMath.fallDamage(b)
            val sb = StringBuilder()
            sb.append("Fall: ").append(b.toInt()).append(" blocks  (you take ").append(fmt(fall)).append(" fall damage)<br>")
            sb.append("Raw smash: <b>").append(fmt(raw)).append("</b> HP<br>")
            sb.append("After ").append(arm.name).append(" armor, Breach ").append(br).append(": <b>").append(fmt(fin)).append("</b> HP<br>")
            if (kill > 0) {
                sb.append("Blocks to kill a 20 HP player in ").append(arm.name).append(": <b>").append(kill).append("</b>")
            } else {
                sb.append("Needs more than ").append(MaceMath.MAX_FALL_CALC).append(" blocks")
            }
            out.text = "<html><body style='width:620px'>" + sb.toString() + "</body></html>"
        }

        val grid = JPanel(GridLayout(0, 2, 8, 6))
        grid.background = Col.bg
        grid.add(lbl("Blocks fallen", 12, Col.textDim))
        grid.add(blocks)
        grid.add(lbl("Density level (0-5)", 12, Col.textDim))
        grid.add(density)
        grid.add(lbl("Breach level (0-4)", 12, Col.textDim))
        grid.add(breach)
        grid.add(lbl("Armor", 12, Col.textDim))
        grid.add(armor)

        v.addRow(grid, 6)
        v.addRow(crit, 8)
        v.addRow(out, 8)

        blocks.addChangeListener { _ -> update() }
        density.addChangeListener { _ -> update() }
        breach.addChangeListener { _ -> update() }
        armor.addActionListener { _ -> update() }
        crit.addActionListener { _ -> update() }
        update()
        return v
    }

    private fun buildQuizScreen(): JPanel {
        var cat = "All"
        val combo = JComboBox(QuizData.categories.toTypedArray())
        combo.addActionListener { _ ->
            val sel = combo.selectedItem
            if (sel != null) cat = sel.toString()
        }
        val row = JPanel(FlowLayout(FlowLayout.LEFT, 8, 0))
        row.background = Col.bg
        row.add(lbl("Category:", 12, Col.textDim))
        row.add(combo)
        return RunPanel(
            "QUIZ",
            "10 questions from the " + QuizData.all.size + "-question bank. Every answer explains itself.",
            row,
            {
                val pool = if (cat == "All") QuizData.all else QuizData.all.filter { it.cat == cat }
                pool.shuffled().take(10).map { McqItem(it.cat + " · difficulty " + it.diff + "/3", it.q, it.options, it.correct, it.why) }
            },
            { correct, total ->
                val pct = if (total > 0) correct * 100 / total else 0
                Save.quizRuns += 1
                if (pct > Save.quizBest) Save.quizBest = pct
                val xp = correct * 3 + (if (pct >= 80) 15 else 0)
                Save.addXp(xp)
                Save.save()
                "+" + xp + " XP added. Best quiz score: " + Save.quizBest + "%."
            }
        )
    }

    private fun buildScenarioScreen(): JPanel = RunPanel(
        "SCENARIO TRAINER",
        "Read the fight: " + ScenarioData.all.size + " in-fight situations. Pick the right answer and learn why.",
        null,
        { ScenarioData.all.shuffled().map { McqItem("", it.q, it.options, it.correct, it.why) } },
        { correct, total ->
            val pct = if (total > 0) correct * 100 / total else 0
            Save.scenarioRuns += 1
            if (pct > Save.scenarioBest) Save.scenarioBest = pct
            val xp = max(5, pct / 2)
            Save.addXp(xp)
            Save.save()
            "+" + xp + " XP added. Best scenario score: " + Save.scenarioBest + "%."
        }
    )

    private fun buildCounterScreen(): JPanel = RunPanel(
        "COUNTER TRAINER",
        CounterData.all.size.toString() + " cues: see what they do, then pick the right answer.",
        null,
        { CounterData.all.shuffled().map { McqItem("", it.cue, it.options, it.correct, it.why) } },
        { correct, total ->
            val pct = if (total > 0) correct * 100 / total else 0
            Save.counterRuns += 1
            if (pct > Save.counterBest) Save.counterBest = pct
            val xp = max(5, pct / 2)
            Save.addXp(xp)
            Save.save()
            "+" + xp + " XP added. Best counter score: " + Save.counterBest + "%."
        }
    )

    private fun buildCombos(): JComponent {
        val v = VStack()
        v.addRow(lbl("COMBO LIBRARY", 18, Col.cyan, true), 4)
        v.addRow(paras(CombosData.all.size.toString() + " combos. Read the steps, then mark one learned when you can do it without thinking.", 640, 12, Col.textDim), 10)
        for (c in CombosData.all) {
            val sb = StringBuilder()
            for (i in c.steps.indices) {
                sb.append((i + 1).toString()).append(". ").append(esc(c.steps[i])).append("<br>")
            }
            sb.append("<br>").append(esc(c.note))
            val done = c.id in Save.combosDone
            val action = btn(if (done) "Learned ✓" else "Mark learned (+10 XP)", Col.green) {
                if (c.id !in Save.combosDone) {
                    Save.combosDone.add(c.id)
                    Save.addXp(10)
                }
                show("combos")
            }
            if (done) action.isEnabled = false
            v.addRow(cardBox(c.name + " — " + c.tagline, html(sb.toString(), 600, 12), action), 12)
        }
        return v
    }

    private fun buildGlossary(): JComponent {
        val v = VStack()
        v.addRow(lbl("GLOSSARY", 18, Col.cyan, true), 4)
        v.addRow(paras(GlossaryData.all.size.toString() + " mace terms. Type to filter and press Enter.", 640, 12, Col.textDim), 6)
        val field = JTextField(26)
        field.background = Col.panel
        field.foreground = Col.text
        field.font = Font("Monospaced", Font.PLAIN, 12)
        field.caretColor = Col.cyan
        val listPanel = JPanel()
        listPanel.layout = BoxLayout(listPanel, BoxLayout.Y_AXIS)
        listPanel.background = Col.bg

        fun fill(query: String) {
            listPanel.removeAll()
            val q = query.trim().lowercase()
            for (g in GlossaryData.all) {
                if (q.isEmpty() || g.term.lowercase().contains(q) || g.def.lowercase().contains(q)) {
                    val l = html("<b>" + esc(g.term) + "</b> — " + esc(g.def), 620, 12)
                    l.alignmentX = Component.LEFT_ALIGNMENT
                    listPanel.add(l)
                    val s = Box.createVerticalStrut(8)
                    s.setAlignmentX(Component.LEFT_ALIGNMENT)
                    listPanel.add(s)
                }
            }
            listPanel.revalidate()
            listPanel.repaint()
        }

        val row = JPanel(FlowLayout(FlowLayout.LEFT, 8, 0))
        row.background = Col.bg
        row.add(field)
        row.add(btn("Filter", Col.cyan) { fill(field.text) })
        row.add(btn("Clear", Col.border) { field.text = ""; fill("") })
        field.addActionListener { _ -> fill(field.text) }
        v.addRow(row, 8)
        v.addRow(listPanel, 4)
        fill("")
        return v
    }

    private fun buildProgress(): JComponent {
        val v = VStack()
        v.addRow(lbl("PROGRESS", 18, Col.cyan, true), 6)
        val rank = Ranks.forXp(Save.xp)
        val next = Ranks.next(Save.xp)
        v.addRow(
            lbl(
                "XP: " + Save.xp + "  ·  Rank: " + rank.label +
                    (if (next != null) "  ·  Next: " + next.label + " at " + next.minXp + " XP" else "  ·  Top rank"),
                14, Col.gold, true
            ), 6
        )
        v.addRow(paras(rank.blurb, 620, 12, Col.textDim), 12)
        v.addRow(paras("Lessons done: " + Save.lessonsDone.size + " / " + Lessons.all.size, 620, 13), 4)
        v.addRow(paras("Quiz runs: " + Save.quizRuns + "  ·  Best: " + Save.quizBest + "%", 620, 13), 4)
        v.addRow(paras("Timing drill runs: " + Save.timingRuns + "  ·  Best: " + Save.timingBest + "%", 620, 13), 4)
        v.addRow(paras("Scenario runs: " + Save.scenarioRuns + "  ·  Best: " + Save.scenarioBest + "%", 620, 13), 4)
        v.addRow(paras("Counter trainer runs: " + Save.counterRuns + "  ·  Best: " + Save.counterBest + "%", 620, 13), 4)
        v.addRow(paras("Combos learned: " + Save.combosDone.size + " / " + CombosData.all.size, 620, 13), 12)
        v.addRow(btn("Reset progress", Col.red) {
            val r = JOptionPane.showConfirmDialog(this, "Erase all saved MaceCraft desktop progress?", "Reset", JOptionPane.YES_NO_OPTION)
            if (r == JOptionPane.YES_OPTION) {
                Save.reset()
                show("progress")
            }
        }, 6)
        return v
    }
}

fun main() {
    try {
        UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName())
    } catch (e: Exception) {
        // Keep the default look and feel.
    }
    UIManager.put("Panel.background", Col.bg)
    UIManager.put("OptionPane.background", Col.panel)
    UIManager.put("OptionPane.messageForeground", Col.text)
    UIManager.put("Button.background", Col.panel2)
    UIManager.put("Button.foreground", Col.text)
    UIManager.put("Label.foreground", Col.text)
    UIManager.put("TabbedPane.background", Col.bg2)
    UIManager.put("TabbedPane.foreground", Col.text)
    UIManager.put("TabbedPane.selected", Col.panel2)
    UIManager.put("ScrollPane.background", Col.bg)
    UIManager.put("Viewport.background", Col.bg)
    UIManager.put("TextField.background", Col.panel)
    UIManager.put("TextField.foreground", Col.text)
    UIManager.put("ComboBox.background", Col.panel2)
    UIManager.put("ComboBox.foreground", Col.text)
    Save.load()
    SwingUtilities.invokeLater { MainFrame().isVisible = true }
}
