package com.chronospire.wear.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.Text
import com.chronospire.wear.data.CardDatabase
import com.chronospire.wear.engine.GameEngine
import com.chronospire.wear.model.*

@Composable
fun BattleScreen(
    state: GameUiState,
    engine: GameEngine,
    onSelectTarget: (Int) -> Unit,
    onPlayCard: (Int) -> Unit,
    onEndTurn: () -> Unit,
    onOpenPotions: () -> Unit,
    onOpenEgo: () -> Unit,
    onOpenGearDeck: () -> Unit
) {
    val activeHero = state.party.getOrNull(state.activeHeroIdx)
    val hpRatio = if (state.teamMaxHp > 0) state.teamHp.toFloat() / state.teamMaxHp else 0f
    val stressRatio = state.teamStress / 100f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Outer Curved HP (Left) & Stress (Right) Arcs
        OuterWatchArcs(hpRatio = hpRatio, stressRatio = stressRatio)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // ZONE 1: Compact Top HUD
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = if (state.endless) "♾️${state.floor}" else "${state.floor}/15",
                    color = Color(0xFFFB923C),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "🪙${state.gold}",
                    color = Color(0xFFFCD34D),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black
                )
                val potCount = state.potions.count { it != null }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xFF3B0764))
                        .border(1.dp, Color(0xFFC084FC).copy(alpha = if (potCount > 0) 0.9f else 0.3f), CircleShape)
                        .clickable(enabled = state.isPlayerTurn && potCount > 0, onClick = onOpenPotions)
                        .padding(horizontal = 6.dp, vertical = 1.dp)
                ) {
                    Text("🧪$potCount", color = Color(0xFFE9D5FF), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xFF18181B))
                        .border(1.dp, Color(0xFFFBBF24).copy(alpha = 0.7f), CircleShape)
                        .clickable(onClick = onOpenGearDeck)
                        .padding(horizontal = 6.dp, vertical = 1.dp)
                ) {
                    Text("⚒️", fontSize = 9.sp)
                }
            }

            // SPEED TURN ORDER TIMELINE STRIP
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color(0xFF09090B))
                    .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                state.turnQueue.take(5).forEachIndexed { idx, entry ->
                    val borderColor = when {
                        entry.isNow && entry.isHero -> Color(0xFFF97316)
                        entry.isNow && !entry.isHero -> Color(0xFFEF4444)
                        entry.isHero -> Color(0xFF22D3EE).copy(alpha = 0.75f)
                        else -> Color(0xFFF43F5E).copy(alpha = 0.75f)
                    }
                    Box(
                        modifier = Modifier
                            .size(if (idx == 0) 20.dp else 16.dp)
                            .clip(CircleShape)
                            .background(Color.Black)
                            .border(if (idx == 0) 1.5.dp else 1.dp, borderColor, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (entry.isHero) HeroAvatar(entry.id, size = if (idx == 0) 18.dp else 14.dp)
                        else EnemyAvatar(entry.id, size = if (idx == 0) 17.dp else 13.dp)
                    }
                    if (idx < state.turnQueue.take(5).lastIndex) {
                        Text("›", color = Color(0xFF71717A), fontSize = 9.sp, fontWeight = FontWeight.Black)
                    }
                }
            }

            // ZONE 2: Wide-Open Enemy Arena
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                state.enemies.forEachIndexed { idx, enemy ->
                    if (enemy.hp <= 0) return@forEachIndexed
                    val isTarget = idx == state.targetEnemyIdx
                    val isActing = !state.isPlayerTurn && idx == state.actingEnemyIdx
                    val intent = enemy.currentIntent()
                    val diamonds = "◆".repeat(enemy.tenacity) + "◇".repeat((enemy.maxTenacity - enemy.tenacity).coerceAtLeast(0))
                    val weakIcons = enemy.weak.take(2).joinToString("") { it.icon }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                when {
                                    isActing -> Color(0xFF7F1D1D).copy(alpha = 0.75f)
                                    isTarget -> Color(0xFF4C0519).copy(alpha = 0.55f)
                                    else -> Color(0xFF18181B).copy(alpha = 0.65f)
                                }
                            )
                            .border(
                                width = if (isActing || isTarget) 1.5.dp else 0.75.dp,
                                color = when {
                                    isActing -> Color(0xFFEF4444)
                                    isTarget -> Color(0xFFF97316)
                                    else -> Color.White.copy(alpha = 0.14f)
                                },
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { onSelectTarget(idx) }
                            .padding(horizontal = 5.dp, vertical = 3.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("💨${enemy.spd}", color = Color(0xFF67E8F9), fontSize = 8.sp, fontWeight = FontWeight.Black)
                            Text(
                                text = if (enemy.broken) "💥อ่อน" else intent.label,
                                color = Color(0xFFFECDD3),
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Black,
                                maxLines = 1
                            )
                        }
                        EnemyAvatar(enemy.templateId, size = 26.dp)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${if (isTarget) "🎯" else ""}${enemy.name}",
                                color = Color.White,
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text("${enemy.hp}", color = Color(0xFFFDA4AF), fontSize = 8.5.sp, fontWeight = FontWeight.Black)
                        }
                        // HP bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF27272A))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth((enemy.hp.toFloat() / enemy.maxHp.coerceAtLeast(1)).coerceIn(0f, 1f))
                                    .background(Color(0xFFF43F5E))
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(diamonds, color = if (enemy.broken) Color(0xFFFDE047) else Color(0xFFFBBF24), fontSize = 8.sp, fontWeight = FontWeight.Black)
                            val dotText = buildString {
                                append(weakIcons)
                                if (enemy.poison > 0) append("☠️${enemy.poison}")
                                if (enemy.burn > 0) append("🔥${enemy.burn}")
                            }
                            Text(dotText, color = Color(0xFFE4E4E7), fontSize = 8.sp, maxLines = 1)
                        }
                    }
                }
            }

            // ZONE 3: Active Hero & Action Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (activeHero != null) {
                        HeroAvatar(
                            heroId = activeHero.id,
                            size = 24.dp,
                            modifier = Modifier
                                .clip(CircleShape)
                                .border(1.5.dp, Color(0xFFF97316), CircleShape)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Brush.horizontalGradient(listOf(Color(0xFF67E8F9), Color(0xFF0EA5E9))))
                            .border(1.dp, Color.White.copy(alpha = 0.85f), CircleShape)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("⚡${state.ap}/${state.maxAp}", color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Black)
                    }
                    Column {
                        Text(
                            text = if (state.isPlayerTurn) activeHero?.name ?: "" else "⚔️ มอนตี!",
                            color = Color(0xFFFCD34D),
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "❤️${state.teamHp} 🛡️${state.teamShield}",
                            color = Color(0xFFBAE6FD),
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    val canEgo = state.ep >= 3 && state.isPlayerTurn
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (canEgo) Color(0xFFFACC15) else Color(0xFF18181B))
                            .border(1.dp, if (canEgo) Color.White else Color(0xFF52525B), CircleShape)
                            .clickable(enabled = state.isPlayerTurn, onClick = onOpenEgo)
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    ) {
                        Text(
                            "🌟${state.ep}",
                            color = if (canEgo) Color.Black else Color(0xFFD4D4D8),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Brush.horizontalGradient(listOf(Color(0xFFF97316), Color(0xFFFBBF24))))
                            .alpha(if (state.isPlayerTurn) 1f else 0.4f)
                            .clickable(enabled = state.isPlayerTurn, onClick = onEndTurn)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("จบเทิร์น", color = Color.Black, fontSize = 9.5.sp, fontWeight = FontWeight.Black)
                    }
                }
            }

            // ZONE 4: 1-Card Center-Focus Swipe Carousel (Tap or Swipe Up to Cast!)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(74.dp),
                contentAlignment = Alignment.Center
            ) {
                if (!state.isPlayerTurn) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF4C0519))
                            .border(1.dp, Color(0xFFFB7185), RoundedCornerShape(14.dp))
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text("⚔️ เทิร์นศัตรู...", color = Color(0xFFFECDD3), fontSize = 11.sp, fontWeight = FontWeight.Black)
                    }
                } else if (state.hand.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF431407))
                            .border(1.dp, Color(0xFFFB923C), RoundedCornerShape(14.dp))
                            .clickable(onClick = onEndTurn)
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text("✨ หมดมือ • แตะจบเทิร์น", color = Color(0xFFFED7AA), fontSize = 10.sp, fontWeight = FontWeight.Black)
                    }
                } else {
                    val pagerState = rememberPagerState(pageCount = { state.hand.size })
                    LaunchedEffect(state.hand.size) {
                        if (pagerState.currentPage >= state.hand.size && state.hand.isNotEmpty()) {
                            pagerState.scrollToPage(state.hand.lastIndex)
                        }
                    }

                    HorizontalPager(
                        state = pagerState,
                        contentPadding = PaddingValues(horizontal = 36.dp),
                        pageSpacing = 8.dp,
                        modifier = Modifier.fillMaxSize()
                    ) { page ->
                        val card = state.hand[page]
                        val tmpl = CardDatabase.BY_ID[card.id]
                        val affordable = card.cost <= state.ap
                        val cardColors = when {
                            card.type == CardType.TRAUMA -> listOf(Color(0xFF701A75), Color(0xFF1E0528))
                            card.rarity == CardRarity.RARE -> listOf(Color(0xFF92400E), Color(0xFF1C1917))
                            card.neutral -> listOf(Color(0xFF115E59), Color(0xFF082F49))
                            card.type == CardType.ATTACK -> listOf(Color(0xFF881337), Color(0xFF18181B))
                            card.type == CardType.POWER -> listOf(Color(0xFF78350F), Color(0xFF18181B))
                            else -> listOf(Color(0xFF0C4A6E), Color(0xFF18181B))
                        }
                        val borderColor = when {
                            card.epiphanyLit -> Color(0xFFFDE047)
                            !affordable -> Color(0xFF52525B)
                            card.neutral -> Color(0xFF22D3EE)
                            else -> Color(0xFFF97316)
                        }

                        var dragAccum = 0f
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .alpha(if (affordable) 1f else 0.48f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Brush.verticalGradient(cardColors))
                                .border(if (card.epiphanyLit) 2.dp else 1.5.dp, borderColor, RoundedCornerShape(14.dp))
                                .pointerInput(card.uid) {
                                    detectVerticalDragGestures(
                                        onDragStart = { dragAccum = 0f },
                                        onVerticalDrag = { _, dragAmount -> dragAccum += dragAmount },
                                        onDragEnd = {
                                            if (dragAccum < -28f) onPlayCard(page)
                                        }
                                    )
                                }
                                .clickable { onPlayCard(page) }
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFF67E8F9))
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text("⚡${card.cost}", color = Color.Black, fontSize = 9.5.sp, fontWeight = FontWeight.Black)
                                }
                                if (card.epiphanyLit) {
                                    Text("💡ตื่นรู้!", color = Color(0xFFFDE047), fontSize = 8.5.sp, fontWeight = FontWeight.Black)
                                } else if (card.neutral) {
                                    Text("🌐ทั่วไป", color = Color(0xFF67E8F9), fontSize = 8.sp, fontWeight = FontWeight.Black)
                                }
                                Text(
                                    text = card.name,
                                    color = if (card.evolved || card.rarity == CardRarity.RARE) Color(0xFFFDE047) else Color.White,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Text(
                                text = engine.cardHeroLabel(card),
                                color = Color(0xFFFCD34D),
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Black,
                                maxLines = 1
                            )

                            Text(
                                text = tmpl?.subText ?: "",
                                color = Color(0xFFE4E4E7),
                                fontSize = 8.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Bottom Compact Deck Info & Feedback
            val feedback = state.lastFeedback
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (activeHero != null) {
                    Text(
                        text = "กอง ${activeHero.drawPile.size} • ทิ้ง ${activeHero.discardPile.size} • 💨${engine.heroStats(activeHero).spd}",
                        color = Color(0xFFA1A1AA),
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (feedback != null) {
                    Text(
                        text = feedback.text,
                        color = Color(feedback.colorHex),
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
