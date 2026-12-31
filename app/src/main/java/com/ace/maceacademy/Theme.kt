package com.ace.maceacademy

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.matchParentSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

object ThemeState {
    var key by mutableStateOf("ink")
}

object Palette {
    private data class Pack(
        val bg: Color, val bg2: Color, val panel: Color, val panel2: Color, val border: Color,
        val cyan: Color, val cyanDim: Color, val gold: Color, val goldDim: Color,
        val text: Color, val textDim: Color
    )

    private val ink = Pack(
        Color(0xFF070C17), Color(0xFF0B1220), Color(0xFF0F1B2E), Color(0xFF14233B), Color(0xFF2B3F63),
        Color(0xFF4AEDD9), Color(0xFF1E8FA6), Color(0xFFFFD54A), Color(0xFFB8860B),
        Color(0xFFE8EEF7), Color(0xFF9AA6B8)
    )
    private val emerald = Pack(
        Color(0xFF06120C), Color(0xFF0A1A12), Color(0xFF0E2418), Color(0xFF143222), Color(0xFF2F5A3E),
        Color(0xFF6BFFA5), Color(0xFF2E8F57), Color(0xFFF2D16B), Color(0xFFA88C3A),
        Color(0xFFEAF5EE), Color(0xFF9DB4A4)
    )
    private val amethyst = Pack(
        Color(0xFF0C0817), Color(0xFF130D24), Color(0xFF1A1330), Color(0xFF231A40), Color(0xFF443466),
        Color(0xFFC79BFF), Color(0xFF7B5BC4), Color(0xFFFFD54A), Color(0xFFB8860B),
        Color(0xFFF0EAFB), Color(0xFFA99BC2)
    )
    private val pack: Pack get() = when (ThemeState.key) {
        "emerald" -> emerald
        "amethyst" -> amethyst
        else -> ink
    }

    val bg: Color get() = pack.bg
    val bg2: Color get() = pack.bg2
    val panel: Color get() = pack.panel
    val panel2: Color get() = pack.panel2
    val border: Color get() = pack.border
    val cyan: Color get() = pack.cyan
    val cyanDim: Color get() = pack.cyanDim
    val gold: Color get() = pack.gold
    val goldDim: Color get() = pack.goldDim
    val text: Color get() = pack.text
    val textDim: Color get() = pack.textDim
    val red = Color(0xFFE5484D)
    val green = Color(0xFF5DBB63)
    val xpGreen = Color(0xFF7CFC5A)
    val dirt = Color(0xFF7A5B3B)
    val stone = Color(0xFF7F8C8D)
    val purple = Color(0xFFB06AB3)
}

val Mono = FontFamily.Monospace

@Composable
fun TitleText(text: String, size: Int = 20, color: Color = Palette.text, modifier: Modifier = Modifier, align: TextAlign = TextAlign.Start) {
    Text(text = text, modifier = modifier, color = color, fontFamily = Mono, fontWeight = FontWeight.Bold, fontSize = size.sp, lineHeight = (size + 5).sp, textAlign = align)
}

@Composable
fun BodyText(text: String, size: Int = 14, color: Color = Palette.text, modifier: Modifier = Modifier) {
    Text(text = text, modifier = modifier, color = color, fontSize = size.sp, lineHeight = (size + 7).sp)
}

@Composable
fun SmallText(text: String, size: Int = 11, color: Color = Palette.textDim, modifier: Modifier = Modifier, align: TextAlign = TextAlign.Start) {
    Text(text = text, modifier = modifier, color = color, fontFamily = Mono, fontSize = size.sp, lineHeight = (size + 4).sp, textAlign = align)
}

object Sprites {
    private val p: Map<Char, Color> = mapOf(
        'K' to Color(0xFF0B0F1A), 'W' to Color(0xFFF1F5F9), 'X' to Color(0xFFE8EEF7), 'G' to Color(0xFF9AA6B8),
        'S' to Color(0xFF8A97A8), 'C' to Color(0xFF4AEDD9), 'c' to Color(0xFF1E8FA6), 'Y' to Color(0xFFFFD54A),
        'y' to Color(0xFFB8860B), 'R' to Color(0xFFE5484D), 'r' to Color(0xFF7A1E22), 'e' to Color(0xFF3A1218),
        'D' to Color(0xFF7A5B3B), 'd' to Color(0xFF4A3521), 'L' to Color(0xFF5DBB63), 'l' to Color(0xFF2F6B3A),
        'B' to Color(0xFF5B8DEF), 'b' to Color(0xFF243B6B), 'P' to Color(0xFFB06AB3), 'p' to Color(0xFF6D3B70),
        'T' to Color(0xFF3BB7A9), 'O' to Color(0xFFFF9F43), 'N' to Color(0xFF6B5B54), 'n' to Color(0xFF3B302C),
        'E' to Color(0xFF14233B), 'M' to Color(0xFF2B3F63)
    )

