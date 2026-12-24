package com.chronospire.wear.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.chronospire.wear.model.EnemyRole
import com.chronospire.wear.model.GearSlot

/**
 * Bespoke Minimal Chrono-Blade Title Emblem (Exact match to v26 HTML demo — pure vector on #000).
 */
@Composable
fun ChronoBladeEmblem(
    size: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val s = w / 96f

        // Outer subtle steel ring
        drawCircle(
            color = Color(0xFF272E3A),
            radius = 42f * s,
            center = Offset(cx, cy),
            style = Stroke(width = 2.2f * s)
        )
        // Inner dashed gold orbit ring
        drawCircle(
            color = Color(0xFFFBBF24),
            radius = 35f * s,
            center = Offset(cx, cy),
            style = Stroke(
                width = 2.4f * s,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f * s, 8f * s), 0f)
            )
        )
        // Top Golden Blade
        val topBlade = Path().apply {
            moveTo(48f * s, 10f * s)
            lineTo(55f * s, 44f * s)
            lineTo(48f * s, 54f * s)
            lineTo(41f * s, 44f * s)
            close()
        }
        drawPath(topBlade, Color(0xFFFBBF24))
        // Bottom Silver Blade
        val botBlade = Path().apply {
            moveTo(48f * s, 86f * s)
            lineTo(53f * s, 56f * s)
            lineTo(48f * s, 48f * s)
            lineTo(43f * s, 56f * s)
            close()
        }
        drawPath(botBlade, Color(0xFFE2E8F0))
        // Crossguard
        drawLine(
            color = Color(0xFFFBBF24),
            start = Offset(28f * s, 48f * s),
            end = Offset(68f * s, 48f * s),
            strokeWidth = 2.6f * s,
            cap = StrokeCap.Round
        )
        // Glowing Center Core
        drawCircle(Color.Black, radius = 4.6f * s, center = Offset(cx, cy))
        drawCircle(Color(0xFFFDE047), radius = 4.6f * s, center = Offset(cx, cy), style = Stroke(width = 2.5f * s))
    }
}

/**
 * Custom Vector Portraits for all 11 Heroes (matching v26 HTML HERO_SVGS).
 */
