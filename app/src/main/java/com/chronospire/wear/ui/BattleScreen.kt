@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.chronospire.wear.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.Text
import com.chronospire.wear.data.CardDatabase
import com.chronospire.wear.engine.GameEngine
import com.chronospire.wear.model.*
import kotlin.math.abs

/**
 * Pixel-Exact 480x480 Proportional Stage BattleScreen matching chrono_spire_watch_demo.html v26!
 * Zero OS emojis on the HUD — 100% custom vector icons (HudIcons.kt) + exact OLED palette.
 * Smooth spring/slide animations in Normal Mode; 100% disabled in Battery Saver (ECO) Mode.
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
    val eco = state.batterySaver
    val isAllyPicking = state.inlineAllyPickCard != null
    val tauntIdx = engine.activeTauntEnemyIndex()
    val livingEnemies = state.enemies.withIndex().filter { it.value.hp > 0 }
    val selectedEnemy = state.enemies.getOrNull(state.targetEnemyIdx)?.takeIf { it.hp > 0 } ?: livingEnemies.firstOrNull()?.value
    val activeHero = state.party.getOrNull(state.activeHeroIdx)

    var focusedIdx by remember { mutableIntStateOf(0) }
    var slideDir by remember { mutableIntStateOf(1) }
    var liveDragX by remember { mutableFloatStateOf(0f) }
    var liveDragY by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(state.hand.size, state.activeHeroIdx) {
        if (state.hand.isEmpty()) focusedIdx = 0
        else if (focusedIdx >= state.hand.size) focusedIdx = state.hand.lastIndex
        liveDragX = 0f
        liveDragY = 0f
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(OledColors.Void),
        contentAlignment = Alignment.Center
    ) {
        val stageSize = minOf(maxWidth, maxHeight)
        val u: Dp = stageSize / 480f
        fun dp(px: Float): Dp = u * px
        fun fsp(px: Float): TextUnit = (px * (stageSize.value / 480f)).sp

        Box(
            modifier = Modifier
                .size(stageSize)
                .background(OledColors.Void)
        ) {
            // =================================================================
            // ROW 1: Top Safe OLED Bar (Y: 18u) — Floor | Gold/Shards | Gear
            // =================================================================
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = dp(18f)),
                horizontalArrangement = Arrangement.spacedBy(dp(6f), Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OledVectorPill(
                    icon = HudIconType.FLOOR,
                    text = when {
                        state.isFarmRun -> "T${state.farmTier}"
                        state.endless -> "∞F${state.floor}"
                        else -> "F${state.floor}/15"
                    },
                    textColor = Color(0xFFFCD34D),
                    borderColor = OledColors.PillBorder,
                    iconSize = dp(11f),
                    fontSize = fsp(11f),
                    padH = dp(7f),
                    padV = dp(2.5f)
                )
                OledVectorPill(
                    icon = if (state.isFarmRun) HudIconType.SHARD else HudIconType.GOLD,
                    text = if (state.isFarmRun) "${state.meta.shards}" else "${state.gold}",
                    textColor = if (state.isFarmRun) Color(0xFFDDD6FE) else Color(0xFFFEF08A),
                    borderColor = OledColors.PillBorder,
                    iconSize = dp(11f),
                    fontSize = fsp(11f),
                    padH = dp(7f),
                    padV = dp(2.5f)
                )
                OledVectorPill(
                    icon = HudIconType.BAG,
                    text = tr(lang, "ของสวมใส่", "GEAR"),
                    textColor = Color(0xFFFDE68A),
                    borderColor = OledColors.Amber.copy(alpha = 0.7f),
                    iconSize = dp(11f),
                    fontSize = fsp(10.5f),
                    padH = dp(7f),
                    padV = dp(2.5f),
                    onClick = onOpenGearDeck
                )
            }

            // =================================================================
            // ROW 2: Speed Turn Order Queue (Y: 42u) — Cyan=Ally, Rose=Enemy
            // =================================================================
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = dp(42f))
                    .clip(CircleShape)
                    .background(Color.Black)
                    .border(dp(1.2f), Color(0xFF27272A), CircleShape)
                    .padding(horizontal = dp(8f), vertical = dp(2f)),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dp(4f))
            ) {
                Text(
                    text = tr(lang, "คิว", "TURN"),
                    color = Color(0xFFA1A1AA),
                    fontSize = fsp(9f),
                    fontWeight = FontWeight.Black
                )
                state.turnQueue.take(5).forEachIndexed { idx, entry ->
                    val ringColor = when {
                        entry.isNow && entry.isHero -> Color(0xFF67E8F9)
                        entry.isNow && !entry.isHero -> Color(0xFFFB7185)
                        entry.isHero -> Color(0xFF06B6D4).copy(alpha = 0.8f)
                        else -> Color(0xFFF43F5E).copy(alpha = 0.8f)
                    }
                    val fillBg = if (entry.isHero) Color(0xFF05202D) else Color(0xFF28070D)
                    val avSize = if (idx == 0) dp(21f) else dp(18f)
                    Box(
                        modifier = Modifier
                            .size(avSize)
                            .clip(CircleShape)
                            .background(fillBg)
                            .border(if (idx == 0) dp(2f) else dp(1.4f), ringColor, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (entry.isHero) HeroAvatar(entry.id, size = avSize - dp(3f))
                        else {
                            val role = state.enemies.getOrNull(entry.index)?.role ?: EnemyRole.DPS
                            EnemyAvatar(entry.id, role = role, size = avSize - dp(3f))
                        }
                    }
                    if (idx < state.turnQueue.take(5).lastIndex) {
                        Text("›", color = Color(0xFF71717A), fontSize = fsp(9f), fontWeight = FontWeight.Black)
                    }
                }
            }

            // =================================================================
            // ROW 3: HSR Selected Target Info Bar (Y: 68u, X: 88u, W: 304u, H: 22u)
            // =================================================================
            val targetBgRaw = when {
                isAllyPicking -> Color(0xFF052418)
                tauntIdx >= 0 -> Color(0xFF2B1503)
                else -> Color(0xFF180509)
            }
            val targetBorderRaw = when {
                isAllyPicking -> OledColors.Emerald
                tauntIdx >= 0 -> OledColors.Amber
                else -> OledColors.Crimson.copy(alpha = 0.85f)
            }
            val targetBg = if (eco) targetBgRaw else animateColorAsState(targetBgRaw, tween(170), label = "tgtBg").value
            val targetBorder = if (eco) targetBorderRaw else animateColorAsState(targetBorderRaw, tween(170), label = "tgtBrd").value
            Row(
                modifier = Modifier
                    .offset(x = dp(88f), y = dp(68f))
                    .size(width = dp(304f), height = dp(22f))
                    .clip(CircleShape)
                    .background(targetBg)
                    .border(dp(1.2f), targetBorder, CircleShape)
                    .clickable(enabled = !isAllyPicking && selectedEnemy != null) {
                        val idx = state.enemies.indexOfFirst { it.uid == selectedEnemy?.uid }
                        if (idx >= 0) onInspectUnit(false, idx)
                    }
                    .padding(horizontal = dp(10f)),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                when {
                    isAllyPicking -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(dp(5f), Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            HudIcon(HudIconType.ALLY, size = dp(12f))
                            Text(
                                text = tr(lang, "แตะฮีโร่ฝั่งซ้ายเพื่อใช้สกิล", "PICK ALLY (LEFT)"),
                                color = Color(0xFF6EE7B7),
                                fontSize = fsp(10.5f),
                                fontWeight = FontWeight.Black,
                                maxLines = 1
                            )
                        }
                    }
                    selectedEnemy != null -> {
                        val taunted = tauntIdx >= 0 && state.enemies.getOrNull(tauntIdx)?.uid == selectedEnemy.uid
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(dp(4f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            HudIcon(if (taunted) HudIconType.TAUNT else HudIconType.TARGET, size = dp(11f))
                            Text(
                                text = if (taunted) "${tr(lang, "ยั่วยุ", "TAUNT")} • ${selectedEnemy.displayName(lang)}"
                                else selectedEnemy.displayName(lang),
                                color = if (taunted) Color(0xFFFDE047) else Color(0xFFFFE4E6),
                                fontSize = fsp(10.5f),
                                fontWeight = FontWeight.Black,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(dp(4f))
                        ) {
                            Text(
                                text = "${selectedEnemy.hp}/${selectedEnemy.maxHp}",
                                color = Color(0xFFFDA4AF),
                                fontSize = fsp(10f),
                                fontWeight = FontWeight.Black
                            )
                            selectedEnemy.weak.take(2).forEach { w ->
                                HudIcon(w.toHudIcon(), size = dp(11f))
                            }
                        }
                    }
                    else -> Text("...", color = Color(0xFF71717A), fontSize = fsp(10f))
                }
            }

            // =================================================================
            // ROW 4 LEFT: Compact 3-Hero Vertical Rail (Y: 104u, X: 50u, W: 102u, H: 144u)
            // =================================================================
            Column(
                modifier = Modifier
                    .offset(x = dp(50f), y = dp(104f))
                    .size(width = dp(102f), height = dp(144f)),
                verticalArrangement = Arrangement.spacedBy(dp(6f), Alignment.CenterVertically)
            ) {
                state.party.forEachIndexed { idx, hero ->
                    val stats = engine.heroStats(hero)
                    val ratio = if (stats.maxHp > 0) (hero.hp.toFloat() / stats.maxHp).coerceIn(0f, 1f) else 0f
                    val isActive = state.isPlayerTurn && idx == state.activeHeroIdx
                    val wasHit = idx in state.lastHitHeroIndices
                    val isTargeted = !state.isPlayerTurn && hero.isAlive && (
                        state.enemyTelegraphTargetIdx == idx ||
                            (state.actingEnemyIdx >= 0 && state.enemies.getOrNull(state.actingEnemyIdx)?.currentIntent()?.type == EnemyIntentType.AOE_ATTACK)
                        )
                    val canPick = isAllyPicking && (hero.isAlive || state.inlineAllyPickCard?.canTargetDead == true)
                    val isRevivePick = canPick && !hero.isAlive

                    val tileBgRaw = when {
                        isAllyPicking && !canPick -> Color.Black
                        isRevivePick -> Color(0xFF251B04)
                        canPick -> Color(0xFF06291C)
                        !hero.isAlive -> Color.Black
                        wasHit && state.lastHitWasBlocked -> Color(0xFF061829)
                        wasHit -> Color(0xFF22070B)
                        isTargeted -> Color(0xFF1E0609)
                        isActive -> Color(0xFF07202C)
                        else -> Color(0xFF041118)
                    }
                    val tileBorderRaw = when {
                        isAllyPicking && !canPick -> Color(0xFF27272A)
                        isRevivePick -> Color(0xFFFDE047)
                        canPick -> Color(0xFF6EE7B7)
                        !hero.isAlive -> Color(0xFF27272A)
                        wasHit && state.lastHitWasBlocked -> OledColors.Sky
                        wasHit || isTargeted -> OledColors.Rose
                        isActive -> Color(0xFF67E8F9)
                        else -> Color(0xFF06B6D4).copy(alpha = 0.6f)
                    }
                    val leftAccent = when {
                        isRevivePick -> Color(0xFFFDE047)
                        canPick -> Color(0xFF6EE7B7)
                        !hero.isAlive -> Color.Transparent
                        isTargeted -> OledColors.Rose
                        isActive -> Color(0xFF67E8F9)
                        else -> Color(0xFF0891B2).copy(alpha = 0.65f)
                    }
                    val tileBg = if (eco) tileBgRaw else animateColorAsState(tileBgRaw, tween(170), label = "hBg$idx").value
                    val tileBorder = if (eco) tileBorderRaw else animateColorAsState(tileBorderRaw, tween(170), label = "hBrd$idx").value
                    val displayRatio = if (eco) ratio else animateFloatAsState(ratio, tween(260), label = "hHp$idx").value
                    val targetScale = when {
                        wasHit -> 0.95f
                        canPick || isActive -> 1.025f
                        else -> 1f
                    }
                    val heroScale = if (eco) 1f else animateFloatAsState(
                        targetScale,
                        spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                        label = "hSc$idx"
                    ).value

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(dp(44f))
                            .graphicsLayer {
                                scaleX = heroScale
                                scaleY = heroScale
                            }
                            .alpha(if ((isAllyPicking && !canPick) || (!hero.isAlive && !canPick)) 0.38f else 1f)
                            .clip(RoundedCornerShape(dp(12f)))
                            .background(tileBg)
                            .border(if (isActive || canPick || wasHit || isTargeted) dp(1.8f) else dp(1f), tileBorder, RoundedCornerShape(dp(12f)))
                            .combinedClickable(
                                onClick = { if (canPick) onConfirmAllyPick(idx) else onInspectUnit(true, idx) },
                                onLongClick = { onInspectUnit(true, idx) }
                            )
                    ) {
                        // Left colored faction bar
                        if (leftAccent != Color.Transparent) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .fillMaxHeight()
                                    .width(if (isActive || canPick) dp(3f) else dp(2f))
                                    .background(leftAccent)
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(start = dp(7f), end = dp(5f), top = dp(3.5f), bottom = dp(3.5f)),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(dp(5f))
                        ) {
                            Box(contentAlignment = Alignment.TopStart) {
                                HeroAvatar(hero.id, size = dp(24f), locked = !hero.isAlive)
                                if (canPick || isActive) {
                                    Box(
                                        modifier = Modifier
                                            .size(dp(11f))
                                            .clip(CircleShape)
                                            .background(if (isRevivePick) Color(0xFFFDE047) else if (canPick) OledColors.Emerald else Color(0xFF67E8F9)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (isRevivePick) "★" else if (canPick) "+" else "▶",
                                            color = Color.Black,
                                            fontSize = fsp(7.5f),
                                            fontWeight = FontWeight.Black
                                        )
                                    }
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = when {
                                            isRevivePick -> tr(lang, "ชุบ", "REV")
                                            !hero.isAlive -> "KO"
                                            else -> "${hero.hp}/${stats.maxHp}"
                                        },
                                        color = when {
                                            isRevivePick -> Color(0xFFFDE047)
                                            !hero.isAlive -> Color(0xFF71717A)
                                            ratio < 0.35f -> Color(0xFFFDA4AF)
                                            else -> Color(0xFF6EE7B7)
                                        },
                                        fontSize = fsp(9.5f),
                                        fontWeight = FontWeight.Black,
                                        maxLines = 1
                                    )
                                    if (hero.shield > 0) {
                                        Text("+${hero.shield}", color = Color(0xFF7DD3FC), fontSize = fsp(8.5f), fontWeight = FontWeight.Black, maxLines = 1)
                                    }
                                }

                                // 4.5u HP bar
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(dp(4.5f))
                                        .clip(CircleShape)
                                        .background(Color(0xFF0C1D28))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .fillMaxWidth(displayRatio)
                                            .background(
                                                when {
                                                    ratio > 0.45f -> OledColors.Emerald
                                                    ratio > 0.25f -> OledColors.Amber
                                                    else -> OledColors.Crimson
                                                }
                                            )
                                    )
                                }

                                // Capped Vector Status Pills (max 2 + overflow)
                                val pills = buildList<Triple<HudIconType, String, Color>> {
                                    if (hero.isAlive) {
                                        if (hero.parryCount > 0) add(Triple(HudIconType.PARRY, "×${hero.parryCount}", Color(0xFF67E8F9)))
                                        if (hero.aggroBonus > 0) add(Triple(HudIconType.AGGRO, "${engine.getHeroAggroPct(hero)}%", OledColors.Amber))
                                        if (hero.thorns > 0) add(Triple(HudIconType.THORNS, "${hero.thorns}", OledColors.Amber))
                                        if (hero.tempStr > 0) add(Triple(HudIconType.STR, "+${hero.tempStr}", Color(0xFFFB923C)))
                                        if (hero.doubleCast > 0) add(Triple(HudIconType.ECHO, "×${hero.doubleCast}", Color(0xFFE879F9)))
                                        if (hero.turretPower > 0) add(Triple(HudIconType.TURRET, "${hero.turretPower}", OledColors.Sky))
                                        if (hero.nextTurnBoost > 0.0) add(Triple(HudIconType.HASTE, "", OledColors.Emerald))
                                    }
                                }
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(dp(2f)),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    pills.take(2).forEach { (ic, txt, clr) ->
                                        VectorStatusPill(ic, txt, clr, clr, iconSize = dp(8.5f), fontSize = fsp(7.5f))
                                    }
                                    if (pills.size > 2) {
                                        Text("+${pills.size - 2}", color = Color(0xFFCBD5E1), fontSize = fsp(7.5f), fontWeight = FontWeight.Black)
                                    }
                                }
                            }
                        }

                        // Hit / Parry / Block popup badge
                        val hitTxt = state.lastHitHeroMap[idx]
                        if (wasHit && !hitTxt.isNullOrBlank()) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .clip(RoundedCornerShape(dp(5f)))
                                    .background(Color.Black.copy(alpha = 0.94f))
                                    .border(dp(1.2f), if (state.lastHitWasBlocked) OledColors.Sky else OledColors.Rose, RoundedCornerShape(dp(5f)))
                                    .padding(horizontal = dp(4f), vertical = dp(1f))
                            ) {
                                Text(hitTxt, color = if (state.lastHitWasBlocked) Color(0xFFBAE6FD) else Color(0xFFFECDD3), fontSize = fsp(9.5f), fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
            }

            // Hairline VS Divider (Y: 108u, X: 158u, H: 134u)
            Box(
                modifier = Modifier
                    .offset(x = dp(158f), y = dp(108f))
                    .size(width = dp(1f), height = dp(134f))
                    .background(Color(0xFF27272A))
            )

            // =================================================================
            // ROW 4 RIGHT: Expanded 1–6 Enemy Arena (Y: 96u, X: 164u, W: 260u, H: 152u)
            // =================================================================
            val count = livingEnemies.size
            val isSwarm = count >= 5
            val cols = when {
                count <= 1 -> 1
                isSwarm -> 3
                else -> 2
            }
            val rows = livingEnemies.chunked(cols)
            val spriteSz = when {
                count <= 1 -> dp(48f)
                count == 2 -> dp(40f)
                isSwarm -> dp(24f)
                else -> dp(30f)
            }
            val tileH = when {
                count <= 1 -> dp(116f)
                count == 2 -> dp(104f)
                else -> dp(72f)
            }

            Column(
                modifier = Modifier
                    .offset(x = dp(164f), y = dp(96f))
                    .size(width = dp(260f), height = dp(152f))
                    .alpha(if (isAllyPicking) 0.35f else 1f),
                verticalArrangement = Arrangement.spacedBy(if (isSwarm) dp(5f) else dp(7f), Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                rows.forEach { rowList ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(if (isSwarm) dp(5f) else dp(7f), Alignment.CenterHorizontally)
                    ) {
                        rowList.forEach { (idx, enemy) ->
                            val isTarget = idx == state.targetEnemyIdx
                            val isActing = !state.isPlayerTurn && idx == state.actingEnemyIdx
                            val wasHit = idx in state.lastHitEnemyIndices
                            val isTaunting = enemy.tauntTurns > 0
                            val isTauntLocked = tauntIdx >= 0 && !isTaunting
                            val isTauntWarn = idx == state.blockedTauntEnemyIdx
                            val intent = enemy.currentIntent()
                            val hpRatio = (enemy.hp.toFloat() / enemy.maxHp.coerceAtLeast(1)).coerceIn(0f, 1f)

                            val tileBgRaw = when {
                                isActing -> Color(0xFF2C0810)
                                isTauntWarn -> Color(0xFF331A04)
                                wasHit -> Color(0xFF241404)
                                isTaunting -> Color(0xFF2A1503)
                                isTauntLocked -> Color(0xFF0A0305)
                                isTarget -> Color(0xFF22070C)
                                else -> Color(0xFF120407)
                            }
                            val tileBorderRaw = when {
                                isActing -> Color(0xFFFCA5A5)
                                isTauntWarn -> OledColors.Amber
                                wasHit -> OledColors.Yellow
                                isTaunting -> OledColors.Amber
                                isTauntLocked -> Color(0xFF881337).copy(alpha = 0.7f)
                                isTarget -> OledColors.Rose
                                else -> OledColors.Crimson.copy(alpha = 0.65f)
                            }
                            val topAccent = when {
                                isActing -> Color(0xFFF87171)
                                isTaunting -> OledColors.Amber
                                isTauntLocked -> Color(0xFF27272A)
                                isTarget -> OledColors.Rose
                                else -> Color(0xFFE11D48).copy(alpha = 0.7f)
                            }
                            val tileBg = if (eco) tileBgRaw else animateColorAsState(tileBgRaw, tween(170), label = "eBg$idx").value
                            val tileBorder = if (eco) tileBorderRaw else animateColorAsState(tileBorderRaw, tween(170), label = "eBrd$idx").value
                            val displayHpRatio = if (eco) hpRatio else animateFloatAsState(hpRatio, tween(260), label = "eHp$idx").value
                            val enemyScaleTarget = when {
                                isActing -> 1.055f
                                wasHit -> 0.94f
                                else -> 1f
                            }
                            val enemyOffsetXTarget = when {
                                isActing -> -5f
                                wasHit -> 4f
                                else -> 0f
                            }
                            val enemyScale = if (eco) 1f else animateFloatAsState(
                                enemyScaleTarget,
                                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                                label = "eSc$idx"
                            ).value
                            val enemyShiftX = if (eco) 0f else animateFloatAsState(
                                enemyOffsetXTarget,
                                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                                label = "eSh$idx"
                            ).value

                            val tileMod = if (count == 1) Modifier.width(dp(172f)).height(tileH)
                            else Modifier.weight(1f).height(tileH)

                            Box(
                                modifier = tileMod
                                    .graphicsLayer {
                                        scaleX = enemyScale
                                        scaleY = enemyScale
                                        translationX = enemyShiftX
                                    }
                                    .alpha(if (isTauntLocked) 0.45f else 1f)
                                    .clip(RoundedCornerShape(dp(12f)))
                                    .background(tileBg)
                                    .border(if (isActing || isTaunting || isTarget || wasHit || isTauntWarn) dp(1.8f) else dp(1f), tileBorder, RoundedCornerShape(dp(12f)))
                                    .combinedClickable(
                                        onClick = { if (isAllyPicking) onCancelAllyPick() else onSelectTarget(idx) },
                                        onLongClick = { onInspectUnit(false, idx) }
                                    )
                            ) {
                                // Top colored accent strip
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopCenter)
                                        .fillMaxWidth()
                                        .height(if (isTaunting) dp(3f) else dp(2f))
                                        .background(topAccent)
                                )

                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = if (isSwarm) dp(4f) else dp(6f), vertical = dp(4f)),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    // Top Row: Target mark / Lock + Compact Vector Intent Pill
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        when {
                                            isActing -> Text("!", color = OledColors.Yellow, fontSize = fsp(9.5f), fontWeight = FontWeight.Black)
                                            isTaunting -> Text("▼", color = OledColors.Amber, fontSize = fsp(9.5f), fontWeight = FontWeight.Black)
                                            isTauntLocked -> HudIcon(HudIconType.LOCK, size = dp(9.5f))
                                            isTarget -> Text("▼", color = OledColors.Rose, fontSize = fsp(9.5f), fontWeight = FontWeight.Black)
                                            else -> Spacer(modifier = Modifier.width(dp(6f)))
                                        }
                                        CompactEnemyIntentPill(enemy, intent, dp(9.5f), fsp(8.5f))
                                    }

                                    // Center: Enemy Vector Portrait with Role Badge
                                    EnemyAvatar(enemy.templateId, role = enemy.role, size = spriteSz)

                                    // Segmented HSR Toughness Bar + HP Bar + HP Value
                                    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(dp(2f))) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(dp(1.5f))) {
                                            repeat(enemy.maxTenacity.coerceAtLeast(1)) { seg ->
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(dp(2.5f))
                                                        .clip(CircleShape)
                                                        .background(if (!enemy.broken && seg < enemy.tenacity) Color(0xFFFDE68A) else Color(0xFF27272A))
                                                )
                                            }
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(dp(3f))
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(dp(4.5f))
                                                    .clip(CircleShape)
                                                    .background(Color(0xFF2A0C12))
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxHeight()
                                                        .fillMaxWidth(displayHpRatio)
                                                        .background(if (isTaunting) OledColors.Amber else OledColors.Crimson)
                                                )
                                            }
                                            Text(
                                                text = if (enemy.block > 0) "${enemy.hp}+${enemy.block}" else "${enemy.hp}",
                                                color = Color.White,
                                                fontSize = fsp(8.5f),
                                                fontWeight = FontWeight.Black,
                                                maxLines = 1
                                            )
                                        }
                                    }

                                    // Bottom Status Line: Solid Amber TAUNT badge OR Capped Vector Status Pills OR Weakness Icons
                                    Row(
                                        modifier = Modifier.height(dp(13f)),
                                        horizontalArrangement = Arrangement.spacedBy(dp(2f), Alignment.CenterHorizontally),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val debuffs = buildList<Triple<HudIconType, String, Color>> {
                                            if (enemy.broken) add(Triple(HudIconType.BROKEN, "!", OledColors.Yellow))
                                            if (enemy.strength > 0) add(Triple(HudIconType.STR, "+${enemy.strength}", Color(0xFFFB923C)))
                                            if (enemy.poison > 0) add(Triple(HudIconType.POISON, "${enemy.poison}", Color(0xFFA3E635)))
                                            if (enemy.burn > 0) add(Triple(HudIconType.BURN, "${enemy.burn}", Color(0xFFFB923C)))
                                            if (enemy.vulnerable > 0) add(Triple(HudIconType.VULNERABLE, "${enemy.vulnerable}", OledColors.Rose))
                                            if (enemy.weakened > 0) add(Triple(HudIconType.WEAKENED, "${enemy.weakened}", OledColors.Violet))
                                        }
                                        if (isTaunting) {
                                            Row(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(dp(4f)))
                                                    .background(OledColors.Amber)
                                                    .padding(horizontal = dp(4f), vertical = dp(0.5f)),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(dp(2f))
                                            ) {
                                                HudIcon(HudIconType.TAUNT, size = dp(9f))
                                                Text("${tr(lang, "ยั่ว", "TAUNT")} ${enemy.tauntTurns}T", color = Color.Black, fontSize = fsp(7.8f), fontWeight = FontWeight.Black)
                                            }
                                            if (debuffs.isNotEmpty()) {
                                                Text("+${debuffs.size}", color = Color(0xFFCBD5E1), fontSize = fsp(7.5f), fontWeight = FontWeight.Black)
                                            }
                                        } else if (debuffs.isNotEmpty()) {
                                            val cap = if (isSwarm) 1 else if (count >= 3) 2 else 3
                                            debuffs.take(cap).forEach { (ic, txt, clr) ->
                                                VectorStatusPill(ic, txt, clr, clr, iconSize = dp(8.5f), fontSize = fsp(7.5f))
                                            }
                                            if (debuffs.size > cap) {
                                                Text("+${debuffs.size - cap}", color = Color(0xFFCBD5E1), fontSize = fsp(7.5f), fontWeight = FontWeight.Black)
                                            }
                                        } else {
                                            enemy.weak.take(if (isSwarm) 2 else 3).forEach { w ->
                                                HudIcon(w.toHudIcon(), size = dp(10f))
                                            }
                                        }
                                    }
                                }

                                // Hit / Taunt-Blocked Overlay Badge
                                if (isTauntWarn) {
                                    Row(
                                        modifier = Modifier
                                            .align(Alignment.Center)
                                            .clip(RoundedCornerShape(dp(6f)))
                                            .background(OledColors.Amber)
                                            .border(dp(1f), Color.White, RoundedCornerShape(dp(6f)))
                                            .padding(horizontal = dp(5f), vertical = dp(2f)),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(dp(2f))
                                    ) {
                                        HudIcon(HudIconType.TAUNT, size = dp(10f))
                                        Text(tr(lang, "ติดยั่วยุ!", "TAUNT!"), color = Color.Black, fontSize = fsp(9.5f), fontWeight = FontWeight.Black)
                                    }
                                } else if (wasHit && !state.lastHitEnemyBadge.isNullOrBlank()) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.Center)
                                            .clip(RoundedCornerShape(dp(6f)))
                                            .background(Color.Black.copy(alpha = 0.94f))
                                            .border(dp(1.2f), OledColors.Yellow, RoundedCornerShape(dp(6f)))
                                            .padding(horizontal = dp(5f), vertical = dp(1.5f))
                                    ) {
                                        Text(state.lastHitEnemyBadge, color = OledColors.Yellow, fontSize = fsp(10.5f), fontWeight = FontWeight.Black)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // =================================================================
            // ROW 6: Thumb-Friendly Bottom Action Bar (Y: 258u, X: 30u, W: 420u, H: 30u)
            // =================================================================
            val potCnt = state.potions.count { it != null }
            val bagCap = engine.getMaxBagSlots()
            val hasT2 = state.potions.any { (it?.tier ?: 1) >= 2 }
            val reqEgo = activeHero?.let { engine.currentEgoCost(it) } ?: 4
            val canEgo = state.isPlayerTurn && !state.egoUsedThisTurn && activeHero != null && state.ep >= reqEgo
            val hasPlayable = state.isPlayerTurn && state.hand.any { it.cost <= state.ap }

            Row(
                modifier = Modifier
                    .offset(x = dp(30f), y = dp(258f))
                    .size(width = dp(420f), height = dp(30f)),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(dp(4f)), verticalAlignment = Alignment.CenterVertically) {
                    // AP Pill
                    OledVectorPill(
                        icon = HudIconType.AP,
                        text = "${state.ap}/${state.maxAp} AP",
                        textColor = if (state.ap > 0 && state.isPlayerTurn) Color(0xFFA5F3FC) else Color(0xFF71717A),
                        borderColor = if (state.ap > 0 && state.isPlayerTurn) OledColors.Cyan else Color(0xFF3F3F46),
                        bgColor = if (state.ap > 0 && state.isPlayerTurn) Color(0xFF04141A) else Color.Black,
                        borderWidth = if (state.ap > 0 && state.isPlayerTurn) dp(1.8f) else dp(1f),
                        iconSize = dp(12f),
                        fontSize = fsp(11.5f),
                        height = dp(29f),
                        padH = dp(8f)
                    )
                    // EGO Pill
                    OledVectorPill(
                        icon = HudIconType.EGO,
                        text = if (canEgo) "EGO!" else "${state.ep}/$reqEgo",
                        textColor = if (canEgo) Color(0xFFFEF08A) else Color(0xFFD4D4D8),
                        borderColor = if (canEgo) OledColors.Yellow else OledColors.PillBorder,
                        bgColor = Color.Black,
                        borderWidth = if (canEgo) dp(1.8f) else dp(1.2f),
                        iconSize = dp(12f),
                        fontSize = fsp(11f),
                        height = dp(29f),
                        padH = dp(8f),
                        onClick = { if (state.isPlayerTurn) onOpenEgo() }
                    )
                    // ITEM BAG Pill
                    OledVectorPill(
                        icon = HudIconType.POTION,
                        text = "$potCnt/$bagCap",
                        textColor = when {
                            hasT2 -> Color(0xFFFEF08A)
                            potCnt > 0 -> Color(0xFFE9D5FF)
                            else -> Color(0xFFA1A1AA)
                        },
                        borderColor = when {
                            hasT2 -> OledColors.Amber
                            potCnt > 0 -> OledColors.Purple
                            else -> OledColors.PillBorder
                        },
                        bgColor = when {
                            hasT2 -> Color(0xFF221604)
                            potCnt > 0 -> Color(0xFF150822)
                            else -> OledColors.PillBg
                        },
                        borderWidth = if (potCnt > 0) dp(1.8f) else dp(1.2f),
                        iconSize = dp(12f),
                        fontSize = fsp(11f),
                        height = dp(29f),
                        padH = dp(8f),
                        onClick = { if (state.isPlayerTurn) onOpenPotions() }
                    )
                    // Status Info Circle
                    Box(
                        modifier = Modifier
                            .size(dp(29f))
                            .clip(CircleShape)
                            .background(OledColors.PillBg)
                            .border(dp(1.2f), OledColors.PillBorder, CircleShape)
                            .clickable(onClick = onOpenStatusGuide),
                        contentAlignment = Alignment.Center
                    ) {
                        HudIcon(HudIconType.INFO, size = dp(14f))
                    }
                }

                // END TURN Button
                Row(
                    modifier = Modifier
                        .height(dp(29f))
                        .clip(CircleShape)
                        .background(if (state.isPlayerTurn) OledColors.Amber else Color.Black)
                        .border(
                            width = if (state.isPlayerTurn && !hasPlayable) dp(1.8f) else dp(1f),
                            color = if (!state.isPlayerTurn) Color(0xFF27272A) else if (!hasPlayable) Color.White else Color.Transparent,
                            shape = CircleShape
                        )
                        .clickable(enabled = state.isPlayerTurn, onClick = onEndTurn)
                        .padding(horizontal = dp(11f)),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(dp(4f))
                ) {
                    Text(
                        text = tr(lang, "จบเทิร์น", "END TURN"),
                        color = if (state.isPlayerTurn) Color.Black else Color(0xFF52525B),
                        fontSize = fsp(11.5f),
                        fontWeight = FontWeight.Black
                    )
                    HudIcon(HudIconType.PLAY, size = dp(9.5f), tint = if (state.isPlayerTurn) Color.Black else Color(0xFF52525B))
                }
            }

            // =================================================================
            // ROW 7: Airy 3-Card Fan Carousel (Y: 296u, W: 480u, H: 100u)
            // =================================================================
            Box(
                modifier = Modifier
                    .offset(x = 0.dp, y = dp(296f))
                    .size(width = dp(480f), height = dp(100f)),
                contentAlignment = Alignment.Center
            ) {
                when {
                    !state.isPlayerTurn -> {
                        val isTauntTel = state.enemyTelegraphText?.contains("TAUNT") == true || state.enemyTelegraphText?.contains("ยั่วยุ") == true
                        val isBlk = state.lastHitWasBlocked && state.lastHitHeroIndices.isNotEmpty()
                        val telBorder = when {
                            isTauntTel -> OledColors.Amber
                            isBlk -> OledColors.Sky
                            else -> OledColors.Rose
                        }
                        Row(
                            modifier = Modifier
                                .padding(horizontal = dp(72f))
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(dp(16f)))
                                .background(if (isTauntTel) Color(0xFF211103) else Color.Black)
                                .border(dp(1.8f), telBorder, RoundedCornerShape(dp(16f)))
                                .padding(horizontal = dp(12f), vertical = dp(12f)),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(dp(6f), Alignment.CenterHorizontally)
                        ) {
                            if (isTauntTel) HudIcon(HudIconType.TAUNT, size = dp(15f))
                            Text(
                                text = state.enemyTelegraphText ?: "...",
                                color = Color.White,
                                fontSize = fsp(13.5f),
                                fontWeight = FontWeight.Black,
                                textAlign = TextAlign.Center,
                                maxLines = 2
                            )
                        }
                    }
                    isAllyPicking -> {
                        val pc = state.inlineAllyPickCard!!
                        Column(
                            modifier = Modifier
                                .padding(horizontal = dp(76f))
                                .fillMaxWidth()
                                .height(dp(92f))
                                .clip(RoundedCornerShape(dp(16f)))
                                .background(Color(0xFF051D14))
                                .border(dp(2f), OledColors.Emerald, RoundedCornerShape(dp(16f)))
                                .padding(horizontal = dp(12f), vertical = dp(7f)),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(dp(6f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(dp(6f)))
                                        .background(Color(0xFF04141A))
                                        .border(dp(1f), OledColors.Cyan, RoundedCornerShape(dp(6f)))
                                        .padding(horizontal = dp(5f), vertical = dp(1.5f)),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(dp(2f))
                                ) {
                                    HudIcon(HudIconType.AP, size = dp(10f))
                                    Text("${pc.cost}", color = Color(0xFFA5F3FC), fontSize = fsp(10.5f), fontWeight = FontWeight.Black)
                                }
                                Text(
                                    text = pc.displayName(lang),
                                    color = Color(0xFFA7F3D0),
                                    fontSize = fsp(12.5f),
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color.Black)
                                        .border(dp(1f), Color(0xFF52525B), CircleShape)
                                        .clickable(onClick = onCancelAllyPick)
                                        .padding(horizontal = dp(8f), vertical = dp(2f))
                                ) {
                                    Text("✕ ${tr(lang, "ยกเลิก", "CANCEL")}", color = Color(0xFFE4E4E7), fontSize = fsp(9.5f), fontWeight = FontWeight.Black)
                                }
                            }
                            Text(
                                text = engine.cardHeroLabel(pc),
                                color = Color(0xFF6EE7B7),
                                fontSize = fsp(17f),
                                fontWeight = FontWeight.Black,
                                maxLines = 1
                            )
                            Text(
                                text = "◀ ${tr(lang, "แตะฮีโร่ฝั่งซ้ายเพื่อใช้การ์ด", "Tap glowing hero on left to cast")}",
                                color = Color(0xFFA7F3D0),
                                fontSize = fsp(10f),
                                fontWeight = FontWeight.Black,
                                maxLines = 1
                            )
                        }
                    }
                    state.hand.isEmpty() -> {
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.Black)
                                .border(dp(2f), OledColors.Amber, CircleShape)
                                .clickable(onClick = onEndTurn)
                                .padding(horizontal = dp(22f), vertical = dp(9f)),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(dp(5f))
                        ) {
                            Text(tr(lang, "จบเทิร์น", "END TURN"), color = Color(0xFFFCD34D), fontSize = fsp(14f), fontWeight = FontWeight.Black)
                            HudIcon(HudIconType.PLAY, size = dp(11f), tint = Color(0xFFFCD34D))
                        }
                    }
                    else -> {
                        val n = state.hand.size
                        val idx = focusedIdx.coerceIn(0, n - 1)
                        val leftIdx = if (n >= 2) (idx - 1 + n) % n else -1
                        val rightIdx = if (n >= 3) (idx + 1) % n else -1

                        val animDragX = if (eco) 0f else animateFloatAsState(
                            targetValue = liveDragX,
                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                            label = "cardDragX"
                        ).value
                        val animDragY = if (eco) 0f else animateFloatAsState(
                            targetValue = liveDragY,
                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                            label = "cardDragY"
                        ).value

                        var dragX = 0f
                        var dragY = 0f
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(n, idx, eco) {
                                    detectDragGestures(
                                        onDragStart = {
                                            dragX = 0f
                                            dragY = 0f
                                            if (!eco) {
                                                liveDragX = 0f
                                                liveDragY = 0f
                                            }
                                        },
                                        onDrag = { _, amt ->
                                            dragX += amt.x
                                            dragY += amt.y
                                            if (!eco) {
                                                liveDragX = dragX.coerceIn(-90f, 90f)
                                                liveDragY = dragY.coerceIn(-70f, 20f)
                                            }
                                        },
                                        onDragCancel = {
                                            liveDragX = 0f
                                            liveDragY = 0f
                                        },
                                        onDragEnd = {
                                            if (dragY < -28f && abs(dragY) > abs(dragX)) {
                                                onPlayCard(idx)
                                            } else if (dragX < -24f && n > 1) {
                                                slideDir = 1
                                                focusedIdx = (idx + 1) % n
                                            } else if (dragX > 24f && n > 1) {
                                                slideDir = -1
                                                focusedIdx = (idx - 1 + n) % n
                                            }
                                            liveDragX = 0f
                                            liveDragY = 0f
                                        }
                                    )
                                }
                        ) {
                            // LEFT PEEK CARD (98x74u, opacity 0.46 — parallax shift in Normal mode)
                            if (leftIdx >= 0) {
                                val lc = state.hand[leftIdx]
                                val leftBoost = if (eco) 0f else (animDragX.coerceIn(0f, 80f) / 80f)
                                PeekCardTile(
                                    card = lc,
                                    lang = lang,
                                    modifier = Modifier
                                        .align(Alignment.CenterStart)
                                        .offset(x = dp(12f))
                                        .size(width = dp(98f), height = dp(74f))
                                        .graphicsLayer {
                                            if (!eco) {
                                                translationX = animDragX * 0.18f
                                                scaleX = 1f + leftBoost * 0.08f
                                                scaleY = 1f + leftBoost * 0.08f
                                            }
                                        },
                                    dp = { dp(it) },
                                    fsp = { fsp(it) },
                                    onClick = {
                                        slideDir = -1
                                        focusedIdx = leftIdx
                                    }
                                )
                            }
                            // RIGHT PEEK CARD (98x74u, opacity 0.46 — parallax shift in Normal mode)
                            if (rightIdx >= 0) {
                                val rc = state.hand[rightIdx]
                                val rightBoost = if (eco) 0f else ((-animDragX).coerceIn(0f, 80f) / 80f)
                                PeekCardTile(
                                    card = rc,
                                    lang = lang,
                                    modifier = Modifier
                                        .align(Alignment.CenterEnd)
                                        .offset(x = dp(-12f))
                                        .size(width = dp(98f), height = dp(74f))
                                        .graphicsLayer {
                                            if (!eco) {
                                                translationX = animDragX * 0.18f
                                                scaleX = 1f + rightBoost * 0.08f
                                                scaleY = 1f + rightBoost * 0.08f
                                            }
                                        },
                                    dp = { dp(it) },
                                    fsp = { fsp(it) },
                                    onClick = {
                                        slideDir = 1
                                        focusedIdx = rightIdx
                                    }
                                )
                            }
                            // CENTER ACTIVE CARD (248x98u — smooth slide/scale & finger drag in Normal mode)
                            val ac = state.hand[idx]
                            val liftProgress = if (eco) 0f else ((-animDragY).coerceIn(0f, 55f) / 55f)
                            val centerMod = Modifier
                                .align(Alignment.Center)
                                .graphicsLayer {
                                    if (!eco) {
                                        translationX = animDragX * 0.46f
                                        translationY = animDragY.coerceAtMost(0f) * 0.42f
                                        rotationZ = (animDragX * 0.045f).coerceIn(-6.5f, 6.5f)
                                        scaleX = 1f + liftProgress * 0.055f
                                        scaleY = 1f + liftProgress * 0.055f
                                    }
                                }

                            if (eco) {
                                ActiveCardTile(
                                    card = ac,
                                    engine = engine,
                                    affordable = ac.cost <= state.ap,
                                    lang = lang,
                                    modifier = centerMod.size(width = dp(248f), height = dp(98f)),
                                    dp = { dp(it) },
                                    fsp = { fsp(it) },
                                    onTap = { onPlayCard(idx) },
                                    onLongPress = { onInspectCard(ac) }
                                )
                            } else {
                                Box(modifier = centerMod) {
                                    AnimatedContent(
                                        targetState = ac,
                                        transitionSpec = {
                                            val dir = if (slideDir >= 0) 1 else -1
                                            (slideInHorizontally(tween(190)) { fullW -> dir * (fullW / 3) } +
                                                fadeIn(tween(160)) +
                                                scaleIn(initialScale = 0.92f, animationSpec = tween(190))) togetherWith
                                                (slideOutHorizontally(tween(150)) { fullW -> -dir * (fullW / 3) } +
                                                    fadeOut(tween(120)) +
                                                    scaleOut(targetScale = 0.92f, animationSpec = tween(150)))
                                        },
                                        label = "skillCarouselCard"
                                    ) { card ->
                                        ActiveCardTile(
                                            card = card,
                                            engine = engine,
                                            affordable = card.cost <= state.ap,
                                            lang = lang,
                                            modifier = Modifier.size(width = dp(248f), height = dp(98f)),
                                            dp = { dp(it) },
                                            fsp = { fsp(it) },
                                            onTap = { onPlayCard(idx) },
                                            onLongPress = { onInspectCard(card) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // =================================================================
            // ROW 8: Carousel Dots + Deck / Status Hint (Y: 402u)
            // =================================================================
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = dp(401f)),
                horizontalArrangement = Arrangement.spacedBy(dp(7f), Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (state.isPlayerTurn && state.hand.isNotEmpty()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(dp(3.5f)), verticalAlignment = Alignment.CenterVertically) {
                        repeat(state.hand.size) { d ->
                            val activeDot = d == focusedIdx.coerceIn(0, state.hand.lastIndex)
                            val dotW = if (eco) (if (activeDot) dp(15f) else dp(5.5f))
                            else animateDpAsState(
                                targetValue = if (activeDot) dp(15f) else dp(5.5f),
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                                label = "dotW$d"
                            ).value
                            val dotClr = if (eco) (if (activeDot) OledColors.Amber else Color(0xFF3F3F46))
                            else animateColorAsState(
                                targetValue = if (activeDot) OledColors.Amber else Color(0xFF3F3F46),
                                animationSpec = tween(170),
                                label = "dotC$d"
                            ).value
                            Box(
                                modifier = Modifier
                                    .size(width = dotW, height = dp(5.5f))
                                    .clip(CircleShape)
                                    .background(dotClr)
                            )
                        }
                    }
                }
                val (hintIcon, hintText, hintClr) = when {
                    !state.isPlayerTurn -> Triple(HudIconType.ATK, tr(lang, "เทิร์นศัตรู...", "Enemy Turn..."), Color(0xFFFDA4AF))
                    !hasPlayable -> Triple(HudIconType.AP, tr(lang, "AP หมด → จบเทิร์น", "No AP → End Turn"), Color(0xFFFCD34D))
                    else -> Triple(HudIconType.DRAW, "${tr(lang, "เด็ค", "Deck")} ${activeHero?.drawPile?.size ?: 0}", Color(0xFFA1A1AA))
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(dp(3f))) {
                    HudIcon(hintIcon, size = dp(10f))
                    Text(hintText, color = hintClr, fontSize = fsp(10f), fontWeight = FontWeight.Bold)
                }
            }

            // =================================================================
            // ROW 9: Bottom Mini Combat Log (Y: 420u, Centered W: 208u, H: 28u)
            // =================================================================
            val latestLog = state.battleLog.firstOrNull()?.text ?: tr(lang, "พร้อมสู้", "Ready")
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = dp(420f))
                    .size(width = dp(208f), height = dp(28f))
                    .clip(RoundedCornerShape(dp(12f)))
                    .background(OledColors.PillBg)
                    .border(dp(1f), Color(0xFF27272A), RoundedCornerShape(dp(12f)))
                    .clickable(onClick = onOpenLog)
                    .padding(horizontal = dp(10f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "• $latestLog",
                    color = Color(0xFFA1A1AA),
                    fontSize = fsp(9.5f),
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun OledVectorPill(
    icon: HudIconType,
    text: String,
    textColor: Color,
    borderColor: Color,
    bgColor: Color = OledColors.HudPillBg,
    borderWidth: Dp = 1.2.dp,
    iconSize: Dp = 11.dp,
    fontSize: TextUnit = 10.sp,
    height: Dp? = null,
    padH: Dp = 6.dp,
    padV: Dp = 2.dp,
    onClick: (() -> Unit)? = null
) {
    val base = Modifier
        .let { if (height != null) it.height(height) else it }
        .clip(CircleShape)
        .background(bgColor)
        .border(borderWidth, borderColor, CircleShape)
        .let { if (onClick != null) it.clickable(onClick = onClick) else it }
        .padding(horizontal = padH, vertical = if (height != null) 0.dp else padV)

    Row(
        modifier = base,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        HudIcon(icon, size = iconSize)
        Text(text, color = textColor, fontSize = fontSize, fontWeight = FontWeight.Black, maxLines = 1)
    }
}

@Composable
private fun CompactEnemyIntentPill(enemy: EnemyState, intent: EnemyIntent, iconSize: Dp, fontSize: TextUnit) {
    if (enemy.broken) {
        VectorStatusPill(HudIconType.BROKEN, "BRK", OledColors.Yellow, OledColors.Yellow, iconSize, fontSize)
        return
    }
    val dmgVal = if (intent.damage > 0) ((intent.damage + enemy.strength) * if (enemy.weakened > 0) 0.75 else 1.0).toInt().coerceAtLeast(2) else 0
    when (intent.type) {
        EnemyIntentType.TAUNT_SHIELD -> VectorStatusPill(HudIconType.TAUNT, "${intent.block}", OledColors.Amber, Color(0xFFFEF08A), iconSize, fontSize)
        EnemyIntentType.HEAL_ALLIES -> VectorStatusPill(HudIconType.HEAL, "+${intent.heal}", OledColors.Emerald, Color(0xFFA7F3D0), iconSize, fontSize)
        EnemyIntentType.BUFF_ALLIES -> VectorStatusPill(HudIconType.STR, "+${intent.buffAtk}", OledColors.Amber, Color(0xFFFDE68A), iconSize, fontSize)
        EnemyIntentType.SUMMON_MINION -> VectorStatusPill(HudIconType.SUMMON, "+", OledColors.Purple, Color(0xFFE9D5FF), iconSize, fontSize)
        EnemyIntentType.AOE_ATTACK -> VectorStatusPill(HudIconType.AOE, "$dmgVal", OledColors.Rose, Color(0xFFFECDD3), iconSize, fontSize)
        EnemyIntentType.ATTACK_BLOCK -> VectorStatusPill(HudIconType.ATK, "$dmgVal", OledColors.Sky, Color.White, iconSize, fontSize)
        EnemyIntentType.ATTACK -> VectorStatusPill(HudIconType.ATK, "$dmgVal", OledColors.Rose, Color(0xFFFECDD3), iconSize, fontSize)
    }
}

private data class CardPalette(val border: Color, val bar: Color, val valueColor: Color, val mainIcon: HudIconType)

private fun cardPaletteFor(card: CardInstance): CardPalette {
    val isParry = card.id in setOf("ironParry", "parryGuard", "riposteBlade", "perfectCounter", "guardianBallad")
    return when {
        isParry -> CardPalette(OledColors.Cyan, OledColors.Cyan, Color(0xFF67E8F9), HudIconType.PARRY)
        card.targetAlly -> CardPalette(OledColors.Emerald, OledColors.Emerald, Color(0xFF6EE7B7), HudIconType.ALLY)
        card.rarity == CardRarity.RARE -> CardPalette(OledColors.Yellow, OledColors.Yellow, Color(0xFFFDE047), card.elem.toHudIcon())
        card.neutral -> CardPalette(OledColors.Cyan, OledColors.Cyan, Color(0xFFA5F3FC), if (card.type == CardType.ATTACK) HudIconType.ATK else HudIconType.SHIELD)
        card.type == CardType.ATTACK -> CardPalette(OledColors.Rose, OledColors.Rose, Color(0xFFFCD34D), card.elem.toHudIcon())
        card.type == CardType.POWER -> CardPalette(OledColors.Amber, OledColors.Amber, Color(0xFFFCD34D), HudIconType.STR)
        else -> CardPalette(OledColors.Sky, OledColors.Sky, Color(0xFF7DD3FC), HudIconType.SHIELD)
    }
}

@Composable
private fun ActiveCardTile(
    card: CardInstance,
    engine: GameEngine,
    affordable: Boolean,
    lang: AppLang,
    modifier: Modifier,
    dp: (Float) -> Dp,
    fsp: (Float) -> TextUnit,
    onTap: () -> Unit,
    onLongPress: () -> Unit
) {
    val pal = cardPaletteFor(card)
    val isParry = card.id in setOf("ironParry", "parryGuard", "riposteBlade", "perfectCounter", "guardianBallad")
    val isAggro = card.id in setOf("ironWall", "counterStance", "ironFortress", "ironSkin", "aegisHymn")

    Box(
        modifier = modifier
            .alpha(if (affordable) 1f else 0.45f)
            .clip(RoundedCornerShape(dp(18f)))
            .background(Color(0xFF070A10))
            .border(
                width = dp(2f),
                color = if (card.epiphanyLit) OledColors.Yellow else if (affordable) pal.border else Color(0xFF475569),
                shape = RoundedCornerShape(dp(18f))
            )
            .combinedClickable(onClick = onTap, onLongClick = onLongPress)
    ) {
        // 3.5u Colored Top Accent Bar
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(dp(3.5f))
                .background(if (affordable) pal.bar else Color(0xFF52525B))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = dp(11f), vertical = dp(6f)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Row: Cost Orb + Card Name + Right Tag Icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dp(5f))
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(dp(6f)))
                        .background(Color(0xFF04141A))
                        .border(dp(1f), OledColors.Cyan, RoundedCornerShape(dp(6f)))
                        .padding(horizontal = dp(5f), vertical = dp(1f)),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(dp(2f))
                ) {
                    HudIcon(HudIconType.AP, size = dp(10f))
                    Text("${card.cost}", color = Color(0xFFA5F3FC), fontSize = fsp(12.5f), fontWeight = FontWeight.Black)
                }

                Text(
                    text = card.displayName(lang),
                    color = if (card.evolved || card.rarity == CardRarity.RARE) Color(0xFFFDE047) else Color.White,
                    fontSize = fsp(13.5f),
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                when {
                    card.epiphanyLit -> Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(dp(4f)))
                            .background(OledColors.Yellow)
                            .padding(horizontal = dp(4f), vertical = dp(1f))
                    ) { Text("★EVO", color = Color.Black, fontSize = fsp(8.5f), fontWeight = FontWeight.Black) }
                    isParry -> HudIcon(HudIconType.PARRY, size = dp(13f))
                    isAggro -> HudIcon(HudIconType.AGGRO, size = dp(13f))
                    card.neutral -> HudIcon(HudIconType.NEUTRAL, size = dp(13f))
                }
            }

            // Center: HUGE Impact Number + Icon
            val cleanStat = engine.cardHeroLabel(card)
                .replace(Regex("[⚔️🔥☠️⚡✨🌐🛡️💪❤️🔰⏩]"), "")
                .trim()
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dp(5f))
            ) {
                HudIcon(pal.mainIcon, size = dp(18f))
                Text(
                    text = cleanStat,
                    color = if (affordable) pal.valueColor else Color(0xFFA1A1AA),
                    fontSize = fsp(21f),
                    fontWeight = FontWeight.Black,
                    maxLines = 1
                )
            }

            // Bottom: Vector Card Chips (exact .card-chip look!)
            Row(
                horizontalArrangement = Arrangement.spacedBy(dp(4f), Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (card.breakDmg > 0) {
                    VectorCardChip(HudIconType.BREAK, "×${card.breakDmg}", Color(0xFFFACC15).copy(alpha = 0.6f), Color(0xFFFEF08A))
                }
                if (card.targetAlly) {
                    VectorCardChip(HudIconType.ALLY, tr(lang, "เพื่อน", "ALLY"), OledColors.Emerald.copy(alpha = 0.6f), Color(0xFFA7F3D0))
                }
                if (isParry) {
                    VectorCardChip(HudIconType.PARRY, "PARRY", OledColors.Cyan.copy(alpha = 0.6f), Color(0xFFA5F3FC))
                }
                if (isAggro) {
                    VectorCardChip(HudIconType.AGGRO, tr(lang, "ดึงเป้า", "AGGRO"), OledColors.Amber.copy(alpha = 0.6f), Color(0xFFFDE68A))
                }
                if (card.breakDmg == 0 && !card.targetAlly && !isParry && !isAggro) {
                    val tmpl = CardDatabase.BY_ID[card.id]
                    val shortTag = tmpl?.subText(lang)?.take(24) ?: ""
                    if (shortTag.isNotEmpty()) {
                        VectorCardChip(null, shortTag)
                    }
                }
            }
        }
    }
}

@Composable
private fun PeekCardTile(
    card: CardInstance,
    lang: AppLang,
    modifier: Modifier,
    dp: (Float) -> Dp,
    fsp: (Float) -> TextUnit,
    onClick: () -> Unit
) {
    val pal = cardPaletteFor(card)
    Column(
        modifier = modifier
            .alpha(0.46f)
            .clip(RoundedCornerShape(dp(14f)))
            .background(Color(0xFF04060A))
            .border(dp(1.4f), pal.border.copy(alpha = 0.7f), RoundedCornerShape(dp(14f)))
            .clickable(onClick = onClick)
            .padding(dp(6f)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text("${card.cost}", color = Color(0xFFA5F3FC), fontSize = fsp(10f), fontWeight = FontWeight.Black)
        HudIcon(pal.mainIcon, size = dp(18f))
        Text(
            text = card.displayName(lang),
            color = Color(0xFFE4E4E7),
            fontSize = fsp(8.5f),
            fontWeight = FontWeight.Black,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