    val mace = listOf("....KKKK....", "...KGGGGK...", "..KGCCCCGK..", "..KGCCCCGK..", "...KGGGGK...", "....KGGK....", ".....KK.....", ".....KDK....", ".....KDK....", ".....KDK....", ".....KDK....", ".....KK.....")
    val heart = listOf(".RR...RR.", "RRRR.RRRR", "RRRRRRRRR", "RRRRRRRRR", ".RRRRRRR.", "..RRRRR..", "...RRR...", "....R....")
    val heartEmpty = listOf(".ee...ee.", "eeee.eeee", "eeeeeeeee", "eeeeeeeee", ".eeeeeee.", "..eeeee..", "...eee...", "....e....")
    val heavyCore = listOf("KKKKKKKKKK", "KSSSSSSSSK", "KSCCCCCCSK", "KSCSSSSCSK", "KSCSSSSCSK", "KSCCCCCCSK", "KSSSSSSSSK", "KSSKKKKSSK", "KSSSSSSSSK", "KKKKKKKKKK")
    val breezeRod = listOf("......KK..", ".....KGCK.", "....KGGCK.", "...KGCCK..", "..KGGCK...", "..KCCK....", ".KGGCK....", ".KGCK.....", "..KK......", "..........")
    val breeze = listOf("....KKKK....", "..KKWWWWKK..", ".KWWWWWWWWK.", ".KWCWWWWCWK.", ".KWWWWWWWWK.", "..KWWWWWWK..", "...KKWWKK...", "....KWWK....", "....KCCK....", "...KCCCCK...", "..KCC..CCK..", "..KK....KK..")
    val windCharge = listOf("...CCCC...", "..CWWWWC..", ".CWWCCWWC.", ".CWCWWCWC.", ".CWCWWCWC.", ".CWWCCWWC.", "..CWWWWC..", "...CCCC...", "....CC....", "..........")
    val elytra = listOf("KK........KK", "KPPK....KPPK", "KPPPKKKKPPPK", ".KPPPPPPPPK.", "..KPPPPPPK..", "...KPPPPK...", "....KPPK....", ".....KK.....", "............")
    val firework = listOf("....RR....", "...RRRR...", "...RRRR...", "....WW....", "...KWWK...", "...KWWK...", "...KWWK...", "...KWWK...", "..KWWWWK..", "..KYYYYK..", "...KYYK...", "....KK....")
    val axe = listOf("..KKKKK...", ".KSSSSSK..", ".KSSSSSSK.", "..KKKSSSK.", ".....KSDK.", ".....KDK..", "....KDK...", "....KDK...", "...KDK....", "...KDK....", "...KDK....", "...KK.....")
    val shield = listOf(".KKKKKKKK.", "KDDDDDDDDK", "KDDSSSSDDK", "KDDSSSSDDK", "KDDSSSSDDK", "KDDSSSSDDK", "KDDSYYSDDK", "KDDDSYSDDK", ".KDDSSDDK.", ".KDDDDDDK.", "..KDDDDK..", "...KKKK...")
    val trident = listOf(".K..K..K..", ".KCKCKCK..", "..KCCCK...", "...KCK....", "....K.....", "....K.....", "....K.....", "....K.....", "....K.....", "....K.....", "....K.....", "....K.....")
    val pearl = listOf("...KKKK...", "..KTTTTK..", ".KTWTTTTK.", ".KTTTTTTK.", ".KTTTTTTK.", ".KTTTTTTK.", "..KTTTTK..", "...KKKK...", "..........", "..........")
    val cobweb = listOf("K...K...K.", ".K..K..K..", "..K.K.K...", "...KKK....", "KKKKWKKKK.", "...KKK....", "..K.K.K...", ".K..K..K..", "K...K...K.", "..........")
    val water = listOf("KKKKKKKK..", "K......K..", "KSSSSSSK..", ".KSSSSK...", ".KSSSSK...", ".KBBBBK...", ".KBBBBK...", "..KBBK....", "..KBBK....", "...KK.....")
    val boat = listOf("..KKKKKKKK..", ".KDDDDDDDDK.", "KDDDDDDDDDDK", "KDDKKKKKKDDK", ".KK......KK.", "............")
    val grass = listOf("LLLLLLLLLL", "LlLlLlLlLl", "DDDDDDDDDD", "DDdDDDdDDD", "DDDDdDDDDD", "dDDDDDdDDD", "DDdDDDDDdD", "DDDDDDDDDD", "dDDDdDDDDD", "DDDDDDDDDD")
    val book = listOf("KKKKKKKK..", "KDDDDDDK..", "KDWWWWDK..", "KDDDDDDK..", "KDWWWWDK..", "KDDDDDDK..", "KDDDDDDK..", "KKKKKKKK..")
    val clock = listOf("..KKKKKK..", ".KWWWWWWK.", "KWWWKKWWWK", "KWWWKWWWWK", "KWWWKWWWWK", "KWWWKKKWWK", "KWWWWWWWWK", ".KWWWWWWK.", "..KKKKKK..", "..........")
    val crown = listOf("Y..Y..Y...", "YY.YY.YY..", "YYYYYYYYY.", "YYYRYRYYY.", "YYYYYYYYY.", "KKKKKKKKK.")
    val trophy = listOf("...YY.....", "..YYYY....", ".YYYYYY...", ".YYYYYY...", "..YYYY....", "...YY.....", "..KYYK....", "..KYYK....", ".KKYYKK...", "KKKKKKKK..")

