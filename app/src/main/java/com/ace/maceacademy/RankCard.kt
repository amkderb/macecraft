package com.ace.maceacademy

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate

/** Draws a shareable rank card as a PNG and opens the Android share sheet. */
object RankCard {

    private fun rankColor(key: String): Int = when (key) {
        "wood" -> 0xFFA0743F.toInt()
        "stone" -> 0xFF9AA0A6.toInt()
        "iron" -> 0xFFD8D8D8.toInt()
        "diamond" -> 0xFF4AEDD9.toInt()
        "netherite" -> 0xFF5A4A43.toInt()
        else -> 0xFFFFD54A.toInt()
    }

    private fun drawPixelMace(c: Canvas, cx: Float, cy: Float, px: Float) {
        val handle = Paint().apply { color = 0xFF7A5B3B.toInt() }
        val head = Paint().apply { color = 0xFF9AA6B8.toInt() }
        val core = Paint().apply { color = 0xFF4AEDD9.toInt() }
        val dark = Paint().apply { color = 0xFF0B0F1A.toInt() }
        c.drawRect(cx - px * 0.9f, cy - px * 3.2f, cx + px * 0.9f, cy + px * 3.2f, dark)
        c.drawRect(cx - px * 0.5f, cy - px * 3f, cx + px * 0.5f, cy + px * 3f, handle)
        c.drawRect(cx - px * 3.2f, cy - px * 3.4f, cx + px * 3.2f, cy - px * 1.2f, dark)
        c.drawRect(cx - px * 3f, cy - px * 3.2f, cx + px * 3f, cy - px * 1.4f, head)
        c.drawRect(cx - px * 1.6f, cy - px * 3f, cx + px * 1.6f, cy - px * 1.8f, core)
    }

    private fun drawRankBlock(c: Canvas, x: Float, y: Float, s: Float, key: String) {
        val base = rankColor(key)
        val dark = Paint().apply { color = 0xFF0B0F1A.toInt() }
        val fill = Paint().apply { color = base }
        val hi = Paint().apply { color = (base and 0x00FFFFFF) or 0x55000000 }
        val sh = Paint().apply { color = 0x44000000 }
        c.drawRect(x, y, x + s, y + s, dark)
        c.drawRect(x + s * 0.08f, y + s * 0.08f, x + s * 0.92f, y + s * 0.92f, fill)
        c.drawRect(x + s * 0.08f, y + s * 0.08f, x + s * 0.92f, y + s * 0.24f, hi)
        c.drawRect(x + s * 0.08f, y + s * 0.78f, x + s * 0.92f, y + s * 0.92f, sh)
        val inner = Paint().apply { color = 0x33FFFFFF }
        c.drawRect(x + s * 0.3f, y + s * 0.36f, x + s * 0.52f, y + s * 0.52f, inner)
        c.drawRect(x + s * 0.58f, y + s * 0.58f, x + s * 0.74f, y + s * 0.7f, inner)
    }