@Composable
fun HeroAvatar(
    heroId: String,
    size: Dp = 28.dp,
    locked: Boolean = false,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val s = w / 64f
        val r = 30f * s
        val c = Offset(32f * s, 32f * s)
        val alpha = if (locked) 0.34f else 1f

        val (bgTop, bgBot, ring) = when (heroId) {
            "ironclad" -> Triple(Color(0xFF38BDF8), Color(0xFF0F172A), Color(0xFF94A3B8))
            "bard" -> Triple(Color(0xFF34D399), Color(0xFF064E3B), Color(0xFFFDE047))
            "venom" -> Triple(Color(0xFF22C55E), Color(0xFF052E16), Color(0xFF4ADE80))
            "pyro" -> Triple(Color(0xFFF97316), Color(0xFF450A0A), Color(0xFFFB923C))
            "cleric" -> Triple(Color(0xFFFEF08A), Color(0xFF14532D), Color(0xFFFDE047))
            "ranger" -> Triple(Color(0xFFF59E0B), Color(0xFF1C1917), Color(0xFFFBBF24))
            "chrono" -> Triple(Color(0xFF38BDF8), Color(0xFF1E1B4B), Color(0xFF38BDF8))
            "frost" -> Triple(Color(0xFF67E8F9), Color(0xFF0C4A6E), Color(0xFFA5F3FC))
            "mecha" -> Triple(Color(0xFFF59E0B), Color(0xFF1E293B), Color(0xFFFBBF24))
            "vampire" -> Triple(Color(0xFFE11D48), Color(0xFF1F0318), Color(0xFFFB7185))
            else -> Triple(Color(0xFFA855F7), Color(0xFF090414), Color(0xFFD8B4FE))
        }

        drawCircle(
            brush = Brush.radialGradient(
                listOf(bgTop.copy(alpha = alpha), bgBot.copy(alpha = alpha)),
                center = Offset(32f * s, 22f * s),
                radius = 40f * s
            ),
            radius = r,
            center = c
        )
        drawCircle(color = ring.copy(alpha = alpha), radius = r, center = c, style = Stroke(width = 3f * s))

        when (heroId) {
            "ironclad" -> {
                val helm = Path().apply {
                    moveTo(18f * s, 46f * s)
                    quadraticBezierTo(32f * s, 54f * s, 46f * s, 46f * s)
                    lineTo(48f * s, 30f * s)
                    quadraticBezierTo(32f * s, 14f * s, 16f * s, 30f * s)
                    close()
                }
                drawPath(helm, Color(0xFF64748B).copy(alpha = alpha))
                drawPath(helm, Color(0xFFE2E8F0).copy(alpha = alpha), style = Stroke(width = 2f * s))
                drawRoundRect(Color(0xFF0F172A), Offset(21f * s, 30f * s), Size(22f * s, 7f * s), CornerRadius(3f * s))
                drawRoundRect(Color(0xFF38BDF8).copy(alpha = alpha), Offset(24f * s, 32f * s), Size(6f * s, 3f * s), CornerRadius(1f * s))
                drawRoundRect(Color(0xFF38BDF8).copy(alpha = alpha), Offset(34f * s, 32f * s), Size(6f * s, 3f * s), CornerRadius(1f * s))
            }
            "bard" -> {
                val cloak = Path().apply {
                    moveTo(17f * s, 50f * s)
                    quadraticBezierTo(20f * s, 20f * s, 32f * s, 14f * s)
                    quadraticBezierTo(44f * s, 20f * s, 47f * s, 50f * s)
                    close()
                }
                drawPath(cloak, Color(0xFF065F46).copy(alpha = alpha))
                drawPath(cloak, Color(0xFFFDE047).copy(alpha = alpha), style = Stroke(width = 2f * s))
                // Golden Star Crown
                val star = Path().apply {
                    moveTo(32f * s, 8f * s); lineTo(35f * s, 15f * s); lineTo(42f * s, 16f * s)
                    lineTo(36f * s, 20f * s); lineTo(38f * s, 26f * s); lineTo(32f * s, 22f * s)
                    lineTo(26f * s, 26f * s); lineTo(28f * s, 20f * s); lineTo(22f * s, 16f * s)
                    lineTo(29f * s, 15f * s); close()
                }
                drawPath(star, Color(0xFFFDE047).copy(alpha = alpha))
                drawCircle(Color(0xFFFEF3C7).copy(alpha = alpha), 10f * s, Offset(32f * s, 35f * s))
                drawCircle(Color(0xFF065F46).copy(alpha = alpha), 2.2f * s, Offset(28f * s, 35f * s))
                drawCircle(Color(0xFF065F46).copy(alpha = alpha), 2.2f * s, Offset(36f * s, 35f * s))
            }
            "venom" -> {
                val hood = Path().apply {
                    moveTo(14f * s, 50f * s)
                    quadraticBezierTo(16f * s, 14f * s, 32f * s, 12f * s)
                    quadraticBezierTo(48f * s, 14f * s, 50f * s, 50f * s)
                    close()
                }
                drawPath(hood, Color(0xFF14532D).copy(alpha = alpha))
                drawPath(hood, Color(0xFF86EFAC).copy(alpha = alpha), style = Stroke(width = 2f * s))
                val mask = Path().apply {
                    moveTo(20f * s, 34f * s)
                    quadraticBezierTo(32f * s, 28f * s, 44f * s, 34f * s)
                    lineTo(42f * s, 46f * s)
                    quadraticBezierTo(32f * s, 52f * s, 22f * s, 46f * s)
                    close()
                }
                drawPath(mask, Color(0xFF0F172A))
                val eyeL = Path().apply { moveTo(23f * s, 29f * s); lineTo(30f * s, 31f * s); lineTo(24f * s, 33f * s); close() }
                val eyeR = Path().apply { moveTo(41f * s, 29f * s); lineTo(34f * s, 31f * s); lineTo(40f * s, 33f * s); close() }
                drawPath(eyeL, Color(0xFFA3E635).copy(alpha = alpha))
                drawPath(eyeR, Color(0xFFA3E635).copy(alpha = alpha))
            }
            "pyro" -> {
                val flameHood = Path().apply {
                    moveTo(16f * s, 48f * s)
                    quadraticBezierTo(16f * s, 20f * s, 32f * s, 10f * s)
                    quadraticBezierTo(48f * s, 20f * s, 48f * s, 48f * s)
                    close()
                }
                drawPath(flameHood, Color(0xFF991B1B).copy(alpha = alpha))
                drawPath(flameHood, Color(0xFFFDBA74).copy(alpha = alpha), style = Stroke(width = 2f * s))
                val eyeL = Path().apply { moveTo(23f * s, 31f * s); lineTo(30f * s, 34f * s); lineTo(24f * s, 36f * s); close() }
                val eyeR = Path().apply { moveTo(41f * s, 31f * s); lineTo(34f * s, 34f * s); lineTo(40f * s, 36f * s); close() }
                drawPath(eyeL, Color(0xFFFEF08A).copy(alpha = alpha))
                drawPath(eyeR, Color(0xFFFEF08A).copy(alpha = alpha))
            }
            "cleric" -> {
                drawOval(Color(0xFFFEF08A).copy(alpha = alpha), Offset(18f * s, 10f * s), Size(28f * s, 8f * s), style = Stroke(width = 2.5f * s))
                val robe = Path().apply {
                    moveTo(18f * s, 50f * s)
                    quadraticBezierTo(20f * s, 20f * s, 32f * s, 18f * s)
                    quadraticBezierTo(44f * s, 20f * s, 46f * s, 50f * s)
                    close()
                }
                drawPath(robe, Color(0xFFECFDF5).copy(alpha = alpha))
                drawCircle(Color(0xFFFDE68A).copy(alpha = alpha), 10f * s, Offset(32f * s, 32f * s))
                drawCircle(Color(0xFF14532D).copy(alpha = alpha), 2.2f * s, Offset(28f * s, 32f * s))
                drawCircle(Color(0xFF14532D).copy(alpha = alpha), 2.2f * s, Offset(36f * s, 32f * s))
            }
            "ranger" -> {
                val hood = Path().apply {
                    moveTo(16f * s, 48f * s)
                    quadraticBezierTo(20f * s, 18f * s, 32f * s, 15f * s)
                    quadraticBezierTo(44f * s, 18f * s, 48f * s, 48f * s)
                    close()
                }
                drawPath(hood, Color(0xFF3F3F46).copy(alpha = alpha))
                drawPath(hood, Color(0xFFD4D4D8).copy(alpha = alpha), style = Stroke(width = 2f * s))
                drawCircle(Color(0xFFFBBF24).copy(alpha = alpha), 2.6f * s, Offset(27f * s, 31f * s))
                drawCircle(Color(0xFFFBBF24).copy(alpha = alpha), 2.6f * s, Offset(37f * s, 31f * s))
            }
            "chrono" -> {
                drawCircle(
                    color = Color(0xFFFDE047).copy(alpha = alpha),
                    radius = 19f * s,
                    center = c,
                    style = Stroke(width = 2f * s, pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f * s, 3f * s), 0f))
                )
                drawCircle(Color(0xFF38BDF8).copy(alpha = alpha), 3f * s, Offset(27f * s, 32f * s))
                drawCircle(Color(0xFF38BDF8).copy(alpha = alpha), 3f * s, Offset(37f * s, 32f * s))
            }
            "frost" -> {
                val crown = Path().apply {
                    moveTo(22f * s, 22f * s); lineTo(27f * s, 10f * s); lineTo(32f * s, 20f * s)
                    lineTo(37f * s, 10f * s); lineTo(42f * s, 22f * s); close()
                }
                drawPath(crown, Color(0xFFE0F2FE).copy(alpha = alpha))
                drawCircle(Color(0xFFE0F2FE).copy(alpha = alpha), 12f * s, Offset(32f * s, 34f * s))
                drawCircle(Color(0xFF0284C7).copy(alpha = alpha), 2.4f * s, Offset(28f * s, 33f * s))
                drawCircle(Color(0xFF0284C7).copy(alpha = alpha), 2.4f * s, Offset(36f * s, 33f * s))
            }
            "mecha" -> {
                drawRoundRect(Color(0xFF334155).copy(alpha = alpha), Offset(17f * s, 18f * s), Size(30f * s, 28f * s), CornerRadius(7f * s))
                drawRoundRect(Color(0xFFFBBF24).copy(alpha = alpha), Offset(17f * s, 18f * s), Size(30f * s, 28f * s), CornerRadius(7f * s), style = Stroke(width = 2.5f * s))
                drawCircle(Color(0xFF38BDF8).copy(alpha = alpha), 3f * s, Offset(27f * s, 29.5f * s))
                drawCircle(Color(0xFFF97316).copy(alpha = alpha), 3f * s, Offset(37f * s, 29.5f * s))
            }
            "vampire" -> {
                drawCircle(Color(0xFFF8FAFC).copy(alpha = alpha), 13f * s, Offset(32f * s, 33f * s))
                drawCircle(Color(0xFFE11D48).copy(alpha = alpha), 2.6f * s, Offset(27f * s, 32f * s))
                drawCircle(Color(0xFFE11D48).copy(alpha = alpha), 2.6f * s, Offset(37f * s, 32f * s))
            }
            else -> {
                val hood = Path().apply {
                    moveTo(14f * s, 52f * s)
                    quadraticBezierTo(16f * s, 14f * s, 32f * s, 10f * s)
                    quadraticBezierTo(48f * s, 14f * s, 50f * s, 52f * s)
                    close()
                }
                drawPath(hood, Color(0xFF1E1B4B).copy(alpha = alpha))
                drawPath(hood, Color(0xFFC084FC).copy(alpha = alpha), style = Stroke(width = 2f * s))
                drawCircle(Color(0xFFF0ABFC).copy(alpha = alpha), 2.8f * s, Offset(28f * s, 31f * s))
                drawCircle(Color(0xFFF0ABFC).copy(alpha = alpha), 2.8f * s, Offset(36f * s, 31f * s))
            }
        }
    }
}

