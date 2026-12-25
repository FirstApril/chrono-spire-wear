package com.chronospire.wear.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.Text
import com.chronospire.wear.data.CardDatabase
import com.chronospire.wear.data.EnemyDatabase
import com.chronospire.wear.data.GearDatabase
import com.chronospire.wear.data.HeroDatabase
import com.chronospire.wear.engine.GameEngine
import com.chronospire.wear.engine.GameViewModel
import com.chronospire.wear.model.*

@Composable
private fun CircularModalFrame(
    title: String,
    titleColor: Color = OledColors.Amber,
    subtitle: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val scroll = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OledColors.Void)
            .verticalScroll(scroll)
            .padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(title, color = titleColor, fontSize = 11.5.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
        if (!subtitle.isNullOrBlank()) {
            Text(subtitle, color = OledColors.Muted, fontSize = 8.5.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        }
        content()
        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun ActionRowButton(
    title: String,
    subtitle: String? = null,
    trailing: String? = null,
    bgColor: Color = OledColors.Card,
    borderColor: Color = OledColors.Border,
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.45f)
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .border(1.2.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.weight(1f)
        ) {
            leading?.invoke()
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (!subtitle.isNullOrBlank()) {
                    Text(subtitle, color = Color(0xFFD4D4D8), fontSize = 7.8.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
        }
        if (!trailing.isNullOrBlank()) {
            Text(trailing, color = Color(0xFFFCD34D), fontSize = 8.5.sp, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
private fun PillButton(
    text: String,
    bgColor: Color = OledColors.PillBg,
    textColor: Color = Color.White,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.45f)
            .clip(CircleShape)
            .background(bgColor)
            .border(1.dp, if (bgColor == OledColors.PillBg) OledColors.PillBorder else Color.Transparent, CircleShape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = textColor, fontSize = 9.sp, fontWeight = FontWeight.Black, maxLines = 1)
    }
}

// ==============================================
// SCREEN 0: PIXEL-EXACT 480u OLED TITLE SCREEN (MATCHES v26 DEMO!)
// ==============================================
@Composable
fun TitleScreen(state: GameUiState, vm: GameViewModel) {
    val lang = state.lang
    val badgeText = when {
        state.meta.wins > 0 -> "WINS ${state.meta.wins}  •  BEST F${state.meta.bestFloor}"
        state.meta.bestFloor > 0 -> "BEST F${state.meta.bestFloor}"
        else -> "WEAR OS ROGUELITE"
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(OledColors.Void),
        contentAlignment = Alignment.Center
    ) {
        val stageSize = minOf(maxWidth, maxHeight)
        val u = stageSize / 480f
        fun dp(px: Float) = u * px
        fun fsp(px: Float) = (px * (stageSize.value / 480f)).sp

        Column(
            modifier = Modifier
                .size(stageSize)
                .background(OledColors.Void)
                .padding(horizontal = dp(60f)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(dp(16f), Alignment.CenterVertically)
        ) {
            ChronoBladeEmblem(size = dp(84f))

            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(dp(4f))) {
                Text(
                    text = "CHRONO SPIRE",
                    color = Color.White,
                    fontSize = fsp(25f),
                    fontWeight = FontWeight.Black,
                    letterSpacing = fsp(3.2f),
                    maxLines = 1
                )
                Text(
                    text = badgeText,
                    color = Color(0xFFA1A1AA),
                    fontSize = fsp(11.5f),
                    fontWeight = FontWeight.Bold,
                    letterSpacing = fsp(1.1f),
                    maxLines = 1
                )
            }

            Column(
                modifier = Modifier.width(dp(230f)),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(dp(8f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .background(OledColors.Amber)
                        .clickable { vm.openHome() }
                        .padding(vertical = dp(11f)),
                    horizontalArrangement = Arrangement.spacedBy(dp(6f), Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HudIcon(HudIconType.PLAY, size = dp(15f), tint = Color.Black)
                    Text(
                        text = tr(lang, "เริ่มเล่น", "PLAY"),
                        color = Color.Black,
                        fontSize = fsp(18f),
                        fontWeight = FontWeight.Black,
                        letterSpacing = fsp(1f)
                    )
                }
                if (state.hasSavedRun) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(CircleShape)
                            .background(Color.Black)
                            .border(dp(2f), OledColors.Emerald, CircleShape)
                            .clickable { vm.resumeSavedRun() }
                            .padding(vertical = dp(7f)),
                        horizontalArrangement = Arrangement.spacedBy(dp(5f), Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HudIcon(HudIconType.PLAY, size = dp(12f), tint = Color(0xFF6EE7B7))
                        Text("F${state.savedRunFloor}", color = Color(0xFF6EE7B7), fontSize = fsp(14f), fontWeight = FontWeight.Black)
                    }
                }
            }

            // Sleek Segmented EN | ไทย + NORMAL | ECO Switchers
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(dp(7f))
            ) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Black)
                        .border(dp(1.2f), Color(0xFF3F3F46), CircleShape)
                        .padding(dp(2.5f)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (lang == AppLang.EN) Color.White else Color.Transparent)
                            .clickable { if (lang != AppLang.EN) vm.toggleLanguage() }
                            .padding(horizontal = dp(14f), vertical = dp(4f))
                    ) {
                        Text("EN", color = if (lang == AppLang.EN) Color.Black else Color(0xFFA1A1AA), fontSize = fsp(11.5f), fontWeight = FontWeight.Black)
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (lang == AppLang.TH) Color.White else Color.Transparent)
                            .clickable { if (lang != AppLang.TH) vm.toggleLanguage() }
                            .padding(horizontal = dp(14f), vertical = dp(4f))
                    ) {
                        Text("ไทย", color = if (lang == AppLang.TH) Color.Black else Color(0xFFA1A1AA), fontSize = fsp(11.5f), fontWeight = FontWeight.Black)
                    }
                }

                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(OledColors.PillBg)
                        .border(dp(1.2f), OledColors.PillBorder, CircleShape)
                        .padding(dp(2.5f)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (!state.batterySaver) OledColors.Cyan else Color.Transparent)
                            .clickable { if (state.batterySaver) vm.toggleBatterySaver() }
                            .padding(horizontal = dp(11f), vertical = dp(3.5f)),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(dp(3f))
                    ) {
                        HudIcon(HudIconType.AP, size = dp(10f))
                        Text(
                            text = tr(lang, "ปกติ", "NORMAL"),
                            color = if (!state.batterySaver) Color.Black else Color(0xFFA1A1AA),
                            fontSize = fsp(10.5f),
                            fontWeight = FontWeight.Black
                        )
                    }
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (state.batterySaver) OledColors.Emerald else Color.Transparent)
                            .clickable { if (!state.batterySaver) vm.toggleBatterySaver() }
                            .padding(horizontal = dp(11f), vertical = dp(3.5f)),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(dp(3f))
                    ) {
                        HudIcon(HudIconType.SHIELD, size = dp(10f))
                        Text(
                            text = tr(lang, "ประหยัดแบต", "ECO"),
                            color = if (state.batterySaver) Color.Black else Color(0xFFA1A1AA),
                            fontSize = fsp(10.5f),
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }
    }
}

