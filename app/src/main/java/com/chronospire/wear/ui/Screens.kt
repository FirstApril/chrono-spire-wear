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
    titleColor: Color = Color(0xFFFBBF24),
    subtitle: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val scroll = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .verticalScroll(scroll)
            .padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(title, color = titleColor, fontSize = 11.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
        if (!subtitle.isNullOrBlank()) {
            Text(subtitle, color = Color(0xFFD4D4D8), fontSize = 8.5.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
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
    bgColor: Color = Color(0xFF141418),
    borderColor: Color = Color.White.copy(alpha = 0.22f),
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.45f)
            .clip(RoundedCornerShape(11.dp))
            .background(bgColor)
            .border(1.2.dp, borderColor, RoundedCornerShape(11.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 5.5.dp),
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
    bgColor: Color = Color(0xFF27272A),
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
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = textColor, fontSize = 9.sp, fontWeight = FontWeight.Black, maxLines = 1)
    }
}

// ==============================================
// SCREEN 0: ULTRA-MINIMAL OLED TITLE SCREEN (EXACT v26 DEMO DESIGN)
// ==============================================
@Composable
fun TitleScreen(state: GameUiState, vm: GameViewModel) {
    val lang = state.lang
    val badgeText = when {
        state.meta.wins > 0 -> "🏆 ${state.meta.wins}  •  F${state.meta.bestFloor}"
        state.meta.bestFloor > 0 -> "BEST F${state.meta.bestFloor}"
        else -> "WEAR OS ROGUELITE"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(horizontal = 30.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)
    ) {
        ChronoBladeEmblem(size = 54.dp)

        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "CHRONO SPIRE",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.6.sp,
                maxLines = 1
            )
            Text(
                text = badgeText,
                color = Color(0xFFA1A1AA),
                fontSize = 7.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                maxLines = 1
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(Color(0xFFFBBF24))
                    .clickable { vm.openHome() }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "▶ ${tr(lang, "เริ่มเล่น", "PLAY")}",
                    color = Color.Black,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.8.sp
                )
            }
            if (state.hasSavedRun) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .background(Color.Black)
                        .border(1.4.dp, Color(0xFF34D399), CircleShape)
                        .clickable { vm.resumeSavedRun() }
                        .padding(vertical = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "▶ F${state.savedRunFloor}",
                        color = Color(0xFF6EE7B7),
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }

        // Sleek Segmented EN | ไทย Pill Switcher
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(Color.Black)
                .border(1.dp, Color(0xFF3F3F46), CircleShape)
                .padding(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (lang == AppLang.EN) Color.White else Color.Transparent)
                    .clickable { if (lang != AppLang.EN) vm.toggleLanguage() }
                    .padding(horizontal = 10.dp, vertical = 2.5.dp)
            ) {
                Text("EN", color = if (lang == AppLang.EN) Color.Black else Color(0xFFA1A1AA), fontSize = 8.5.sp, fontWeight = FontWeight.Black)
            }
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (lang == AppLang.TH) Color.White else Color.Transparent)
                    .clickable { if (lang != AppLang.TH) vm.toggleLanguage() }
                    .padding(horizontal = 10.dp, vertical = 2.5.dp)
            ) {
                Text("ไทย", color = if (lang == AppLang.TH) Color.Black else Color(0xFFA1A1AA), fontSize = 8.5.sp, fontWeight = FontWeight.Black)
            }
        }
    }
}

