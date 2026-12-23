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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 12.dp, bottom = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // ROW 1: Top Safe Bar (Centered well inside top circular chord — zero clipping!)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = if (state.endless) "♾️${state.floor}" else "F${state.floor}/15",
                    color = Color(0xFFFB923C),
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "🪙${state.gold}",
                    color = Color(0xFFFCD34D),
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Black
                )
                val potCount = state.potions.count { it != null }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xFF3B0764))
                        .border(1.dp, Color(0xFFC084FC).copy(alpha = if (potCount > 0) 0.9f else 0.3f), CircleShape)
                        .clickable(enabled = state.isPlayerTurn && potCount > 0, onClick = onOpenPotions)
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                ) {
                    Text("🧪$potCount", color = Color(0xFFE9D5FF), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xFF18181B))
                        .border(1.dp, Color(0xFFFBBF24).copy(alpha = 0.75f), CircleShape)
                        .clickable(onClick = onOpenGearDeck)
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                ) {
                    Text("⚒️", fontSize = 8.sp)
                }
            }

            // ROW 2: Compact Speed Turn Order Timeline (Next 5 living actors)
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color(0xFF09090B))
                    .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                    .padding(horizontal = 5.dp, vertical = 1.5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.5.dp)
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
                            .size(if (idx == 0) 16.dp else 13.dp)
                            .clip(CircleShape)
                            .background(Color.Black)
                            .border(if (idx == 0) 1.4.dp else 0.9.dp, borderColor, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (entry.isHero) HeroAvatar(entry.id, size = if (idx == 0) 14.dp else 11.dp)
                        else EnemyAvatar(entry.id, size = if (idx == 0) 13.dp else 10.dp)
                    }
                    if (idx < state.turnQueue.take(5).lastIndex) {
                        Text("›", color = Color(0xFF71717A), fontSize = 8.sp, fontWeight = FontWeight.Black)
                    }
                }
            }

            // ROW 3: Enemy Arena (Clear Telegraph Glow when attacking + Gold Flash when hit!)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                state.enemies.forEachIndexed { idx, enemy ->
                    if (enemy.hp <= 0) return@forEachIndexed
                    val isTarget = idx == state.targetEnemyIdx
                    val isActing = !state.isPlayerTurn && idx == state.actingEnemyIdx
                    val wasHit = idx in state.lastHitEnemyIndices
                    val intent = enemy.currentIntent()
                    val diamonds = "◆".repeat(enemy.tenacity) + "◇".repeat((enemy.maxTenacity - enemy.tenacity).coerceAtLeast(0))
                    val weakIcons = enemy.weak.take(2).joinToString("") { it.icon }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                when {
                                    isActing -> Color(0xFF991B1B)
                                    wasHit -> Color(0xFF78350F)
                                    isTarget -> Color(0xFF3F0B19)
                                    else -> Color(0xFF18181B)
                                }
                            )
                            .border(
                                width = if (isActing || wasHit) 2.dp else if (isTarget) 1.3.dp else 0.8.dp,
                                color = when {
                                    isActing -> Color(0xFFEF4444)
                                    wasHit -> Color(0xFFFDE047)
                                    isTarget -> Color(0xFFF97316)
                                    else -> Color.White.copy(alpha = 0.16f)
                                },
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { onSelectTarget(idx) }
                            .padding(horizontal = 4.dp, vertical = 2.5.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isActing) "⚔️ตี!" else "💨${enemy.spd}",
                                    color = if (isActing) Color(0xFFFDE047) else Color(0xFF67E8F9),
                                    fontSize = 7.5.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Text(
                                    text = if (enemy.broken) "💥อ่อน" else intent.label,
                                    color = Color(0xFFFECDD3),
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                EnemyAvatar(enemy.templateId, size = 20.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${if (isTarget) "🎯" else ""}${enemy.name}",
                                            color = Color.White,
                                            fontSize = 7.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text("${enemy.hp}", color = Color(0xFFFDA4AF), fontSize = 8.sp, fontWeight = FontWeight.Black)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(3.5.dp)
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
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(diamonds, color = if (enemy.broken) Color(0xFFFDE047) else Color(0xFFFBBF24), fontSize = 7.5.sp, fontWeight = FontWeight.Black)
                                val extra = buildString {
                                    append(weakIcons)
                                    if (enemy.poison > 0) append("☠️${enemy.poison}")
                                    if (enemy.burn > 0) append("🔥${enemy.burn}")
                                }
                                Text(extra, color = Color(0xFFE4E4E7), fontSize = 7.5.sp, maxLines = 1)
                            }
                        }

                        // Floating Hit Damage Badge right on the hit enemy!
                        if (wasHit && !state.lastHitEnemyBadge.isNullOrBlank()) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color.Black.copy(alpha = 0.85f))
                                    .border(1.dp, Color(0xFFFDE047), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text(state.lastHitEnemyBadge, color = Color(0xFFFDE047), fontSize = 9.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
            }

            // ROW 4A: 3-HERO INDIVIDUAL HP STRIP (Widest center of circular screen — always visible!)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                state.party.forEachIndexed { idx, hero ->
                    val stats = engine.heroStats(hero)
                    val isActive = state.isPlayerTurn && idx == state.activeHeroIdx
                    val isTargetedByEnemy = !state.isPlayerTurn && (state.enemyTelegraphTargetIdx == idx || (state.actingEnemyIdx >= 0 && state.enemies.getOrNull(state.actingEnemyIdx)?.currentIntent()?.type == EnemyIntentType.AOE_ATTACK && hero.isAlive))
                    val wasHit = idx in state.lastHitHeroIndices
                    val hpRatio = if (stats.maxHp > 0) hero.hp.toFloat() / stats.maxHp else 0f

                    val bgColor = when {
                        !hero.isAlive -> Color(0xFF18181B)
                        wasHit && state.lastHitWasBlocked -> Color(0xFF0C4A6E)
                        wasHit -> Color(0xFF7F1D1D)
                        isTargetedByEnemy -> Color(0xFF450A0A)
                        isActive -> Color(0xFF431407)
                        else -> Color(0xFF18181B)
                    }
                    val borderColor = when {
                        !hero.isAlive -> Color(0xFF3F3F46)
                        wasHit && state.lastHitWasBlocked -> Color(0xFF38BDF8)
                        wasHit || isTargetedByEnemy -> Color(0xFFEF4444)
                        isActive -> Color(0xFFF97316)
                        else -> Color.White.copy(alpha = 0.14f)
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .alpha(if (hero.isAlive) 1f else 0.45f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(bgColor)
                            .border(if (isActive || wasHit || isTargetedByEnemy) 1.5.dp else 0.75.dp, borderColor, RoundedCornerShape(8.dp))
                            .padding(horizontal = 3.dp, vertical = 2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            HeroAvatar(hero.id, size = 16.dp, locked = !hero.isAlive)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (!hero.isAlive) "💀0" else "${hero.hp}/${stats.maxHp}",
                                    color = if (!hero.isAlive) Color(0xFFA1A1AA) else if (hpRatio < 0.35f) Color(0xFFFCA5A5) else Color.White,
                                    fontSize = 7.5.sp,
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(3.5.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF27272A))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .fillMaxWidth(hpRatio.coerceIn(0f, 1f))
                                            .background(if (hpRatio > 0.45f) Color(0xFF22C55E) else if (hpRatio > 0.25f) Color(0xFFF59E0B) else Color(0xFFEF4444))
                                    )
                                }
                            }
                        }

                        // Hit/Block Badge right on the hero who got attacked!
                        if (wasHit && !state.lastHitHeroBadge.isNullOrBlank()) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color.Black.copy(alpha = 0.88f))
                                    .padding(horizontal = 3.dp, vertical = 0.5.dp)
                            ) {
                                Text(
                                    text = state.lastHitHeroBadge,
                                    color = if (state.lastHitWasBlocked) Color(0xFF38BDF8) else Color(0xFFF87171),
                                    fontSize = 7.5.sp,
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // ROW 4B: Compact Action Bar (AP + Shield + Ego + จบเทิร์น — ALWAYS fits 100% inside circle!)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Brush.horizontalGradient(listOf(Color(0xFF67E8F9), Color(0xFF0EA5E9))))
                            .border(1.dp, Color.White.copy(alpha = 0.85f), CircleShape)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("⚡${state.ap}/${state.maxAp}", color = Color.Black, fontSize = 9.5.sp, fontWeight = FontWeight.Black)
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xFF082F49))
                            .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.7f), CircleShape)
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text("🛡️${state.teamShield}", color = Color(0xFFBAE6FD), fontSize = 9.sp, fontWeight = FontWeight.Black)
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
                            .padding(horizontal = 6.dp, vertical = 2.5.dp)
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
                            .padding(horizontal = 8.dp, vertical = 2.5.dp)
                    ) {
                        Text("จบเทิร์น", color = Color.Black, fontSize = 9.sp, fontWeight = FontWeight.Black)
                    }
                }
            }

            // ROW 5: 1-Card Swipe Carousel OR Clear Enemy Attack Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                contentAlignment = Alignment.Center
            ) {
                if (!state.isPlayerTurn) {
                    val isBlocked = state.lastHitWasBlocked && state.lastHitHeroIndices.isNotEmpty()
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 24.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isBlocked) Color(0xFF0C4A6E) else Color(0xFF7F1D1D))
                            .border(1.5.dp, if (isBlocked) Color(0xFF38BDF8) else Color(0xFFEF4444), RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = state.enemyTelegraphText ?: "⚔️ เทิร์นศัตรู...",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center,
                            maxLines = 2
                        )
                    }
                } else if (state.hand.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF431407))
                            .border(1.dp, Color(0xFFFB923C), RoundedCornerShape(12.dp))
                            .clickable(onClick = onEndTurn)
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text("✨ หมดมือ • แตะจบเทิร์น", color = Color(0xFFFED7AA), fontSize = 9.5.sp, fontWeight = FontWeight.Black)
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
                        contentPadding = PaddingValues(horizontal = 32.dp),
                        pageSpacing = 7.dp,
                        modifier = Modifier.fillMaxSize()
                    ) { page ->
                        val card = state.hand[page]
                        val tmpl = CardDatabase.BY_ID[card.id]
                        val affordable = card.cost <= state.ap
                        val cardColors = when {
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
                                .clip(RoundedCornerShape(12.dp))
                                .background(Brush.verticalGradient(cardColors))
                                .border(if (card.epiphanyLit) 2.dp else 1.5.dp, borderColor, RoundedCornerShape(12.dp))
                                .pointerInput(card.uid) {
                                    detectVerticalDragGestures(
                                        onDragStart = { dragAccum = 0f },
                                        onVerticalDrag = { _, dragAmount -> dragAccum += dragAmount },
                                        onDragEnd = { if (dragAccum < -24f) onPlayCard(page) }
                                    )
                                }
                                .clickable { onPlayCard(page) }
                                .padding(horizontal = 7.dp, vertical = 3.5.dp),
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
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(Color(0xFF67E8F9))
                                        .padding(horizontal = 3.5.dp, vertical = 0.5.dp)
                                ) {
                                    Text("⚡${card.cost}", color = Color.Black, fontSize = 8.5.sp, fontWeight = FontWeight.Black)
                                }
                                if (card.epiphanyLit) {
                                    Text("💡ตื่นรู้", color = Color(0xFFFDE047), fontSize = 8.sp, fontWeight = FontWeight.Black)
                                } else if (card.neutral) {
                                    Text("🌐ทั่วไป", color = Color(0xFF67E8F9), fontSize = 7.5.sp, fontWeight = FontWeight.Black)
                                }
                                Text(
                                    text = card.name,
                                    color = if (card.evolved || card.rarity == CardRarity.RARE) Color(0xFFFDE047) else Color.White,
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Text(
                                text = engine.cardHeroLabel(card),
                                color = Color(0xFFFCD34D),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                maxLines = 1
                            )

                            Text(
                                text = tmpl?.subText ?: "",
                                color = Color(0xFFE4E4E7),
                                fontSize = 7.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // ROW 6: Ultra-Compact Bottom Safe Strip (Never clips on circular bezel!)
            if (activeHero != null) {
                Text(
                    text = "${activeHero.name} • 🃏${activeHero.drawPile.size} • 💨${engine.heroStats(activeHero).spd}",
                    color = Color(0xFFA1A1AA),
                    fontSize = 7.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
    }
}
