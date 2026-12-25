package com.chronospire.wear.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.Text
import com.chronospire.wear.model.Element

/**
 * Exact v26 OLED Color Tokens matching chrono_spire_watch_demo.html.
 */
object OledColors {
    val Void = Color(0xFF000000)
    val Card = Color(0xFF080B11)
    val CardHi = Color(0xFF0E131D)
    val PillBg = Color(0xFF05070B)
    val HudPillBg = Color(0xFF05080F)
    val ChipBg = Color(0xFF04070D)
    val Border = Color(0xFF232B38)
    val PillBorder = Color(0xFF263040)
    val ChipBorder = Color(0xFF273245)
    val Muted = Color(0xFF94A3B8)
    val Amber = Color(0xFFFBBF24)
    val Yellow = Color(0xFFFDE047)
    val Cyan = Color(0xFF22D3EE)
    val Sky = Color(0xFF38BDF8)
    val Rose = Color(0xFFFB7185)
    val Crimson = Color(0xFFF43F5E)
    val Emerald = Color(0xFF34D399)
    val Violet = Color(0xFFA78BFA)
    val Purple = Color(0xFFC084FC)
}

enum class HudIconType {
    ATK, AOE, PIERCE, SHIELD, PARRY, THORNS, AGGRO, TAUNT, TARGET,
    PHYS, POISON, BURN, VOLT, ICE, LIGHT, BLOOD, SCYTHE, NEUTRAL,
    STR, ECHO, TURRET, HASTE, DELAY, VULNERABLE, WEAKENED, BREAK, BROKEN,
    HEAL, ALLY, DRAW, SUMMON,
    AP, EGO, FLOOR, GOLD, SHARD, POTION, BAG, SPD, INFO, PLAY, LOCK, BOOK, ALCHEMY, CROWN
}

fun Element.toHudIcon(): HudIconType = when (this) {
    Element.PHYS -> HudIconType.PHYS
    Element.POISON -> HudIconType.POISON
    Element.VOLT -> HudIconType.VOLT
    Element.LIGHT -> HudIconType.LIGHT
    Element.FIRE -> HudIconType.BURN
    Element.NEUTRAL -> HudIconType.NEUTRAL
}

/**
 * Zero OS emoji mismatch: hand-drawn OLED vector icons matching SVG_ICONS 1-to-1!
 */
