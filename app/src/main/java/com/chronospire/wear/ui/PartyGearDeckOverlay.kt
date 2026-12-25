package com.chronospire.wear.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.Text
import com.chronospire.wear.data.GearDatabase
import com.chronospire.wear.engine.GameEngine
import com.chronospire.wear.engine.GameViewModel
import com.chronospire.wear.model.*

/**
 * Pixel-Exact 480u OLED Per-Hero GEAR & DECK Overlay matching chrono_spire_watch_demo.html!
 * Supports Normal-mode smooth tab animations and zero-animation Eco/Battery Saver mode.
 */
@Composable
fun PartyGearDeckOverlay(
    state: GameUiState,
    engine: GameEngine,
    vm: GameViewModel
) {
    val lang = state.lang
    val eco = state.batterySaver
    val isPermMode = state.screen == Screen.HOME || state.screen == Screen.FARM_TOWER || state.isFarmRun

    var selectedHeroIdx by remember {
        mutableIntStateOf(state.activeHeroIdx.coerceIn(0, (state.party.size - 1).coerceAtLeast(0)))
    }
    var modeTab by remember { mutableStateOf("gear") } // "gear" | "deck"
    var swapSlot by remember { mutableStateOf<GearSlot?>(null) }

    if (selectedHeroIdx >= state.party.size && state.party.isNotEmpty()) {
        selectedHeroIdx = 0
    }
    val hero = state.party.getOrNull(selectedHeroIdx)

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

        Column(
            modifier = Modifier
                .size(stageSize)
                .background(OledColors.Void)
                .padding(horizontal = dp(56f), vertical = dp(42f)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(dp(7f), Alignment.CenterVertically)
        ) {
            // =================================================================
            // ROW 1: Header ([BagIcon] GEAR & DECK  |  [Shard/Gold] value)
            // =================================================================
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dp(4f)),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(dp(5f))
                ) {
                    HudIcon(HudIconType.BAG, size = dp(15f))
                    Text(
                        text = tr(lang, "ของ & เด็ค", "GEAR & DECK"),
                        color = Color(0xFFFCD34D),
                        fontSize = fsp(14.5f),
                        fontWeight = FontWeight.Black,
                        maxLines = 1
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(dp(4f))
                ) {
                    HudIcon(if (isPermMode) HudIconType.SHARD else HudIconType.GOLD, size = dp(14f))
                    Text(
                        text = "${if (isPermMode) state.meta.shards else state.gold}",
                        color = Color.White,
                        fontSize = fsp(14f),
                        fontWeight = FontWeight.Black,
                        maxLines = 1
                    )
                }
            }

            // =================================================================
            // ROW 2: 3-Hero Selector Pills
            // =================================================================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(dp(6f))
            ) {
                state.party.forEachIndexed { idx, h ->
                    val selected = idx == selectedHeroIdx
                    val targetBg = if (selected) OledColors.Card else Color.Black
                    val targetBorder = if (selected) OledColors.Amber else Color(0xFF27272A)
                    val bg = if (eco) targetBg else animateColorAsState(targetBg, tween(160), label = "heroTabBg").value
                    val brd = if (eco) targetBorder else animateColorAsState(targetBorder, tween(160), label = "heroTabBrd").value

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(dp(12f)))
                            .background(bg)
                            .border(if (selected) dp(1.8f) else dp(1.2f), brd, RoundedCornerShape(dp(12f)))
                            .clickable {
                                selectedHeroIdx = idx
                                swapSlot = null
                            }
                            .padding(horizontal = dp(5f), vertical = dp(6f)),
                        horizontalArrangement = Arrangement.spacedBy(dp(4f), Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HeroAvatar(h.id, size = dp(18f), locked = !h.isAlive)
                        Text(
                            text = h.displayName(lang),
                            color = if (selected) Color(0xFFFDE68A) else Color(0xFFA1A1AA),
                            fontSize = fsp(11f),
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // =================================================================
            // ROW 3: 2-Tab Mode Switch ([ATK] GEAR | [DRAW] DECK)
            // =================================================================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(dp(6f))
            ) {
                val gearSel = modeTab == "gear"
                val deckSel = modeTab == "deck"
                val gearBg = if (eco) (if (gearSel) OledColors.Amber else OledColors.PillBg)
                else animateColorAsState(if (gearSel) OledColors.Amber else OledColors.PillBg, tween(160), label = "gearTabBg").value
                val deckBg = if (eco) (if (deckSel) OledColors.Cyan else OledColors.PillBg)
                else animateColorAsState(if (deckSel) OledColors.Cyan else OledColors.PillBg, tween(160), label = "deckTabBg").value

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(dp(12f)))
                        .background(gearBg)
                        .border(dp(1.2f), if (gearSel) OledColors.Amber else OledColors.PillBorder, RoundedCornerShape(dp(12f)))
                        .clickable { modeTab = "gear"; swapSlot = null }
                        .padding(vertical = dp(6.5f)),
                    horizontalArrangement = Arrangement.spacedBy(dp(4f), Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HudIcon(HudIconType.ATK, size = dp(12f))
                    Text(
                        text = tr(lang, "ของ", "GEAR"),
                        color = if (gearSel) Color.Black else Color(0xFFD4D4D8),
                        fontSize = fsp(12f),
                        fontWeight = FontWeight.Black
                    )
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(dp(12f)))
                        .background(deckBg)
                        .border(dp(1.2f), if (deckSel) OledColors.Cyan else OledColors.PillBorder, RoundedCornerShape(dp(12f)))
                        .clickable { modeTab = "deck"; swapSlot = null }
                        .padding(vertical = dp(6.5f)),
                    horizontalArrangement = Arrangement.spacedBy(dp(4f), Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HudIcon(HudIconType.DRAW, size = dp(12f))
                    Text(
                        text = tr(lang, "เด็ค", "DECK"),
                        color = if (deckSel) Color.Black else Color(0xFFD4D4D8),
                        fontSize = fsp(12f),
                        fontWeight = FontWeight.Black
                    )
                }
            }

            // =================================================================
            // ROW 4 & 5: Hero Stat Strip + Scrollable Gear / Swap / Deck Body
            // =================================================================
            if (hero != null) {
                val stats = engine.heroStats(hero)
                val bodyKey = Triple(selectedHeroIdx, modeTab, swapSlot)

                val bodyContent: @Composable (Triple<Int, String, GearSlot?>) -> Unit = { (hIdx, tab, slot) ->
                    val curHero = state.party.getOrNull(hIdx) ?: hero
                    val curStats = engine.heroStats(curHero)
                    val scroll = rememberScrollState()

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(dp(202f))
                            .verticalScroll(scroll),
                        verticalArrangement = Arrangement.spacedBy(dp(6f))
                    ) {
                        // Hero Stat Summary Strip
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(dp(12f)))
                                .background(OledColors.Card)
                                .border(dp(1f), OledColors.Border, RoundedCornerShape(dp(12f)))
                                .padding(horizontal = dp(10f), vertical = dp(6f)),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(dp(5f))
                            ) {
                                Text("Lv.${curHero.level}", color = Color.White, fontSize = fsp(11.5f), fontWeight = FontWeight.Black)
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(dp(2f))) {
                                    HudIcon(HudIconType.HEAL, size = dp(10.5f))
                                    Text("${curHero.hp}/${curStats.maxHp}", color = Color.White, fontSize = fsp(11.5f), fontWeight = FontWeight.Black)
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(dp(6f))
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(dp(2f))) {
                                    HudIcon(HudIconType.ATK, size = dp(10f))
                                    Text("${curStats.atk}", color = Color(0xFF67E8F9), fontSize = fsp(11.5f), fontWeight = FontWeight.Black)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(dp(2f))) {
                                    HudIcon(HudIconType.SPD, size = dp(10f))
                                    Text("${curStats.spd}", color = Color(0xFF67E8F9), fontSize = fsp(11.5f), fontWeight = FontWeight.Black)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(dp(2f))) {
                                    HudIcon(HudIconType.BURN, size = dp(10f))
                                    Text("${curStats.crit}%", color = Color(0xFF67E8F9), fontSize = fsp(11.5f), fontWeight = FontWeight.Black)
                                }
                            }
                        }

                        if (tab == "deck") {
                            // DECK TAB
                            curHero.deck.forEach { card ->
                                val upCost = if (isPermMode) null else engine.cardUpgradeCost(card)
                                val canUp = upCost != null && state.gold >= upCost && (state.screen != Screen.BATTLE || state.isPlayerTurn)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(dp(12f)))
                                        .background(OledColors.Card)
                                        .border(
                                            dp(1.2f),
                                            if (card.neutral) OledColors.Cyan.copy(alpha = 0.7f) else OledColors.Border,
                                            RoundedCornerShape(dp(12f))
                                        )
                                        .clickable { vm.openCardDetail(card) }
                                        .padding(horizontal = dp(9f), vertical = dp(6f)),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(dp(2f))
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(dp(4f))
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(dp(5f)))
                                                    .background(Color(0xFF04141A))
                                                    .border(dp(1f), OledColors.Cyan, RoundedCornerShape(dp(5f)))
                                                    .padding(horizontal = dp(4f), vertical = dp(1f)),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(dp(1.5f))
                                            ) {
                                                HudIcon(HudIconType.AP, size = dp(9f))
                                                Text("${card.cost}", color = Color(0xFFA5F3FC), fontSize = fsp(10f), fontWeight = FontWeight.Black)
                                            }
                                            Text(
                                                text = card.displayName(lang),
                                                color = if (card.upgraded) Color(0xFF6EE7B7) else Color.White,
                                                fontSize = fsp(11.5f),
                                                fontWeight = FontWeight.Black,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        val cleanBig = engine.cardHeroLabel(card)
                                            .replace(Regex("[⚔️🔥☠️⚡✨🌐🛡️💪❤️🔰⏩]"), "")
                                            .trim()
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(dp(3f))
                                        ) {
                                            HudIcon(card.elem.toHudIcon(), size = dp(10.5f))
                                            Text(cleanBig, color = Color(0xFFFCD34D), fontSize = fsp(11.5f), fontWeight = FontWeight.Black, maxLines = 1)
                                        }
                                    }

                                    if (!isPermMode) {
                                        if (upCost != null) {
                                            Row(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(dp(8f)))
                                                    .background(if (canUp) OledColors.Emerald else Color.Black)
                                                    .border(
                                                        dp(1f),
                                                        if (canUp) OledColors.Emerald else Color(0xFF27272A),
                                                        RoundedCornerShape(dp(8f))
                                                    )
                                                    .clickable(enabled = canUp) { vm.upgradeCardFromDeck(hIdx, card.uid) }
                                                    .padding(horizontal = dp(7f), vertical = dp(4f)),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(dp(2.5f))
                                            ) {
                                                Text("+$upCost", color = if (canUp) Color.Black else Color(0xFF71717A), fontSize = fsp(10f), fontWeight = FontWeight.Black)
                                                HudIcon(HudIconType.GOLD, size = dp(9.5f))
                                            }
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(dp(7f)))
                                                    .background(Color.Black)
                                                    .border(dp(1f), OledColors.Amber.copy(alpha = 0.65f), RoundedCornerShape(dp(7f)))
                                                    .padding(horizontal = dp(6f), vertical = dp(3f))
                                            ) {
                                                Text("MAX", color = Color(0xFFFCD34D), fontSize = fsp(9.5f), fontWeight = FontWeight.Black)
                                            }
                                        }
                                    } else {
                                        HudIcon(HudIconType.INFO, size = dp(12f))
                                    }
                                }
                            }
                        } else if (slot != null) {
                            // SLOT SWAP SUBVIEW
                            val curGear = curHero.gearFor(slot)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = dp(3f)),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(slot.label(lang), color = Color(0xFFFCD34D), fontSize = fsp(11.5f), fontWeight = FontWeight.Black)
                                Text(
                                    text = "◀ ${tr(lang, "กลับ", "Back")}",
                                    color = Color(0xFFE4E4E7),
                                    fontSize = fsp(11f),
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.clickable { swapSlot = null }
                                )
                            }
                            val matches = state.bag.withIndex().filter { it.value.slot == slot }
                            if (matches.isEmpty()) {
                                Text(
                                    text = tr(lang, "ไม่มีอุปกรณ์สำรองในช่องนี้", "No spare gear for this slot"),
                                    color = OledColors.Muted,
                                    fontSize = fsp(10.5f),
                                    modifier = Modifier.padding(vertical = dp(8f))
                                )
                            } else {
                                matches.forEach { (bagIdx, g) ->
                                    val sv = g.salvageShards()
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(dp(12f)))
                                            .background(OledColors.Card)
                                            .border(dp(1.2f), OledColors.Purple.copy(alpha = 0.7f), RoundedCornerShape(dp(12f)))
                                            .padding(horizontal = dp(8f), vertical = dp(6f)),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(dp(5f))
                                    ) {
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(dp(2f))
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(dp(4f))
                                            ) {
                                                Text(
                                                    text = g.displayName(lang),
                                                    color = Color.White,
                                                    fontSize = fsp(11.5f),
                                                    fontWeight = FontWeight.Black,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f, fill = false)
                                                )
                                                Text(g.tier.label, color = Color(g.tier.colorHex), fontSize = fsp(9.5f), fontWeight = FontWeight.Bold, maxLines = 1)
                                            }
                                            Text(
                                                text = GearDatabase.statDiffSummary(g, curGear, lang),
                                                color = Color(0xFFCBD5E1),
                                                fontSize = fsp(10f),
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (g.affixes.isNotEmpty()) {
                                                AffixPillsRow(g.affixes, lang, { dp(it) }, { fsp(it) })
                                            }
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(dp(8f)))
                                                .background(OledColors.Amber)
                                                .clickable {
                                                    vm.swapBagGearToHero(hIdx, bagIdx)
                                                    swapSlot = null
                                                }
                                                .padding(horizontal = dp(8f), vertical = dp(4.5f))
                                        ) {
                                            Text(tr(lang, "ใส่", "EQUIP"), color = Color.Black, fontSize = fsp(10.5f), fontWeight = FontWeight.Black)
                                        }
                                        Row(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(dp(8f)))
                                                .background(Color.Black)
                                                .border(dp(1f), OledColors.Violet.copy(alpha = 0.65f), RoundedCornerShape(dp(8f)))
                                                .clickable { vm.sellBagGear(bagIdx) }
                                                .padding(horizontal = dp(6f), vertical = dp(4.5f)),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(dp(2f))
                                        ) {
                                            Text(
                                                text = "+${if (isPermMode) sv else g.sellPrice}",
                                                color = Color(0xFFDDD6FE),
                                                fontSize = fsp(9.5f),
                                                fontWeight = FontWeight.Black
                                            )
                                            HudIcon(if (isPermMode) HudIconType.SHARD else HudIconType.GOLD, size = dp(9f))
                                        }
                                    }
                                }
                            }
                        } else {
                            // GEAR TAB: 3 Equipped Slot Cards (Weapon, Armor, Boots)
                            listOf(GearSlot.WEAPON, GearSlot.ARMOR, GearSlot.BOOTS).forEach { gearSlot ->
                                val g = curHero.gearFor(gearSlot)
                                val spareCount = state.bag.count { it.slot == gearSlot }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(dp(12f)))
                                        .background(OledColors.Card)
                                        .border(dp(1.1f), OledColors.Border, RoundedCornerShape(dp(12f)))
                                        .padding(horizontal = dp(9f), vertical = dp(7f)),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(dp(7f))
                                ) {
                                    GearIcon(gearSlot, Color(g.tier.colorHex), size = dp(20f))

                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(dp(2.5f))
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(dp(4f))
                                        ) {
                                            Text(
                                                text = g.displayName(lang),
                                                color = Color.White,
                                                fontSize = fsp(11.5f),
                                                fontWeight = FontWeight.Black,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            Text(
                                                text = g.tier.label,
                                                color = Color(g.tier.colorHex),
                                                fontSize = fsp(9.5f),
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1
                                            )
                                        }
                                        // Base Stat Icons Row
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(dp(6f))
                                        ) {
                                            if (g.atk > 0) GearStatBadge(HudIconType.ATK, "+${g.atk}", dp(10f), fsp(10.5f))
                                            if (g.hp > 0) GearStatBadge(HudIconType.HEAL, "+${g.hp}", dp(10f), fsp(10.5f))
                                            if (g.blk > 0) GearStatBadge(HudIconType.SHIELD, "+${g.blk}", dp(10f), fsp(10.5f))
                                            if (g.spd > 0) GearStatBadge(HudIconType.SPD, "+${g.spd}", dp(10f), fsp(10.5f))
                                        }
                                        // Mythic/Rare Affix Badges (exact yellow pill look from demo!)
                                        if (g.affixes.isNotEmpty()) {
                                            AffixPillsRow(g.affixes, lang, { dp(it) }, { fsp(it) })
                                        }
                                    }

                                    if (spareCount > 0) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(dp(8f)))
                                                .background(Color.Black)
                                                .border(dp(1.2f), OledColors.Purple, RoundedCornerShape(dp(8f)))
                                                .clickable { swapSlot = gearSlot }
                                                .padding(horizontal = dp(8f), vertical = dp(5f))
                                        ) {
                                            Text(
                                                text = "⇄ ${tr(lang, "เปลี่ยน", "SWAP")} ($spareCount)",
                                                color = Color(0xFFE9D5FF),
                                                fontSize = fsp(10f),
                                                fontWeight = FontWeight.Black,
                                                maxLines = 1
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = "✓ ${tr(lang, "ใส่แล้ว", "ON")}",
                                            color = Color(0xFF71717A),
                                            fontSize = fsp(10f),
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }

                            // Spare Bag Salvage / Sell List
                            if (state.bag.isNotEmpty()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = dp(3f), start = dp(2f)),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(dp(4f))
                                ) {
                                    HudIcon(HudIconType.BAG, size = dp(10.5f))
                                    Text(
                                        text = if (isPermMode) tr(lang, "กระเป๋า (${state.bag.size}) • แตะย่อยเป็นเพชร", "Bag (${state.bag.size}) • Tap to Salvage")
                                        else tr(lang, "กระเป๋า (${state.bag.size}) • แตะเพื่อขาย", "Bag (${state.bag.size}) • Tap to Sell"),
                                        color = OledColors.Muted,
                                        fontSize = fsp(10f),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                state.bag.forEachIndexed { idx, item ->
                                    val sv = item.salvageShards()
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(dp(10f)))
                                            .background(Color.Black)
                                            .border(dp(1f), Color(0xFF27272A), RoundedCornerShape(dp(10f)))
                                            .clickable { vm.sellBagGear(idx) }
                                            .padding(horizontal = dp(9f), vertical = dp(5.5f)),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(dp(5f)),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            GearIcon(item.slot, Color(item.tier.colorHex), size = dp(14f))
                                            Text(
                                                text = item.displayName(lang),
                                                color = Color(0xFFE4E4E7),
                                                fontSize = fsp(10.5f),
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(dp(2f))
                                        ) {
                                            Text(
                                                text = "+${if (isPermMode) sv else item.sellPrice}",
                                                color = if (isPermMode) Color(0xFFC4B5FD) else Color(0xFFFCD34D),
                                                fontSize = fsp(10.5f),
                                                fontWeight = FontWeight.Black
                                            )
                                            HudIcon(if (isPermMode) HudIconType.SHARD else HudIconType.GOLD, size = dp(10f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (eco) {
                    bodyContent(bodyKey)
                } else {
                    AnimatedContent(
                        targetState = bodyKey,
                        transitionSpec = {
                            (fadeIn(tween(150)) + slideInHorizontally(tween(160)) { it / 12 }) togetherWith
                                (fadeOut(tween(110)) + slideOutHorizontally(tween(120)) { -it / 12 })
                        },
                        label = "gearDeckBodyAnim"
                    ) { k ->
                        bodyContent(k)
                    }
                }
            }

            // =================================================================
            // ROW 6: Bottom Centered ✕ CLOSE Pill
            // =================================================================
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(OledColors.PillBg)
                    .border(dp(1.2f), OledColors.PillBorder, CircleShape)
                    .clickable { vm.closeOverlay() }
                    .padding(horizontal = dp(24f), vertical = dp(6.5f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "✕ ${tr(lang, "ปิด", "CLOSE")}",
                    color = Color.White,
                    fontSize = fsp(12.5f),
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}

@Composable
private fun GearStatBadge(icon: HudIconType, text: String, iconSize: Dp, fontSize: TextUnit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        HudIcon(icon, size = iconSize)
        Text(text, color = Color(0xFFD4D4D8), fontSize = fontSize, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

@Composable
private fun AffixPillsRow(
    affixes: List<GearAffix>,
    lang: AppLang,
    dp: (Float) -> Dp,
    fsp: (Float) -> TextUnit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(dp(4f)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        affixes.take(2).forEach { af ->
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(dp(6f)))
                    .background(Color(0xFF1F1604))
                    .border(dp(0.9f), OledColors.Amber.copy(alpha = 0.75f), RoundedCornerShape(dp(6f)))
                    .padding(horizontal = dp(5f), vertical = dp(1f))
            ) {
                Text(
                    text = "✦ ${af.format(lang)}",
                    color = Color(0xFFFEF08A),
                    fontSize = fsp(9f),
                    fontWeight = FontWeight.Black,
                    maxLines = 1
                )
            }
        }
    }
}
