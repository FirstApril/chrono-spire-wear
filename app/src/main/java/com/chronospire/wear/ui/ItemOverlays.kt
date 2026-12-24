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
import com.chronospire.wear.data.ItemDatabase
import com.chronospire.wear.engine.GameEngine
import com.chronospire.wear.engine.GameViewModel
import com.chronospire.wear.model.*

/**
 * Shared v26 Item Bag, Pre-Run Item Stash, 24-Recipe Discovery Book,
 * Mystery Craft Preview, and Large Watch Detail Readers.
 */
@Composable
fun CraftPreviewBox(
    a: PotionItem?,
    b: PotionItem?,
    res: PotionItem?,
    discovered: Boolean,
    lang: AppLang,
    onFuse: () -> Unit
) {
    if (a != null && b != null && res != null) {
        if (discovered) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF1E1404))
                    .border(1.5.dp, Color(0xFFFACC15), RoundedCornerShape(12.dp))
                    .padding(7.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "${a.icon}+${b.icon} → ✓ ${tr(lang, "รู้จักสูตร", "KNOWN")}",
                            color = Color(0xFF6EE7B7),
                            fontSize = 7.5.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            "${res.icon} ${res.displayName(lang)}",
                            color = Color(0xFFFEF08A),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFFBBF24))
                            .clickable(onClick = onFuse)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("⚗️${tr(lang, "รวม!", "FUSE!")}", color = Color.Black, fontSize = 9.sp, fontWeight = FontWeight.Black)
                    }
                }
                Text(res.displayDesc(lang), color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
            }
        } else {
            // MYSTERY UNDISCOVERED COMBO — NO SPOILERS!
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF140D21))
                    .border(1.5.dp, Color(0xFF22D3EE), RoundedCornerShape(12.dp))
                    .padding(7.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "${a.icon}+${b.icon} → ${tr(lang, "ยังไม่เคยคราฟ", "Not Yet Crafted")}",
                            color = Color(0xFFFCD34D),
                            fontSize = 7.5.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text("❓ ???", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Black)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF22D3EE))
                            .clickable(onClick = onFuse)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("⚗️${tr(lang, "รวม!", "FUSE!")}", color = Color.Black, fontSize = 9.sp, fontWeight = FontWeight.Black)
                    }
                }
                Text(
                    tr(lang, "✨ สูตรปริศนา! กดรวมเพื่อปลดล็อกสูตรคราฟ", "✨ Mystery combo! Fuse to discover recipe"),
                    color = Color(0xFFA5F3FC),
                    fontSize = 7.8.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    } else {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF110C19))
                .border(1.dp, Color(0xFFFBBF24).copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                .padding(6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (a != null) "${a.icon} ${a.displayName(lang)} + ${tr(lang, "เลือกชิ้นที่ 2", "Pick 2nd item")}"
                else tr(lang, "เลือกไอเทม Tier 1 สองชิ้นเพื่อทดลองคราฟ!", "Pick 2 Tier-1 items to fuse & discover!"),
                color = Color(0xFFFDE68A),
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun CraftUnlockBannerBox(banner: CraftBanner?, lang: AppLang) {
    if (banner == null) return
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (banner.isNew) Color(0xFF1A1504) else Color(0xFF0B1B15))
            .border(1.5.dp, if (banner.isNew) Color(0xFFFACC15) else Color(0xFF34D399), RoundedCornerShape(12.dp))
            .padding(6.dp)
    ) {
        Text(
            text = if (banner.isNew) tr(lang, "✨ ปลดล็อกสูตรคราฟใหม่!", "✨ NEW RECIPE UNLOCKED!")
            else tr(lang, "⚗️ คราฟสำเร็จ!", "⚗️ CRAFTED!"),
            color = if (banner.isNew) Color(0xFFFDE047) else Color(0xFF6EE7B7),
            fontSize = 8.sp,
            fontWeight = FontWeight.Black
        )
        Text(
            text = "${banner.aIcon}+${banner.bIcon} → ${banner.result.icon} ${banner.result.displayName(lang)}",
            color = Color.White,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Black,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(banner.result.displayDesc(lang), color = Color(0xFFE4E4E7), fontSize = 8.sp)
    }
}

@Composable
fun RecipeBookContent(
    engine: GameEngine,
    sourceItems: List<PotionItem?>,
    lang: AppLang,
    onQuickPick: (Int, Int) -> Unit
) {
    val total = ItemDatabase.ALCHEMY_RECIPES.size
    val found = engine.getDiscoveredRecipeCount()
    val pct = (found * 100) / total.coerceAtLeast(1)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF07151C))
            .border(1.dp, Color(0xFF22D3EE).copy(alpha = 0.7f), RoundedCornerShape(10.dp))
            .padding(6.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("📖 ${tr(lang, "สมุดสูตรคราฟ", "RECIPE BOOK")}", color = Color(0xFF67E8F9), fontSize = 8.5.sp, fontWeight = FontWeight.Black)
            Text("$found/$total ($pct%)", color = Color(0xFFFCD34D), fontSize = 8.5.sp, fontWeight = FontWeight.Black)
        }
        Box(modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape).background(Color(0xFF18181B))) {
            Box(modifier = Modifier.fillMaxHeight().fillMaxWidth(found.toFloat() / total.coerceAtLeast(1)).background(Color(0xFF22D3EE)))
        }
        Text(
            tr(lang, "คราฟให้ตรงสูตรเพื่อเปิดเผยสูตรถาวร", "Fuse matching T1 pairs to reveal permanently"),
            color = Color(0xFFD4D4D8),
            fontSize = 7.5.sp
        )
    }

    val sections = listOf(
        tr(lang, "✦ ผสมข้ามสาย (★ Hybrid)", "✦ Cross-Type Hybrids (★)") to ItemDatabase.ALCHEMY_RECIPES.filter { it.kind != RecipeKind.SUPER },
        tr(lang, "✦ อัปขั้นชนิดเดิม (★+ Super)", "✦ Same-Item Super (★+)") to ItemDatabase.ALCHEMY_RECIPES.filter { it.kind == RecipeKind.SUPER }
    )
    sections.forEach { (hdr, recipes) ->
        Text(hdr, color = Color(0xFF67E8F9), fontSize = 8.sp, fontWeight = FontWeight.Black, modifier = Modifier.fillMaxWidth().padding(top = 3.dp))
        recipes.forEach { rec ->
            val known = engine.isRecipeDiscovered(rec.id)
            val res = ItemDatabase.CRAFTED_ITEMS[rec.id] ?: return@forEach
            if (!known) {
                val tag = when (rec.kind) {
                    RecipeKind.SUPER -> "★+"
                    RecipeKind.WILD -> "★ANY"
                    else -> "★"
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.Black)
                        .border(1.dp, Color(0xFF3F3F46), RoundedCornerShape(10.dp))
                        .padding(horizontal = 7.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("❓ ??? $tag", color = Color(0xFFA1A1AA), fontSize = 9.sp, fontWeight = FontWeight.Black)
                        Text("[ ? ] + [ ? ] → ???", color = Color(0xFF71717A), fontSize = 7.5.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF18181B))
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text(tr(lang, "ยังไม่เคยคราฟ", "Not Yet Crafted"), color = Color(0xFFA1A1AA), fontSize = 7.sp, fontWeight = FontWeight.Black)
                    }
                }
            } else {
                val aIt = rec.a?.let { ItemDatabase.BASE_BY_ID[it] }
                val bIt = rec.b?.let { ItemDatabase.BASE_BY_ID[it] }
                val formula = if (rec.kind == RecipeKind.WILD) {
                    tr(lang, "ไอเทม T1 คู่อื่นๆ + ไอเทม T1", "Any other T1 + T1")
                } else {
                    "${aIt?.icon ?: ""}${aIt?.displayName(lang) ?: ""} + ${bIt?.icon ?: ""}${bIt?.displayName(lang) ?: ""}"
                }
                val ready = ItemDatabase.findRecipeIngredientIndices(sourceItems, rec)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF14111D))
                        .border(1.2.dp, if (ready != null) Color(0xFF22D3EE) else Color(0xFFFACC15).copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 7.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${res.icon} ${res.displayName(lang)}", color = Color(0xFFFEF08A), fontSize = 9.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(formula, color = Color(0xFFA5F3FC), fontSize = 7.5.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(res.displayDesc(lang), color = Color(0xFFE4E4E7), fontSize = 7.5.sp)
                    }
                    if (ready != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(7.dp))
                                .background(Color(0xFF22D3EE))
                                .clickable { onQuickPick(ready.first, ready.second) }
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            Text("⚗️${tr(lang, "คราฟ", "FUSE")}", color = Color.Black, fontSize = 8.sp, fontWeight = FontWeight.Black)
                        }
                    } else {
                        Text("✓", color = Color(0xFF6EE7B7), fontSize = 9.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(start = 4.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun InRunItemBagOverlay(state: GameUiState, engine: GameEngine, vm: GameViewModel) {
    val lang = state.lang
    val cap = engine.getMaxBagSlots()
    val used = state.potions.count { it != null }
    val scroll = rememberScrollState()
    val canUse = state.screen == Screen.BATTLE && state.isPlayerTurn

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .verticalScroll(scroll)
            .padding(horizontal = 24.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(
            text = when (state.potionModalTab) {
                "craft" -> "⚗️ ${tr(lang, "คราฟไอเทม", "CRAFT ITEMS")} ($used/$cap)"
                "recipes" -> "📖 ${tr(lang, "สมุดสูตรคราฟ", "RECIPES")} (${engine.getDiscoveredRecipeCount()}/24)"
                else -> "🎒 ${tr(lang, "กระเป๋าไอเทม", "ITEM BAG")} ($used/$cap)"
            },
            color = Color(0xFFC084FC),
            fontSize = 11.sp,
            fontWeight = FontWeight.Black
        )

        // 3-Tab Row: USE | CRAFT | 📖 X/24
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            TabChip("🎒${tr(lang, "ใช้", "USE")}", state.potionModalTab == "use", Color(0xFFC084FC), Modifier.weight(1f)) { vm.setPotionModalTab("use") }
            TabChip("⚗️${tr(lang, "คราฟ", "CRAFT")}", state.potionModalTab == "craft", Color(0xFFFBBF24), Modifier.weight(1f)) { vm.setPotionModalTab("craft") }
            TabChip("📖${engine.getDiscoveredRecipeCount()}/24", state.potionModalTab == "recipes", Color(0xFF22D3EE), Modifier.weight(1f)) { vm.setPotionModalTab("recipes") }
        }

        when (state.potionModalTab) {
            "recipes" -> RecipeBookContent(engine, state.potions, lang) { s1, s2 -> vm.quickPickBagRecipe(s1, s2) }
            "craft" -> {
                val a = state.craftSelectedSlots.getOrNull(0)?.let { state.potions.getOrNull(it) }
                val b = state.craftSelectedSlots.getOrNull(1)?.let { state.potions.getOrNull(it) }
                val res = ItemDatabase.getCraftResult(a, b)
                CraftPreviewBox(a, b, res, res != null && engine.isRecipeDiscovered(res.id), lang) { vm.executeCraftSelected() }
                state.potions.forEachIndexed { idx, p ->
                    if (p == null) return@forEachIndexed
                    val isT2 = p.tier >= 2
                    val selPos = state.craftSelectedSlots.indexOf(idx)
                    val isSel = selPos >= 0
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(if (isT2) 0.45f else 1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSel) Color(0xFF261805) else Color(0xFF141418))
                            .border(1.2.dp, if (isSel) Color(0xFFFDE047) else Color(0xFF3F3F46), RoundedCornerShape(10.dp))
                            .clickable(enabled = !isT2) { vm.toggleCraftSlot(idx) }
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${p.icon} ${p.displayName(lang)}", color = if (isT2) Color(0xFFFEF08A) else Color.White, fontSize = 9.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(p.displayDesc(lang), color = Color(0xFFD4D4D8), fontSize = 7.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Text(if (isT2) "MAX" else if (isSel) "#${selPos + 1}" else "+", color = if (isSel) Color(0xFFFDE047) else Color(0xFFFBBF24), fontSize = 9.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
            else -> {
                CraftUnlockBannerBox(state.lastCraftBanner, lang)
                state.potions.forEachIndexed { idx, p ->
                    if (p != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF160E24))
                                .border(1.2.dp, if (p.tier >= 2) Color(0xFFFACC15) else Color(0xFFC084FC), RoundedCornerShape(10.dp))
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${p.icon} ${p.displayName(lang)}", color = if (p.tier >= 2) Color(0xFFFEF08A) else Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(p.displayDesc(lang), color = Color(0xFFE4E4E7), fontSize = 7.8.sp)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                if (canUse) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(7.dp))
                                            .background(if (p.tier >= 2) Color(0xFFFDE047) else Color(0xFFFBBF24))
                                            .clickable { vm.usePotion(idx) }
                                            .padding(horizontal = 7.dp, vertical = 4.dp)
                                    ) { Text(tr(lang, "ใช้", "USE"), color = Color.Black, fontSize = 8.5.sp, fontWeight = FontWeight.Black) }
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(Color.Black)
                                        .border(1.dp, Color(0xFF52525B), RoundedCornerShape(7.dp))
                                        .clickable { vm.discardPotion(idx) }
                                        .padding(horizontal = 5.dp, vertical = 4.dp)
                                ) { Text("✕", color = Color(0xFFA1A1AA), fontSize = 8.sp, fontWeight = FontWeight.Black) }
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF0A0A0C))
                                .border(1.dp, Color(0xFF27272A), RoundedCornerShape(10.dp))
                                .padding(horizontal = 8.dp, vertical = 5.dp)
                        ) {
                            Text("${tr(lang, "ช่องว่าง", "Empty")} #${idx + 1}", color = Color(0xFF71717A), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(Color(0xFF27272A))
                .clickable { vm.closeOverlay() }
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) { Text("✕ ${tr(lang, "ปิด", "CLOSE")}", color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Black) }
        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
fun PreRunItemStashOverlay(state: GameUiState, engine: GameEngine, vm: GameViewModel) {
    val lang = state.lang
    val vault = state.meta.itemVault
    val cap = engine.getMaxBagSlots()
    val packed = state.stashSelectedIndices.size
    val scroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .verticalScroll(scroll)
            .padding(horizontal = 24.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(
            text = when (state.stashModalTab) {
                "craft" -> "⚗️ ${tr(lang, "คราฟในคลัง", "STASH CRAFT")}"
                "recipes" -> "📖 ${tr(lang, "สมุดสูตรคราฟ", "RECIPES")} (${engine.getDiscoveredRecipeCount()}/24)"
                else -> "🧪 ${tr(lang, "คลังไอเทม", "ITEM STASH")} ($packed/$cap)"
            },
            color = Color(0xFFC084FC),
            fontSize = 11.sp,
            fontWeight = FontWeight.Black
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            TabChip("🎒${tr(lang, "พก", "PACK")}", state.stashModalTab == "pack", Color(0xFFC084FC), Modifier.weight(1f)) { vm.setStashTab("pack") }
            TabChip("⚗️${tr(lang, "คราฟ", "CRAFT")}", state.stashModalTab == "craft", Color(0xFFFBBF24), Modifier.weight(1f)) { vm.setStashTab("craft") }
            TabChip("📖${engine.getDiscoveredRecipeCount()}/24", state.stashModalTab == "recipes", Color(0xFF22D3EE), Modifier.weight(1f)) { vm.setStashTab("recipes") }
        }

        when (state.stashModalTab) {
            "recipes" -> RecipeBookContent(engine, vault, lang) { i1, i2 -> vm.quickPickStashRecipe(i1, i2) }
            "craft" -> {
                val a = state.stashCraftSel.getOrNull(0)?.let { vault.getOrNull(it) }
                val b = state.stashCraftSel.getOrNull(1)?.let { vault.getOrNull(it) }
                val res = ItemDatabase.getCraftResult(a, b)
                CraftPreviewBox(a, b, res, res != null && engine.isRecipeDiscovered(res.id), lang) { vm.executeStashCraft() }
                vault.forEachIndexed { idx, p ->
                    val isT2 = p.tier >= 2
                    val selPos = state.stashCraftSel.indexOf(idx)
                    val isSel = selPos >= 0
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(if (isT2) 0.45f else 1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSel) Color(0xFF261805) else Color(0xFF141418))
                            .border(1.2.dp, if (isSel) Color(0xFFFDE047) else Color(0xFF3F3F46), RoundedCornerShape(10.dp))
                            .clickable(enabled = !isT2) { vm.toggleStashCraftSlot(idx) }
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${p.icon} ${p.displayName(lang)}", color = if (isT2) Color(0xFFFEF08A) else Color.White, fontSize = 9.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(p.displayDesc(lang), color = Color(0xFFD4D4D8), fontSize = 7.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Text(if (isT2) "MAX" else if (isSel) "#${selPos + 1}" else "+", color = if (isSel) Color(0xFFFDE047) else Color(0xFFFBBF24), fontSize = 9.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
            else -> {
                CraftUnlockBannerBox(state.lastCraftBanner, lang)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF0C0814))
                        .border(1.dp, Color(0xFFA855F7).copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 7.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${tr(lang, "พกเข้าหอ", "Packed")}: $packed/$cap  📦${vault.size}", color = Color(0xFFE9D5FF), fontSize = 8.sp, fontWeight = FontWeight.Black)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF581C87))
                                .clickable { vm.autoPackStash() }
                                .padding(horizontal = 5.dp, vertical = 2.dp)
                        ) { Text(tr(lang, "ออโต้", "AUTO"), color = Color.White, fontSize = 7.5.sp, fontWeight = FontWeight.Black) }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF18181B))
                                .clickable { vm.clearStashPack() }
                                .padding(horizontal = 5.dp, vertical = 2.dp)
                        ) { Text(tr(lang, "ล้าง", "CLR"), color = Color(0xFFD4D4D8), fontSize = 7.5.sp, fontWeight = FontWeight.Black) }
                    }
                }
                if (vault.isEmpty()) {
                    Text(
                        tr(lang, "คลังว่าง — นำไอเทมที่เหลือออกจากหอมาเก็บได้!", "Stash empty — unused tower items extract here!"),
                        color = Color(0xFFA1A1AA), fontSize = 8.5.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    vault.forEachIndexed { idx, p ->
                        val isPacked = idx in state.stashSelectedIndices
                        val salv = if (p.tier >= 2) 5 else 2
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isPacked) Color(0xFF07261A) else Color(0xFF141418))
                                .border(1.2.dp, if (isPacked) Color(0xFF34D399) else if (p.tier >= 2) Color(0xFFFACC15) else Color(0xFF3F3F46), RoundedCornerShape(10.dp))
                                .clickable { vm.toggleStashPack(idx) }
                                .padding(horizontal = 7.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${p.icon} ${p.displayName(lang)}", color = if (p.tier >= 2) Color(0xFFFEF08A) else Color.White, fontSize = 9.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(p.displayDesc(lang), color = Color(0xFFD4D4D8), fontSize = 7.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isPacked) Color(0xFF34D399) else Color(0xFF2E1065))
                                        .padding(horizontal = 5.dp, vertical = 3.dp)
                                ) {
                                    Text(if (isPacked) "✓" else "+", color = if (isPacked) Color.Black else Color.White, fontSize = 8.sp, fontWeight = FontWeight.Black)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color.Black)
                                        .border(1.dp, Color(0xFF7C3AED), RoundedCornerShape(6.dp))
                                        .clickable { vm.salvageStashItem(idx) }
                                        .padding(horizontal = 4.dp, vertical = 3.dp)
                                ) {
                                    Text("+$salv💎", color = Color(0xFFC4B5FD), fontSize = 7.sp, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(Color(0xFF34D399))
                .clickable { vm.closeOverlay() }
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) { Text("✓ ${tr(lang, "พร้อมลุย", "READY")}", color = Color.Black, fontSize = 9.5.sp, fontWeight = FontWeight.Black) }
        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun TabChip(label: String, selected: Boolean, accent: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(if (selected) accent else Color(0xFF141418))
            .border(1.dp, accent.copy(alpha = if (selected) 1f else 0.6f), CircleShape)
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = if (selected) Color.Black else Color.White, fontSize = 8.sp, fontWeight = FontWeight.Black, maxLines = 1)
    }
}

