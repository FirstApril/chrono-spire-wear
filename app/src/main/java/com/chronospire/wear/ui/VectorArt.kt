package com.chronospire.wear.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.chronospire.wear.model.GearSlot

@Composable
fun OuterWatchArcs(
    hpRatio: Float,
    stressRatio: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val strokeWidth = 5.5.dp.toPx()
        val inset = strokeWidth / 2f + 2.dp.toPx()
        val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
        val topLeft = Offset(inset, inset)

        // Left Arc: Team HP (145° .. 215° — bottom-left to top-left)
        drawArc(
            color = Color.White.copy(alpha = 0.14f),
            startAngle = 145f,
            sweepAngle = 70f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
        if (hpRatio > 0.01f) {
            val hpColor = when {
                hpRatio > 0.5f -> Color(0xFF22C55E)
                hpRatio > 0.25f -> Color(0xFFF59E0B)
                else -> Color(0xFFEF4444)
            }
            drawArc(
                color = hpColor,
                startAngle = 145f,
                sweepAngle = 70f * hpRatio.coerceIn(0f, 1f),
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }

        // Right Arc: Team Stress (35° down to -35° — bottom-right to top-right)
        drawArc(
            color = Color.White.copy(alpha = 0.14f),
            startAngle = -35f,
            sweepAngle = 70f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
        if (stressRatio > 0.01f) {
            val stSweep = 70f * stressRatio.coerceIn(0f, 1f)
            drawArc(
                color = if (stressRatio >= 0.75f) Color(0xFFE879F9) else Color(0xFFA855F7),
                startAngle = 35f - stSweep,
                sweepAngle = stSweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
fun HeroAvatar(
    heroId: String,
    size: Dp = 28.dp,
    locked: Boolean = false,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val r = w * 0.47f
        val c = Offset(w / 2f, h / 2f)

        val (bgTop, bgBot, ring, accent) = when (heroId) {
            "ironclad" -> listOf(Color(0xFF38BDF8), Color(0xFF0F172A), Color(0xFF94A3B8), Color(0xFF38BDF8))
            "venom" -> listOf(Color(0xFF22C55E), Color(0xFF052E16), Color(0xFF4ADE80), Color(0xFFA3E635))
            "chrono" -> listOf(Color(0xFF38BDF8), Color(0xFF1E1B4B), Color(0xFF38BDF8), Color(0xFFFDE047))
            "cleric" -> listOf(Color(0xFFFEF08A), Color(0xFF14532D), Color(0xFFFDE047), Color(0xFF4ADE80))
            "pyro" -> listOf(Color(0xFFF97316), Color(0xFF450A0A), Color(0xFFFB923C), Color(0xFFFDE047))
            "ranger" -> listOf(Color(0xFFF59E0B), Color(0xFF1C1917), Color(0xFFFBBF24), Color(0xFFFEF08A))
            "vampire" -> listOf(Color(0xFFE11D48), Color(0xFF1F0318), Color(0xFFFB7185), Color(0xFFF43F5E))
            "frost" -> listOf(Color(0xFF67E8F9), Color(0xFF0C4A6E), Color(0xFFA5F3FC), Color(0xFFE0F2FE))
            "mecha" -> listOf(Color(0xFFF59E0B), Color(0xFF1E293B), Color(0xFFFBBF24), Color(0xFF38BDF8))
            else -> listOf(Color(0xFFA855F7), Color(0xFF090414), Color(0xFFD8B4FE), Color(0xFFF0ABFC))
        }

        val alpha = if (locked) 0.35f else 1f
        drawCircle(
            brush = Brush.radialGradient(listOf(bgTop.copy(alpha = alpha), bgBot.copy(alpha = alpha)), center = Offset(w * 0.5f, h * 0.35f), radius = r * 1.2f),
            radius = r,
            center = c
        )
        drawCircle(color = ring.copy(alpha = alpha), radius = r, center = c, style = Stroke(width = w * 0.055f))

        // Distinct Hero Silhouette & Eyes
        when (heroId) {
            "ironclad" -> {
                drawRoundRect(Color(0xFF64748B).copy(alpha = alpha), Offset(w * 0.25f, h * 0.26f), Size(w * 0.50f, h * 0.48f), CornerRadius(w * 0.14f))
                drawRoundRect(Color(0xFF0F172A), Offset(w * 0.30f, h * 0.44f), Size(w * 0.40f, h * 0.12f), CornerRadius(w * 0.04f))
                drawCircle(accent.copy(alpha = alpha), w * 0.055f, Offset(w * 0.41f, h * 0.50f))
                drawCircle(accent.copy(alpha = alpha), w * 0.055f, Offset(w * 0.59f, h * 0.50f))
            }
            "venom", "reaper" -> {
                val hood = Path().apply {
                    moveTo(w * 0.22f, h * 0.78f)
                    quadraticBezierTo(w * 0.24f, h * 0.18f, w * 0.50f, h * 0.16f)
                    quadraticBezierTo(w * 0.76f, h * 0.18f, w * 0.78f, h * 0.78f)
                    close()
                }
                drawPath(hood, (if (heroId == "venom") Color(0xFF14532D) else Color(0xFF1E1B4B)).copy(alpha = alpha))
                drawCircle(Color(0xFF020617), w * 0.18f, Offset(w * 0.50f, h * 0.49f))
                drawCircle(accent.copy(alpha = alpha), w * 0.055f, Offset(w * 0.42f, h * 0.48f))
                drawCircle(accent.copy(alpha = alpha), w * 0.055f, Offset(w * 0.58f, h * 0.48f))
            }
            "chrono" -> {
                drawCircle(accent.copy(alpha = alpha), w * 0.30f, c, style = Stroke(width = w * 0.045f))
                drawCircle(Color(0xFF312E81).copy(alpha = alpha), w * 0.20f, Offset(w * 0.5f, h * 0.52f))
                drawCircle(Color(0xFF38BDF8).copy(alpha = alpha), w * 0.055f, Offset(w * 0.42f, h * 0.50f))
                drawCircle(Color(0xFF38BDF8).copy(alpha = alpha), w * 0.055f, Offset(w * 0.58f, h * 0.50f))
            }
            "pyro" -> {
                val flame = Path().apply {
                    moveTo(w * 0.50f, h * 0.14f)
                    lineTo(w * 0.72f, h * 0.45f)
                    lineTo(w * 0.68f, h * 0.76f)
                    lineTo(w * 0.32f, h * 0.76f)
                    lineTo(w * 0.28f, h * 0.45f)
                    close()
                }
                drawPath(flame, Color(0xFF991B1B).copy(alpha = alpha))
                drawCircle(accent.copy(alpha = alpha), w * 0.06f, Offset(w * 0.42f, h * 0.52f))
                drawCircle(accent.copy(alpha = alpha), w * 0.06f, Offset(w * 0.58f, h * 0.52f))
            }
            "mecha" -> {
                drawRoundRect(Color(0xFF334155).copy(alpha = alpha), Offset(w * 0.24f, h * 0.28f), Size(w * 0.52f, h * 0.46f), CornerRadius(w * 0.10f))
                drawRoundRect(Color(0xFF0F172A), Offset(w * 0.30f, h * 0.40f), Size(w * 0.40f, h * 0.15f), CornerRadius(w * 0.04f))
                drawCircle(Color(0xFF38BDF8).copy(alpha = alpha), w * 0.055f, Offset(w * 0.41f, h * 0.47f))
                drawCircle(Color(0xFFF97316).copy(alpha = alpha), w * 0.055f, Offset(w * 0.59f, h * 0.47f))
            }
            else -> {
                // Cleric, Ranger, Vampire, Frost
                drawCircle(Color(0xFFF8FAFC).copy(alpha = alpha * 0.9f), w * 0.20f, Offset(w * 0.50f, h * 0.50f))
                drawCircle(bgBot.copy(alpha = alpha), w * 0.048f, Offset(w * 0.43f, h * 0.49f))
                drawCircle(bgBot.copy(alpha = alpha), w * 0.048f, Offset(w * 0.57f, h * 0.49f))
                drawLine(accent.copy(alpha = alpha), Offset(w * 0.32f, h * 0.24f), Offset(w * 0.68f, h * 0.24f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
            }
        }
    }
}

@Composable
fun EnemyAvatar(
    templateId: String,
    size: Dp = 36.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val (body, stroke, eye) = when (templateId) {
            "goblin", "slime", "boss1", "bramble" -> Triple(Color(0xFF16A34A), Color(0xFF86EFAC), Color(0xFFFEF08A))
            "spider", "wraith", "darkPriest" -> Triple(Color(0xFF581C87), Color(0xFFC084FC), Color(0xFFF43F5E))
            "wolf", "assassin" -> Triple(Color(0xFF27272A), Color(0xFFA1A1AA), Color(0xFFFB7185))
            "flame", "drake", "boss3" -> Triple(Color(0xFFDC2626), Color(0xFFFB923C), Color(0xFFFEF08A))
            "gargoyle", "golem", "boss2" -> Triple(Color(0xFF475569), Color(0xFF38BDF8), Color(0xFFEF4444))
            else -> Triple(Color(0xFF312E81), Color(0xFF818CF8), Color(0xFFFDE047))
        }

        // Boss Crown or Ears
        if (templateId.startsWith("boss")) {
            val crown = Path().apply {
                moveTo(w * 0.28f, h * 0.26f)
                lineTo(w * 0.36f, h * 0.08f)
                lineTo(w * 0.50f, h * 0.20f)
                lineTo(w * 0.64f, h * 0.08f)
                lineTo(w * 0.72f, h * 0.26f)
                close()
            }
            drawPath(crown, Color(0xFFFACC15))
        }

        drawOval(color = body, topLeft = Offset(w * 0.14f, h * 0.20f), size = Size(w * 0.72f, h * 0.66f))
        drawOval(color = stroke, topLeft = Offset(w * 0.14f, h * 0.20f), size = Size(w * 0.72f, h * 0.66f), style = Stroke(width = w * 0.05f))

        // Eyes
        drawCircle(eye, w * 0.075f, Offset(w * 0.39f, h * 0.49f))
        drawCircle(eye, w * 0.075f, Offset(w * 0.61f, h * 0.49f))
        // Angry brow / mouth
        drawLine(Color(0xFF09090B), Offset(w * 0.36f, h * 0.67f), Offset(w * 0.64f, h * 0.67f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
    }
}

@Composable
fun GearIcon(
    slot: GearSlot,
    tierColor: Color,
    size: Dp = 22.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        when (slot) {
            GearSlot.WEAPON -> {
                drawLine(tierColor, Offset(w * 0.20f, h * 0.80f), Offset(w * 0.82f, h * 0.18f), strokeWidth = w * 0.18f, cap = StrokeCap.Round)
                drawLine(Color.White, Offset(w * 0.26f, h * 0.56f), Offset(w * 0.48f, h * 0.78f), strokeWidth = w * 0.12f, cap = StrokeCap.Round)
            }
            GearSlot.ARMOR -> {
                val shield = Path().apply {
                    moveTo(w * 0.50f, h * 0.12f)
                    lineTo(w * 0.85f, h * 0.28f)
                    lineTo(w * 0.78f, h * 0.68f)
                    lineTo(w * 0.50f, h * 0.90f)
                    lineTo(w * 0.22f, h * 0.68f)
                    lineTo(w * 0.15f, h * 0.28f)
                    close()
                }
                drawPath(shield, tierColor)
                drawPath(shield, Color.White, style = Stroke(width = w * 0.07f))
            }
            GearSlot.BOOTS -> {
                drawRoundRect(tierColor, Offset(w * 0.20f, h * 0.32f), Size(w * 0.58f, h * 0.48f), CornerRadius(w * 0.16f))
                drawLine(Color(0xFF67E8F9), Offset(w * 0.68f, h * 0.32f), Offset(w * 0.92f, h * 0.22f), strokeWidth = w * 0.10f, cap = StrokeCap.Round)
                drawLine(Color(0xFF67E8F9), Offset(w * 0.70f, h * 0.48f), Offset(w * 0.94f, h * 0.44f), strokeWidth = w * 0.10f, cap = StrokeCap.Round)
            }
        }
    }
}