    fun get(name: String): List<String> = when (name) {
        "mace" -> mace; "heart" -> heart; "heartEmpty" -> heartEmpty; "heavyCore" -> heavyCore
        "breezeRod" -> breezeRod; "breeze" -> breeze; "windCharge" -> windCharge; "elytra" -> elytra
        "firework" -> firework; "axe" -> axe; "shield" -> shield; "trident" -> trident; "pearl" -> pearl
        "cobweb" -> cobweb; "water" -> water; "boat" -> boat; "grass" -> grass; "book" -> book
        "clock" -> clock; "crown" -> crown; "trophy" -> trophy
        else -> grass
    }
}

@Composable
fun PixelSprite(pattern: List<String>, modifier: Modifier = Modifier, palette: Map<Char, Color> = mapOf()) {
    val pal = if (palette.isEmpty()) defaultPalette else palette
    Canvas(modifier) {
        val rows = pattern.size
        if (rows == 0) return@Canvas
        val cols = pattern.maxOf { it.length }
        if (cols == 0) return@Canvas
        val s = minOf(size.width / cols, size.height / rows)
        val ox = (size.width - s * cols) / 2f
        val oy = (size.height - s * rows) / 2f
        for (y in 0 until rows) {
            val row = pattern[y]
            for (x in row.indices) {
                val color = pal[row[x]] ?: continue
                drawRect(color, topLeft = Offset(ox + x * s, oy + y * s), size = Size(s + 0.6f, s + 0.6f))
            }
        }
    }
}

private val defaultPalette: Map<Char, Color> = mapOf(
    'K' to Color(0xFF0B0F1A), 'W' to Color(0xFFF1F5F9), 'X' to Color(0xFFE8EEF7), 'G' to Color(0xFF9AA6B8),
    'S' to Color(0xFF8A97A8), 'C' to Color(0xFF4AEDD9), 'c' to Color(0xFF1E8FA6), 'Y' to Color(0xFFFFD54A),
    'y' to Color(0xFFB8860B), 'R' to Color(0xFFE5484D), 'r' to Color(0xFF7A1E22), 'e' to Color(0xFF3A1218),
    'D' to Color(0xFF7A5B3B), 'd' to Color(0xFF4A3521), 'L' to Color(0xFF5DBB63), 'l' to Color(0xFF2F6B3A),
    'B' to Color(0xFF5B8DEF), 'b' to Color(0xFF243B6B), 'P' to Color(0xFFB06AB3), 'p' to Color(0xFF6D3B70),
    'T' to Color(0xFF3BB7A9), 'O' to Color(0xFFFF9F43), 'N' to Color(0xFF6B5B54), 'n' to Color(0xFF3B302C),
    'E' to Color(0xFF14233B), 'M' to Color(0xFF2B3F63)
)

@Composable
fun PixelSprite(name: String, size: Dp, modifier: Modifier = Modifier) {
    PixelSprite(Sprites.get(name), modifier.size(size))
}