// ==============================================
// LARGE WATCH DETAIL READERS (CARD / UNIT / STATUS / LOG)
// ==============================================
@Composable
fun CardDetailReaderOverlay(state: GameUiState, engine: GameEngine, vm: GameViewModel) {
    val card = state.inspectCard ?: return
    val lang = state.lang
    val tmpl = CardDatabase.BY_ID[card.id]
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(horizontal = 26.dp, vertical = 26.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text("${card.elem.icon} ${card.displayName(lang)}", color = Color(0xFFFDE047), fontSize = 13.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF141418))
                .border(1.5.dp, Color(0xFFF97316), RoundedCornerShape(14.dp))
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text("⚡${card.cost} AP • ${engine.cardHeroLabel(card)}", color = Color(0xFF67E8F9), fontSize = 12.sp, fontWeight = FontWeight.Black)
            Text(tmpl?.subText(lang) ?: "", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            if (card.breakDmg > 0) {
                Text("Break: ${"◆".repeat(card.breakDmg)}", color = Color(0xFFFBBF24), fontSize = 9.sp, fontWeight = FontWeight.Black)
            }
        }
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(Color(0xFF27272A))
                .clickable { vm.closeOverlay() }
                .padding(horizontal = 18.dp, vertical = 6.dp)
        ) { Text("✕ ${tr(lang, "ปิด", "CLOSE")}", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black) }
    }
}

