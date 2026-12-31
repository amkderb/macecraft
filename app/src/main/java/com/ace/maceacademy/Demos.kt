package com.ace.maceacademy

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun DemoBox(kind: String) {
    PixelPanel(borderColor = Palette.cyanDim, bracketColor = Palette.cyan, padding = 10.dp) {
        SmallText("DEMO", size = 10, color = Palette.cyan)
        Spacer(Modifier.height(6.dp))
        when (kind) {
            "acquisition" -> AcquisitionDemo()
            "mace" -> MaceDemo()
            "density" -> DensityDemo()
            "mobility" -> MobilityDemo()
            else -> AnimatedDemo(kind)
        }
    }
}

@Composable
private fun AcquisitionDemo() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            DemoStage("grass", "Trial Chamber")
            DemoArrow()
            DemoStage("breeze", "Breeze")
            DemoArrow()
            DemoStage("breezeRod", "Breeze Rod")
        }
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            DemoStage("heavyCore", "Ominous Vault")
            DemoArrow()
            DemoStage("mace", "Mace")
            DemoArrow()
            DemoStage("windCharge", "4 Charges")
        }
        Spacer(Modifier.height(6.dp))
        SmallText("Heavy Core above Breeze Rod in the crafting grid = 1 Mace", size = 10, color = Palette.gold, align = TextAlign.Center)
    }
}

@Composable
private fun DemoArrow() {
    SmallText(" > ", size = 16, color = Palette.gold, modifier = Modifier.padding(horizontal = 1.dp))
}

@Composable
private fun DemoStage(sprite: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(3.dp)) {
        Box(
            Modifier
                .background(Palette.panel2)
                .border(1.5.dp, Palette.border)
                .padding(5.dp)
        ) {
            PixelSprite(sprite, 34.dp)
        }
        Spacer(Modifier.height(3.dp))
        SmallText(label, size = 9, color = Palette.textDim, align = TextAlign.Center)
    }
}

@Composable
private fun MaceDemo() {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Box(Modifier.size(92.dp), contentAlignment = Alignment.Center) {
            PixelSprite("mace", 84.dp)
        }
        Spacer(Modifier.height(4.dp))
        SmallText("6 DMG  |  0.6 SPEED  |  3 REACH", size = 11, color = Palette.cyan, align = TextAlign.Center)
        SmallText("500 durability  |  Epic  |  Java 1.21+", size = 10, color = Palette.textDim, align = TextAlign.Center)
    }
}

@Composable
private fun MobilityDemo() {
    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            DemoStage("elytra", "Elytra")
            DemoStage("trident", "Riptide")
            DemoStage("cobweb", "Cobweb")
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            DemoStage("water", "Water")
            DemoStage("boat", "Boat")
            DemoStage("pearl", "Pearl")
        }
    }
}