@Composable
fun HudIcon(
    type: HudIconType,
    size: Dp = 12.dp,
    tint: Color = Color.Unspecified,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val s = this.size.width / 24f
        fun stroke(w: Float, cap: StrokeCap = StrokeCap.Round) =
            Stroke(width = w * s, cap = cap, join = StrokeJoin.Round)

        when (type) {
            HudIconType.ATK, HudIconType.PHYS -> {
                val fill = if (type == HudIconType.ATK) Color(0xFFFB7185) else Color(0xFFCBD5E1)
                val p = Path().apply {
                    moveTo(5f * s, 19f * s); lineTo(17f * s, 4f * s); lineTo(20f * s, 7f * s); lineTo(8f * s, 20f * s); close()
                }
                drawPath(p, fill)
                drawPath(p, Color.White, style = stroke(1.5f))
                drawLine(Color(0xFFE2E8F0), Offset(4f * s, 15f * s), Offset(9f * s, 20f * s), strokeWidth = 2.4f * s, cap = StrokeCap.Round)
            }
            HudIconType.AOE -> {
                val p1 = Path().apply { moveTo(3f * s, 16f * s); cubicTo(7f * s, 10f * s, 14f * s, 7f * s, 21f * s, 8f * s) }
                val p2 = Path().apply { moveTo(4f * s, 20f * s); cubicTo(9f * s, 14f * s, 15f * s, 12f * s, 21f * s, 14f * s) }
                drawPath(p1, Color(0xFFFB7185), style = stroke(2.6f))
                drawPath(p2, Color(0xFFFDE047), style = stroke(2.2f))
                drawCircle(Color(0xFFFDA4AF), 2.2f * s, Offset(19f * s, 8f * s))
            }
            HudIconType.PIERCE -> {
                val sh = Path().apply {
                    moveTo(12f * s, 3f * s); lineTo(19f * s, 6f * s); lineTo(19f * s, 12f * s)
                    cubicTo(19f * s, 16.5f * s, 16f * s, 19.5f * s, 12f * s, 21f * s)
                    cubicTo(8f * s, 19.5f * s, 5f * s, 16.5f * s, 5f * s, 12f * s); lineTo(5f * s, 6f * s); close()
                }
                drawPath(sh, Color(0xFF1E293B))
                drawPath(sh, Color(0xFF94A3B8), style = stroke(1.6f))
                drawLine(Color(0xFFF43F5E), Offset(3f * s, 20f * s), Offset(21f * s, 4f * s), strokeWidth = 2.6f * s, cap = StrokeCap.Round)
            }
            HudIconType.SHIELD -> {
                val sh = Path().apply {
                    moveTo(12f * s, 2f * s); lineTo(20f * s, 5.5f * s); lineTo(20f * s, 12f * s)
                    cubicTo(20f * s, 17f * s, 16.5f * s, 20.5f * s, 12f * s, 22f * s)
                    cubicTo(7.5f * s, 20.5f * s, 4f * s, 17f * s, 4f * s, 12f * s); lineTo(4f * s, 5.5f * s); close()
                }
                drawPath(sh, Color(0xFF0284C7))
                drawPath(sh, Color(0xFF7DD3FC), style = stroke(2f))
            }
            HudIconType.PARRY -> {
                val blade = Path().apply {
                    moveTo(4f * s, 19f * s); lineTo(16f * s, 5f * s); lineTo(19f * s, 8f * s); lineTo(7f * s, 20f * s); close()
                }
                drawPath(blade, Color(0xFF22D3EE))
                drawPath(blade, Color(0xFFECFEFF), style = stroke(1.5f))
                val arc = Path().apply { moveTo(5f * s, 6f * s); cubicTo(9f * s, 4f * s, 15f * s, 5f * s, 19f * s, 10f * s) }
                drawPath(arc, Color(0xFFFDE047), style = stroke(2.4f))
                drawCircle(Color(0xFFFDE047), 2.5f * s, Offset(17.5f * s, 7.5f * s))
            }
            HudIconType.THORNS -> {
                val pts = listOf(12f to 1.5f, 14.8f to 7.5f, 21.5f to 6.5f, 16.8f to 11.5f, 21.5f to 17f, 14.8f to 16f, 12f to 22.5f, 9.2f to 16f, 2.5f to 17f, 7.2f to 11.5f, 2.5f to 6.5f, 9.2f to 7.5f)
                val p = Path().apply { moveTo(pts[0].first * s, pts[0].second * s); pts.drop(1).forEach { lineTo(it.first * s, it.second * s) }; close() }
                drawPath(p, Color(0xFFD97706))
                drawPath(p, Color(0xFFFEF08A), style = stroke(1.5f))
                drawCircle(Color(0xFFFEF08A), 3f * s, Offset(12f * s, 12f * s))
            }
            HudIconType.AGGRO -> {
                drawCircle(Color(0xFF7F1D1D), 8f * s, Offset(12f * s, 12f * s))
                drawCircle(Color(0xFFFBBF24), 8f * s, Offset(12f * s, 12f * s), style = stroke(2f))
                drawCircle(Color(0xFFEF4444), 3.5f * s, Offset(12f * s, 12f * s))
                drawLine(Color(0xFFFDE047), Offset(12f * s, 1.5f * s), Offset(12f * s, 6f * s), strokeWidth = 2.2f * s, cap = StrokeCap.Round)
                drawLine(Color(0xFFFDE047), Offset(12f * s, 18f * s), Offset(12f * s, 22.5f * s), strokeWidth = 2.2f * s, cap = StrokeCap.Round)
                drawLine(Color(0xFFFDE047), Offset(1.5f * s, 12f * s), Offset(6f * s, 12f * s), strokeWidth = 2.2f * s, cap = StrokeCap.Round)
                drawLine(Color(0xFFFDE047), Offset(18f * s, 12f * s), Offset(22.5f * s, 12f * s), strokeWidth = 2.2f * s, cap = StrokeCap.Round)
            }
            HudIconType.TAUNT -> {
                drawCircle(Color(0xFF854D0E), 8.5f * s, Offset(12f * s, 12f * s))
                drawCircle(Color(0xFFFACC15), 8.5f * s, Offset(12f * s, 12f * s), style = stroke(2f))
                drawCircle(Color(0xFFFEF08A), 4f * s, Offset(12f * s, 12f * s), style = stroke(2f))
                drawLine(Color(0xFFFDE047), Offset(12f * s, 1.5f * s), Offset(12f * s, 6f * s), strokeWidth = 2.2f * s, cap = StrokeCap.Round)
                drawLine(Color(0xFFFDE047), Offset(12f * s, 18f * s), Offset(12f * s, 22.5f * s), strokeWidth = 2.2f * s, cap = StrokeCap.Round)
                drawLine(Color(0xFFFDE047), Offset(1.5f * s, 12f * s), Offset(6f * s, 12f * s), strokeWidth = 2.2f * s, cap = StrokeCap.Round)
                drawLine(Color(0xFFFDE047), Offset(18f * s, 12f * s), Offset(22.5f * s, 12f * s), strokeWidth = 2.2f * s, cap = StrokeCap.Round)
            }
            HudIconType.TARGET -> {
                drawCircle(Color(0xFFFB923C), 7f * s, Offset(12f * s, 12f * s), style = stroke(2.2f))
                drawCircle(Color(0xFFFDE047), 2.4f * s, Offset(12f * s, 12f * s))
                drawLine(Color(0xFFFB923C), Offset(12f * s, 2f * s), Offset(12f * s, 6f * s), strokeWidth = 2f * s, cap = StrokeCap.Round)
                drawLine(Color(0xFFFB923C), Offset(12f * s, 18f * s), Offset(12f * s, 22f * s), strokeWidth = 2f * s, cap = StrokeCap.Round)
                drawLine(Color(0xFFFB923C), Offset(2f * s, 12f * s), Offset(6f * s, 12f * s), strokeWidth = 2f * s, cap = StrokeCap.Round)
                drawLine(Color(0xFFFB923C), Offset(18f * s, 12f * s), Offset(22f * s, 12f * s), strokeWidth = 2f * s, cap = StrokeCap.Round)
            }
            HudIconType.POISON -> {
                val drop = Path().apply {
                    moveTo(12f * s, 2.5f * s)
                    cubicTo(12f * s, 2.5f * s, 5.5f * s, 10f * s, 5.5f * s, 15f * s)
                    cubicTo(5.5f * s, 18.6f * s, 8.4f * s, 21.5f * s, 12f * s, 21.5f * s)
                    cubicTo(15.6f * s, 21.5f * s, 18.5f * s, 18.6f * s, 18.5f * s, 15f * s)
                    cubicTo(18.5f * s, 10f * s, 12f * s, 2.5f * s, 12f * s, 2.5f * s); close()
                }
                drawPath(drop, Color(0xFF16A34A))
                drawPath(drop, Color(0xFFBEF264), style = stroke(1.9f))
                drawCircle(Color(0xFFD9F99D), 1.6f * s, Offset(10f * s, 15.5f * s))
                drawCircle(Color(0xFFECFCCB), 1.15f * s, Offset(14.2f * s, 13.5f * s))
            }
            HudIconType.BURN -> {
                val fl = Path().apply {
                    moveTo(12.5f * s, 2f * s)
                    cubicTo(15f * s, 6.5f * s, 19f * s, 9f * s, 19f * s, 14f * s)
                    cubicTo(19f * s, 18.5f * s, 15.8f * s, 21.5f * s, 12f * s, 21.5f * s)
                    cubicTo(8.2f * s, 21.5f * s, 5f * s, 18.5f * s, 5f * s, 14f * s)
                    cubicTo(5f * s, 10f * s, 8.5f * s, 7f * s, 12.5f * s, 2f * s); close()
                }
                drawPath(fl, Color(0xFFEA580C))
                drawPath(fl, Color(0xFFFDE047), style = stroke(1.6f))
                drawCircle(Color(0xFFFEF08A), 3f * s, Offset(12f * s, 16.5f * s))
            }
            HudIconType.VOLT, HudIconType.AP -> {
                val fill = if (type == HudIconType.AP) Color(0xFF22D3EE) else Color(0xFF38BDF8)
                val p = Path().apply {
                    moveTo(13f * s, 2f * s); lineTo(4f * s, 14f * s); lineTo(11f * s, 14f * s)
                    lineTo(10f * s, 22f * s); lineTo(20f * s, 10f * s); lineTo(13f * s, 10f * s); close()
                }
                drawPath(p, fill)
                drawPath(p, Color(0xFFECFEFF), style = stroke(1.5f))
            }
            HudIconType.ICE -> {
                drawLine(Color(0xFF67E8F9), Offset(12f * s, 2f * s), Offset(12f * s, 22f * s), strokeWidth = 2.2f * s, cap = StrokeCap.Round)
                drawLine(Color(0xFF67E8F9), Offset(3.5f * s, 7f * s), Offset(20.5f * s, 17f * s), strokeWidth = 2.2f * s, cap = StrokeCap.Round)
                drawLine(Color(0xFF67E8F9), Offset(20.5f * s, 7f * s), Offset(3.5f * s, 17f * s), strokeWidth = 2.2f * s, cap = StrokeCap.Round)
                drawCircle(Color(0xFF0891B2), 3f * s, Offset(12f * s, 12f * s))
                drawCircle(Color(0xFFECFEFF), 3f * s, Offset(12f * s, 12f * s), style = stroke(1.5f))
            }
            HudIconType.LIGHT -> {
                val p = Path().apply {
                    moveTo(12f * s, 2f * s); lineTo(14.5f * s, 9.5f * s); lineTo(22f * s, 12f * s)
                    lineTo(14.5f * s, 14.5f * s); lineTo(12f * s, 22f * s); lineTo(9.5f * s, 14.5f * s)
                    lineTo(2f * s, 12f * s); lineTo(9.5f * s, 9.5f * s); close()
                }
                drawPath(p, Color(0xFFFDE047))
                drawPath(p, Color.White, style = stroke(1.3f))
            }
            HudIconType.BLOOD -> {
                val drop = Path().apply {
                    moveTo(12f * s, 2.5f * s)
                    cubicTo(12f * s, 2.5f * s, 6f * s, 10f * s, 6f * s, 15f * s)
                    cubicTo(6f * s, 18.5f * s, 8.7f * s, 21f * s, 12f * s, 21f * s)
                    cubicTo(15.3f * s, 21f * s, 18f * s, 18.5f * s, 18f * s, 15f * s)
                    cubicTo(18f * s, 10f * s, 12f * s, 2.5f * s, 12f * s, 2.5f * s); close()
                }
                drawPath(drop, Color(0xFFE11D48))
                drawPath(drop, Color(0xFFFDA4AF), style = stroke(1.8f))
            }
            HudIconType.SCYTHE -> {
                drawLine(Color(0xFFE2E8F0), Offset(6f * s, 21f * s), Offset(16f * s, 5f * s), strokeWidth = 2.2f * s, cap = StrokeCap.Round)
                val b = Path().apply { moveTo(16f * s, 5f * s); cubicTo(11f * s, 3f * s, 5f * s, 6f * s, 4f * s, 11f * s); lineTo(16f * s, 10f * s); close() }
                drawPath(b, Color(0xFFA855F7))
                drawPath(b, Color(0xFFF5D0FE), style = stroke(1.4f))
            }
            HudIconType.NEUTRAL -> {
                drawCircle(Color(0xFF67E8F9), 8.5f * s, Offset(12f * s, 12f * s), style = stroke(2f))
                drawOval(Color(0xFF67E8F9), Offset(8f * s, 3.5f * s), Size(8f * s, 17f * s), style = stroke(1.5f))
                drawLine(Color(0xFF67E8F9), Offset(4f * s, 12f * s), Offset(20f * s, 12f * s), strokeWidth = 1.6f * s)
            }
            HudIconType.STR -> {
                val p = Path().apply {
                    moveTo(12f * s, 3f * s); lineTo(20f * s, 11f * s); lineTo(15.5f * s, 11f * s)
                    lineTo(15.5f * s, 21f * s); lineTo(8.5f * s, 21f * s); lineTo(8.5f * s, 11f * s); lineTo(4f * s, 11f * s); close()
                }
                drawPath(p, Color(0xFFF97316))
                drawPath(p, Color(0xFFFEF08A), style = stroke(1.8f))
            }
            HudIconType.ECHO -> {
                drawRoundRect(Color(0xFF7E22CE), Offset(3f * s, 6f * s), Size(11f * s, 14f * s), CornerRadius(2.5f * s))
                drawRoundRect(Color(0xFFE879F9), Offset(3f * s, 6f * s), Size(11f * s, 14f * s), CornerRadius(2.5f * s), style = stroke(1.6f))
                drawRoundRect(Color(0xFFA855F7), Offset(10f * s, 3f * s), Size(11f * s, 14f * s), CornerRadius(2.5f * s))
                drawRoundRect(Color(0xFFF5D0FE), Offset(10f * s, 3f * s), Size(11f * s, 14f * s), CornerRadius(2.5f * s), style = stroke(1.6f))
            }
            HudIconType.TURRET -> {
                drawRoundRect(Color(0xFF334155), Offset(3f * s, 13f * s), Size(14f * s, 7f * s), CornerRadius(2f * s))
                drawRoundRect(Color(0xFF38BDF8), Offset(3f * s, 13f * s), Size(14f * s, 7f * s), CornerRadius(2f * s), style = stroke(1.6f))
                drawRoundRect(Color(0xFFF97316), Offset(11f * s, 7f * s), Size(10f * s, 4.5f * s), CornerRadius(1.5f * s))
                drawCircle(Color(0xFF0EA5E9), 3.5f * s, Offset(9f * s, 10.5f * s))
            }
            HudIconType.HASTE -> {
                val p1 = Path().apply { moveTo(3f * s, 5f * s); lineTo(12f * s, 12f * s); lineTo(3f * s, 19f * s); close() }
                val p2 = Path().apply { moveTo(12f * s, 5f * s); lineTo(21f * s, 12f * s); lineTo(12f * s, 19f * s); close() }
                drawPath(p1, Color(0xFF10B981)); drawPath(p1, Color(0xFFA7F3D0), style = stroke(1.5f))
                drawPath(p2, Color(0xFF34D399)); drawPath(p2, Color(0xFFECFDF5), style = stroke(1.5f))
            }
            HudIconType.DELAY -> {
                val p1 = Path().apply { moveTo(21f * s, 5f * s); lineTo(12f * s, 12f * s); lineTo(21f * s, 19f * s); close() }
                val p2 = Path().apply { moveTo(12f * s, 5f * s); lineTo(3f * s, 12f * s); lineTo(12f * s, 19f * s); close() }
                drawPath(p1, Color(0xFF6366F1)); drawPath(p1, Color(0xFFC7D2FE), style = stroke(1.5f))
                drawPath(p2, Color(0xFF818CF8)); drawPath(p2, Color(0xFFE0E7FF), style = stroke(1.5f))
            }
            HudIconType.VULNERABLE -> {
                val l = Path().apply {
                    moveTo(11f * s, 2.5f * s); lineTo(4f * s, 5.5f * s); lineTo(4f * s, 12f * s)
                    lineTo(11f * s, 21.5f * s); lineTo(10f * s, 14f * s); lineTo(12.5f * s, 11f * s); close()
                }
                val r = Path().apply {
                    moveTo(13.5f * s, 2.5f * s); lineTo(20f * s, 5.5f * s); lineTo(20f * s, 12f * s)
                    lineTo(13.5f * s, 21.5f * s); lineTo(15f * s, 14f * s); lineTo(12.5f * s, 11f * s); close()
                }
                drawPath(l, Color(0xFFE11D48)); drawPath(l, Color(0xFFFDA4AF), style = stroke(1.4f))
                drawPath(r, Color(0xFFBE123C)); drawPath(r, Color(0xFFFECDD3), style = stroke(1.4f))
            }
            HudIconType.WEAKENED -> {
                val p = Path().apply {
                    moveTo(12f * s, 21f * s); lineTo(4f * s, 13f * s); lineTo(8.5f * s, 13f * s)
                    lineTo(8.5f * s, 3f * s); lineTo(15.5f * s, 3f * s); lineTo(15.5f * s, 13f * s); lineTo(20f * s, 13f * s); close()
                }
                drawPath(p, Color(0xFF7C3AED))
                drawPath(p, Color(0xFFDDD6FE), style = stroke(1.8f))
            }
            HudIconType.BREAK, HudIconType.BROKEN -> {
                val p = Path().apply {
                    moveTo(12f * s, 2f * s); lineTo(21f * s, 12f * s); lineTo(12f * s, 22f * s); lineTo(3f * s, 12f * s); close()
                }
                drawPath(p, if (type == HudIconType.BROKEN) Color(0xFFCA8A04) else Color(0xFFFACC15))
                drawPath(p, Color(0xFFFEF9C3), style = stroke(1.7f))
                if (type == HudIconType.BROKEN) {
                    val cr = Path().apply { moveTo(13f * s, 4f * s); lineTo(9.5f * s, 12f * s); lineTo(14f * s, 12f * s); lineTo(10.5f * s, 20f * s) }
                    drawPath(cr, Color.White, style = stroke(2.1f))
                }
            }
            HudIconType.HEAL -> {
                val p = Path().apply {
                    moveTo(9f * s, 3f * s); lineTo(15f * s, 3f * s); lineTo(15f * s, 9f * s); lineTo(21f * s, 9f * s)
                    lineTo(21f * s, 15f * s); lineTo(15f * s, 15f * s); lineTo(15f * s, 21f * s); lineTo(9f * s, 21f * s)
                    lineTo(9f * s, 15f * s); lineTo(3f * s, 15f * s); lineTo(3f * s, 9f * s); lineTo(9f * s, 9f * s); close()
                }
                drawPath(p, Color(0xFF22C55E))
                drawPath(p, Color(0xFFBBF7D0), style = stroke(1.6f))
            }
            HudIconType.ALLY -> {
                drawCircle(Color(0xFF10B981), 4f * s, Offset(12f * s, 8.5f * s))
                drawCircle(Color(0xFFA7F3D0), 4f * s, Offset(12f * s, 8.5f * s), style = stroke(1.5f))
                val b = Path().apply { moveTo(5f * s, 20f * s); cubicTo(5f * s, 16f * s, 8f * s, 14f * s, 12f * s, 14f * s); cubicTo(16f * s, 14f * s, 19f * s, 16f * s, 19f * s, 20f * s) }
                drawPath(b, Color(0xFF059669))
                drawPath(b, Color(0xFFA7F3D0), style = stroke(1.6f))
            }
            HudIconType.DRAW -> {
                drawRoundRect(Color(0xFF0E7490), Offset(4f * s, 4f * s), Size(11f * s, 15f * s), CornerRadius(2.5f * s))
                drawRoundRect(Color(0xFF67E8F9), Offset(4f * s, 4f * s), Size(11f * s, 15f * s), CornerRadius(2.5f * s), style = stroke(1.7f))
                drawLine(Color(0xFFFEF08A), Offset(16f * s, 10f * s), Offset(22f * s, 10f * s), strokeWidth = 2.4f * s, cap = StrokeCap.Round)
                drawLine(Color(0xFFFEF08A), Offset(19f * s, 7f * s), Offset(19f * s, 13f * s), strokeWidth = 2.4f * s, cap = StrokeCap.Round)
            }
            HudIconType.SUMMON -> {
                drawCircle(Color(0xFF6B21A8), 8.5f * s, Offset(12f * s, 12f * s))
                drawCircle(Color(0xFFE879F9), 8.5f * s, Offset(12f * s, 12f * s), style = Stroke(width = 2f * s, pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f * s, 2f * s))))
                drawCircle(Color(0xFFFEF08A), 1.5f * s, Offset(9.5f * s, 11f * s))
                drawCircle(Color(0xFFFEF08A), 1.5f * s, Offset(14.5f * s, 11f * s))
            }
            HudIconType.EGO -> {
                val pts = listOf(12f to 2f, 14.9f to 8.6f, 22f to 9.3f, 16.6f to 14f, 18.2f to 21f, 12f to 17.3f, 5.8f to 21f, 7.4f to 14f, 2f to 9.3f, 9.1f to 8.6f)
                val p = Path().apply { moveTo(pts[0].first * s, pts[0].second * s); pts.drop(1).forEach { lineTo(it.first * s, it.second * s) }; close() }
                drawPath(p, Color(0xFFFACC15))
                drawPath(p, Color(0xFFFEF9C3), style = stroke(1.5f))
            }
            HudIconType.FLOOR -> {
                val p = Path().apply {
                    moveTo(12f * s, 2f * s); lineTo(17f * s, 9f * s); lineTo(15f * s, 9f * s)
                    lineTo(15f * s, 21f * s); lineTo(9f * s, 21f * s); lineTo(9f * s, 9f * s); lineTo(7f * s, 9f * s); close()
                }
                drawPath(p, if (tint != Color.Unspecified) tint else Color(0xFFF59E0B))
                drawPath(p, Color(0xFFFEF3C7), style = stroke(1.5f))
                drawLine(Color(0xFFFDE68A), Offset(6f * s, 21f * s), Offset(18f * s, 21f * s), strokeWidth = 2f * s, cap = StrokeCap.Round)
            }
            HudIconType.GOLD -> {
                drawCircle(Color(0xFFD97706), 9f * s, Offset(12f * s, 12f * s))
                drawCircle(Color(0xFFFDE047), 9f * s, Offset(12f * s, 12f * s), style = stroke(2f))
                drawCircle(Color(0xFFFEF9C3), 4.5f * s, Offset(12f * s, 12f * s), style = stroke(1.6f))
            }
            HudIconType.SHARD -> {
                val p = Path().apply { moveTo(12f * s, 2f * s); lineTo(20f * s, 10f * s); lineTo(12f * s, 22f * s); lineTo(4f * s, 10f * s); close() }
                drawPath(p, Color(0xFF8B5CF6))
                drawPath(p, Color(0xFFEDE9FE), style = stroke(1.6f))
                drawLine(Color(0xFFDDD6FE), Offset(4f * s, 10f * s), Offset(20f * s, 10f * s), strokeWidth = 1.2f * s)
            }
            HudIconType.POTION, HudIconType.ALCHEMY -> {
                val p = Path().apply {
                    moveTo(10f * s, 3f * s); lineTo(10f * s, 8f * s); lineTo(5.5f * s, 15.5f * s)
                    cubicTo(5.5f * s, 19f * s, 7.5f * s, 21f * s, 12f * s, 21f * s)
                    cubicTo(16.5f * s, 21f * s, 18.5f * s, 19f * s, 18.5f * s, 15.5f * s)
                    lineTo(14f * s, 8f * s); lineTo(14f * s, 3f * s); close()
                }
                val body = if (type == HudIconType.ALCHEMY) Color(0xFFD97706) else Color(0xFF7E22CE)
                val edge = if (type == HudIconType.ALCHEMY) Color(0xFFFDE047) else Color(0xFFE879F9)
                drawPath(p, body)
                drawPath(p, edge, style = stroke(1.8f))
                drawLine(edge, Offset(8.5f * s, 3f * s), Offset(15.5f * s, 3f * s), strokeWidth = 1.8f * s, cap = StrokeCap.Round)
                drawLine(Color(0xFFF5D0FE), Offset(7.5f * s, 15.5f * s), Offset(16.5f * s, 15.5f * s), strokeWidth = 1.5f * s, cap = StrokeCap.Round)
            }
            HudIconType.BAG -> {
                drawRoundRect(Color(0xFF92400E), Offset(4f * s, 8f * s), Size(16f * s, 13f * s), CornerRadius(3f * s))
                drawRoundRect(Color(0xFFFBBF24), Offset(4f * s, 8f * s), Size(16f * s, 13f * s), CornerRadius(3f * s), style = stroke(1.8f))
                drawArc(Color(0xFFFDE68A), 180f, 180f, false, Offset(9f * s, 3.5f * s), Size(6f * s, 9f * s), style = stroke(1.8f))
                drawRoundRect(Color(0xFFFEF08A), Offset(10f * s, 12f * s), Size(4f * s, 3f * s), CornerRadius(1f * s))
            }
            HudIconType.SPD -> {
                drawLine(Color(0xFF67E8F9), Offset(3f * s, 9f * s), Offset(17f * s, 9f * s), strokeWidth = 2.2f * s, cap = StrokeCap.Round)
                drawLine(Color(0xFF67E8F9), Offset(6f * s, 13f * s), Offset(21f * s, 13f * s), strokeWidth = 2.2f * s, cap = StrokeCap.Round)
                drawLine(Color(0xFF67E8F9), Offset(4f * s, 17f * s), Offset(14f * s, 17f * s), strokeWidth = 2.2f * s, cap = StrokeCap.Round)
            }
            HudIconType.INFO -> {
                drawCircle(Color(0xFF0F172A), 9f * s, Offset(12f * s, 12f * s))
                drawCircle(Color(0xFF94A3B8), 9f * s, Offset(12f * s, 12f * s), style = stroke(2f))
                drawLine(Color(0xFFF8FAFC), Offset(12f * s, 10.5f * s), Offset(12f * s, 16.5f * s), strokeWidth = 2.4f * s, cap = StrokeCap.Round)
                drawCircle(Color(0xFFF8FAFC), 1.3f * s, Offset(12f * s, 7.2f * s))
            }
            HudIconType.PLAY -> {
                val p = Path().apply { moveTo(6f * s, 4f * s); lineTo(20f * s, 12f * s); lineTo(6f * s, 20f * s); close() }
                drawPath(p, if (tint != Color.Unspecified) tint else Color.Black)
            }
            HudIconType.LOCK -> {
                drawRoundRect(Color(0xFF94A3B8), Offset(5f * s, 11f * s), Size(14f * s, 10f * s), CornerRadius(2.5f * s), style = stroke(2.1f))
                drawArc(Color(0xFF94A3B8), 180f, 180f, false, Offset(8f * s, 4.5f * s), Size(8f * s, 13f * s), style = stroke(2.1f))
            }
            HudIconType.BOOK -> {
                drawRoundRect(Color(0xFF083344), Offset(4f * s, 3f * s), Size(16f * s, 18f * s), CornerRadius(2.5f * s))
                drawRoundRect(Color(0xFF22D3EE), Offset(4f * s, 3f * s), Size(16f * s, 18f * s), CornerRadius(2.5f * s), style = stroke(1.8f))
                drawLine(Color(0xFFA5F3FC), Offset(9f * s, 3f * s), Offset(9f * s, 21f * s), strokeWidth = 1.6f * s)
            }
            HudIconType.CROWN -> {
                val p = Path().apply {
                    moveTo(3f * s, 18f * s); lineTo(5f * s, 7f * s); lineTo(10f * s, 12f * s)
                    lineTo(12f * s, 5f * s); lineTo(14f * s, 12f * s); lineTo(19f * s, 7f * s); lineTo(21f * s, 18f * s); close()
                }
                drawPath(p, Color(0xFFFACC15))
                drawPath(p, Color(0xFFFEF9C3), style = stroke(1.5f))
            }
        }
    }
}