@Composable
fun UnitDetailReaderOverlay(state: GameUiState, engine: GameEngine, vm: GameViewModel) {
    val lang = state.lang
    val scroll = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .verticalScroll(scroll)
            .padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (state.inspectUnitIsHero) {
            val h = state.party.getOrNull(state.inspectUnitIdx)
            if (h != null) {
                val st = engine.heroStats(h)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HeroAvatar(h.id, size = 32.dp)
                    Column {
                        Text(h.displayName(lang), color = Color(0xFF67E8F9), fontSize = 12.sp, fontWeight = FontWeight.Black)
                        Text("❤️${h.hp}/${st.maxHp} • ⚔️${st.atk} • 💨${st.spd}", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Text("◎ ${tr(lang, "โอกาสถูกเล็ง", "Aggro")}: ${engine.getHeroAggroPct(h)}%  •  🛡️${h.shield}  •  🔰×${h.parryCount}  •  💪+${h.tempStr}", color = Color(0xFFFDE047), fontSize = 8.5.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Text("🌟 ${h.displayEgoName(lang)}: ${h.displayEgoDesc(lang)}", color = Color(0xFFD4D4D8), fontSize = 8.5.sp, textAlign = TextAlign.Center)
                Text("⚔️ ${h.weapon.displayName(lang)} • 🛡️ ${h.armor.displayName(lang)} • 👢 ${h.boots.displayName(lang)}", color = Color(0xFFA1A1AA), fontSize = 8.sp, textAlign = TextAlign.Center)
            }
        } else {
            val e = state.enemies.getOrNull(state.inspectUnitIdx)
            if (e != null) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    EnemyAvatar(e.templateId, role = e.role, size = 32.dp)
                    Column {
                        Text("${e.role.icon} ${e.displayName(lang)}", color = Color(0xFFFDA4AF), fontSize = 12.sp, fontWeight = FontWeight.Black)
                        Text("❤️${e.hp}/${e.maxHp} • 🛡️${e.block} • 💨${e.spd}", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Text("${tr(lang, "แพ้ธาตุ", "Weak")}: ${e.weak.joinToString(" ") { it.icon }}  •  ◆${e.tenacity}/${e.maxTenacity}", color = Color(0xFFFBBF24), fontSize = 9.sp, fontWeight = FontWeight.Black)
                Text("${tr(lang, "สกิลวนรอบ", "Skill Pattern")}:", color = Color(0xFF67E8F9), fontSize = 8.5.sp, fontWeight = FontWeight.Black)
                e.pattern.forEachIndexed { i, p ->
                    val isNow = i == (e.intentIdx % e.pattern.size)
                    Text(
                        text = "${if (isNow) "▶ " else "• "}${p.label}",
                        color = if (isNow) Color(0xFFFDE047) else Color(0xFFE4E4E7),
                        fontSize = 9.sp,
                        fontWeight = if (isNow) FontWeight.Black else FontWeight.Normal
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(Color(0xFF27272A))
                .clickable { vm.closeOverlay() }
                .padding(horizontal = 18.dp, vertical = 6.dp)
        ) { Text("✕ ${tr(lang, "ปิด", "CLOSE")}", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black) }
        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
fun StatusGuideOverlay(state: GameUiState, engine: GameEngine, vm: GameViewModel) {
    val lang = state.lang
    val scroll = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .verticalScroll(scroll)
            .padding(horizontal = 24.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text("ⓘ ${tr(lang, "สถานะในสนาม", "BATTLE STATUS")}", color = Color(0xFF67E8F9), fontSize = 11.sp, fontWeight = FontWeight.Black)
        state.party.filter { it.isAlive }.forEach { h ->
            Text(
                "${h.displayName(lang)}: ◎${engine.getHeroAggroPct(h)}% 🛡️${h.shield} 🔰×${h.parryCount} 💪+${h.tempStr} ✴️${h.thorns}",
                color = Color(0xFF6EE7B7), fontSize = 8.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth()
            )
        }
        state.enemies.filter { it.hp > 0 }.forEach { e ->
            Text(
                "${e.displayName(lang)}: ${if (e.tauntTurns > 0) "🧲TAUNT(${e.tauntTurns}T) " else ""}☠️${e.poison} 🔥${e.burn} 💢${e.vulnerable} ⬇${e.weakened}",
                color = Color(0xFFFDA4AF), fontSize = 8.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(Color(0xFF27272A))
                .clickable { vm.closeOverlay() }
                .padding(horizontal = 18.dp, vertical = 6.dp)
        ) { Text("✕ ${tr(lang, "ปิด", "CLOSE")}", color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Black) }
        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
fun MiniLogOverlay(state: GameUiState, vm: GameViewModel) {
    val lang = state.lang
    val scroll = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .verticalScroll(scroll)
            .padding(horizontal = 24.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text("📜 ${tr(lang, "บันทึกการต่อสู้", "BATTLE LOG")}", color = Color(0xFFFCD34D), fontSize = 11.sp, fontWeight = FontWeight.Black)
        if (state.battleLog.isEmpty()) {
            Text(tr(lang, "ยังไม่มีบันทึก", "No events yet"), color = Color(0xFF71717A), fontSize = 9.sp)
        } else {
            state.battleLog.take(18).forEach { entry ->
                Text(
                    text = "• ${entry.text}",
                    color = if (entry.isEnemy) Color(0xFFFDA4AF) else Color(0xFFBAE6FD),
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(Color(0xFF27272A))
                .clickable { vm.closeOverlay() }
                .padding(horizontal = 18.dp, vertical = 6.dp)
        ) { Text("✕ ${tr(lang, "ปิด", "CLOSE")}", color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Black) }
        Spacer(modifier = Modifier.height(10.dp))
    }
}
