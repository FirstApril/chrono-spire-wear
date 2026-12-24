@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.chronospire.wear.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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

/**
 * v26 HSR Minimalist Split Arena BattleScreen for Circular Wear OS (AMOLED #000000):
 * - Top Safe Header + Dynamic Target Info / Taunt / Ally-Pick Bar
 * - Middle Split Arena:
 *     LEFT: Compact 3-Hero Vertical Rail (in-place emerald 1-tap ally targeting + hold to inspect)
 *     RIGHT: Adaptive 1–6 Enemy Grid (clear Gold TAUNT badge & locked dimming + HSR segmented Toughness + hold to inspect)
 * - Bottom Thumb Action Bar: AP • 🧪 Item Bag • 📜 Log • 🌟 EGO • END
 * - Hand Carousel: Swipe L/R, Tap/Swipe-Up to play, Long-press for Large Card Reader!
 */
@Composable
fun BattleScreen(
    state: GameUiState,
    engine: GameEngine,
    onSelectTarget: (Int) -> Unit,
    onPlayCard: (Int) -> Unit,
    onConfirmAllyPick: (Int) -> Unit,
    onCancelAllyPick: () -> Unit,
    onEndTurn: () -> Unit,
    onOpenPotions: () -> Unit,
    onOpenEgo: () -> Unit,
    onOpenGearDeck: () -> Unit,
    onOpenLog: () -> Unit,
    onOpenStatusGuide: () -> Unit,
    onInspectCard: (CardInstance) -> Unit,
    onInspectUnit: (Boolean, Int) -> Unit
) {
    val lang = state.lang
    val isAllyPicking = state.inlineAllyPickCard != null
    val tauntIdx = engine.activeTauntEnemyIndex()
    val livingEnemies = state.enemies.withIndex().filter { it.value.hp > 0 }
    val selectedEnemy = state.enemies.getOrNull(state.targetEnemyIdx)?.takeIf { it.hp > 0 } ?: livingEnemies.firstOrNull()?.value

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 10.dp, bottom = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. TOP SAFE HEADER (Floor • Gold • Gear • Status Info)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = when {
                        state.isFarmRun -> "⚔️T${state.farmTier}"
                        state.endless -> "♾️F${state.floor}"
                        else -> "F${state.floor}/15"
                    },
                    color = Color(0xFFFB923C),
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Black
                )
                if (!state.isFarmRun) {
                    Text("🪙${state.gold}", color = Color(0xFFFCD34D), fontSize = 8.5.sp, fontWeight = FontWeight.Black)
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xFF18181B))
                        .border(1.dp, Color(0xFFFBBF24).copy(alpha = 0.7f), CircleShape)
                        .clickable(onClick = onOpenGearDeck)
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                ) { Text("⚒️", fontSize = 8.sp) }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xFF18181B))
                        .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.7f), CircleShape)
                        .clickable(onClick = onOpenStatusGuide)
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                ) { Text("ⓘ", color = Color(0xFF67E8F9), fontSize = 8.sp, fontWeight = FontWeight.Black) }
            }

            // 2. TARGET INFO / TAUNT / ALLY PICK BAR (Centered inside top circular chord)
            val barBg = when {
                isAllyPicking -> Color(0xFF064E3B)
                tauntIdx >= 0 -> Color(0xFF451A03)
                else -> Color(0xFF0D0D12)
            }
            val barBorder = when {
                isAllyPicking -> Color(0xFF34D399)
                tauntIdx >= 0 -> Color(0xFFFACC15)
                else -> Color(0xFF3F3F46)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .clip(CircleShape)
                    .background(barBg)
                    .border(1.dp, barBorder, CircleShape)
                    .padding(horizontal = 7.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                when {
                    isAllyPicking -> {
                        Text(
                            text = tr(lang, "◀ แตะเพื่อนฝั่งซ้ายเพื่อใช้สกิล", "◀ PICK ALLY (LEFT)"),
                            color = Color(0xFF6EE7B7),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1
                        )
                    }
                    selectedEnemy != null -> {
                        val taunted = tauntIdx >= 0 && state.enemies.getOrNull(tauntIdx)?.uid == selectedEnemy.uid
                        val weakTxt = selectedEnemy.weak.take(2).joinToString("") { it.icon }
                        Text(
                            text = buildString {
                                if (taunted) append("🧲TAUNT ")
                                append("${selectedEnemy.displayName(lang)} ${selectedEnemy.hp}/${selectedEnemy.maxHp} ")
                                append(weakTxt)
                            },
                            color = if (taunted) Color(0xFFFDE047) else Color(0xFFE4E4E7),
                            fontSize = 7.8.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    else -> Text("...", color = Color(0xFF71717A), fontSize = 8.sp)
                }
            }

            // 3. SPLIT ARENA (LEFT: 3-Hero Vertical Rail | RIGHT: 1–6 Adaptive Enemy Grid)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 10.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // LEFT RAIL: 3 HEROES (Compact Vertical Stack)
                Column(
                    modifier = Modifier
                        .width(58.dp)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically)
                ) {
                    state.party.forEachIndexed { idx, hero ->
                        val stats = engine.heroStats(hero)
                        val isActive = state.isPlayerTurn && idx == state.activeHeroIdx
                        val wasHit = idx in state.lastHitHeroIndices
                        val isTargetedByEnemy = !state.isPlayerTurn && (state.enemyTelegraphTargetIdx == idx ||
                            (state.actingEnemyIdx >= 0 && state.enemies.getOrNull(state.actingEnemyIdx)?.currentIntent()?.type == EnemyIntentType.AOE_ATTACK && hero.isAlive))
                        val canPickAlly = isAllyPicking && (hero.isAlive || state.inlineAllyPickCard?.canTargetDead == true)
                        val hpRatio = if (stats.maxHp > 0) hero.hp.toFloat() / stats.maxHp else 0f

                        val bg = when {
                            canPickAlly -> Color(0xFF064E3B)
                            !hero.isAlive -> Color(0xFF141418)
                            wasHit && state.lastHitWasBlocked -> Color(0xFF0C4A6E)
                            wasHit -> Color(0xFF7F1D1D)
                            isTargetedByEnemy -> Color(0xFF450A0A)
                            isActive -> Color(0xFF1E293B)
                            else -> Color(0xFF111116)
                        }
                        val border = when {
                            canPickAlly -> Color(0xFF34D399)
                            !hero.isAlive -> Color(0xFF3F3F46)
                            wasHit && state.lastHitWasBlocked -> Color(0xFF38BDF8)
                            wasHit || isTargetedByEnemy -> Color(0xFFEF4444)
                            isActive -> Color(0xFF22D3EE)
                            else -> Color(0xFF27272A)
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .alpha(if (hero.isAlive || canPickAlly) 1f else 0.42f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(bg)
                                .border(if (canPickAlly || isActive || wasHit) 1.5.dp else 0.8.dp, border, RoundedCornerShape(8.dp))
                                .combinedClickable(
                                    onClick = {
                                        if (canPickAlly) onConfirmAllyPick(idx)
                                        else onInspectUnit(true, idx)
                                    },
                                    onLongClick = { onInspectUnit(true, idx) }
                                )
                                .padding(horizontal = 3.dp, vertical = 2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.5.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                HeroAvatar(hero.id, size = 16.dp, locked = !hero.isAlive)
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = when {
                                            canPickAlly && !hero.isAlive -> "★REV"
                                            canPickAlly -> "+PICK"
                                            !hero.isAlive -> "💀0"
                                            else -> "${hero.hp}"
                                        },
                                        color = if (canPickAlly) Color(0xFF6EE7B7) else Color.White,
                                        fontSize = 7.5.sp,
                                        fontWeight = FontWeight.Black,
                                        maxLines = 1
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(3.dp)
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
                                    val buffTxt = buildString {
                                        if (hero.parryCount > 0) append("🔰")
                                        if (hero.shield > 0) append("🛡${hero.shield}")
                                        else if (hero.tempStr > 0) append("💪${hero.tempStr}")
                                    }
                                    if (buffTxt.isNotEmpty()) {
                                        Text(buffTxt, color = Color(0xFF7DD3FC), fontSize = 6.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                    }
                                }
                            }
                            val hitTxt = state.lastHitHeroMap[idx]
                            if (wasHit && !hitTxt.isNullOrBlank()) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color.Black.copy(alpha = 0.88f))
                                        .padding(horizontal = 2.dp)
                                ) {
                                    Text(hitTxt, color = if (state.lastHitWasBlocked) Color(0xFF38BDF8) else Color(0xFFF87171), fontSize = 7.sp, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                    }
                }

                // RIGHT ARENA: ADAPTIVE 1–6 ENEMIES (Dims during Ally Pick!)
                val cols = when {
                    livingEnemies.size <= 1 -> 1
                    livingEnemies.size <= 4 -> 2
                    else -> 3
                }
                val rows = livingEnemies.chunked(cols)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .alpha(if (isAllyPicking) 0.32f else 1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically)
                ) {
                    rows.forEach { rowEntries ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            rowEntries.forEach { (idx, enemy) ->
                                val isTarget = idx == state.targetEnemyIdx
                                val isActing = !state.isPlayerTurn && idx == state.actingEnemyIdx
                                val wasHit = idx in state.lastHitEnemyIndices
                                val isTaunter = enemy.tauntTurns > 0
                                val isLockedByTaunt = tauntIdx >= 0 && tauntIdx != idx
                                val wasBlockedTap = idx == state.blockedTauntEnemyIdx
                                val hpRatio = (enemy.hp.toFloat() / enemy.maxHp.coerceAtLeast(1)).coerceIn(0f, 1f)

                                val bg = when {
                                    isActing -> Color(0xFF991B1B)
                                    wasBlockedTap -> Color(0xFF78350F)
                                    wasHit -> Color(0xFF78350F)
                                    isTaunter -> Color(0xFF422006)
                                    isTarget -> Color(0xFF3B0A17)
                                    else -> Color(0xFF141418)
                                }
                                val border = when {
                                    isActing -> Color(0xFFEF4444)
                                    wasHit -> Color(0xFFFDE047)
                                    isTaunter -> Color(0xFFFACC15)
                                    isTarget -> Color(0xFFF43F5E)
                                    else -> Color(0xFF3F3F46)
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .alpha(if (isLockedByTaunt) 0.45f else 1f)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(bg)
                                        .border(if (isTaunter || isActing || isTarget || wasHit) 1.6.dp else 0.8.dp, border, RoundedCornerShape(9.dp))
                                        .combinedClickable(
                                            onClick = { if (!isAllyPicking) onSelectTarget(idx) },
                                            onLongClick = { onInspectUnit(false, idx) }
                                        )
                                        .padding(horizontal = 3.dp, vertical = 2.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxSize(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        // Top pill: TAUNT / LOCK / Intent
                                        val topTag = when {
                                            isTaunter -> "🧲TAUNT ${enemy.tauntTurns}T"
                                            isLockedByTaunt -> "🔒"
                                            enemy.broken -> "💥BRK"
                                            else -> enemy.currentIntent().label
                                        }
                                        Text(
                                            text = topTag,
                                            color = if (isTaunter) Color(0xFFFDE047) else Color(0xFFFECDD3),
                                            fontSize = if (cols >= 3) 6.5.sp else 7.5.sp,
                                            fontWeight = FontWeight.Black,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )

                                        // Avatar + HP
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            EnemyAvatar(enemy.templateId, size = if (cols >= 3) 14.dp else 18.dp)
                                            Text(
                                                text = "${enemy.hp}",
                                                color = Color(0xFFFDA4AF),
                                                fontSize = if (cols >= 3) 7.5.sp else 8.5.sp,
                                                fontWeight = FontWeight.Black
                                            )
                                        }

                                        // Segmented Toughness Bar + HP Bar + Capped Statuses
                                        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(1.5.dp)) {
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                                                repeat(enemy.maxTenacity.coerceAtLeast(1)) { seg ->
                                                    Box(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .height(2.dp)
                                                            .background(if (seg < enemy.tenacity) Color(0xFFFBBF24) else Color(0xFF27272A))
                                                    )
                                                }
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(3.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(0xFF27272A))
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxHeight()
                                                        .fillMaxWidth(hpRatio)
                                                        .background(Color(0xFFF43F5E))
                                                )
                                            }
                                            val stList = buildList {
                                                if (enemy.block > 0) add("🛡${enemy.block}")
                                                if (enemy.poison > 0) add("☠${enemy.poison}")
                                                if (enemy.burn > 0) add("🔥${enemy.burn}")
                                                if (enemy.vulnerable > 0) add("💢")
                                                if (enemy.weakened > 0) add("⬇")
                                            }
                                            if (stList.isNotEmpty()) {
                                                val capped = if (stList.size > 2) "${stList.take(2).joinToString("")}+${stList.size - 2}" else stList.joinToString("")
                                                Text(capped, color = Color(0xFFE4E4E7), fontSize = 6.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                            }
                                        }
                                    }

                                    if (wasHit && !state.lastHitEnemyBadge.isNullOrBlank()) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.Center)
                                                .clip(RoundedCornerShape(5.dp))
                                                .background(Color.Black.copy(alpha = 0.88f))
                                                .border(1.dp, Color(0xFFFDE047), RoundedCornerShape(5.dp))
                                                .padding(horizontal = 3.dp)
                                        ) {
                                            Text(state.lastHitEnemyBadge, color = Color(0xFFFDE047), fontSize = 8.sp, fontWeight = FontWeight.Black)
                                        }
                                    } else if (wasBlockedTap) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.Center)
                                                .clip(RoundedCornerShape(5.dp))
                                                .background(Color(0xFF78350F))
                                                .padding(horizontal = 3.dp)
                                        ) {
                                            Text("TAUNT!", color = Color(0xFFFDE047), fontSize = 7.5.sp, fontWeight = FontWeight.Black)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. BOTTOM THUMB ACTION BAR (AP • 🧪 Item Bag • 📜 Log • 🌟 EGO • END)
            val potUsed = state.potions.count { it != null }
            val potCap = engine.getMaxBagSlots()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Brush.horizontalGradient(listOf(Color(0xFF67E8F9), Color(0xFF0EA5E9))))
                            .padding(horizontal = 5.5.dp, vertical = 2.dp)
                    ) {
                        Text("⚡${state.ap}/${state.maxAp}", color = Color.Black, fontSize = 8.5.sp, fontWeight = FontWeight.Black)
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xFF3B0764))
                            .border(1.dp, Color(0xFFC084FC), CircleShape)
                            .clickable(enabled = state.isPlayerTurn, onClick = onOpenPotions)
                            .padding(horizontal = 5.5.dp, vertical = 2.dp)
                    ) {
                        Text("🧪$potUsed/$potCap", color = Color(0xFFE9D5FF), fontSize = 8.5.sp, fontWeight = FontWeight.Black)
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xFF18181B))
                            .border(1.dp, Color(0xFF52525B), CircleShape)
                            .clickable(onClick = onOpenLog)
                            .padding(horizontal = 4.5.dp, vertical = 2.dp)
                    ) {
                        Text("📜", fontSize = 8.sp)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                    val activeHero = state.party.getOrNull(state.activeHeroIdx)
                    val canEgo = state.isPlayerTurn && !state.egoUsedThisTurn && activeHero != null && state.ep >= engine.currentEgoCost(activeHero)
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (canEgo) Color(0xFFFACC15) else Color(0xFF18181B))
                            .border(1.dp, if (canEgo) Color.White else Color(0xFF52525B), CircleShape)
                            .clickable(enabled = state.isPlayerTurn, onClick = onOpenEgo)
                            .padding(horizontal = 5.5.dp, vertical = 2.dp)
                    ) {
                        Text("🌟${state.ep}", color = if (canEgo) Color.Black else Color(0xFFD4D4D8), fontSize = 8.5.sp, fontWeight = FontWeight.Black)
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Brush.horizontalGradient(listOf(Color(0xFFF97316), Color(0xFFFBBF24))))
                            .alpha(if (state.isPlayerTurn) 1f else 0.4f)
                            .clickable(enabled = state.isPlayerTurn, onClick = onEndTurn)
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(tr(lang, "จบ", "END"), color = Color.Black, fontSize = 8.5.sp, fontWeight = FontWeight.Black)
                    }
                }
            }

            // 5. BOTTOM HAND ZONE (In-Place Ally Pick / Enemy Banner / Swipeable Cards)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                contentAlignment = Alignment.Center
            ) {
                when {
                    isAllyPicking -> {
                        val c = state.inlineAllyPickCard!!
                        Row(
                            modifier = Modifier
                                .padding(horizontal = 24.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF064E3B))
                                .border(1.5.dp, Color(0xFF34D399), RoundedCornerShape(12.dp))
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(c.displayName(lang), color = Color(0xFF6EE7B7), fontSize = 9.sp, fontWeight = FontWeight.Black, maxLines = 1)
                                Text(tr(lang, "แตะฮีโร่ด้านซ้ายเพื่อร่าย", "Tap left hero to cast"), color = Color.White, fontSize = 7.5.sp, maxLines = 1)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.Black)
                                    .border(1.dp, Color(0xFFFB7185), CircleShape)
                                    .clickable(onClick = onCancelAllyPick)
                                    .padding(horizontal = 7.dp, vertical = 3.dp)
                            ) {
                                Text("✕", color = Color(0xFFFDA4AF), fontSize = 9.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                    !state.isPlayerTurn -> {
                        val isBlocked = state.lastHitWasBlocked && state.lastHitHeroIndices.isNotEmpty()
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 26.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isBlocked) Color(0xFF0C4A6E) else Color(0xFF7F1D1D))
                                .border(1.5.dp, if (isBlocked) Color(0xFF38BDF8) else Color(0xFFEF4444), RoundedCornerShape(12.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = state.enemyTelegraphText ?: tr(lang, "⚔️ เทิร์นศัตรู...", "⚔️ Enemy Turn..."),
                                color = Color.White,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Black,
                                textAlign = TextAlign.Center,
                                maxLines = 2
                            )
                        }
                    }
                    state.hand.isEmpty() -> {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF431407))
                                .border(1.dp, Color(0xFFFB923C), RoundedCornerShape(12.dp))
                                .clickable(onClick = onEndTurn)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(tr(lang, "✨ หมดมือ • แตะจบเทิร์น", "✨ No Cards • END TURN"), color = Color(0xFFFED7AA), fontSize = 9.sp, fontWeight = FontWeight.Black)
                        }
                    }
                    else -> {
                        val pagerState = rememberPagerState(pageCount = { state.hand.size })
                        LaunchedEffect(state.hand.size) {
                            if (pagerState.currentPage >= state.hand.size && state.hand.isNotEmpty()) {
                                pagerState.scrollToPage(state.hand.lastIndex)
                            }
                        }
                        HorizontalPager(
                            state = pagerState,
                            contentPadding = PaddingValues(horizontal = 36.dp),
                            pageSpacing = 6.dp,
                            modifier = Modifier.fillMaxSize()
                        ) { page ->
                            val card = state.hand[page]
                            val tmpl = CardDatabase.BY_ID[card.id]
                            val affordable = card.cost <= state.ap
                            val cardColors = when {
                                card.rarity == CardRarity.RARE -> listOf(Color(0xFF92400E), Color(0xFF1C1917))
                                card.targetAlly -> listOf(Color(0xFF065F46), Color(0xFF09090B))
                                card.neutral -> listOf(Color(0xFF115E59), Color(0xFF082F49))
                                card.type == CardType.ATTACK -> listOf(Color(0xFF881337), Color(0xFF18181B))
                                card.type == CardType.POWER -> listOf(Color(0xFF78350F), Color(0xFF18181B))
                                else -> listOf(Color(0xFF0C4A6E), Color(0xFF18181B))
                            }
                            val borderColor = when {
                                card.epiphanyLit -> Color(0xFFFDE047)
                                !affordable -> Color(0xFF52525B)
                                card.targetAlly -> Color(0xFF34D399)
                                card.neutral -> Color(0xFF22D3EE)
                                else -> Color(0xFFF97316)
                            }

                            var dragAccum = 0f
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .alpha(if (affordable) 1f else 0.48f)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(Brush.verticalGradient(cardColors))
                                    .border(if (card.epiphanyLit) 2.dp else 1.4.dp, borderColor, RoundedCornerShape(11.dp))
                                    .pointerInput(card.uid) {
                                        detectVerticalDragGestures(
                                            onDragStart = { dragAccum = 0f },
                                            onVerticalDrag = { _, dragAmount -> dragAccum += dragAmount },
                                            onDragEnd = { if (dragAccum < -24f) onPlayCard(page) }
                                        )
                                    }
                                    .combinedClickable(
                                        onClick = { onPlayCard(page) },
                                        onLongClick = { onInspectCard(card) }
                                    )
                                    .padding(horizontal = 6.dp, vertical = 3.dp),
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
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color(0xFF67E8F9))
                                            .padding(horizontal = 3.dp)
                                    ) { Text("⚡${card.cost}", color = Color.Black, fontSize = 8.sp, fontWeight = FontWeight.Black) }
                                    Text(
                                        text = card.displayName(lang),
                                        color = if (card.evolved || card.rarity == CardRarity.RARE) Color(0xFFFDE047) else Color.White,
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Black,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f).padding(start = 4.dp)
                                    )
                                    if (card.epiphanyLit) Text("💡", fontSize = 8.sp)
                                }
                                Text(
                                    text = engine.cardHeroLabel(card),
                                    color = Color(0xFFFCD34D),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1
                                )
                                Text(
                                    text = tmpl?.subText(lang) ?: "",
                                    color = Color(0xFFE4E4E7),
                                    fontSize = 7.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