@Composable
fun PixelPanel(
    modifier: Modifier = Modifier,
    borderColor: Color = Palette.border,
    bracketColor: Color = Palette.cyan,
    padding: Dp = 14.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().background(Palette.panel).border(2.dp, borderColor).padding(padding),
            content = content
        )
        Canvas(Modifier.matchParentSize()) {
            val c = 14f
            val w = 3f
            val col = bracketColor
            drawLine(col, Offset(0f, 0f), Offset(c, 0f), w)
            drawLine(col, Offset(0f, 0f), Offset(0f, c), w)
            drawLine(col, Offset(size.width, 0f), Offset(size.width - c, 0f), w)
            drawLine(col, Offset(size.width, 0f), Offset(size.width, c), w)
            drawLine(col, Offset(0f, size.height), Offset(c, size.height), w)
            drawLine(col, Offset(0f, size.height), Offset(0f, size.height - c), w)
            drawLine(col, Offset(size.width, size.height), Offset(size.width - c, size.height), w)
            drawLine(col, Offset(size.width, size.height), Offset(size.width, size.height - c), w)
        }
    }
}

@Composable
fun PixelButton(text: String, modifier: Modifier = Modifier, color: Color = Palette.cyan, enabled: Boolean = true, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .background(if (enabled) Palette.panel2 else Palette.panel)
            .border(2.dp, if (enabled) color else Palette.border)
            .clickable(enabled = enabled) { onClick() }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, color = if (enabled) Palette.text else Palette.textDim, fontFamily = Mono, fontWeight = FontWeight.Bold, fontSize = 13.sp, textAlign = TextAlign.Center)
    }
}

@Composable
fun HeartsRow(progress: Float, modifier: Modifier = Modifier) {
    val full = (progress.coerceIn(0f, 1f) * 10).roundToInt()
    Row(modifier) {
        for (i in 0 until 10) PixelSprite(if (i < full) Sprites.heart else Sprites.heartEmpty, Modifier.size(18.dp))
    }
}

@Composable
fun XpBar(progress: Float, level: Int, modifier: Modifier = Modifier, color: Color = Palette.xpGreen) {
    Column(modifier) {
        TitleText(level.toString(), size = 13, color = color, modifier = Modifier.fillMaxWidth(), align = TextAlign.Center)
        Spacer(Modifier.height(3.dp))
        Canvas(Modifier.fillMaxWidth().height(12.dp)) {
            drawRect(Color(0xFF1A1F2B))
            val p = progress.coerceIn(0f, 1f)
            val segs = 20
            val gap = 3f
            val segW = (size.width - gap * (segs - 1)) / segs
            for (i in 0 until segs) {
                val filled = (i + 0.5f) / segs <= p
                drawRect(if (filled) color else Color(0xFF2A3242), topLeft = Offset(i * (segW + gap), 2f), size = Size(segW, size.height - 4f))
            }
            drawRect(Palette.border, size = size, style = Stroke(width = 2f))
        }
    }
}

@Composable
fun RankBlock(rankKey: String, size: Dp, modifier: Modifier = Modifier) {
    val base = when (rankKey) {
        "wood" -> Color(0xFFA0743F); "stone" -> Color(0xFF9AA0A6); "iron" -> Color(0xFFD8D8D8)
        "diamond" -> Color(0xFF4AEDD9); "netherite" -> Color(0xFF5A4A43); else -> Color(0xFFFFD54A)
    }
    Canvas(modifier.size(size)) {
        val px = size.toPx() / 10f
        drawRect(Color(0xFF0B0F1A), size = size)
        drawRect(base, topLeft = Offset(px, px), size = Size(size.width - 2 * px, size.height - 2 * px))
        drawRect(base.copy(alpha = 0.55f), topLeft = Offset(px, px), size = Size(size.width - 2 * px, px * 2))
        drawRect(Color(0x44000000), topLeft = Offset(px, size.height - px * 3), size = Size(size.width - 2 * px, px * 2))
        val inner = base.copy(alpha = 0.35f)
        drawRect(inner, topLeft = Offset(px * 3, px * 4), size = Size(px * 2, px * 2))
        drawRect(inner, topLeft = Offset(px * 6, px * 6), size = Size(px * 1.5f, px * 1.5f))
    }
}

@Composable
fun PixelChip(text: String, color: Color = Palette.cyan, modifier: Modifier = Modifier) {
    Box(modifier.background(Palette.panel2).border(1.5.dp, color, RoundedCornerShape(0.dp)).padding(horizontal = 6.dp, vertical = 3.dp)) {
        SmallText(text, size = 10, color = color)
    }
}

@Composable
fun SpacerH(w: Dp) = Spacer(Modifier.width(w))

@Composable
fun SpacerV(h: Dp) = Spacer(Modifier.height(h))