    private fun text(c: Canvas, s: String, x: Float, y: Float, size: Float, color: Int, bold: Boolean = true, align: Paint.Align = Paint.Align.LEFT) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            textSize = size
            typeface = if (bold) Typeface.create(Typeface.MONOSPACE, Typeface.BOLD) else Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            textAlign = align
        }
        c.drawText(s, x, y, p)
    }

    fun buildBitmap(data: ProgressData, rank: RankInfo): Bitmap {
        val w = 1000
        val h = 1240
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val bg = Paint().apply { color = 0xFF070C17.toInt() }
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bg)

        val grid = Paint().apply { color = 0xFF122036.toInt() }
        for (i in 0..w step 40) c.drawLine(i.toFloat(), 0f, i.toFloat(), h.toFloat(), grid)
        for (j in 0..h step 40) c.drawLine(0f, j.toFloat(), w.toFloat(), j.toFloat(), grid)

        val border = Paint().apply { color = 0xFF2B3F63.toInt(); style = Paint.Style.STROKE; strokeWidth = 8f }
        c.drawRect(20f, 20f, w - 20f, h - 20f, border)
        val cyan = Paint().apply { color = 0xFF4AEDD9.toInt(); style = Paint.Style.STROKE; strokeWidth = 10f }
        val cLen = 70f
        c.drawLine(20f, 20f, 20f + cLen, 20f, cyan); c.drawLine(20f, 20f, 20f, 20f + cLen, cyan)
        c.drawLine(w - 20f, 20f, w - 20f - cLen, 20f, cyan); c.drawLine(w - 20f, 20f, w - 20f, 20f + cLen, cyan)
        c.drawLine(20f, h - 20f, 20f + cLen, h - 20f, cyan); c.drawLine(20f, h - 20f, 20f, h - 20f - cLen, cyan)
        c.drawLine(w - 20f, h - 20f, w - 20f - cLen, h - 20f, cyan); c.drawLine(w - 20f, h - 20f, w - 20f, h - 20f - cLen, cyan)

        text(c, "MACECRAFT", w / 2f, 110f, 64f, 0xFFE8EEF7.toInt(), align = Paint.Align.CENTER)
        text(c, "JAVA 1.21+ MACE PVP RANK CARD", w / 2f, 160f, 24f, 0xFF4AEDD9.toInt(), align = Paint.Align.CENTER)

        drawPixelMace(c, 190f, 360f, 26f)

        val rk = rank.key
        drawRankBlock(c, 380f, 220f, 110f, rk)
        text(c, rank.label.uppercase(), 520f, 300f, 84f, rankColor(rk))
        text(c, rank.blurb, 520f, 350f, 22f, 0xFF9AA6B8.toInt(), bold = false)

        val barX = 80f
        val barY = 440f
        val barW = 840f
        val barH = 34f
        val barBg = Paint().apply { color = 0xFF1A1F2B.toInt() }
        val barFill = Paint().apply { color = 0xFF7CFC5A.toInt() }
        c.drawRect(barX, barY, barX + barW, barY + barH, barBg)
        val next = Ranks.next(data.xp)
        val curMin = rank.minXp
        val nextMin = next?.minXp ?: (curMin + 1)
        val frac = if (rank.key == "wemmbu") 1f else ((data.xp - curMin).toFloat() / (nextMin - curMin).coerceAtLeast(1)).coerceIn(0f, 1f)
        c.drawRect(barX, barY, barX + barW * frac, barY + barH, barFill)
        c.drawRect(barX, barY, barX + barW, barY + barH, Paint().apply { color = 0xFF2B3F63.toInt(); style = Paint.Style.STROKE; strokeWidth = 5f })
        text(c, data.xp.toString() + " XP" + (if (rank.key == "wemmbu") "  |  TOP RANK" else "  |  NEXT: " + (next?.label ?: "")), w / 2f, 510f, 24f, 0xFFE8EEF7.toInt(), align = Paint.Align.CENTER)

        val heart = Paint().apply { color = 0xFFE5484D.toInt() }
        val heartEmpty = Paint().apply { color = 0xFF3A1218.toInt() }
        val heartsFull = (frac * 10).toInt()
        for (i in 0 until 10) {
            val hx = 80f + i * 50f
            val hy = 560f
            val p = if (i < heartsFull) heart else heartEmpty
            c.drawRect(hx + 10f, hy, hx + 30f, hy + 12f, p)
            c.drawRect(hx, hy + 8f, hx + 40f, hy + 24f, p)
            c.drawRect(hx + 8f, hy + 22f, hx + 32f, hy + 34f, p)
            c.drawRect(hx + 14f, hy + 32f, hx + 26f, hy + 40f, p)
        }

        val stats = listOf(
            "LESSONS" to data.lessons.size.toString() + "/" + Lessons.all.size,
            "STREAK" to data.streak.toString() + " days",
            "ACHIEVEMENTS" to data.ach.size.toString() + "/" + Achievements.all.size,
            "QUIZ BEST" to data.quizBest.toString() + "%",
            "COMBOS" to data.combosDone.size.toString() + "/" + CombosData.all.size,
            "SCENARIOS" to data.scenarioBest.toString() + "%"
        )
        var sy = 670f
        for (i in stats.indices step 2) {
            for (j in 0..1) {
                val idx = i + j
                if (idx < stats.size) {
                    val x = 80f + j * 440f
                    val box = Paint().apply { color = 0xFF0F1B2E.toInt() }
                    val boxBorder = Paint().apply { color = 0xFF2B3F63.toInt(); style = Paint.Style.STROKE; strokeWidth = 4f }
                    c.drawRect(x, sy, x + 400f, sy + 100f, box)
                    c.drawRect(x, sy, x + 400f, sy + 100f, boxBorder)
                    text(c, stats[idx].first, x + 20f, sy + 38f, 20f, 0xFF9AA6B8.toInt())
                    text(c, stats[idx].second, x + 20f, sy + 80f, 40f, 0xFF4AEDD9.toInt())
                }
            }
            sy += 120f
        }
        val line = if (data.wemmbuEarned) "Wemmbu rank earned: real mace fight on JackpotMC MaceSMP" else if (data.trialSteps.isNotEmpty()) "Wemmbu Trial in progress" else "Grinding to Wemmbu: win a real mace fight on MaceSMP"
        text(c, line, w / 2f, sy + 40f, 22f, 0xFFFFD54A.toInt(), align = Paint.Align.CENTER)
        text(c, "play.jackpotmc.com  |  " + LocalDate.now().toString(), w / 2f, h - 60f, 20f, 0xFF9AA6B8.toInt(), align = Paint.Align.CENTER)
        return bmp
    }

    fun share(context: Context, data: ProgressData, rank: RankInfo): String {
        val bmp = buildBitmap(data, rank)
        val dir = File(context.cacheDir, "cards")
        if (!dir.exists()) dir.mkdirs()
        val file = File(dir, "macecraft-rank.png")
        FileOutputStream(file).use { out ->
            bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        val uri: Uri = FileProvider.getUriForFile(context, context.packageName + ".fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "My MaceCraft rank: " + rank.label + " (" + data.xp + " XP). Java 1.21+ mace PvP.")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, "Share rank card")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
        return uri.toString()
    }
}