/**
 * Custom Vector Enemy Portrait with Role Emblem (Crown / Shield / Healer Cross / War Horn / Summon Egg).
 */
@Composable
fun EnemyAvatar(
    templateId: String,
    role: EnemyRole = EnemyRole.DPS,
    size: Dp = 32.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val (body, stroke, eye) = when {
            templateId.contains("goblin") || templateId.contains("Slime") || templateId.contains("slime") || templateId == "boss1" || templateId == "bramble" ->
                Triple(Color(0xFF15803D), Color(0xFF86EFAC), Color(0xFFFEF08A))
            templateId in setOf("spider", "wraith", "darkPriest", "necromancer", "shadowImp") ->
                Triple(Color(0xFF581C87), Color(0xFFC084FC), Color(0xFFF43F5E))
            templateId in setOf("wolf", "assassin") ->
                Triple(Color(0xFF27272A), Color(0xFFA1A1AA), Color(0xFFFB7185))
            templateId in setOf("flamePriest", "warDrummer", "drake", "boss3") ->
                Triple(Color(0xFFDC2626), Color(0xFFFB923C), Color(0xFFFEF08A))
            templateId in setOf("gargoyle", "golem", "boss2", "mechFactory", "miniDrone") ->
                Triple(Color(0xFF475569), Color(0xFF38BDF8), Color(0xFFEF4444))
            else -> Triple(Color(0xFF312E81), Color(0xFF818CF8), Color(0xFFFDE047))
        }

        if (role == EnemyRole.BOSS || templateId.startsWith("boss") || templateId == "wraith") {
            val crown = Path().apply {
                moveTo(w * 0.28f, h * 0.24f)
                lineTo(w * 0.36f, h * 0.06f)
                lineTo(w * 0.50f, h * 0.18f)
                lineTo(w * 0.64f, h * 0.06f)
                lineTo(w * 0.72f, h * 0.24f)
                close()
            }
            drawPath(crown, Color(0xFFFACC15))
        }

        drawOval(color = body, topLeft = Offset(w * 0.14f, h * 0.20f), size = Size(w * 0.66f, h * 0.62f))
        drawOval(color = stroke, topLeft = Offset(w * 0.14f, h * 0.20f), size = Size(w * 0.66f, h * 0.62f), style = Stroke(width = w * 0.045f))
        drawCircle(eye, w * 0.068f, Offset(w * 0.37f, h * 0.48f))
        drawCircle(eye, w * 0.068f, Offset(w * 0.57f, h * 0.48f))
        drawLine(Color(0xFF09090B), Offset(w * 0.34f, h * 0.65f), Offset(w * 0.60f, h * 0.65f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)

        // Role Emblem Overlay
        when (role) {
            EnemyRole.TANK -> {
                val sh = Path().apply {
                    moveTo(w * 0.74f, h * 0.30f); lineTo(w * 0.94f, h * 0.38f)
                    lineTo(w * 0.90f, h * 0.66f); lineTo(w * 0.74f, h * 0.76f)
                    lineTo(w * 0.58f, h * 0.66f); lineTo(w * 0.54f, h * 0.38f); close()
                }
                drawPath(sh, Color(0xFF475569))
                drawPath(sh, Color(0xFFE2E8F0), style = Stroke(width = w * 0.04f))
            }
            EnemyRole.HEALER -> {
                drawLine(Color(0xFF4ADE80), Offset(w * 0.80f, h * 0.18f), Offset(w * 0.80f, h * 0.42f), strokeWidth = w * 0.09f, cap = StrokeCap.Round)
                drawLine(Color(0xFF4ADE80), Offset(w * 0.68f, h * 0.30f), Offset(w * 0.92f, h * 0.30f), strokeWidth = w * 0.09f, cap = StrokeCap.Round)
            }
            EnemyRole.BUFFER -> {
                val horn = Path().apply {
                    moveTo(w * 0.70f, h * 0.34f); lineTo(w * 0.95f, h * 0.18f); lineTo(w * 0.92f, h * 0.48f); close()
                }
                drawPath(horn, Color(0xFFFACC15))
                drawPath(horn, Color.White, style = Stroke(width = w * 0.03f))
            }
            EnemyRole.SUMMONER -> {
                drawCircle(Color(0xFFC084FC), w * 0.13f, Offset(w * 0.82f, h * 0.62f))
                drawCircle(Color.White, w * 0.13f, Offset(w * 0.82f, h * 0.62f), style = Stroke(width = w * 0.03f))
            }
            else -> {}
        }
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