/**
 * Exact .st-pill from v26 demo: crisp #05070B pill with colored border + custom vector icon + numeric value.
 */
@Composable
fun VectorStatusPill(
    icon: HudIconType,
    text: String,
    borderColor: Color,
    textColor: Color,
    iconSize: Dp = 8.dp,
    fontSize: TextUnit = 7.sp,
    bgColor: Color = OledColors.PillBg
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(bgColor)
            .border(0.8.dp, borderColor, RoundedCornerShape(4.dp))
            .padding(horizontal = 3.dp, vertical = 0.5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(1.5.dp)
    ) {
        HudIcon(icon, size = iconSize)
        if (text.isNotEmpty()) {
            Text(text, color = textColor, fontSize = fontSize, fontWeight = FontWeight.Black, maxLines = 1)
        }
    }
}

/**
 * Exact .card-chip from v26 demo: dark #04070D tag with #273245 border + vector icon.
 */
@Composable
fun VectorCardChip(
    icon: HudIconType?,
    text: String,
    borderColor: Color = OledColors.ChipBorder,
    textColor: Color = Color(0xFFE2E8F0)
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(5.dp))
            .background(OledColors.ChipBg)
            .border(0.8.dp, borderColor, RoundedCornerShape(5.dp))
            .padding(horizontal = 4.dp, vertical = 1.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        if (icon != null) HudIcon(icon, size = 8.5.dp)
        if (text.isNotEmpty()) {
            Text(text, color = textColor, fontSize = 7.5.sp, fontWeight = FontWeight.Black, maxLines = 1)
        }
    }
}