// ==============================================
// SCREEN 1: PIXEL-EXACT 480u 1-SCREEN SQUAD HUB (MATCHES v26 DEMO!)
// ==============================================
@Composable
fun HomePartyScreen(state: GameUiState, vm: GameViewModel) {
    val lang = state.lang
    val unlockedCount = HeroDatabase.ALL.count { HeroDatabase.isUnlocked(it, state.meta) }
    val diff = EnemyDatabase.difficulty(state.selectedAscension)
    val diffColor = when (state.selectedAscension) {
        1 -> OledColors.Emerald
        2 -> OledColors.Sky
        3 -> Color(0xFFFB923C)
        else -> OledColors.Rose
    }
    val capShort = when (state.selectedAscension) {
        1 -> "Rare"
        2 -> "Epic"
        3 -> "Legend"
        else -> "Mythic★"
    }
    val packed = state.stashSelectedIndices.size
    val cap = vm.engine.getMaxBagSlots()
    val ready = state.selectedPartyIds.size == 3
    val pickedNames = state.selectedPartyIds.mapNotNull { HeroDatabase.BY_ID[it]?.name(lang) }.joinToString(" • ")

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(OledColors.Void),
        contentAlignment = Alignment.Center
    ) {
        val stageSize = minOf(maxWidth, maxHeight)
        val u = stageSize / 480f
        fun dp(px: Float) = u * px
        fun fsp(px: Float) = (px * (stageSize.value / 480f)).sp

        Column(
            modifier = Modifier
                .size(stageSize)
                .background(OledColors.Void)
                .padding(horizontal = dp(58f), vertical = dp(44f)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(dp(7f), Alignment.CenterVertically)
        ) {
            // Row 1: Top Header (‹ Back | SQUAD 3/3 • 4/11 | ShardIcon 40)
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = dp(6f)),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(dp(28f))
                        .clip(CircleShape)
                        .background(OledColors.PillBg)
                        .border(dp(1.4f), OledColors.PillBorder, CircleShape)
                        .clickable { vm.openTitle() },
                    contentAlignment = Alignment.Center
                ) {
                    Text("‹", color = Color(0xFFD4D4D8), fontSize = fsp(15f), fontWeight = FontWeight.Black)
                }

                Text(
                    text = "${tr(lang, "ทีม", "SQUAD")} ${state.selectedPartyIds.size}/3 • $unlockedCount/${HeroDatabase.ALL.size}",
                    color = Color.White,
                    fontSize = fsp(13f),
                    fontWeight = FontWeight.Black,
                    maxLines = 1
                )

                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Black)
                        .border(dp(1.3f), OledColors.Violet.copy(alpha = 0.75f), CircleShape)
                        .padding(horizontal = dp(8f), vertical = dp(3f)),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(dp(3f))
                ) {
                    HudIcon(HudIconType.SHARD, size = dp(12f))
                    Text("${state.meta.shards}", color = Color(0xFFDDD6FE), fontSize = fsp(12.5f), fontWeight = FontWeight.Black)
                }
            }

            // Row 2: Selected Party Preview Line
            Text(
                text = if (pickedNames.isNotEmpty()) pickedNames else tr(lang, "เลือกฮีโร่ 3 ตัว", "Pick 3 Heroes"),
                color = Color(0xFFFCD34D),
                fontSize = fsp(11f),
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Row 3: 3-Column Scrollable Hero Grid (maxHeight = 160u — exact demo height!)
            val gridScroll = rememberScrollState()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dp(160f))
                    .verticalScroll(gridScroll),
                verticalArrangement = Arrangement.spacedBy(dp(6f))
            ) {
                HeroDatabase.ALL.chunked(3).forEach { rowHeroes ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(dp(6f))
                    ) {
                        rowHeroes.forEach { hero ->
                            val unlocked = HeroDatabase.isUnlocked(hero, state.meta)
                            val slotIdx = state.selectedPartyIds.indexOf(hero.id)
                            val picked = slotIdx >= 0
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(dp(14f)))
                                    .background(if (picked) OledColors.Card else Color.Black)
                                    .border(
                                        width = dp(1.8f),
                                        color = when {
                                            picked -> OledColors.Amber
                                            !unlocked -> Color(0xFF27272A)
                                            else -> Color(0xFF27272A)
                                        },
                                        shape = RoundedCornerShape(dp(14f))
                                    )
                                    .clickable { vm.toggleHeroSelection(hero.id) }
                                    .padding(vertical = dp(5f), horizontal = dp(4f))
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(dp(2f))
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        HeroAvatar(hero.id, size = dp(32f), locked = !unlocked)
                                        if (!unlocked) HudIcon(HudIconType.LOCK, size = dp(14f))
                                    }
                                    Text(
                                        text = hero.name(lang),
                                        color = if (picked) Color(0xFFFDE68A) else if (unlocked) Color.White else Color(0xFFA1A1AA),
                                        fontSize = fsp(11.5f),
                                        fontWeight = FontWeight.Black,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(dp(2.5f))
                                    ) {
                                        if (unlocked) {
                                            HudIcon(hero.elem.toHudIcon(), size = dp(10f))
                                            Text("${hero.spd}", color = Color(0xFF67E8F9), fontSize = fsp(10.5f), fontWeight = FontWeight.Bold)
                                        } else {
                                            HudIcon(HudIconType.SHARD, size = dp(10f))
                                            Text("${hero.shardCost}", color = Color(0xFFC4B5FD), fontSize = fsp(10.5f), fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                if (picked) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .clip(RoundedCornerShape(dp(5f)))
                                            .background(OledColors.Amber)
                                            .padding(horizontal = dp(4.5f), vertical = dp(1f))
                                    ) {
                                        Text("${slotIdx + 1}", color = Color.Black, fontSize = fsp(9.5f), fontWeight = FontWeight.Black)
                                    }
                                }
                            }
                        }
                        repeat(3 - rowHeroes.size) { Spacer(modifier = Modifier.weight(1f)) }
                    }
                }
            }

            // Row 4: Difficulty Selector (− | Dot + Normal • Epic | + | Resume)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dp(6f))
            ) {
                Box(
                    modifier = Modifier
                        .size(dp(28f))
                        .clip(CircleShape)
                        .background(OledColors.PillBg)
                        .border(dp(1.4f), OledColors.PillBorder, CircleShape)
                        .clickable { vm.changeAscension(-1) },
                    contentAlignment = Alignment.Center
                ) { Text("−", color = Color.White, fontSize = fsp(15f), fontWeight = FontWeight.Black) }

                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Black)
                        .border(dp(1.3f), diffColor.copy(alpha = 0.85f), CircleShape)
                        .padding(horizontal = dp(11f), vertical = dp(4f)),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(dp(5f))
                ) {
                    Box(modifier = Modifier.size(dp(8f)).clip(CircleShape).background(diffColor))
                    Text("${diff.name(lang)} • $capShort", color = diffColor, fontSize = fsp(12.5f), fontWeight = FontWeight.Black)
                }

                Box(
                    modifier = Modifier
                        .size(dp(28f))
                        .clip(CircleShape)
                        .background(OledColors.PillBg)
                        .border(dp(1.4f), OledColors.PillBorder, CircleShape)
                        .clickable { vm.changeAscension(1) },
                    contentAlignment = Alignment.Center
                ) { Text("+", color = Color.White, fontSize = fsp(15f), fontWeight = FontWeight.Black) }

                if (state.hasSavedRun) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.Black)
                            .border(dp(1.4f), OledColors.Emerald, CircleShape)
                            .clickable { vm.resumeSavedRun() }
                            .padding(horizontal = dp(9f), vertical = dp(4f)),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(dp(3f))
                    ) {
                        HudIcon(HudIconType.PLAY, size = dp(9f), tint = Color(0xFF6EE7B7))
                        Text("F${state.savedRunFloor}", color = Color(0xFF6EE7B7), fontSize = fsp(11.5f), fontWeight = FontWeight.Black)
                    }
                }
            }

            // Row 5: Primary Dual-Tower Row (Solid Amber SPIRE | Cyan Outline FARM)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(dp(8f))) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .alpha(if (ready) 1f else 0.45f)
                        .clip(CircleShape)
                        .background(OledColors.Amber)
                        .clickable(enabled = ready) { vm.launchRun() }
                        .padding(vertical = dp(8f)),
                    horizontalArrangement = Arrangement.spacedBy(dp(5f), Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HudIcon(HudIconType.ATK, size = dp(14f))
                    Text(
                        text = if (ready) tr(lang, "หอปกติ", "SPIRE") else "${state.selectedPartyIds.size}/3",
                        color = Color.Black,
                        fontSize = fsp(14.5f),
                        fontWeight = FontWeight.Black
                    )
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .alpha(if (ready) 1f else 0.45f)
                        .clip(CircleShape)
                        .background(Color.Black)
                        .border(dp(2f), OledColors.Cyan, CircleShape)
                        .clickable(enabled = ready) { vm.openFarmTower() }
                        .padding(vertical = dp(8f)),
                    horizontalArrangement = Arrangement.spacedBy(dp(5f), Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HudIcon(HudIconType.FLOOR, size = dp(14f), tint = OledColors.Cyan)
                    Text(
                        text = tr(lang, "หอฟาร์ม", "FARM"),
                        color = Color(0xFFA5F3FC),
                        fontSize = fsp(14.5f),
                        fontWeight = FontWeight.Black
                    )
                }
            }

            // Row 6: Bottom 3-Pill Utility Row (BagIcon 0 | PotionIcon 2/3 | ShardIcon UP)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(dp(6f))) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .background(OledColors.PillBg)
                        .border(dp(1.4f), OledColors.Amber.copy(alpha = 0.65f), CircleShape)
                        .clickable { vm.openPermanentArmory() }
                        .padding(vertical = dp(6f)),
                    horizontalArrangement = Arrangement.spacedBy(dp(4f), Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HudIcon(HudIconType.BAG, size = dp(12f))
                    Text("${state.meta.gearVault.size}", color = Color.White, fontSize = fsp(12f), fontWeight = FontWeight.Black)
                }

                Row(
                    modifier = Modifier
                        .weight(1.1f)
                        .clip(CircleShape)
                        .background(OledColors.PillBg)
                        .border(dp(1.4f), OledColors.Purple.copy(alpha = 0.85f), CircleShape)
                        .clickable { vm.openItemStash("pack") }
                        .padding(vertical = dp(6f)),
                    horizontalArrangement = Arrangement.spacedBy(dp(4f), Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HudIcon(HudIconType.POTION, size = dp(12f))
                    Text("$packed/$cap", color = Color.White, fontSize = fsp(12f), fontWeight = FontWeight.Black)
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .background(OledColors.PillBg)
                        .border(dp(1.4f), OledColors.Violet.copy(alpha = 0.7f), CircleShape)
                        .clickable { vm.openTalents() }
                        .padding(vertical = dp(6f)),
                    horizontalArrangement = Arrangement.spacedBy(dp(4f), Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HudIcon(HudIconType.SHARD, size = dp(12f))
                    Text("UP", color = Color(0xFFDDD6FE), fontSize = fsp(12f), fontWeight = FontWeight.Black)
                }
            }
        }
    }
}

