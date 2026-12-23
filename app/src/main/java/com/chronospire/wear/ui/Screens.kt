package com.chronospire.wear.ui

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
            .padding(horizontal = 26.dp, vertical = 26.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(title, color = titleColor, fontSize = 11.5.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
        if (!subtitle.isNullOrBlank()) {
            Text(subtitle, color = Color(0xFFD4D4D8), fontSize = 9.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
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
    bgColor: Color = Color(0xFF18181B),
    borderColor: Color = Color.White.copy(alpha = 0.22f),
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
                Text(title, color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (!subtitle.isNullOrBlank()) {
                    Text(subtitle, color = Color(0xFFD4D4D8), fontSize = 8.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
        if (!trailing.isNullOrBlank()) {
            Text(trailing, color = Color(0xFFFCD34D), fontSize = 9.sp, fontWeight = FontWeight.Black)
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
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = textColor, fontSize = 9.5.sp, fontWeight = FontWeight.Black, maxLines = 1)
    }
}

// ==============================================
// SCREEN 0: HOME — 3 STARTER HEROES + 7 UNLOCKABLE / BUYABLE WITH 💎
// ==============================================
@Composable
fun HomePartyScreen(state: GameUiState, vm: GameViewModel) {
    val unlockedCount = HeroDatabase.ALL.count { HeroDatabase.isUnlocked(it, state.meta) }
    CircularModalFrame(
        title = "⏳ จัดทีม ($unlockedCount/10 ฮีโร่)",
        titleColor = Color(0xFFFB923C),
        subtitle = "💎 ${state.meta.shards} • แตะตัวที่ล็อกเพื่อดูเงื่อนไข/ซื้อ"
    ) {
        HeroDatabase.ALL.chunked(2).forEach { pair ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                pair.forEach { hero ->
                    val unlocked = HeroDatabase.isUnlocked(hero, state.meta)
                    val picked = hero.id in state.selectedPartyIds
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (picked) Color(0xFF431407) else if (!unlocked) Color(0xFF09090B) else Color(0xFF18181B))
                            .border(
                                width = if (picked) 1.5.dp else 1.dp,
                                color = if (picked) Color(0xFFFB923C) else if (!unlocked) Color(0xFF581C87) else Color(0xFF3F3F46),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { vm.toggleHeroSelection(hero.id) }
                            .padding(vertical = 5.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        HeroAvatar(hero.id, size = 24.dp, locked = !unlocked)
                        Text(hero.name, color = Color.White, fontSize = 8.5.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            text = if (unlocked) "${hero.elem.icon} 💨${hero.spd}" else "🔒 💎${hero.shardCost}",
                            color = if (unlocked) Color(0xFF67E8F9) else Color(0xFFC4B5FD),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        if (state.meta.maxAscension > 1) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                PillButton("−", onClick = { vm.changeAscension(-1) })
                Text("🔥 Lv.${state.selectedAscension}", color = Color(0xFFFDA4AF), fontSize = 9.5.sp, fontWeight = FontWeight.Black)
                PillButton("+", onClick = { vm.changeAscension(1) })
            }
        }

        if (state.hasSavedRun) {
            PillButton(
                text = "▶️ ต่อจากชั้น ${state.savedRunFloor}",
                bgColor = Color(0xFF065F46),
                textColor = Color(0xFFA7F3D0),
                modifier = Modifier.fillMaxWidth(),
                onClick = { vm.resumeSavedRun() }
            )
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            PillButton(
                text = "💎 อัปถาวร",
                bgColor = Color(0xFF4C1D95),
                textColor = Color(0xFFDDD6FE),
                modifier = Modifier.weight(1f),
                onClick = { vm.openTalents() }
            )
            val ready = state.selectedPartyIds.size == 3
            PillButton(
                text = if (ready) "⚔️ ลงดัน!" else "เลือก ${state.selectedPartyIds.size}/3",
                bgColor = Color(0xFFF97316),
                textColor = Color.Black,
                modifier = Modifier.weight(1.2f),
                enabled = ready,
                onClick = { vm.launchRun() }
            )
        }
    }
}

// ==============================================
// SCREEN 0B: SOUL FORGE TALENTS
// ==============================================
@Composable
fun TalentsScreen(state: GameUiState, vm: GameViewModel) {
    CircularModalFrame(title = "✨ Soul Forge ถาวร", titleColor = Color(0xFFC4B5FD), subtitle = "มี 💎 ${state.meta.shards} Shards") {
        EnemyDatabase.TALENTS.forEach { t ->
            val lv = vm.engine.getTalentLevel(t.id)
            val isMax = lv >= t.maxLevel
            val cost = t.baseCost + lv * t.stepCost
            val can = !isMax && state.meta.shards >= cost
            ActionRowButton(
                title = "${t.icon} ${t.name} Lv.$lv/${t.maxLevel}",
                subtitle = t.desc(lv),
                trailing = if (isMax) "MAX" else "💎$cost",
                bgColor = if (isMax) Color(0xFF064E3B) else Color(0xFF2E1065),
                borderColor = if (can) Color(0xFFA78BFA) else Color(0xFF3F3F46),
                enabled = can,
                onClick = { vm.buyTalent(t.id) }
            )
        }
        PillButton("◀ กลับ", onClick = { vm.openHome() })
    }
}

// ==============================================
// SCREEN 2: BRANCHING PATH
// ==============================================
@Composable
fun PathChoiceScreen(state: GameUiState, vm: GameViewModel) {
    val act = vm.engine.getAct()
    val partySummary = state.party.joinToString(" ") { h -> "${if (h.isAlive) "❤️${h.hp}" else "💀0"}" }
    CircularModalFrame(
        title = if (state.endless) "🗺️ Endless ชั้น ${state.floor}" else "🗺️ Act $act • ชั้น ${state.floor}/15",
        titleColor = Color(0xFFFB923C),
        subtitle = "$partySummary • 🪙${state.gold}"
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
        PillButton("⚒️ อุปกรณ์ & เด็คทีละตัว", bgColor = Color(0xFF27272A), textColor = Color(0xFFFCD34D), onClick = { vm.openOverlay(Overlay.PARTY_GEAR_DECK) })
    }
}

// ==============================================
// SCREEN 3: POST-BATTLE CARD REWARD
// ==============================================
@Composable
fun RewardScreen(state: GameUiState, engine: GameEngine, vm: GameViewModel) {
    CircularModalFrame(title = "🏆 ชนะด่าน! เลือกการ์ด 1 ใบ", titleColor = Color(0xFFFBBF24), subtitle = state.rewardBanner) {
        state.rewardCards.forEachIndexed { idx, card ->
            val tmpl = CardDatabase.BY_ID[card.id]
            val ownerHero = card.ownerHeroId?.let { id -> state.party.find { it.id == id } }
            ActionRowButton(
                title = "${if (card.neutral) "🌐 " else ""}${card.name} (⚡${card.cost})",
                subtitle = "${ownerHero?.let { "เด็ค ${it.name} • " } ?: "ใส่ตัวไหนก็ได้ • "}${tmpl?.subText ?: ""}",
                trailing = engine.cardHeroLabel(card),
                bgColor = if (card.neutral) Color(0xFF083344) else Color(0xFF18181B),
                borderColor = if (card.neutral) Color(0xFF22D3EE) else Color(0xFFFB923C),
                leading = {
                    if (ownerHero != null) HeroAvatar(ownerHero.id, size = 18.dp)
                    else Text("🌐", fontSize = 13.sp)
                },
                onClick = { vm.pickRewardCard(idx) }
            )
        }
        PillButton("ข้าม (+15 🪙)", onClick = { vm.skipReward() })
    }
}

// ==============================================
// SCREEN 3B: BOSS RELIC DRAFT
// ==============================================
@Composable
fun BossRelicScreen(state: GameUiState, vm: GameViewModel) {
    CircularModalFrame(title = "👑 ผ่าน Act ${state.bossRelicAct}!", titleColor = Color(0xFFFDE047), subtitle = "❤️ ฟื้นเลือด & ชุบเพื่อนทั้งทีม 55%!") {
        state.bossRelicChoices.forEach { relic ->
            ActionRowButton(
                title = "${relic.icon} ${relic.name}",
                subtitle = relic.desc,
                bgColor = Color(0xFF451A03),
                borderColor = Color(0xFFFBBF24),
                onClick = { vm.pickBossRelic(relic) }
            )
        }
    }
}

// ==============================================
// SCREEN 4: MYSTERY EVENT
// ==============================================
@Composable
fun EventScreen(state: GameUiState, vm: GameViewModel) {
    val (title, desc, c0, c1) = when (state.activeEventId) {
        0 -> listOf("🎁 คลังอาวุธโบราณ", "เลือกเปิดหีบอุปกรณ์ระดับ Epic หรือขนทองกลับ!", "🎁 สุ่มอุปกรณ์ Epic (เปลี่ยน/ขายทันที)", "🪙 กวาดเหรียญทอง +45 🪙")
        1 -> listOf("⛲ น้ำพุแห่งชีวิต", "ฟื้นเลือดทั้งทีม 60% หรือรับการ์ดทั่วไป Rare!", "❤️ ฟื้นเลือดทั้งทีม +60% & ชุบเพื่อน!", "🌐 รับการ์ดทั่วไป Rare ฟรี 1 ใบ!")
        else -> listOf("🧪 นักปรุงยาพเนจร", "เติมยาฟรี 2 ช่อง หรือฝึกซ้อมรับ +50 XP ทั้งทีม!", "🧪 เติมยาฟรี 2 ช่อง", "⭐ ฝึกหนัก +50 XP ทั้งทีม!")
    }
    CircularModalFrame(title = title, titleColor = Color(0xFFD8B4FE), subtitle = desc) {
        ActionRowButton(title = c0, bgColor = Color(0xFF1E1B4B), borderColor = Color(0xFFA78BFA), onClick = { vm.chooseEventOption(0) })
        ActionRowButton(title = c1, bgColor = Color(0xFF064E3B), borderColor = Color(0xFF34D399), onClick = { vm.chooseEventOption(1) })
    }
}

// ==============================================
// SCREEN 5: CAMPFIRE
// ==============================================
@Composable
fun CampfireScreen(state: GameUiState, vm: GameViewModel) {
    val hpText = state.party.joinToString(" ") { h -> "${h.name}:${h.hp}" }
    CircularModalFrame(title = "🔥 แคมป์ไฟ (ชั้น ${state.floor})", titleColor = Color(0xFFFB923C), subtitle = hpText) {
        ActionRowButton(
            title = "⛺ พักฟื้นทั้งทีม (+50% HP)",
            subtitle = "ฟื้นเลือดและชุบเพื่อนที่หมดสติ!",
            bgColor = Color(0xFF064E3B),
            borderColor = Color(0xFF34D399),
            onClick = { vm.campfireRest() }
        )
        ActionRowButton(
            title = "⚒️ อัปเกรดการ์ด 1 ใบ",
            subtitle = "เพิ่มพลังถาวรให้การ์ดของตัวใดก็ได้",
            bgColor = Color(0xFF451A03),
            borderColor = Color(0xFFFBBF24),
            onClick = { vm.openCardPicker("upgrade", returnToShop = false) }
        )
    }
}

// ==============================================
// SCREEN 5B: SHOP (🌐 NEUTRAL GENERIC CARDS + GEAR + POTION)
// ==============================================
@Composable
fun ShopScreen(state: GameUiState, vm: GameViewModel) {
    val sh = state.shopState ?: return
    CircularModalFrame(
        title = "🛒 ร้านค้า (ชั้น ${state.floor})",
        titleColor = Color(0xFFC084FC),
        subtitle = "🪙${state.gold} • ซื้อ 🌐 การ์ดทั่วไปใส่ให้ตัวไหนก็ได้!"
    ) {
        sh.neutralCards.forEachIndexed { idx, card ->
            if (card == null) return@forEachIndexed
            val tmpl = CardDatabase.BY_ID[card.id]
            val price = tmpl?.shopPrice ?: 24
            val can = state.gold >= price
            ActionRowButton(
                title = "🌐 ${if (card.rarity == CardRarity.RARE) "★" else ""}${card.name} (⚡${card.cost})",
                subtitle = tmpl?.subText,
                trailing = "🪙$price",
                bgColor = if (card.rarity == CardRarity.RARE) Color(0xFF451A03) else Color(0xFF083344),
                borderColor = if (card.rarity == CardRarity.RARE) Color(0xFFFACC15) else Color(0xFF22D3EE),
                enabled = can,
                onClick = { vm.buyShopNeutralCard(idx) }
            )
        }

        sh.gearOffer?.let { g ->
            ActionRowButton(
                title = "${g.name} (${g.tier.label})",
                subtitle = g.summary(),
                trailing = "🪙${g.buyPrice}",
                bgColor = Color(0xFF27272A),
                borderColor = Color(g.tier.colorHex),
                enabled = state.gold >= g.buyPrice,
                leading = { GearIcon(g.slot, Color(g.tier.colorHex), size = 18.dp) },
                onClick = { vm.buyShopGear() }
            )
        }

        sh.potionOffer?.let { p ->
            val hasFreeSlot = state.potions.any { it == null }
            ActionRowButton(
                title = "${p.icon} ${p.name}",
                subtitle = p.desc,
                trailing = "🪙${p.price}",
                bgColor = Color(0xFF3B0764),
                borderColor = Color(0xFFC084FC),
                enabled = hasFreeSlot && state.gold >= p.price,
                onClick = { vm.buyShopPotion() }
            )
        }

        if (!sh.removedUsed) {
            ActionRowButton(
                title = "🗑️ ลบการ์ด 1 ใบ",
                subtitle = "รีดเด็คส่วนตัวให้จั่วไวขึ้น",
                trailing = "🪙${sh.removePrice}",
                bgColor = Color(0xFF4C0519),
                borderColor = Color(0xFFFB7185),
                enabled = state.gold >= sh.removePrice,
                onClick = { vm.openCardPicker("remove", returnToShop = true) }
            )
        }

        PillButton("ออกจากร้าน → เดินต่อ", bgColor = Color(0xFFF97316), textColor = Color.Black, modifier = Modifier.fillMaxWidth(), onClick = { vm.leaveShop() })
    }
}

// ==============================================
// SCREEN 6: CARD PICKER
// ==============================================
@Composable
fun CardPickerScreen(state: GameUiState, vm: GameViewModel) {
    val isUpgrade = state.cardPickerMode == "upgrade"
    CircularModalFrame(
        title = if (isUpgrade) "⚒️ แตะการ์ดเพื่ออัปเกรด" else "🗑️ แตะการ์ดที่อยากลบ",
        titleColor = if (isUpgrade) Color(0xFF34D399) else Color(0xFFFB7185)
    ) {
        state.party.forEachIndexed { hIdx, hero ->
            hero.deck.forEach { card ->
                if (isUpgrade && card.upgraded) return@forEach
                if (!isUpgrade && hero.deck.size <= 4) return@forEach
                ActionRowButton(
                    title = "${if (card.neutral) "🌐" else ""}${card.name} (⚡${card.cost})",
                    subtitle = "เด็ค ${hero.name}",
                    trailing = if (isUpgrade) "→ +" else "ลบ ✕",
                    leading = { HeroAvatar(hero.id, size = 18.dp) },
                    onClick = { vm.pickCardInPicker(hIdx, card.uid) }
                )
            }
        }
        PillButton("ยกเลิก", onClick = { vm.cancelCardPicker() })
    }
}

// ==============================================
// SCREEN 7: END RUN
// ==============================================
@Composable
fun EndRunScreen(state: GameUiState, vm: GameViewModel) {
    CircularModalFrame(
        title = if (state.endWon) "🏆 พิชิตทั้ง 3 Act!" else "💀 ทีมพ่ายแพ้",
        titleColor = if (state.endWon) Color(0xFFFDE047) else Color(0xFFFB7185),
        subtitle = "ถึงชั้น ${state.floor} • รับ +${state.endShardsEarned} 💎 (รวม ${state.meta.shards})"
    ) {
        if (state.endWon && !state.endless) {
            PillButton(
                text = "♾️ ลุยต่อ Endless (ชั้น 16+)!",
                bgColor = Color(0xFF9333EA),
                modifier = Modifier.fillMaxWidth(),
                onClick = { vm.enterEndlessMode() }
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            PillButton("💎 อัป/ซื้อตัว", bgColor = Color(0xFF4C1D95), modifier = Modifier.weight(1f), onClick = { vm.openHome() })
            PillButton("🔄 ลุยอีกรอบ", bgColor = Color(0xFFF97316), textColor = Color.Black, modifier = Modifier.weight(1f), onClick = { vm.launchRun() })
        }
    }
}

// ==============================================
// OVERLAYS (INCLUDING LOCKED HERO UNLOCK/BUY WITH 💎!)
// ==============================================
@Composable
fun ActiveOverlayLayer(state: GameUiState, engine: GameEngine, vm: GameViewModel) {
    when (state.overlay) {
        Overlay.NONE -> Unit

        Overlay.HERO_UNLOCK -> {
            val hero = state.inspectLockedHeroId?.let { HeroDatabase.BY_ID[it] } ?: return
            val canAfford = state.meta.shards >= hero.shardCost
            CircularModalFrame(
                title = "🔒 ${hero.name} (${hero.elem.icon})",
                titleColor = Color(0xFFC4B5FD),
                subtitle = "❤️${hero.hp}  ⚔️${hero.atk}  💨${hero.spd} • มี 💎${state.meta.shards}"
            ) {
                HeroAvatar(hero.id, size = 34.dp)
                Text(
                    text = "${hero.passiveName}: ${hero.passiveDesc}",
                    color = Color(0xFFE4E4E7),
                    fontSize = 8.5.sp,
                    textAlign = TextAlign.Center
                )
                ActionRowButton(
                    title = "🎯 ปลดล็อกฟรีตามเงื่อนไข",
                    subtitle = HeroDatabase.unlockConditionText(hero, state.meta),
                    bgColor = Color(0xFF18181B),
                    borderColor = Color(0xFF52525B),
                    onClick = {}
                )
                ActionRowButton(
                    title = "💎 ซื้อปลดล็อกทันที!",
                    subtitle = if (canAfford) "ใช้เพชรปลดล็อกเล่นได้เลย!" else "เพชรยังไม่พอ (ขาด ${hero.shardCost - state.meta.shards}💎)",
                    trailing = "💎${hero.shardCost}",
                    bgColor = if (canAfford) Color(0xFF4C1D95) else Color(0xFF18181B),
                    borderColor = if (canAfford) Color(0xFFC084FC) else Color(0xFF3F3F46),
                    enabled = canAfford,
                    onClick = { vm.buyLockedHero(hero.id) }
                )
                PillButton("ปิด", onClick = { vm.closeOverlay() })
            }
        }

        Overlay.POTIONS -> CircularModalFrame("🧪 ยาพกติดตัว (ใช้ฟรี)", Color(0xFFD8B4FE)) {
            state.potions.forEachIndexed { idx, p ->
                if (p != null) {
                    ActionRowButton(
                        title = "${p.icon} ${p.name}",
                        subtitle = p.desc,
                        trailing = "ใช้เลย",
                        bgColor = Color(0xFF3B0764),
                        borderColor = Color(0xFFC084FC),
                        onClick = { vm.usePotion(idx) }
                    )
                }
            }
            PillButton("ปิด", onClick = { vm.closeOverlay() })
        }

        Overlay.EGO -> CircularModalFrame("🌟 ท่าไม้ตายทีม (Ego)", Color(0xFFFDE047), "มี 🌟 EP: ${state.ep}/${state.maxEp}") {
            state.party.forEachIndexed { idx, h ->
                val can = h.isAlive && state.ep >= h.egoCost
                ActionRowButton(
                    title = if (h.isAlive) h.egoName else "💀 ${h.name} (หมดสติ)",
                    subtitle = h.egoDesc,
                    trailing = "🌟${h.egoCost}",
                    bgColor = if (can) Color(0xFF451A03) else Color(0xFF18181B),
                    borderColor = if (can) Color(0xFFFBBF24) else Color(0xFF3F3F46),
                    enabled = can,
                    leading = { HeroAvatar(h.id, size = 18.dp, locked = !h.isAlive) },
                    onClick = { vm.castEgoSkill(idx) }
                )
            }
            PillButton("ปิด", onClick = { vm.closeOverlay() })
        }

        Overlay.EPIPHANY -> CircularModalFrame(
            title = "💡 ตื่นรู้กลางไฟต์!",
            titleColor = Color(0xFFFDE047),
            subtitle = "${state.pendingEpiphanyCard?.name ?: ""} กำลังวิวัฒนาการ!"
        ) {
            state.epiphanyOptions.forEach { opt ->
                ActionRowButton(
                    title = opt.title,
                    subtitle = opt.subtitle,
                    bgColor = Color(0xFF1E1B4B),
                    borderColor = Color(0xFFFDE047),
                    onClick = { vm.chooseEpiphany(opt.id) }
                )
            }
        }

        Overlay.LOOT_GEAR -> {
            val gear = state.pendingLootGear ?: return
            CircularModalFrame(
                title = "🎁 ${gear.name} (${gear.tier.label})",
                titleColor = Color(gear.tier.colorHex),
                subtitle = "${gear.slot.label}: ${gear.summary()}"
            ) {
                state.party.forEachIndexed { idx, h ->
                    val diff = GearDatabase.statDiffSummary(gear, h.gearFor(gear.slot))
                    ActionRowButton(
                        title = "ใส่ให้ ${h.name}",
                        subtitle = diff,
                        trailing = "เปลี่ยน",
                        bgColor = Color(0xFF18181B),
                        borderColor = Color(0xFFFB923C),
                        leading = { HeroAvatar(h.id, size = 18.dp) },
                        onClick = { vm.equipPendingLootToHero(idx) }
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PillButton("เก็บคลัง", modifier = Modifier.weight(1f), onClick = { vm.stashPendingLoot() })
                    PillButton("ขาย +${gear.sellPrice}🪙", bgColor = Color(0xFF78350F), textColor = Color(0xFFFDE68A), modifier = Modifier.weight(1f), onClick = { vm.sellPendingLoot() })
                }
            }
        }

        Overlay.ASSIGN_NEUTRAL -> {
            val card = state.pendingNeutralCard ?: return
            val tmpl = CardDatabase.BY_ID[card.id]
            CircularModalFrame(
                title = "🌐 ใส่เด็คฮีโร่ตัวไหน?",
                titleColor = Color(0xFF67E8F9),
                subtitle = "${card.name} (⚡${card.cost}) • ${tmpl?.subText ?: ""}"
            ) {
                state.party.forEachIndexed { idx, h ->
                    val st = engine.heroStats(h)
                    ActionRowButton(
                        title = "ใส่เด็ค ${h.name}",
                        subtitle = "เด็ค ${h.deck.size} ใบ • 💨${st.spd}",
                        trailing = "เลือก",
                        bgColor = Color(0xFF083344),
                        borderColor = Color(0xFF22D3EE),
                        leading = { HeroAvatar(h.id, size = 18.dp) },
                        onClick = { vm.assignPendingNeutralCardToHero(idx) }
                    )
                }
                PillButton("ยกเลิก", onClick = { vm.closeOverlay() })
            }
        }

        Overlay.PARTY_GEAR_DECK -> {
            var heroIdx by remember { mutableIntStateOf(state.activeHeroIdx.coerceIn(0, (state.party.size - 1).coerceAtLeast(0))) }
            var showDeck by remember { mutableStateOf(false) }
            var swapSlot by remember { mutableStateOf<GearSlot?>(null) }
            val hero = state.party.getOrNull(heroIdx) ?: return
            val st = engine.heroStats(hero)

            CircularModalFrame(
                title = "⚒️ อุปกรณ์ & เด็ค (🪙${state.gold})",
                titleColor = Color(0xFFFCD34D),
                subtitle = "${hero.name} Lv.${hero.level} • ❤️${hero.hp}/${st.maxHp} ⚔️+${st.atk} 💨${st.spd}"
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    state.party.forEachIndexed { i, h ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (i == heroIdx) Color(0xFF431407) else Color(0xFF18181B))
                                .border(1.dp, if (i == heroIdx) Color(0xFFFB923C) else Color(0xFF3F3F46), RoundedCornerShape(10.dp))
                                .clickable { heroIdx = i; swapSlot = null }
                                .padding(vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            HeroAvatar(h.id, size = 18.dp, locked = !h.isAlive)
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    PillButton("⚔️ อุปกรณ์", bgColor = if (!showDeck) Color(0xFFF59E0B) else Color(0xFF27272A), textColor = if (!showDeck) Color.Black else Color.White, modifier = Modifier.weight(1f)) { showDeck = false; swapSlot = null }
                    PillButton("🃏 เด็ค (${hero.deck.size})", bgColor = if (showDeck) Color(0xFF22D3EE) else Color(0xFF27272A), textColor = if (showDeck) Color.Black else Color.White, modifier = Modifier.weight(1f)) { showDeck = true; swapSlot = null }
                }

                if (showDeck) {
                    hero.deck.forEach { card ->
                        ActionRowButton(
                            title = "${if (card.neutral) "🌐 " else ""}${card.name}",
                            subtitle = CardDatabase.BY_ID[card.id]?.subText,
                            trailing = "⚡${card.cost}",
                            bgColor = if (card.neutral) Color(0xFF083344) else Color(0xFF18181B),
                            borderColor = if (card.neutral) Color(0xFF22D3EE) else Color(0xFF3F3F46),
                            onClick = {}
                        )
                    }
                } else if (swapSlot != null) {
                    val slot = swapSlot!!
                    val curGear = hero.gearFor(slot)
                    Text("เปลี่ยน/ขาย ${slot.label} ในคลัง", color = Color(0xFFFCD34D), fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                    val matching = state.bag.mapIndexedNotNull { bIdx, g -> if (g.slot == slot) bIdx to g else null }
                    if (matching.isEmpty()) {
                        Text("ไม่มีของช่องนี้ในคลัง", color = Color(0xFFA1A1AA), fontSize = 8.5.sp)
                    } else {
                        matching.forEach { (bIdx, g) ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.weight(1f)) {
                                    ActionRowButton(
                                        title = g.name,
                                        subtitle = GearDatabase.statDiffSummary(g, curGear),
                                        trailing = "เปลี่ยน",
                                        bgColor = Color(0xFF2E1065),
                                        borderColor = Color(g.tier.colorHex),
                                        onClick = { vm.swapBagGearToHero(heroIdx, bIdx); swapSlot = null }
                                    )
                                }
                                PillButton("ขาย", bgColor = Color(0xFF78350F), textColor = Color(0xFFFDE68A), onClick = { vm.sellBagGear(bIdx) })
                            }
                        }
                    }
                    PillButton("◀ กลับ", onClick = { swapSlot = null })
                } else {
                    GearSlot.entries.forEach { slot ->
                        val g = hero.gearFor(slot)
                        val bagCount = state.bag.count { it.slot == slot }
                        ActionRowButton(
                            title = "${g.name} (${slot.label})",
                            subtitle = g.summary(),
                            trailing = if (bagCount > 0) "🔄($bagCount)" else g.tier.label,
                            bgColor = Color(0xFF18181B),
                            borderColor = Color(g.tier.colorHex),
                            leading = { GearIcon(slot, Color(g.tier.colorHex), size = 18.dp) },
                            onClick = { if (bagCount > 0) swapSlot = slot }
                        )
                    }
                    if (state.bag.isNotEmpty()) {
                        Text("🎒 คลัง (${state.bag.size} ชิ้น) — แตะขายด่วน", color = Color(0xFFA1A1AA), fontSize = 8.sp)
                        state.bag.forEachIndexed { bIdx, item ->
                            ActionRowButton(
                                title = item.name,
                                subtitle = item.summary(),
                                trailing = "ขาย +${item.sellPrice}🪙",
                                bgColor = Color(0xFF1C1917),
                                borderColor = Color(item.tier.colorHex).copy(alpha = 0.6f),
                                leading = { GearIcon(item.slot, Color(item.tier.colorHex), size = 16.dp) },
                                onClick = { vm.sellBagGear(bIdx) }
                            )
                        }
                    }
                }

                PillButton("ปิด", onClick = { vm.closeOverlay() })
            }
        }
    }
}