// ==============================================
// SCREEN 1: ULTRA-MINIMAL 1-SCREEN CIRCULAR SQUAD HUB (EXACT v26 DEMO LAYOUT!)
// ==============================================
@Composable
fun HomePartyScreen(state: GameUiState, vm: GameViewModel) {
    val lang = state.lang
    val diff = EnemyDatabase.difficulty(state.selectedAscension)
    val packed = state.stashSelectedIndices.size
    val cap = vm.engine.getMaxBagSlots()
    val ready = state.selectedPartyIds.size == 3
    val pickedNames = state.selectedPartyIds.mapNotNull { HeroDatabase.BY_ID[it]?.name(lang) }.joinToString(" • ")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // Row 1: Compact Top Header (‹ Back | 3/3 | 💎Shards)
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(Color.Black)
                    .border(1.dp, Color(0xFF52525B), CircleShape)
                    .clickable { vm.openTitle() },
                contentAlignment = Alignment.Center
            ) {
                Text("‹", color = Color(0xFFD4D4D8), fontSize = 11.sp, fontWeight = FontWeight.Black)
            }
            Text("${state.selectedPartyIds.size}/3", color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Black)
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.Black)
                    .border(1.dp, Color(0xFFA78BFA).copy(alpha = 0.8f), CircleShape)
                    .padding(horizontal = 6.dp, vertical = 1.5.dp)
            ) {
                Text("💎${state.meta.shards}", color = Color(0xFFDDD6FE), fontSize = 8.5.sp, fontWeight = FontWeight.Black)
            }
        }

        // Row 2: Selected Party Preview (1 crisp amber line)
        Text(
            text = if (pickedNames.isNotEmpty()) pickedNames else tr(lang, "เลือกฮีโร่ 3 ตัว", "Pick 3 Heroes"),
            color = Color(0xFFFCD34D),
            fontSize = 7.8.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        // Row 3: Bounded 3-Column Scrollable Hero Grid (Keeps ALL action buttons visible on 1 screen!)
        val gridScroll = rememberScrollState()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(gridScroll),
            verticalArrangement = Arrangement.spacedBy(3.5.dp)
        ) {
            HeroDatabase.ALL.chunked(3).forEach { rowHeroes ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(3.5.dp)
                ) {
                    rowHeroes.forEach { hero ->
                        val unlocked = HeroDatabase.isUnlocked(hero, state.meta)
                        val picked = hero.id in state.selectedPartyIds
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (picked) Color(0xFF1F1404) else Color.Black)
                                .border(
                                    width = if (picked) 1.4.dp else 0.8.dp,
                                    color = when {
                                        picked -> Color(0xFFFBBF24)
                                        !unlocked -> Color(0xFF581C87)
                                        else -> Color(0xFF3F3F46)
                                    },
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { vm.toggleHeroSelection(hero.id) }
                                .padding(vertical = 3.5.dp, horizontal = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(contentAlignment = Alignment.BottomEnd) {
                                HeroAvatar(hero.id, size = 21.dp, locked = !unlocked)
                                if (!unlocked) {
                                    Text("🔒", fontSize = 7.sp)
                                }
                            }
                            Text(
                                text = hero.name(lang),
                                color = if (picked) Color(0xFFFEF08A) else if (unlocked) Color.White else Color(0xFFA1A1AA),
                                fontSize = 7.sp,
                                fontWeight = FontWeight.Black,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    repeat(3 - rowHeroes.size) { Spacer(modifier = Modifier.weight(1f)) }
                }
            }
        }

        // Row 4: Compact Difficulty Selector + Resume pill
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(19.dp)
                    .clip(CircleShape)
                    .background(Color.Black)
                    .border(1.dp, Color(0xFF52525B), CircleShape)
                    .clickable { vm.changeAscension(-1) },
                contentAlignment = Alignment.Center
            ) { Text("−", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black) }

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.Black)
                    .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.85f), CircleShape)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text("${diff.icon} ${diff.name(lang)}", color = Color(0xFFBAE6FD), fontSize = 8.sp, fontWeight = FontWeight.Black)
            }

            Box(
                modifier = Modifier
                    .size(19.dp)
                    .clip(CircleShape)
                    .background(Color.Black)
                    .border(1.dp, Color(0xFF52525B), CircleShape)
                    .clickable { vm.changeAscension(1) },
                contentAlignment = Alignment.Center
            ) { Text("+", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black) }

            if (state.hasSavedRun) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Black)
                        .border(1.dp, Color(0xFF34D399), CircleShape)
                        .clickable { vm.resumeSavedRun() }
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) { Text("▶F${state.savedRunFloor}", color = Color(0xFF6EE7B7), fontSize = 7.8.sp, fontWeight = FontWeight.Black) }
            }
        }

        // Row 5: Dual Tower Primary Row (Solid Amber SPIRE | Cyan Outline FARM)
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .alpha(if (ready) 1f else 0.45f)
                    .clip(CircleShape)
                    .background(Color(0xFFFBBF24))
                    .clickable(enabled = ready) { vm.launchRun() }
                    .padding(vertical = 5.5.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (ready) "⚔️ ${tr(lang, "หอคอย", "SPIRE")}" else "${state.selectedPartyIds.size}/3",
                    color = Color.Black,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Black
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .alpha(if (ready) 1f else 0.45f)
                    .clip(CircleShape)
                    .background(Color.Black)
                    .border(1.5.dp, Color(0xFF22D3EE), CircleShape)
                    .clickable(enabled = ready) { vm.openFarmTower() }
                    .padding(vertical = 5.5.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "🏛️ ${tr(lang, "ฟาร์ม", "FARM")}",
                    color = Color(0xFFA5F3FC),
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }

        // Row 6: Bottom 3-Pill Utility Bar (🎒 Armory | 🧪 Stash | 💎 UP)
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .background(Color.Black)
                    .border(1.dp, Color(0xFFFBBF24).copy(alpha = 0.7f), CircleShape)
                    .clickable { vm.openPermanentArmory() }
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) { Text("🎒 ${state.meta.gearVault.size}", color = Color(0xFFFDE68A), fontSize = 8.sp, fontWeight = FontWeight.Black) }

            Box(
                modifier = Modifier
                    .weight(1.1f)
                    .clip(CircleShape)
                    .background(Color.Black)
                    .border(1.dp, Color(0xFFC084FC).copy(alpha = 0.85f), CircleShape)
                    .clickable { vm.openItemStash("pack") }
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) { Text("🧪 $packed/$cap", color = Color(0xFFE9D5FF), fontSize = 8.sp, fontWeight = FontWeight.Black) }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .background(Color.Black)
                    .border(1.dp, Color(0xFFA78BFA).copy(alpha = 0.75f), CircleShape)
                    .clickable { vm.openTalents() }
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) { Text("💎 UP", color = Color(0xFFDDD6FE), fontSize = 8.sp, fontWeight = FontWeight.Black) }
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

        Overlay.PARTY_GEAR_DECK -> {
            CircularModalFrame(title = "⚒️ ${tr(lang, "อุปกรณ์ทีม", "SQUAD GEAR")}", titleColor = Color(0xFFFBBF24), subtitle = "📦 ${state.bag.size}") {
                state.party.forEach { h ->
                    Text("${h.displayName(lang)}: ${h.weapon.displayName(lang)} • ${h.armor.displayName(lang)} • ${h.boots.displayName(lang)}", color = Color(0xFFE4E4E7), fontSize = 8.sp, modifier = Modifier.fillMaxWidth())
                }
                state.bag.forEachIndexed { bIdx, g ->
                    ActionRowButton(
                        title = g.displayName(lang),
                        subtitle = g.summary(lang),
                        trailing = "${g.sellPrice}🪙",
                        borderColor = Color(g.tier.colorHex),
                        leading = { GearIcon(g.slot, Color(g.tier.colorHex), size = 18.dp) },
                        onClick = { vm.swapBagGearToHero(state.activeHeroIdx.coerceIn(0, (state.party.size - 1).coerceAtLeast(0)), bIdx) }
                    )
                }
                PillButton("✕ ${tr(lang, "ปิด", "CLOSE")}") { vm.closeOverlay() }
            }
        }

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