// ==============================================
// SCREEN 1B: GEAR FARM TOWER (T1–T5)
// ==============================================
@Composable
fun FarmTowerScreen(state: GameUiState, vm: GameViewModel) {
    val lang = state.lang
    CircularModalFrame(
        title = "⚔️ ${tr(lang, "หอฟาร์มอุปกรณ์ถาวร", "GEAR FARM TOWER")}",
        titleColor = Color(0xFF38BDF8),
        subtitle = "${tr(lang, "ชนะต่อเนื่อง", "Streak")}: ${state.farmStreak} • 💎${state.meta.shards}"
    ) {
        GearDatabase.FARM_TIERS.forEach { spec ->
            ActionRowButton(
                title = spec.name(lang),
                subtitle = spec.sub(lang),
                trailing = "▶",
                bgColor = Color(0xFF0C1A2A),
                borderColor = when (spec.tier) {
                    1 -> Color(0xFF34D399)
                    2 -> Color(0xFF38BDF8)
                    3 -> Color(0xFFC084FC)
                    4 -> Color(0xFFFBBF24)
                    else -> Color(0xFFFB7185)
                },
                onClick = { vm.launchFarmRun(spec.tier) }
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            PillButton("🧪 ${tr(lang, "คลัง", "STASH")}", bgColor = Color(0xFF3B0764), modifier = Modifier.weight(1f)) { vm.openItemStash("pack") }
            PillButton("◀ ${tr(lang, "กลับ", "BACK")}", modifier = Modifier.weight(1f)) { vm.openHome() }
        }
    }
}

// ==============================================
// SCREEN 1C: 10 PERMANENT DIAMOND TALENTS
// ==============================================
@Composable
fun TalentsScreen(state: GameUiState, vm: GameViewModel) {
    val lang = state.lang
    CircularModalFrame(
        title = "✨ ${tr(lang, "อัปเกรดถาวร", "SOUL FORGE")}",
        titleColor = Color(0xFFC4B5FD),
        subtitle = "💎 ${state.meta.shards} Shards"
    ) {
        EnemyDatabase.TALENTS.forEach { t ->
            val lv = vm.engine.getTalentLevel(t.id)
            val isMax = lv >= t.maxLevel
            val cost = t.costForLevel(lv)
            val can = !isMax && state.meta.shards >= cost
            ActionRowButton(
                title = "${t.icon} ${t.name(lang)} Lv.$lv/${t.maxLevel}",
                subtitle = t.desc(lv, lang),
                trailing = if (isMax) "MAX" else "💎$cost",
                bgColor = if (isMax) Color(0xFF064E3B) else if (t.endgame) Color(0xFF3B0764) else Color(0xFF1E1038),
                borderColor = if (can) Color(0xFFA78BFA) else Color(0xFF3F3F46),
                enabled = can,
                onClick = { vm.buyTalent(t.id) }
            )
        }
        PillButton("◀ ${tr(lang, "กลับ", "BACK")}") { vm.openHome() }
    }
}

// ==============================================
// SCREEN 2: BRANCHING PATH + VOLUNTARY EXTRACT TO STASH
// ==============================================
@Composable
fun PathChoiceScreen(state: GameUiState, vm: GameViewModel) {
    val lang = state.lang
    val act = vm.engine.getAct()
    val hpSummary = state.party.joinToString(" ") { h -> if (h.isAlive) "❤️${h.hp}" else "💀0" }
    val itemCount = state.potions.count { it != null }
    CircularModalFrame(
        title = if (state.endless) "🗺️ Endless F${state.floor}" else "🗺️ Act $act • F${state.floor}/15",
        titleColor = Color(0xFFFB923C),
        subtitle = "$hpSummary • 🪙${state.gold}"
    ) {
        state.pathOptions.forEach { opt ->
            ActionRowButton(
                title = "${opt.icon} ${opt.title}",
                subtitle = opt.subtitle,
                bgColor = Color(0xFF1E1B4B),
                borderColor = Color(0xFFFB923C),
                onClick = { vm.choosePath(opt) }
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            PillButton("⚒️ ${tr(lang, "ของ", "GEAR")}", bgColor = Color(0xFF18181B), modifier = Modifier.weight(1f)) { vm.openOverlay(Overlay.PARTY_GEAR_DECK) }
            PillButton("🏃 ${tr(lang, "ถอนตัว", "EXTRACT")} ($itemCount)", bgColor = Color(0xFF065F46), textColor = Color(0xFFA7F3D0), modifier = Modifier.weight(1.3f)) { vm.extractEarlyAndReturnHome() }
        }
    }
}

// ==============================================
// SCREEN 3..8: REWARD, BOSS RELIC, CAMPFIRE, SHOP (3 ITEMS!), EVENT, PICKER, END
// ==============================================
@Composable
fun RewardScreen(state: GameUiState, engine: GameEngine, vm: GameViewModel) {
    val lang = state.lang
    CircularModalFrame(title = "🏆 ${tr(lang, "เลือกรางวัล", "REWARD")}", titleColor = Color(0xFFFDE047), subtitle = state.rewardBanner) {
        state.rewardCards.forEachIndexed { idx, card ->
            val tmpl = CardDatabase.BY_ID[card.id]
            ActionRowButton(
                title = "${card.elem.icon} ${card.displayName(lang)} (⚡${card.cost})",
                subtitle = tmpl?.subText(lang) ?: "",
                trailing = if (card.neutral) "🌐" else "+",
                bgColor = Color(0xFF1C1917),
                borderColor = if (card.rarity == CardRarity.RARE) Color(0xFFFACC15) else Color(0xFFFB923C),
                onClick = { vm.pickRewardCard(idx) }
            )
        }
        PillButton(tr(lang, "ข้าม ▶", "SKIP ▶")) { vm.skipReward() }
    }
}

@Composable
fun BossRelicScreen(state: GameUiState, vm: GameViewModel) {
    val lang = state.lang
    CircularModalFrame(title = "👑 Act ${state.bossRelicAct} Relic!", titleColor = Color(0xFFFDE047)) {
        state.bossRelicChoices.forEach { relic ->
            ActionRowButton(
                title = "${relic.icon} ${relic.displayName(lang)}",
                subtitle = relic.displayDesc(lang),
                bgColor = Color(0xFF271805),
                borderColor = Color(0xFFFACC15),
                onClick = { vm.pickBossRelic(relic) }
            )
        }
    }
}

@Composable
fun CampfireScreen(state: GameUiState, vm: GameViewModel) {
    val lang = state.lang
    CircularModalFrame(title = "🔥 ${tr(lang, "กองไฟพักผ่อน", "CAMPFIRE")}", titleColor = Color(0xFFFB923C)) {
        ActionRowButton(
            title = "❤️ ${tr(lang, "พักฟื้น 40% HP", "Rest (+40% HP)")}",
            subtitle = tr(lang, "ฟื้นเลือดฮีโร่ทั้งทีม", "Heal all party heroes"),
            bgColor = Color(0xFF064E3B),
            borderColor = Color(0xFF34D399),
            onClick = { vm.campfireRest() }
        )
        ActionRowButton(
            title = "⚒️ ${tr(lang, "อัปเกรดการ์ด+", "Upgrade Card+")}",
            subtitle = tr(lang, "เพิ่มพลังการ์ด 1 ใบถาวร", "Permanently upgrade 1 card"),
            bgColor = Color(0xFF431407),
            borderColor = Color(0xFFFBBF24),
            onClick = { vm.openCardPicker("upgrade", returnToShop = false) }
        )
    }
}

@Composable
fun ShopScreen(state: GameUiState, vm: GameViewModel) {
    val lang = state.lang
    val shop = state.shopState ?: return
    val used = state.potions.count { it != null }
    val cap = vm.engine.getMaxBagSlots()

    CircularModalFrame(title = "🛒 ${tr(lang, "ร้านค้า & อัปการ์ด", "SHOP & FORGE")}", titleColor = Color(0xFFFCD34D), subtitle = "🪙 ${state.gold} • 🎒$used/$cap") {
        PillButton("🎒 ${tr(lang, "กระเป๋า/คราฟ", "BAG / CRAFT")} ($used/$cap)", bgColor = Color(0xFF3B0764), textColor = Color(0xFFE9D5FF), modifier = Modifier.fillMaxWidth()) {
            vm.openPotionModal("craft")
        }

        // 3 Consumable Items in Stock!
        shop.potionOffers.forEachIndexed { idx, pot ->
            if (pot != null) {
                ActionRowButton(
                    title = "${pot.icon} ${pot.displayName(lang)}",
                    subtitle = pot.displayDesc(lang),
                    trailing = "🪙${pot.price}",
                    bgColor = Color(0xFF1A0F2E),
                    borderColor = Color(0xFFC084FC),
                    enabled = state.gold >= pot.price,
                    onClick = { vm.buyShopPotion(idx) }
                )
            }
        }

        // Gear Offer
        shop.gearOffer?.let { g ->
            ActionRowButton(
                title = "${g.displayName(lang)} (${g.slot.label(lang)})",
                subtitle = g.summary(lang),
                trailing = "🪙${g.buyPrice}",
                bgColor = Color(0xFF1E293B),
                borderColor = Color(g.tier.colorHex),
                enabled = state.gold >= g.buyPrice,
                leading = { GearIcon(g.slot, Color(g.tier.colorHex), size = 18.dp) },
                onClick = { vm.buyShopGear() }
            )
        }

        // Neutral Cards
        shop.neutralCards.forEachIndexed { idx, card ->
            if (card != null) {
                val price = CardDatabase.BY_ID[card.id]?.shopPrice ?: 24
                ActionRowButton(
                    title = "🌐 ${card.displayName(lang)} (⚡${card.cost})",
                    subtitle = CardDatabase.BY_ID[card.id]?.subText(lang) ?: "",
                    trailing = "🪙$price",
                    bgColor = Color(0xFF082F49),
                    borderColor = Color(0xFF22D3EE),
                    enabled = state.gold >= price,
                    onClick = { vm.buyShopNeutralCard(idx) }
                )
            }
        }

        // Upgrade Card+ & Remove Card
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            PillButton("⚒️+${shop.upgradePrice}🪙", bgColor = Color(0xFF431407), textColor = Color(0xFFFDE047), modifier = Modifier.weight(1f), enabled = state.gold >= shop.upgradePrice) {
                vm.openCardPicker("upgrade", returnToShop = true)
            }
            PillButton("🗑️${shop.removePrice}🪙", bgColor = Color(0xFF3F0B19), textColor = Color(0xFFFDA4AF), modifier = Modifier.weight(1f), enabled = !shop.removedUsed && state.gold >= shop.removePrice) {
                vm.openCardPicker("remove", returnToShop = true)
            }
        }
        PillButton(tr(lang, "ออกร้าน ▶", "LEAVE ▶"), bgColor = Color(0xFFF97316), textColor = Color.Black, modifier = Modifier.fillMaxWidth()) { vm.leaveShop() }
    }
}

@Composable
fun EventScreen(state: GameUiState, vm: GameViewModel) {
    val lang = state.lang
    CircularModalFrame(title = "❓ ${tr(lang, "แท่นบูชาปริศนา", "MYSTERY SHRINE")}", titleColor = Color(0xFF67E8F9)) {
        ActionRowButton(
            title = "🧪 ${tr(lang, "เปิดหีบสมบัติ", "Open Chest")}",
            subtitle = tr(lang, "รับไอเทมสุ่ม + ทอง +14🪙", "Random Item + 14🪙"),
            bgColor = Color(0xFF2E1065), borderColor = Color(0xFFC084FC),
            onClick = { vm.chooseEventOption(0) }
        )
        ActionRowButton(
            title = "❤️ ${tr(lang, "ดื่มน้ำพุศักดิ์สิทธิ์", "Drink Spring")}",
            subtitle = tr(lang, "ฮีลทุกคน +18 HP", "Heal all heroes +18 HP"),
            bgColor = Color(0xFF064E3B), borderColor = Color(0xFF34D399),
            onClick = { vm.chooseEventOption(1) }
        )
    }
}

@Composable
fun CardPickerScreen(state: GameUiState, vm: GameViewModel) {
    val lang = state.lang
    val isUpg = state.cardPickerMode == "upgrade"
    CircularModalFrame(
        title = if (isUpg) "⚒️ ${tr(lang, "เลือกการ์ดอัป+", "UPGRADE CARD+")}" else "🗑️ ${tr(lang, "เลือกการ์ดลบ", "REMOVE CARD")}",
        titleColor = if (isUpg) Color(0xFFFDE047) else Color(0xFFFDA4AF)
    ) {
        state.party.forEachIndexed { hIdx, h ->
            Text(h.displayName(lang), color = Color(0xFF67E8F9), fontSize = 8.5.sp, fontWeight = FontWeight.Black)
            h.deck.forEach { card ->
                val enabled = if (isUpg) !card.upgraded else h.deck.size > 3
                ActionRowButton(
                    title = "${card.displayName(lang)} (⚡${card.cost})",
                    subtitle = CardDatabase.BY_ID[card.id]?.subText(lang) ?: "",
                    trailing = if (isUpg && card.upgraded) "MAX" else if (isUpg) "+UP" else "DEL",
                    enabled = enabled,
                    onClick = { vm.pickCardInPicker(hIdx, card.uid) }
                )
            }
        }
        PillButton(tr(lang, "ยกเลิก", "CANCEL")) { vm.cancelCardPicker() }
    }
}

@Composable
fun EndRunScreen(state: GameUiState, vm: GameViewModel) {
    val lang = state.lang
    CircularModalFrame(
        title = if (state.endWon) "🏆 ${tr(lang, "พิชิตหอคอย!", "SPIRE CLEARED!")}" else "💀 ${tr(lang, "พ่ายแพ้", "DEFEATED")}",
        titleColor = if (state.endWon) Color(0xFFFDE047) else Color(0xFFF87171),
        subtitle = "💎 +${state.endShardsEarned} Shards • 🧪 ${tr(lang, "นำไอเทมออก", "Extracted")}: ${state.extractedItemsCount}"
    ) {
        if (state.endWon && !state.endless) {
            PillButton("♾️ ${tr(lang, "ลุย Endless ต่อ!", "ENTER ENDLESS!")}", bgColor = Color(0xFF4C1D95), textColor = Color(0xFFE9D5FF), modifier = Modifier.fillMaxWidth()) {
                vm.enterEndlessMode()
            }
        }
        PillButton("🏠 ${tr(lang, "กลับหน้าหลัก", "HOME")}", bgColor = Color(0xFFF97316), textColor = Color.Black, modifier = Modifier.fillMaxWidth()) {
            vm.openHome()
        }
    }
}

// ==============================================
// ACTIVE OVERLAY ROUTER
// ==============================================
@Composable
fun ActiveOverlayLayer(state: GameUiState, engine: GameEngine, vm: GameViewModel) {
    val lang = state.lang
    when (state.overlay) {
        Overlay.POTIONS -> InRunItemBagOverlay(state, engine, vm)
        Overlay.ITEM_STASH -> PreRunItemStashOverlay(state, engine, vm)
        Overlay.CARD_DETAIL -> CardDetailReaderOverlay(state, engine, vm)
        Overlay.UNIT_DETAIL -> UnitDetailReaderOverlay(state, engine, vm)
        Overlay.STATUS_GUIDE -> StatusGuideOverlay(state, engine, vm)
        Overlay.MINI_LOG -> MiniLogOverlay(state, vm)

        Overlay.EGO -> {
            val tierTag = when (state.egoTier) {
                1 -> "×1"
                2 -> "×2 (×1.6)"
                else -> "×3 MAX (×2.3)"
            }
            CircularModalFrame(title = "🌟 EGO ($tierTag)", titleColor = Color(0xFFFDE047), subtitle = "EP: ${state.ep}/${state.maxEp}") {
                state.party.forEachIndexed { idx, h ->
                    val cost = engine.currentEgoCost(h)
                    val can = !state.egoUsedThisTurn && h.isAlive && state.ep >= cost
                    ActionRowButton(
                        title = "${h.displayName(lang)}: ${h.displayEgoName(lang)}",
                        subtitle = h.displayEgoDesc(lang),
                        trailing = "🌟$cost",
                        bgColor = Color(0xFF271805),
                        borderColor = if (can) Color(0xFFFACC15) else Color(0xFF3F3F46),
                        enabled = can,
                        leading = { HeroAvatar(h.id, size = 20.dp) },
                        onClick = { vm.castEgoSkill(idx) }
                    )
                }
                PillButton("✕ ${tr(lang, "ปิด", "CLOSE")}") { vm.closeOverlay() }
            }
        }

        Overlay.EPIPHANY -> {
            CircularModalFrame(title = "💡 ${tr(lang, "ตื่นรู้การ์ด!", "EPIPHANY!")}", titleColor = Color(0xFFFDE047), subtitle = state.pendingEpiphanyCard?.displayName(lang)) {
                state.epiphanyOptions.forEach { opt ->
                    ActionRowButton(title = opt.title, subtitle = opt.subtitle, bgColor = Color(0xFF271805), borderColor = Color(0xFFFACC15)) {
                        vm.chooseEpiphany(opt.id)
                    }
                }
            }
        }

        Overlay.LOOT_GEAR -> {
            val g = state.pendingLootGear ?: return
            CircularModalFrame(
                title = "⚔️ ${g.displayName(lang)}",
                titleColor = Color(g.tier.colorHex),
                subtitle = "${g.tier.label} • ${g.summary(lang)}"
            ) {
                state.party.forEachIndexed { idx, h ->
                    val diff = GearDatabase.statDiffSummary(g, h.gearFor(g.slot), lang)
                    ActionRowButton(
                        title = "${tr(lang, "ใส่ให้", "Equip")} ${h.displayName(lang)}",
                        subtitle = diff,
                        bgColor = Color(0xFF0F172A),
                        borderColor = Color(g.tier.colorHex),
                        leading = { HeroAvatar(h.id, size = 18.dp) },
                        onClick = { vm.equipPendingLootToHero(idx) }
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    PillButton("📦 ${tr(lang, "เก็บ", "VAULT")}", modifier = Modifier.weight(1f)) { vm.stashPendingLoot() }
                    val sellTxt = if (state.isFarmRun) "+${g.salvageShards()}💎" else "+${g.sellPrice}🪙"
                    PillButton("💰 $sellTxt", bgColor = Color(0xFF78350F), textColor = Color(0xFFFDE047), modifier = Modifier.weight(1f)) { vm.sellPendingLoot() }
                }
            }
        }

        Overlay.ASSIGN_NEUTRAL -> {
            val c = state.pendingNeutralCard ?: return
            CircularModalFrame(title = "🌐 ${tr(lang, "มอบการ์ดให้ใคร?", "ASSIGN CARD")}", titleColor = Color(0xFF67E8F9), subtitle = c.displayName(lang)) {
                state.party.forEachIndexed { idx, h ->
                    ActionRowButton(
                        title = h.displayName(lang),
                        subtitle = "${tr(lang, "เด็ค", "Deck")}: ${h.deck.size}",
                        leading = { HeroAvatar(h.id, size = 18.dp) },
                        onClick = { vm.assignPendingNeutralCardToHero(idx) }
                    )
                }
                PillButton("✕ ${tr(lang, "ยกเลิก", "CANCEL")}") { vm.closeOverlay() }
            }
        }

        Overlay.PARTY_GEAR_DECK -> PartyGearDeckOverlay(state, engine, vm)

        Overlay.HERO_UNLOCK -> {
            val hero = HeroDatabase.BY_ID[state.inspectLockedHeroId] ?: return
            val cond = HeroDatabase.unlockConditionText(hero, state.meta, lang)
            val canBuy = state.meta.shards >= hero.shardCost
            CircularModalFrame(title = "🔒 ${hero.name(lang)}", titleColor = Color(0xFFC4B5FD), subtitle = hero.passiveDesc(lang)) {
                Text("${tr(lang, "เงื่อนไขฟรี", "Free Unlock")}: $cond", color = Color(0xFFFDE047), fontSize = 9.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                PillButton(
                    text = "💎 ${tr(lang, "ปลดล็อกเลย", "UNLOCK NOW")} (${hero.shardCost}💎)",
                    bgColor = Color(0xFF7C3AED),
                    textColor = Color.White,
                    enabled = canBuy,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { vm.buyLockedHero(hero.id) }
                )
                PillButton("✕ ${tr(lang, "ปิด", "CLOSE")}") { vm.closeOverlay() }
            }
        }

        Overlay.NONE -> {}
    }
}