@Composable
private fun DensityDemo() {
    val tr = rememberInfiniteTransition(label = "density")
    val grow by tr.animateFloat(
        0.2f, 1f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Reverse),
        label = "grow"
    )
    Column {
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(130.dp)
        ) {
            val w = size.width
            val h = size.height
            val base = h - 6f
            val groups = 4
            val gw = w / groups
            val maxVal = 90f
            for (g in 0 until groups) {
                val normal = when (g) { 0 -> 18f; 1 -> 28f; 2 -> 30f; else -> 40f }
                val dense = when (g) { 0 -> 25.5f; 1 -> 48f; 2 -> 55f; else -> 90f }
                val x = g * gw + gw * 0.2f
                val bw = gw * 0.22f
                val hn = (normal / maxVal) * (h - 26f) * grow
                val hd = (dense / maxVal) * (h - 26f) * grow
                drawRect(Color(0xFF9AA6B8), Offset(x, base - hn), Size(bw, hn))
                drawRect(Palette.cyan, Offset(x + bw + 4f, base - hd), Size(bw, hd))
                drawRect(Palette.border, Offset(g * gw, 0f), Size(1.5f, h))
            }
            drawLine(Palette.textDim, Offset(0f, base), Offset(w, base), 2f)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            SmallText("3 blocks", size = 10)
            SmallText("8 blocks", size = 10)
            SmallText("10 blocks", size = 10)
            SmallText("20 blocks", size = 10)
        }
        SmallText("grey = no enchant   cyan = Density V", size = 9, color = Palette.textDim, align = TextAlign.Center, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun AnimatedDemo(kind: String) {
    val dur = when (kind) {
        "smash" -> 1800
        "fall" -> 2300
        "burst" -> 1900
        "windcharge" -> 1900
        "elytra" -> 2500
        "shield" -> 2400
        else -> 2000
    }
    val tr = rememberInfiniteTransition(label = "demo-$kind")
    val t by tr.animateFloat(
        0f, 1f,
        animationSpec = infiniteRepeatable(tween(dur, easing = LinearEasing), RepeatMode.Restart),
        label = "t"
    )
    Box(Modifier.fillMaxWidth()) {
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(170.dp)
        ) {
            val w = size.width
            val h = size.height
            val groundY = h - 18f

            fun drawMace(cx: Float, cy: Float, s: Float) {
                drawRect(Color(0xFF7A5B3B), Offset(cx - s * 0.14f, cy), Size(s * 0.28f, s * 1.1f))
                drawRect(Color(0xFF9AA6B8), Offset(cx - s * 0.6f, cy - s * 0.65f), Size(s * 1.2f, s * 0.7f))
                drawRect(Palette.cyan, Offset(cx - s * 0.3f, cy - s * 0.5f), Size(s * 0.6f, s * 0.4f))
            }

            fun drawDummy(cx: Float, cy: Float, s: Float) {
                drawRect(Color(0xFFE5484D), Offset(cx - s * 0.5f, cy - s), Size(s, s))
                drawRect(Color(0xFF7A1E22), Offset(cx - s * 0.35f, cy - s * 0.75f), Size(s * 0.2f, s * 0.2f))
                drawRect(Color(0xFF7A1E22), Offset(cx + s * 0.15f, cy - s * 0.75f), Size(s * 0.2f, s * 0.2f))
            }

            fun drawBurst(cx: Float, cy: Float, r: Float, a: Float) {
                if (a <= 0f) return
                val col = Palette.cyan.copy(alpha = a.coerceIn(0f, 1f))
                drawCircle(col, radius = r, center = Offset(cx, cy), style = Stroke(width = 3f))
                drawLine(col, Offset(cx - r * 1.3f, cy), Offset(cx - r * 0.6f, cy), 3f)
                drawLine(col, Offset(cx + r * 0.6f, cy), Offset(cx + r * 1.3f, cy), 3f)
                drawLine(col, Offset(cx, cy - r * 1.3f), Offset(cx, cy - r * 0.6f), 3f)
            }

            drawRect(Color(0xFF1A2436), Offset(0f, groundY), Size(w, h - groundY))
            drawLine(Palette.border, Offset(0f, groundY), Offset(w, groundY), 2f)

            when (kind) {
                "smash" -> {
                    val targetX = w * 0.62f
                    drawDummy(targetX, groundY, 26f)
                    val p = (t / 0.74f).coerceIn(0f, 1f)
                    val y = (12f + (groundY - 52f - 12f) * p)
                    if (t < 0.74f) drawMace(targetX, y, 18f)
                    else drawBurst(targetX, groundY - 22f, 16f + (t - 0.74f) * 160f, (0.98f - t) * 5f)
                    for (i in 0..3) {
                        val ly = groundY - (i + 1) * ((groundY - 30f) / 4f)
                        drawLine(Palette.border, Offset(8f, ly), Offset(22f, ly), 2f)
                    }
                }
                "fall" -> {
                    val p = (t / 0.66f).coerceIn(0f, 1f)
                    val leftX = w * 0.25f
                    val rightX = w * 0.72f
                    val topY = 14f
                    val landY = groundY - 22f
                    val y = topY + (landY - topY) * p
                    if (t < 0.7f) {
                        drawRect(Palette.cyan, Offset(leftX - 10f, y - 14f), Size(20f, 24f))
                        drawRect(Color(0xFFB06AB3), Offset(rightX - 10f, y - 14f), Size(20f, 24f))
                    }
                    drawDummy(rightX + 24f, groundY, 24f)
                    if (t >= 0.7f) {
                        drawBurst(rightX + 6f, groundY - 22f, 14f + (t - 0.7f) * 130f, (1.05f - t) * 4f)
                        drawCircle(Palette.red.copy(alpha = ((0.95f - t) * 3f).coerceIn(0f, 0.7f)), 14f, Offset(leftX, groundY - 20f))
                    }
                    drawLine(Palette.border, Offset(w * 0.49f, 6f), Offset(w * 0.49f, h - 6f), 1.5f)
                }
                "burst" -> {
                    val targetX = w * 0.5f
                    drawDummy(targetX, groundY, 24f)
                    if (t < 0.16f) {
                        drawRect(Palette.cyan, Offset(targetX + 26f, groundY - 36f), Size(18f, 22f))
                    } else if (t < 0.72f) {
                        val p = (t - 0.16f) / 0.56f
                        val py = (groundY - 40f) - p * (groundY - 70f)
                        drawRect(Palette.cyan, Offset(targetX + 6f, py), Size(18f, 22f))
                        drawRect(Color(0xFF243B6B), Offset(targetX + 2f, py + 2f), Size(8f, 12f))
                        drawRect(Color(0xFF243B6B), Offset(targetX + 20f, py + 2f), Size(8f, 12f))
                        drawBurst(targetX, groundY - 20f, 14f + p * 40f, (1f - p) * 0.8f)
                    } else {
                        val p = (t - 0.72f) / 0.28f
                        val py = 70f + p * (groundY - 90f)
                        drawRect(Palette.cyan, Offset(targetX + 6f, py), Size(18f, 22f))
                        drawMace(targetX + 15f, py + 22f, 11f)
                        if (p > 0.8f) drawBurst(targetX, groundY - 20f, 24f, 0.8f)
                    }
                }
                "windcharge" -> {
                    val px = w * 0.4f
                    val targetX = w * 0.68f
                    drawDummy(targetX, groundY, 24f)
                    if (t < 0.14f) {
                        drawRect(Palette.cyan, Offset(px - 8f, groundY - 34f), Size(16f, 22f))
                        drawRect(Color(0xFFFFD54A), Offset(px - 5f, groundY - 16f), Size(10f, 10f))
                    } else if (t < 0.55f) {
                        val p = (t - 0.14f) / 0.41f
                        val y = (groundY - 34f) - p * (groundY - 86f)
                        drawRect(Palette.cyan, Offset(px - 8f, y), Size(16f, 22f))
                        drawCircle(Palette.cyan.copy(alpha = 0.5f - p * 0.4f), 10f + p * 14f, Offset(px, groundY - 12f), style = Stroke(2f))
                    } else if (t < 0.86f) {
                        val p = (t - 0.55f) / 0.31f
                        val x = px + (targetX - 8f - px) * p
                        val y = (86f) + (groundY - 56f - 86f) * p
                        drawRect(Palette.cyan, Offset(x - 8f, y), Size(16f, 22f))
                        drawMace(x, y + 22f, 11f)
                    } else {
                        drawBurst(targetX, groundY - 22f, 30f + (t - 0.86f) * 100f, (1f - t) * 6f)
                    }
                }
                "elytra" -> {
                    val targetX = w * 0.68f
                    drawDummy(targetX, groundY, 24f)
                    val startX = w * 0.18f
                    val startY = groundY - 30f
                    if (t < 0.3f) {
                        val p = t / 0.3f
                        val x = startX
                        val y = startY - p * (groundY - 50f)
                        drawRect(Palette.cyan, Offset(x - 8f, y), Size(16f, 22f))
                        drawLine(Palette.gold, Offset(x - 10f, y + 24f), Offset(x - 10f, y + 34f), 3f)
                    } else if (t < 0.78f) {
                        val p = (t - 0.3f) / 0.48f
                        val x = startX + (targetX - 8f - startX) * p
                        val y = (50f) + (groundY - 60f - 50f) * p
                        drawRect(Palette.purple, Offset(x - 8f, y), Size(16f, 22f))
                        if (t < 0.73f) {
                            drawRect(Palette.purple, Offset(x - 22f, y + 2f), Size(14f, 9f))
                            drawRect(Palette.purple, Offset(x + 8f, y + 2f), Size(14f, 9f))
                        }
                    } else {
                        drawBurst(targetX, groundY - 22f, 30f + (t - 0.78f) * 120f, (1.02f - t) * 4f)
                    }
                }
                "shield" -> {
                    val px = w * 0.5f
                    val stunStart = 0.18f
                    val stunEnd = 0.62f
                    val stunned = t in stunStart..stunEnd
                    val shieldColor = if (stunned) Color(0xFF6B7280) else Color(0xFFE5484D)
                    drawRect(Palette.cyan, Offset(px + 34f, groundY - 44f), Size(18f, 26f))
                    if (t < 0.18f) {
                        drawRect(Color(0xFF7A5B3B), Offset(px + 12f, groundY - 56f), Size(10f, 22f))
                        drawRect(Color(0xFF9AA6B8), Offset(px + 2f, groundY - 62f), Size(22f, 12f))
                    } else if (t < stunEnd) {
                        val p = (t - stunStart) / (stunEnd - stunStart)
                        drawRect(shieldColor, Offset(px - 20f, groundY - 50f), Size(14f, 34f))
                        drawRect(Palette.gold, Offset(px - 20f, groundY - 50f + 34f * p), Size(14f, 3f))
                    }
                    if (t >= 0.52f && t < 0.72f) {
                        val p = (t - 0.52f) / 0.2f
                        val y = 20f + p * (groundY - 70f)
                        drawMace(px - 3f, y, 16f)
                    }
                    if (t >= 0.7f) {
                        drawBurst(px - 2f, groundY - 26f, 22f + (t - 0.7f) * 100f, (1.02f - t) * 4f)
                    }
                }
            }
            drawRect(Palette.border, size = size, style = Stroke(2f))
        }
        val caption = when (kind) {
            "smash" -> "Fall > 1.5 blocks, hit: +4 / +2 / +1 per block"
            "fall" -> "No hit: full fall damage   |   Smash: fall cancelled"
            "burst" -> "Smash, Wind Burst up, smash again"
            "windcharge" -> "Aim down: about 6 blocks up, then smash"
            "elytra" -> "Dive, EXIT elytra flight (Java), smash"
            "shield" -> "Axe the shield: 5 second lock, then smash"
            else -> ""
        }
        SmallText(caption, size = 10, color = Palette.textDim, align = TextAlign.Center, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 1.dp))
    }
}
