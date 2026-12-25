package com.chronospire.wear.engine

import com.chronospire.wear.data.*
import com.chronospire.wear.model.*
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Pure Kotlin Chrono Spire v26 Game Engine:
 * - Individual Hero HP, Per-Hero Buffs (Shield, Parry, Thorns, Str, Aggro, Echo, Turret)
 * - HSR-style Speed/AV Turn Queue, Toughness/Break, Role-based Waves (up to 6 enemies) + Taunt
 * - In-place Ally Targeting (Sun Bard, Cleric, Chrono, Neutral heals/buffs)
 * - EGO Tier Scaling (×1/×2/×3, Max EP 20), 10 Diamond Talents (incl. Bag Slots & Endgame % stats)
 * - Dual Towers: Normal Spire (4 Difficulty Tiers + Endless) & Gear Farm Tower (T1–T5, Mythic ★ Affixes)
 * - Shared Pre-Run Item Stash, Tower Extraction, 34 Consumable Items & 24-Recipe Discovery Book
 */
class GameEngine(
    initialMeta: MetaProgress = MetaProgress(),
    private var savedRun: RunSaveData? = null,
    private val rng: Random = Random.Default
) {
    var onHaptic: (HapticEvent) -> Unit = {}
    var onPersistMeta: (MetaProgress) -> Unit = {}
    var onPersistRun: (RunSaveData?) -> Unit = {}

    private var nextCardUid = 100
    private var nextGearUid = 100
    private var nextEnemyUid = 100
    private var nextFeedbackId = 1
    private var nextLogId = 1
    private var stashTouched = false

    var state: GameUiState
        private set

    init {
        val hydratedMeta = hydrateMeta(initialMeta)
        val initPack = defaultStashSelection(hydratedMeta)
        state = GameUiState(
            screen = Screen.TITLE,
            meta = hydratedMeta,
            hasSavedRun = savedRun != null,
            savedRunFloor = savedRun?.floor ?: 1,
            selectedPartyIds = listOf("ironclad", "bard", "pyro"),
            selectedAscension = 2,
            stashSelectedIndices = initPack
        )
    }

    private fun hydrateMeta(raw: MetaProgress): MetaProgress {
        val gearMap = raw.heroGear.toMutableMap()
        HeroDatabase.ALL.forEach { h ->
            if (!gearMap.containsKey(h.id)) {
                gearMap[h.id] = GearDatabase.starterLoadout { nextGearUid++ }
            } else {
                val g = gearMap[h.id]!!
                nextGearUid = max(nextGearUid, maxOf(g.weapon.uid, g.armor.uid, g.boots.uid) + 1)
            }
        }
        raw.gearVault.forEach { if (it.uid >= nextGearUid) nextGearUid = it.uid + 1 }
        val vault = if (raw.itemVault.isEmpty() && raw.wins == 0 && raw.bestFloor == 0 && raw.discoveredRecipes.isEmpty()) {
            ItemDatabase.defaultStarterVault()
        } else raw.itemVault
        return raw.copy(heroGear = gearMap, itemVault = vault)
    }

    private fun defaultStashSelection(meta: MetaProgress): List<Int> {
        val cap = 3 + meta.talents.bagSlots
        val count = min(cap, min(2, meta.itemVault.size))
        return (0 until count).toList()
    }

    private fun lang(): AppLang = state.meta.lang
    private fun t(th: String, en: String): String = tr(lang(), th, en)

    private fun emitHaptic(e: HapticEvent) = onHaptic(e)
    private fun persistMeta(m: MetaProgress) {
        state = state.copy(meta = m)
        onPersistMeta(m)
    }

    private fun feedback(text: String, colorHex: Long = 0xFFFACC15) {
        state = state.copy(lastFeedback = FloatingFeedback(nextFeedbackId++, text, colorHex))
    }

    private fun addLog(text: String, isEnemy: Boolean = false, actorTag: String = "", targetTag: String = "") {
        val entry = BattleLogEntry(nextLogId++, text, isEnemy, actorTag, targetTag)
        state = state.copy(battleLog = (listOf(entry) + state.battleLog).take(35))
    }

    // ==============================================
    // LANGUAGE, NAVIGATION, PARTY & TALENTS
    // ==============================================
    fun toggleLanguage() {
        val next = if (state.meta.lang == AppLang.EN) AppLang.TH else AppLang.EN
        persistMeta(state.meta.copy(lang = next))
        emitHaptic(HapticEvent.LIGHT)
    }

    fun toggleBatterySaver() {
        persistMeta(state.meta.copy(batterySaver = !state.meta.batterySaver))
        emitHaptic(HapticEvent.LIGHT)
    }

    fun openTitle() {
        state = state.copy(screen = Screen.TITLE, overlay = Overlay.NONE)
    }

    fun openHome() {
        val synced = syncStashSelection(state.meta, state.stashSelectedIndices)
        state = state.copy(
            screen = Screen.HOME,
            overlay = Overlay.NONE,
            isFarmRun = false,
            inlineAllyPickHandIdx = -1,
            inlineAllyPickCard = null,
            stashSelectedIndices = synced,
            hasSavedRun = savedRun != null,
            savedRunFloor = savedRun?.floor ?: 1
        )
    }

    fun openTalents() {
        state = state.copy(screen = Screen.TALENTS, overlay = Overlay.NONE)
    }

    fun openFarmTower() {
        state = state.copy(screen = Screen.FARM_TOWER, overlay = Overlay.NONE)
    }

    fun openPermanentArmory() {
        val previewParty = state.selectedPartyIds.map { buildHero(it) }
        state = state.copy(
            party = if (state.screen == Screen.HOME || state.screen == Screen.FARM_TOWER) previewParty else state.party,
            bag = state.meta.gearVault,
            overlay = Overlay.PARTY_GEAR_DECK
        )
        emitHaptic(HapticEvent.LIGHT)
    }

    fun getMaxBagSlots(meta: MetaProgress = state.meta): Int = (3 + meta.talents.bagSlots).coerceIn(3, 8)

    fun getTalentLevel(id: String, meta: MetaProgress = state.meta): Int = when (id) {
        "vitality" -> meta.talents.vitality
        "might" -> meta.talents.might
        "speed" -> meta.talents.speed
        "fortress" -> meta.talents.fortress
        "greed" -> meta.talents.greed
        "bagSlots" -> meta.talents.bagSlots
        "rareLuck" -> meta.talents.rareLuck
        "hpPct" -> meta.talents.hpPct
        "atkPct" -> meta.talents.atkPct
        "spdPct" -> meta.talents.spdPct
        else -> 0
    }

    fun buyTalent(id: String): Boolean {
        val def = EnemyDatabase.TALENTS.firstOrNull { it.id == id } ?: return false
        val lv = getTalentLevel(id)
        if (lv >= def.maxLevel) return false
        val cost = def.costForLevel(lv)
        if (state.meta.shards < cost) return false
        val tal = state.meta.talents
        val newTal = when (id) {
            "vitality" -> tal.copy(vitality = lv + 1)
            "might" -> tal.copy(might = lv + 1)
            "speed" -> tal.copy(speed = lv + 1)
            "fortress" -> tal.copy(fortress = lv + 1)
            "greed" -> tal.copy(greed = lv + 1)
            "bagSlots" -> tal.copy(bagSlots = lv + 1)
            "rareLuck" -> tal.copy(rareLuck = lv + 1)
            "hpPct" -> tal.copy(hpPct = lv + 1)
            "atkPct" -> tal.copy(atkPct = lv + 1)
            "spdPct" -> tal.copy(spdPct = lv + 1)
            else -> tal
        }
        persistMeta(state.meta.copy(shards = state.meta.shards - cost, talents = newTal))
        emitHaptic(HapticEvent.WIN)
        return true
    }

    fun toggleHeroSelection(heroId: String) {
        val hero = HeroDatabase.BY_ID[heroId] ?: return
        if (!HeroDatabase.isUnlocked(hero, state.meta)) {
            state = state.copy(inspectLockedHeroId = heroId, overlay = Overlay.HERO_UNLOCK)
            emitHaptic(HapticEvent.LIGHT)
            return
        }
        val cur = state.selectedPartyIds.toMutableList()
        if (heroId in cur) cur.remove(heroId)
        else if (cur.size < 3) cur.add(heroId)
        else { cur.removeAt(0); cur.add(heroId) }
        state = state.copy(selectedPartyIds = cur)
        emitHaptic(HapticEvent.LIGHT)
    }

    fun buyLockedHero(heroId: String): Boolean {
        val hero = HeroDatabase.BY_ID[heroId] ?: return false
        if (HeroDatabase.isUnlocked(hero, state.meta)) return false
        if (state.meta.shards < hero.shardCost) return false
        val newMeta = state.meta.copy(
            shards = state.meta.shards - hero.shardCost,
            purchasedHeroIds = state.meta.purchasedHeroIds + heroId
        )
        persistMeta(newMeta)
        val party = state.selectedPartyIds.toMutableList()
        if (party.size < 3 && heroId !in party) party.add(heroId)
        state = state.copy(selectedPartyIds = party, overlay = Overlay.NONE, inspectLockedHeroId = null)
        emitHaptic(HapticEvent.WIN)
        return true
    }

    fun changeAscension(delta: Int) {
        val next = (state.selectedAscension + delta).coerceIn(1, 4)
        state = state.copy(selectedAscension = next)
        emitHaptic(HapticEvent.LIGHT)
    }

    // ==============================================
    // 24-RECIPE DISCOVERY + PRE-RUN SHARED ITEM STASH (v25-v26)
    // ==============================================
    fun isRecipeDiscovered(recipeId: String): Boolean = recipeId in state.meta.discoveredRecipes

    fun getDiscoveredRecipeCount(): Int {
        val known = state.meta.discoveredRecipes.toSet()
        return ItemDatabase.ALCHEMY_RECIPES.count { it.id in known }
    }

    private fun markRecipeDiscovered(recipeId: String): Boolean {
        if (!ItemDatabase.CRAFTED_ITEMS.containsKey(recipeId)) return false
        if (recipeId in state.meta.discoveredRecipes) return false
        persistMeta(state.meta.copy(discoveredRecipes = state.meta.discoveredRecipes + recipeId))
        return true
    }

    private fun syncStashSelection(meta: MetaProgress, current: List<Int>): List<Int> {
        val cap = getMaxBagSlots(meta)
        val valid = current.filter { it in meta.itemVault.indices }.distinct().take(cap)
        return if (!stashTouched && valid.isEmpty() && meta.itemVault.isNotEmpty()) {
            defaultStashSelection(meta)
        } else valid
    }

    fun openItemStash(tab: String = "pack") {
        val synced = syncStashSelection(state.meta, state.stashSelectedIndices)
        state = state.copy(
            overlay = Overlay.ITEM_STASH,
            stashModalTab = tab,
            stashSelectedIndices = synced,
            stashCraftSel = emptyList(),
            lastCraftBanner = null
        )
        emitHaptic(HapticEvent.LIGHT)
    }

    fun setStashTab(tab: String) {
        state = state.copy(stashModalTab = tab, stashCraftSel = emptyList(), lastCraftBanner = null)
        emitHaptic(HapticEvent.LIGHT)
    }

    fun quickPickStashRecipe(i1: Int, i2: Int) {
        state = state.copy(stashModalTab = "craft", stashCraftSel = listOf(i1, i2), lastCraftBanner = null)
        emitHaptic(HapticEvent.LIGHT)
    }

    fun toggleStashPack(idx: Int) {
        if (idx !in state.meta.itemVault.indices) return
        stashTouched = true
        val cur = state.stashSelectedIndices.toMutableList()
        if (idx in cur) {
            cur.remove(idx)
            emitHaptic(HapticEvent.LIGHT)
        } else {
            if (cur.size >= getMaxBagSlots()) {
                feedback(t("กระเป๋าเต็ม!", "BAG FULL!"), 0xFFF59E0B)
                emitHaptic(HapticEvent.HEAVY)
                return
            }
            cur.add(idx)
            emitHaptic(HapticEvent.LIGHT)
        }
        state = state.copy(stashSelectedIndices = cur, lastCraftBanner = null)
    }

    fun autoPackStash() {
        stashTouched = true
        val cap = getMaxBagSlots()
        val picked = state.meta.itemVault.indices
            .sortedByDescending { state.meta.itemVault[it].tier }
            .take(cap)
        state = state.copy(stashSelectedIndices = picked, lastCraftBanner = null)
        emitHaptic(HapticEvent.SHIELD)
    }

    fun clearStashPack() {
        stashTouched = true
        state = state.copy(stashSelectedIndices = emptyList(), lastCraftBanner = null)
        emitHaptic(HapticEvent.LIGHT)
    }

    fun toggleStashCraftSlot(idx: Int) {
        val item = state.meta.itemVault.getOrNull(idx) ?: return
        if (item.tier >= 2) { emitHaptic(HapticEvent.HEAVY); return }
        val cur = state.stashCraftSel.toMutableList()
        if (idx in cur) cur.remove(idx)
        else if (cur.size < 2) cur.add(idx)
        else { cur.removeAt(0); cur.add(idx) }
        state = state.copy(stashCraftSel = cur, lastCraftBanner = null)
        emitHaptic(HapticEvent.LIGHT)
    }

    fun executeStashCraft(): Boolean {
        if (state.stashCraftSel.size != 2) return false
        val i1 = state.stashCraftSel[0]
        val i2 = state.stashCraftSel[1]
        if (i1 == i2) return false
        val vault = state.meta.itemVault.toMutableList()
        val a = vault.getOrNull(i1) ?: return false
        val b = vault.getOrNull(i2) ?: return false
        val res = ItemDatabase.getCraftResult(a, b) ?: return false

        val keepIdx = min(i1, i2)
        val remIdx = max(i1, i2)
        vault[keepIdx] = res
        vault.removeAt(remIdx)

        val nextSel = state.stashSelectedIndices
            .filter { it != i1 && it != i2 }
            .map { if (it > remIdx) it - 1 else it }
            .toMutableList()
        if (nextSel.size < getMaxBagSlots() && keepIdx !in nextSel) {
            nextSel.add(0, keepIdx)
            stashTouched = true
        }

        persistMeta(state.meta.copy(itemVault = vault))
        val isNew = markRecipeDiscovered(res.id)
        state = state.copy(
            stashCraftSel = emptyList(),
            stashSelectedIndices = nextSel,
            stashModalTab = "pack",
            lastCraftBanner = CraftBanner(a.icon, b.icon, res, isNew)
        )
        emitHaptic(HapticEvent.WIN)
        return true
    }

    fun salvageStashItem(idx: Int) {
        val vault = state.meta.itemVault.toMutableList()
        val item = vault.getOrNull(idx) ?: return
        val gain = if (item.tier >= 2) 5 else 2
        vault.removeAt(idx)
        val nextSel = state.stashSelectedIndices
            .filter { it != idx }
            .map { if (it > idx) it - 1 else it }
        persistMeta(state.meta.copy(itemVault = vault, shards = state.meta.shards + gain))
        state = state.copy(stashSelectedIndices = nextSel, stashCraftSel = emptyList(), lastCraftBanner = null)
        emitHaptic(HapticEvent.LIGHT)
    }

    private fun packLoadoutForRun(): List<PotionItem?> {
        val cap = getMaxBagSlots()
        val synced = syncStashSelection(state.meta, state.stashSelectedIndices)
        val vault = state.meta.itemVault.toMutableList()
        val slots = MutableList<PotionItem?>(cap) { null }
        val sortedDesc = synced.sortedDescending()
        val packed = mutableListOf<PotionItem>()
        for (idx in synced) {
            vault.getOrNull(idx)?.let { packed.add(it.copy()) }
        }
        for (idx in sortedDesc) {
            if (idx in vault.indices) vault.removeAt(idx)
        }
        packed.take(cap).forEachIndexed { i, it -> slots[i] = it }
        if (packed.isNotEmpty()) {
            persistMeta(state.meta.copy(itemVault = vault))
            state = state.copy(stashSelectedIndices = syncStashSelection(state.meta, emptyList()))
        }
        return slots
    }

    fun extractRunItemsToStash(bonusRandomItem: Boolean = false): Int {
        val remaining = state.potions.filterNotNull().map { it.copy() }.toMutableList()
        if (bonusRandomItem) {
            remaining.add(ItemDatabase.BASE_ITEMS[rng.nextInt(ItemDatabase.BASE_ITEMS.size)].copy())
        }
        if (remaining.isEmpty()) return 0
        val newVault = state.meta.itemVault + remaining
        persistMeta(state.meta.copy(itemVault = newVault))
        state = state.copy(
            potions = List(getMaxBagSlots()) { null },
            extractedItemsCount = remaining.size
        )
        return remaining.size
    }

    fun extractEarlyAndReturnHome() {
        val count = extractRunItemsToStash(bonusRandomItem = false)
        clearSavedRun()
        openHome()
        if (count > 0) feedback(t("นำไอเทมออก $count ชิ้น!", "Extracted $count item(s)!"), 0xFF34D399)
        emitHaptic(HapticEvent.WIN)
    }

    // ==============================================
    // STATS, CARDS, SYNERGIES & LAUNCH RUN
    // ==============================================
    fun heroStats(hero: HeroState, meta: MetaProgress = state.meta, relics: List<BossRelic> = state.relics): HeroStats {
        val gearList = listOf(hero.weapon, hero.armor, hero.boots)
        val affixes = gearList.flatMap { it.affixes }
        fun sumAffix(key: String) = affixes.filter { it.key == key }.sumOf { it.value }

        val atkPct = meta.talents.atkPct * 8 + sumAffix("atkPct")
        val hpPct = meta.talents.hpPct * 10 + sumAffix("hpPct")
        val spdPct = meta.talents.spdPct * 5

        val relicHp = if (relics.any { it.id == "bossVital" }) 12 else 0
        val relicAtk = if (relics.any { it.id == "bossMight" }) 4 else 0
        val relicSpd = if (relics.any { it.id == "bossWind" }) 24 else 0

        val rawHp = hero.baseHp + (hero.level - 1) * 4 + gearList.sumOf { it.hp } + meta.talents.vitality * 5 + relicHp
        val rawAtk = hero.baseAtk + (hero.level - 1) + gearList.sumOf { it.atk } + meta.talents.might + relicAtk
        val rawSpd = hero.baseSpd + gearList.sumOf { it.spd } + meta.talents.speed * 6 + relicSpd + sumAffix("spdFlat")
        val blk = gearList.sumOf { it.blk }

        return HeroStats(
            maxHp = max(10, (rawHp * (1.0 + hpPct / 100.0)).roundToInt()),
            atk = max(1, (rawAtk * (1.0 + atkPct / 100.0)).roundToInt()),
            spd = max(40, (rawSpd * (1.0 + spdPct / 100.0)).roundToInt()),
            blk = blk,
            crit = (6 + sumAffix("crit")).coerceAtMost(85),
            startShield = sumAffix("startShield"),
            parryBonus = sumAffix("parryDmg"),
            goldPct = sumAffix("goldPct"),
            startEp = sumAffix("startEp")
        )
    }

    fun getHeroAggroPct(hero: HeroState): Int {
        val living = state.party.filter { it.isAlive }
        val total = living.sumOf { it.effectiveAggro() }.coerceAtLeast(1)
        return if (!hero.isAlive) 0 else ((hero.effectiveAggro() * 100.0) / total).roundToInt()
    }

    fun createCardInstance(templateId: String, upgraded: Boolean = false): CardInstance {
        val tmpl = CardDatabase.BY_ID[templateId] ?: CardDatabase.ALL.first()
        val valBonus = if (upgraded) (if (tmpl.type == CardType.ATTACK) 3 else 2) else 0
        return CardInstance(
            uid = nextCardUid++,
            id = tmpl.id,
            ownerHeroId = tmpl.ownerHeroId,
            neutral = tmpl.neutral,
            elem = tmpl.elem,
            rarity = tmpl.rarity,
            name = tmpl.nameTh,
            nameEn = tmpl.nameEn,
            cost = tmpl.cost,
            type = tmpl.type,
            value = tmpl.value + valBonus,
            breakDmg = tmpl.breakDmg,
            targetAlly = tmpl.targetAlly,
            canTargetDead = tmpl.canTargetDead,
            upgraded = upgraded
        )
    }

    private fun buildHero(heroId: String): HeroState {
        val tmpl = HeroDatabase.BY_ID[heroId] ?: HeroDatabase.ALL.first()
        val loadout = state.meta.heroGear[heroId] ?: GearDatabase.starterLoadout { nextGearUid++ }
        val base = HeroState(
            id = tmpl.id,
            name = tmpl.nameTh,
            nameEn = tmpl.nameEn,
            elem = tmpl.elem,
            baseHp = tmpl.hp,
            baseAtk = tmpl.atk,
            baseSpd = tmpl.spd,
            baseAggro = tmpl.baseAggro,
            hp = tmpl.hp,
            egoCost = tmpl.egoCost,
            egoName = tmpl.egoNameTh,
            egoNameEn = tmpl.egoNameEn,
            egoDesc = tmpl.egoDescTh,
            egoDescEn = tmpl.egoDescEn,
            weapon = loadout.weapon,
            armor = loadout.armor,
            boots = loadout.boots,
            deck = tmpl.starterDeck.map { createCardInstance(it) }
        )
        val fullHp = heroStats(base, state.meta, emptyList()).maxHp
        return base.copy(hp = fullHp)
    }

    private fun computeSynergies(party: List<HeroState>): List<String> {
        val out = mutableListOf<String>()
        val ids = party.map { it.id }.toSet()
        if (party.count { it.elem == Element.FIRE } >= 2) out.add(t("🔥เปลวเพลิง+2", "🔥Blaze+2"))
        if (party.count { it.elem == Element.LIGHT } >= 2) out.add(t("✨แสงสว่าง+1EP", "✨Radiant+1EP"))
        if (party.count { it.elem == Element.VOLT } >= 2) out.add(t("⚡ความเร็ว+8", "⚡Volt+8SPD"))
        if ("ironclad" in ids && "bard" in ids) out.add(t("⚜️แนวหน้าทอง", "⚜️Golden Guard"))
        if ("venom" in ids && "pyro" in ids) out.add(t("🌋พิษเพลิง", "🌋Toxic Flame"))
        return out
    }

    fun launchRun() {
        if (state.selectedPartyIds.size != 3) return
        val party = state.selectedPartyIds.map { buildHero(it) }
        val potions = packLoadoutForRun()
        val startGold = 30 + state.meta.talents.greed * 12
        state = state.copy(
            screen = Screen.BATTLE,
            overlay = Overlay.NONE,
            isFarmRun = false,
            farmStreak = 0,
            ascension = state.selectedAscension,
            floor = 1,
            maxFloors = 15,
            endless = false,
            gold = startGold,
            elitesKilled = 0,
            maxAp = 2,
            cardsPerTurn = 4,
            ep = 1,
            maxEp = 20,
            egoTier = 1,
            egoUsedThisTurn = false,
            party = party,
            bag = state.meta.gearVault,
            potions = potions,
            relics = emptyList(),
            synergies = computeSynergies(party),
            battleLog = emptyList(),
            extractedItemsCount = 0
        )
        startBattle(RoomType.NORMAL)
    }

    fun launchFarmRun(tier: Int) {
        if (state.selectedPartyIds.size != 3) return
        val spec = GearDatabase.farmTier(tier)
        val party = state.selectedPartyIds.map { buildHero(it) }
        val potions = packLoadoutForRun()
        state = state.copy(
            screen = Screen.BATTLE,
            overlay = Overlay.NONE,
            isFarmRun = true,
            farmTier = spec.tier,
            ascension = 2,
            floor = 1,
            maxFloors = 1,
            endless = false,
            gold = 0,
            elitesKilled = 0,
            maxAp = 2,
            cardsPerTurn = 4,
            ep = 2,
            maxEp = 20,
            egoTier = 1,
            egoUsedThisTurn = false,
            party = party,
            bag = state.meta.gearVault,
            potions = potions,
            relics = emptyList(),
            synergies = computeSynergies(party),
            battleLog = emptyList(),
            extractedItemsCount = 0
        )
        startBattle(RoomType.ELITE)
    }

    fun resumeSavedRun() {
        val run = savedRun ?: return
        val relics = run.relicIds.mapNotNull { EnemyDatabase.BOSS_RELIC_BY_ID[it] }
        val cap = getMaxBagSlots()
        val pots = MutableList<PotionItem?>(cap) { i -> run.potions.getOrNull(i) }
        state = state.copy(
            screen = Screen.PATH,
            overlay = Overlay.NONE,
            isFarmRun = false,
            ascension = run.ascension,
            floor = run.floor,
            endless = run.endless,
            gold = run.gold,
            elitesKilled = run.elitesKilled,
            maxAp = run.maxAp,
            cardsPerTurn = run.cardsPerTurn,
            party = run.party,
            bag = run.bag,
            potions = pots,
            relics = relics,
            synergies = computeSynergies(run.party),
            hasSavedRun = true,
            savedRunFloor = run.floor
        )
        nextFloorChoice()
    }

    private fun saveActiveRun() {
        if (state.isFarmRun || state.party.isEmpty()) return
        val run = RunSaveData(
            ascension = state.ascension,
            floor = state.floor,
            endless = state.endless,
            gold = state.gold,
            elitesKilled = state.elitesKilled,
            maxAp = state.maxAp,
            cardsPerTurn = state.cardsPerTurn,
            party = state.party,
            bag = state.bag,
            potions = state.potions,
            relicIds = state.relics.map { it.id }
        )
        savedRun = run
        state = state.copy(hasSavedRun = true, savedRunFloor = run.floor)
        onPersistRun(run)
    }

    private fun clearSavedRun() {
        savedRun = null
        state = state.copy(hasSavedRun = false)
        onPersistRun(null)
    }

    private fun syncPartyGearToMeta() {
        val map = state.meta.heroGear.toMutableMap()
        state.party.forEach { h -> map[h.id] = HeroGearLoadout(h.weapon, h.armor, h.boots) }
        persistMeta(state.meta.copy(heroGear = map, gearVault = state.bag))
    }

    fun getAct(floor: Int = state.floor): Int = if (state.isFarmRun) {
        GearDatabase.farmTier(state.farmTier).act
    } else when {
        floor <= 5 -> 1
        floor <= 10 -> 2
        else -> 3
    }

    // ==============================================
    // BATTLE SETUP (UP TO 6 ROLE-BASED ENEMIES!)
    // ==============================================
    private fun spawnEnemy(templateId: String, hpMult: Double, atkAdd: Int, spdAdd: Int, blockAdd: Int, tenAdd: Int): EnemyState {
        val tmpl = EnemyDatabase.BY_ID[templateId] ?: EnemyDatabase.ALL.first()
        val hp = max(12, (tmpl.baseHp * hpMult).roundToInt())
        val spd = max(60, tmpl.spd + spdAdd)
        val ten = (tmpl.tenacity + tenAdd).coerceAtLeast(1)
        val scaledPattern = tmpl.pattern.map { p ->
            p.copy(
                damage = if (p.damage > 0) p.damage + atkAdd else 0,
                block = if (p.block > 0) p.block + blockAdd else 0
            )
        }
        return EnemyState(
            uid = nextEnemyUid++,
            templateId = tmpl.id,
            name = tmpl.nameTh,
            nameEn = tmpl.nameEn,
            role = tmpl.role,
            hp = hp,
            maxHp = hp,
            block = blockAdd / 2,
            spd = spd,
            av = 10000.0 / spd,
            tenacity = ten,
            maxTenacity = ten,
            weak = tmpl.weak,
            gold = tmpl.gold,
            elite = tmpl.elite,
            boss = tmpl.boss,
            pattern = scaledPattern
        )
    }

    private fun buildEncounter(roomType: RoomType): List<EnemyState> {
        val act = getAct()
        val hpM: Double
        val aAdd: Int
        val sAdd: Int
        val bAdd: Int
        val tAdd: Int
        if (state.isFarmRun) {
            val f = GearDatabase.farmTier(state.farmTier)
            val streakMult = 1.0 + state.farmStreak * 0.12
            hpM = f.hpMult * streakMult
            aAdd = f.atkAdd
            sAdd = f.spdAdd
            bAdd = f.blockAdd
            tAdd = f.tenAdd
        } else {
            val d = EnemyDatabase.difficulty(state.ascension)
            val floorScale = 1.0 + (state.floor - 1) * 0.08 + if (state.endless) (state.floor - 15) * 0.18 else 0.0
            hpM = d.hpMult * floorScale
            aAdd = d.atkAdd + (state.floor - 1) / 3
            sAdd = d.spdAdd
            bAdd = d.blockAdd
            tAdd = d.tenAdd
        }

        val ids: List<String> = when {
            state.isFarmRun -> when (state.farmTier) {
                1 -> listOf("goblinShield", "goblinShaman", "wolf")
                2 -> listOf("gargoyle", "flamePriest", "warDrummer", "assassin")
                3 -> listOf("golem", "flamePriest", "mechFactory", "assassin")
                4 -> listOf("darkPaladin", "darkPriest", "chronoHerald", "drake")
                else -> listOf("wraith", "darkPaladin", "darkPriest", "chronoHerald", "necromancer")
            }
            roomType == RoomType.BOSS -> when (act) {
                1 -> listOf("boss1", "goblinShaman", "goblinBanner")
                2 -> listOf("boss2", "mechFactory", "warDrummer")
                else -> listOf("boss3", "darkPaladin", "darkPriest", "chronoHerald")
            }
            roomType == RoomType.ELITE -> when (act) {
                1 -> listOf("bramble", "goblinShaman", "wolf", "spider")
                2 -> listOf("golem", "flamePriest", "warDrummer", "assassin")
                else -> listOf("wraith", "darkPaladin", "darkPriest", "drake")
            }
            else -> when (act) {
                1 -> listOf(
                    listOf("goblinShield", "goblinShaman", "wolf"),
                    listOf("goblinBanner", "slimeMother", "spider"),
                    listOf("goblinShield", "goblinBanner", "wolf", "spider")
                )[rng.nextInt(3)]
                2 -> listOf(
                    listOf("gargoyle", "flamePriest", "assassin"),
                    listOf("gargoyle", "warDrummer", "mechFactory", "assassin"),
                    listOf("flamePriest", "warDrummer", "assassin", "miniDrone")
                )[rng.nextInt(3)]
                else -> listOf(
                    listOf("darkPaladin", "darkPriest", "drake"),
                    listOf("darkPaladin", "chronoHerald", "necromancer", "drake"),
                    listOf("darkPriest", "chronoHerald", "drake", "shadowImp", "shadowImp")
                )[rng.nextInt(3)]
            }
        }
        return ids.take(MAX_ENEMIES).map { spawnEnemy(it, hpM, aAdd, sAdd, bAdd, tAdd) }
    }

    fun startBattle(roomType: RoomType) {
        val enemies = buildEncounter(roomType)
        val hasShieldRelic = state.relics.any { it.id == "bossShield" }
        val fortressShield = state.meta.talents.fortress * 4 + if (hasShieldRelic) 14 else 0
        var startEp = 1 + state.party.sumOf { heroStats(it).startEp }
        if (state.party.count { it.elem == Element.LIGHT } >= 2) startEp += 1

        val preparedParty = state.party.map { h ->
            val st = heroStats(h)
            val initShield = fortressShield + st.startShield + if (h.id == "ironclad") 6 else 0
            val initThorns = (if (h.id == "ironclad") 2 else 0) + if (hasShieldRelic) 3 else 0
            h.copy(
                drawPile = h.deck.shuffled(rng),
                discardPile = emptyList(),
                av = 10000.0 / st.spd,
                nextTurnBoost = 0.0,
                shield = if (h.isAlive) initShield else 0,
                tempStr = 0,
                thorns = if (h.isAlive) initThorns else 0,
                parryCount = 0,
                parryDmg = 0,
                aggroBonus = 0,
                aggroTurns = 0,
                doubleCast = 0,
                turretPower = 0
            )
        }

        state = state.copy(
            screen = Screen.BATTLE,
            overlay = Overlay.NONE,
            party = preparedParty,
            enemies = enemies,
            hand = emptyList(),
            targetEnemyIdx = 0,
            ep = min(state.maxEp, startEp),
            egoTier = 1,
            egoUsedThisTurn = false,
            inlineAllyPickHandIdx = -1,
            inlineAllyPickCard = null,
            actingEnemyIdx = -1,
            enemyTelegraphTargetIdx = -1,
            enemyTelegraphText = null,
            lastHitHeroIndices = emptySet(),
            lastHitHeroMap = emptyMap(),
            lastHitHeroBadge = null,
            lastHitEnemyIndices = emptySet(),
            lastHitEnemyBadge = null,
            blockedTauntEnemyIdx = -1
        )
        advanceTimelineToNextActor()
        saveActiveRun()
    }

    private fun computeTurnQueue(): List<TurnQueueEntry> {
        data class Sim(val isHero: Boolean, val idx: Int, val id: String, val name: String, val spd: Int, var av: Double)
        val sims = mutableListOf<Sim>()
        state.party.forEachIndexed { i, h ->
            if (h.isAlive) sims.add(Sim(true, i, h.id, h.displayName(lang()), heroStats(h).spd, h.av))
        }
        state.enemies.forEachIndexed { i, e ->
            if (e.hp > 0) sims.add(Sim(false, i, e.templateId, e.displayName(lang()), e.spd, e.av))
        }
        if (sims.isEmpty()) return emptyList()
        val out = mutableListOf<TurnQueueEntry>()
        repeat(6) { step ->
            val next = sims.minByOrNull { it.av } ?: return@repeat
            val dt = next.av
            sims.forEach { it.av = max(0.0, it.av - dt) }
            out.add(TurnQueueEntry(next.isHero, next.idx, next.id, next.name, next.spd, step == 0))
            next.av = 10000.0 / next.spd.coerceAtLeast(30)
        }
        return out
    }

    private fun advanceTimelineToNextActor(): Boolean {
        if (checkBattleOver()) return false
        val livingHeroes = state.party.withIndex().filter { it.value.isAlive }
        val livingEnemies = state.enemies.withIndex().filter { it.value.hp > 0 }
        if (livingHeroes.isEmpty() || livingEnemies.isEmpty()) return false

        val minHero = livingHeroes.minByOrNull { it.value.av }!!
        val minEnemy = livingEnemies.minByOrNull { it.value.av }!!
        val dt = min(minHero.value.av, minEnemy.value.av)

        val advParty = state.party.map { if (it.isAlive) it.copy(av = max(0.0, it.av - dt)) else it }
        val advEnemies = state.enemies.map { if (it.hp > 0) it.copy(av = max(0.0, it.av - dt)) else it }
        state = state.copy(party = advParty, enemies = advEnemies)

        return if (minHero.value.av <= minEnemy.value.av) {
            startHeroTurn(minHero.index)
            false
        } else {
            startEnemyTurn(minEnemy.index)
            true
        }
    }

    private fun startHeroTurn(heroIdx: Int) {
        val party = state.party.toMutableList()
        val h = party[heroIdx]
        val nextAggroTurns = if (h.aggroTurns > 0) h.aggroTurns - 1 else 0
        val nextAggroBonus = if (nextAggroTurns > 0) h.aggroBonus else 0
        val keptShield = (h.shield * 0.5).toInt()
        party[heroIdx] = h.copy(shield = keptShield, aggroTurns = nextAggroTurns, aggroBonus = nextAggroBonus)

        state = state.copy(
            party = party,
            isPlayerTurn = true,
            activeHeroIdx = heroIdx,
            actingEnemyIdx = -1,
            enemyTelegraphTargetIdx = -1,
            enemyTelegraphText = null,
            ap = state.maxAp,
            egoUsedThisTurn = false,
            hand = emptyList(),
            inlineAllyPickHandIdx = -1,
            inlineAllyPickCard = null
        )
        drawHeroCards(heroIdx, state.cardsPerTurn)
        ensureValidTarget()
        state = state.copy(turnQueue = computeTurnQueue())
    }

    private fun drawHeroCards(heroIdx: Int, count: Int) {
        val party = state.party.toMutableList()
        var h = party.getOrNull(heroIdx) ?: return
        val hand = state.hand.toMutableList()
        var draw = h.drawPile.toMutableList()
        var disc = h.discardPile.toMutableList()
        repeat(count) {
            if (hand.size >= 7) return@repeat
            if (draw.isEmpty() && disc.isNotEmpty()) {
                draw = disc.shuffled(rng).toMutableList()
                disc = mutableListOf()
            }
            if (draw.isNotEmpty()) {
                var c = draw.removeAt(0)
                if (!c.evolved && !c.epiphanyLit && rng.nextDouble() < 0.08) {
                    c = c.copy(epiphanyLit = true)
                }
                hand.add(c)
            }
        }
        h = h.copy(drawPile = draw, discardPile = disc)
        party[heroIdx] = h
        state = state.copy(party = party, hand = hand)
    }

    // ==============================================
    // TAUNT ENFORCEMENT & TARGETING
    // ==============================================
    fun activeTauntEnemyIndex(): Int = state.enemies.indexOfFirst { it.hp > 0 && it.tauntTurns > 0 }

    private fun ensureValidTarget() {
        val tauntIdx = activeTauntEnemyIndex()
        if (tauntIdx >= 0) {
            state = state.copy(targetEnemyIdx = tauntIdx)
            return
        }
        val cur = state.enemies.getOrNull(state.targetEnemyIdx)
        if (cur == null || cur.hp <= 0) {
            val first = state.enemies.indexOfFirst { it.hp > 0 }
            if (first >= 0) state = state.copy(targetEnemyIdx = first)
        }
    }

    fun selectTargetEnemy(idx: Int) {
        val e = state.enemies.getOrNull(idx) ?: return
        if (e.hp <= 0) return
        val tauntIdx = activeTauntEnemyIndex()
        if (tauntIdx >= 0 && tauntIdx != idx) {
            val taunter = state.enemies[tauntIdx]
            state = state.copy(targetEnemyIdx = tauntIdx, blockedTauntEnemyIdx = idx)
            feedback(t("🛡️ โดนยั่วยุโดย ${taunter.displayName(lang())}!", "🛡️ TAUNTED by ${taunter.displayName(lang())}!"), 0xFFFACC15)
            emitHaptic(HapticEvent.HEAVY)
            return
        }
        state = state.copy(targetEnemyIdx = idx, blockedTauntEnemyIdx = -1)
        emitHaptic(HapticEvent.LIGHT)
    }

    fun clearCombatFlashes() {
        state = state.copy(
            lastHitEnemyIndices = emptySet(),
            lastHitEnemyBadge = null,
            lastHitHeroIndices = emptySet(),
            lastHitHeroMap = emptyMap(),
            lastHitHeroBadge = null,
            blockedTauntEnemyIdx = -1
        )
    }

    // ==============================================
    // CARD DAMAGE CALCULATION (WITH TOTAL IN PARENS!)
    // ==============================================
    fun calcCardDmg(card: CardInstance, baseOverride: Int? = null): Int {
        val h = state.party.getOrNull(state.activeHeroIdx) ?: return card.value
        val st = heroStats(h)
        var base = (baseOverride ?: card.value) + st.atk + h.tempStr + card.bonusVal
        if (h.elem == Element.FIRE && state.party.count { it.elem == Element.FIRE } >= 2) base += 2
        val target = state.enemies.getOrNull(state.targetEnemyIdx)
        if (target != null && target.hp > 0) {
            if (target.broken) base = (base * 1.45).roundToInt()
            if (target.vulnerable > 0) base = (base * 1.35).roundToInt()
        }
        return max(1, base)
    }

    fun cardHeroLabel(card: CardInstance): String {
        val tmpl = CardDatabase.BY_ID[card.id] ?: return "${card.value}"
        val d = calcCardDmg(card)
        val livingEnemies = state.enemies.count { it.hp > 0 }.coerceAtLeast(1)
        return when (tmpl.effect) {
            CardEffectKind.DOUBLE_SHOT -> "⚔️$d×2 (${d * 2})"
            CardEffectKind.DRONE_BARRAGE -> {
                val h = state.party.getOrNull(state.activeHeroIdx)
                val per = d + (h?.turretPower ?: 0)
                "🔥$per×2 (${per * 2 * livingEnemies})"
            }
            CardEffectKind.FIREBALL_AOE, CardEffectKind.VENOM_MIST_AOE, CardEffectKind.RADIANT_NOVA,
            CardEffectKind.SNARE_DELAY_AOE, CardEffectKind.SANGUINE_NOVA, CardEffectKind.FROST_NOVA_DELAY,
            CardEffectKind.EMP_SHOCK, CardEffectKind.VOID_SLASH_AOE, CardEffectKind.NEUTRAL_OVERLOAD_BURST,
            CardEffectKind.INFERNO_DETONATE -> {
                val total = d * livingEnemies
                if (livingEnemies > 1) "${card.elem.icon}$d ALL ($total)" else "${card.elem.icon}$d"
            }
            CardEffectKind.SHIELD_SLAM -> {
                val h = state.party.getOrNull(state.activeHeroIdx)
                val tot = d + (h?.shield ?: 0)
                "⚔️$tot (${tot})"
            }
            CardEffectKind.IRON_PARRY, CardEffectKind.BARD_GUARDIAN_BALLAD, CardEffectKind.NEUTRAL_PARRY_GUARD -> "PARRY×1 ($d)"
            CardEffectKind.NEUTRAL_PERFECT_COUNTER -> "PARRY×2 ($d)"
            CardEffectKind.BARD_WAR_ANTHEM -> "✨${calcCardDmg(card, 2)} • 💪+${card.value}"
            CardEffectKind.BARD_AEGIS_HYMN -> "🛡️+${card.value}"
            CardEffectKind.BARD_TEMPO_CHORUS -> "⏩+${min(60, card.value)}% • ×2"
            CardEffectKind.BARD_RADIANT_CHORD -> "❤️+${card.value} • 🛡️10"
            else -> when (card.type) {
                CardType.ATTACK -> "${card.elem.icon}$d"
                CardType.POWER -> "⚡+${card.value}"
                CardType.SKILL -> if (card.targetAlly) "✨+${card.value}" else "🛡️+${card.value}"
            }
        }
    }

    // ==============================================
    // PLAY CARD + IN-PLACE ALLY PICKING
    // ==============================================
    fun playCard(handIdx: Int): Boolean {
        if (!state.isPlayerTurn || state.overlay != Overlay.NONE) return false
        val card = state.hand.getOrNull(handIdx) ?: return false
        if (card.cost > state.ap) {
            feedback(t("⚡ AP ไม่พอ!", "Not enough AP!"), 0xFFFB7185)
            emitHaptic(HapticEvent.HEAVY)
            return false
        }
        if (card.targetAlly) {
            state = state.copy(inlineAllyPickHandIdx = handIdx, inlineAllyPickCard = card)
            emitHaptic(HapticEvent.LIGHT)
            return true
        }
        return executePlayCard(handIdx, allyIdx = state.activeHeroIdx)
    }

    fun confirmInlineAllyPick(allyIdx: Int): Boolean {
        val hIdx = state.inlineAllyPickHandIdx
        val card = state.inlineAllyPickCard ?: return false
        val targetHero = state.party.getOrNull(allyIdx) ?: return false
        if (!card.canTargetDead && !targetHero.isAlive) {
            emitHaptic(HapticEvent.HEAVY)
            return false
        }
        state = state.copy(inlineAllyPickHandIdx = -1, inlineAllyPickCard = null)
        return executePlayCard(hIdx, allyIdx = allyIdx)
    }

    fun cancelInlineAllyPick() {
        state = state.copy(inlineAllyPickHandIdx = -1, inlineAllyPickCard = null)
        emitHaptic(HapticEvent.LIGHT)
    }

    private fun executePlayCard(handIdx: Int, allyIdx: Int): Boolean {
        val card = state.hand.getOrNull(handIdx) ?: return false
        if (card.cost > state.ap) return false
        ensureValidTarget()

        val hand = state.hand.toMutableList()
        hand.removeAt(handIdx)
        val party = state.party.toMutableList()
        val actorIdx = state.activeHeroIdx
        val actor = party[actorIdx]
        val casts = if (actor.doubleCast > 0) 2 else 1
        val nextDouble = max(0, actor.doubleCast - 1)
        party[actorIdx] = actor.copy(
            discardPile = actor.discardPile + card.copy(epiphanyLit = false),
            doubleCast = nextDouble
        )
        state = state.copy(
            party = party,
            hand = hand,
            ap = state.ap - card.cost,
            ep = min(state.maxEp, state.ep + 1 + card.epBonus),
            lastHitEnemyIndices = emptySet(),
            lastHitEnemyBadge = null
        )

        repeat(casts) {
            resolveCardEffect(card, actorIdx, allyIdx)
            // Turret auto follow-up!
            val turret = state.party.getOrNull(actorIdx)?.turretPower ?: 0
            if (turret > 0) {
                ensureValidTarget()
                applyDamageAndBreak(state.targetEnemyIdx, card, turret, 0, ignoreWeak = false)
            }
        }
        if (card.drawBonus > 0) drawHeroCards(actorIdx, card.drawBonus)

        if (card.epiphanyLit && !card.evolved && !checkBattleOver()) {
            openEpiphanyOverlay(actorIdx, card)
            return true
        }

        if (!checkBattleOver()) {
            ensureValidTarget()
            state = state.copy(turnQueue = computeTurnQueue())
        }
        return true
    }

    private fun updateHero(idx: Int, fn: (HeroState) -> HeroState) {
        val p = state.party.toMutableList()
        val cur = p.getOrNull(idx) ?: return
        p[idx] = fn(cur)
        state = state.copy(party = p)
    }

    private fun gainHeroShield(idx: Int, amount: Int) {
        val h = state.party.getOrNull(idx) ?: return
        if (!h.isAlive) return
        val blkBonus = heroStats(h).blk
        updateHero(idx) { it.copy(shield = it.shield + amount + blkBonus) }
    }

    private fun gainAllHeroesShield(amount: Int) {
        state.party.indices.forEach { i -> if (state.party[i].isAlive) gainHeroShield(i, amount) }
    }

    private fun gainHeroStr(idx: Int, amount: Int) {
        if (state.party.getOrNull(idx)?.isAlive == true) {
            updateHero(idx) { it.copy(tempStr = it.tempStr + amount) }
        }
    }

    private fun gainAllHeroesStr(amount: Int) {
        state.party.indices.forEach { i -> gainHeroStr(i, amount) }
    }

    private fun gainHeroAggro(idx: Int, bonus: Int, turns: Int = 2) {
        if (state.party.getOrNull(idx)?.isAlive == true) {
            updateHero(idx) { it.copy(aggroBonus = max(it.aggroBonus, bonus), aggroTurns = max(it.aggroTurns, turns)) }
        }
    }

    private fun gainHeroParry(idx: Int, count: Int, baseDmg: Int, aggroBonus: Int = 0) {
        val h = state.party.getOrNull(idx) ?: return
        if (!h.isAlive) return
        val pBonus = heroStats(h).parryBonus
        updateHero(idx) {
            it.copy(
                parryCount = it.parryCount + count,
                parryDmg = max(it.parryDmg, baseDmg + pBonus),
                aggroBonus = if (aggroBonus > 0) max(it.aggroBonus, aggroBonus) else it.aggroBonus,
                aggroTurns = if (aggroBonus > 0) max(it.aggroTurns, 2) else it.aggroTurns
            )
        }
    }

    private fun healOrReviveHero(idx: Int, amount: Int, reviveRatio: Double = 0.0) {
        val h = state.party.getOrNull(idx) ?: return
        val mx = heroStats(h).maxHp
        val newHp = if (!h.isAlive) {
            if (reviveRatio > 0.0) max(1, (mx * reviveRatio).roundToInt()) else min(mx, max(1, amount))
        } else min(mx, h.hp + amount)
        updateHero(idx) { it.copy(hp = newHp) }
    }

    private fun healAndReviveAll(amount: Int) {
        state.party.indices.forEach { i -> healOrReviveHero(i, amount) }
    }

    private fun advanceHeroTurn(idx: Int, pct: Int) {
        val h = state.party.getOrNull(idx) ?: return
        if (!h.isAlive) return
        val cut = (10000.0 / heroStats(h).spd) * (pct / 100.0)
        updateHero(idx) { it.copy(av = max(0.0, it.av - cut)) }
    }

    private fun delayEnemyTurn(idx: Int, pct: Int) {
        val es = state.enemies.toMutableList()
        val e = es.getOrNull(idx) ?: return
        if (e.hp <= 0) return
        val push = (10000.0 / e.spd) * (pct / 100.0)
        es[idx] = e.copy(av = e.av + push)
        state = state.copy(enemies = es)
    }

    private fun applyDamageAndBreak(enemyIdx: Int, card: CardInstance, rawDmg: Int, breakPower: Int, ignoreWeak: Boolean = false) {
        val es = state.enemies.toMutableList()
        val e = es.getOrNull(enemyIdx) ?: return
        if (e.hp <= 0) return
        val actor = state.party.getOrNull(state.activeHeroIdx)
        val critChance = (actor?.let { heroStats(it).crit } ?: 6) / 100.0
        val crit = rng.nextDouble() < critChance
        var dmg = if (crit) (rawDmg * 1.30).roundToInt() else rawDmg
        var blk = e.block
        if (blk > 0) {
            val absorbed = min(blk, dmg)
            blk -= absorbed
            dmg -= absorbed
        }
        val newHp = max(0, e.hp - dmg)
        var newTen = e.tenacity
        var newBroken = e.broken
        var newTaunt = e.tauntTurns
        var badge = if (crit) "💥-$dmg!" else "-$dmg"

        val effElem = if (card.neutral && actor != null) actor.elem else card.elem
        if (newHp > 0 && breakPower > 0 && !newBroken && (ignoreWeak || effElem in e.weak)) {
            newTen = max(0, newTen - breakPower)
            if (newTen == 0) {
                newBroken = true
                newTaunt = 0 // Breaking cancels Taunt!
                badge = "BREAK!"
                val m = state.meta
                persistMeta(m.copy(stats = m.stats.copy(totalBreaks = m.stats.totalBreaks + 1)))
                emitHaptic(HapticEvent.HEAVY)
                addLog(t("เกราะแตก! ${e.displayName(lang())} ชะงัก!", "BROKE ${e.displayName(lang())}!"), false)
            }
        }
        es[enemyIdx] = e.copy(
            hp = newHp,
            block = blk,
            tenacity = newTen,
            broken = newBroken,
            tauntTurns = newTaunt,
            av = if (newBroken && !e.broken) e.av + (10000.0 / e.spd) * 0.40 else e.av
        )
        state = state.copy(
            enemies = es,
            lastHitEnemyIndices = state.lastHitEnemyIndices + enemyIdx,
            lastHitEnemyBadge = badge
        )
        if (newBroken && !e.broken) drawHeroCards(state.activeHeroIdx, 1)
        emitHaptic(HapticEvent.LIGHT)
    }

    private fun hitAllEnemies(card: CardInstance, rawDmg: Int, breakPower: Int, ignoreWeak: Boolean = false) {
        state.enemies.indices.forEach { i ->
            if (state.enemies[i].hp > 0) applyDamageAndBreak(i, card, rawDmg, breakPower, ignoreWeak)
        }
    }

    private fun resolveCardEffect(card: CardInstance, actorIdx: Int, allyIdx: Int) {
        val tmpl = CardDatabase.BY_ID[card.id] ?: return
        val dmg = calcCardDmg(card)
        val tIdx = state.targetEnemyIdx
        val actor = state.party[actorIdx]
        val allyName = state.party.getOrNull(allyIdx)?.displayName(lang()) ?: actor.displayName(lang())

        when (tmpl.effect) {
            CardEffectKind.STRIKE, CardEffectKind.VOLT_BREAK, CardEffectKind.ICE_LANCE -> {
                applyDamageAndBreak(tIdx, card, dmg, card.breakDmg)
            }
            CardEffectKind.SHIELD -> {
                gainHeroShield(actorIdx, card.value)
                gainHeroAggro(actorIdx, 240, 2)
                emitHaptic(HapticEvent.SHIELD)
            }
            CardEffectKind.IRON_PARRY -> {
                gainHeroParry(actorIdx, 1, card.value, 320)
                gainHeroShield(actorIdx, 4)
                emitHaptic(HapticEvent.SHIELD)
            }
            CardEffectKind.SHIELD_SLAM -> {
                applyDamageAndBreak(tIdx, card, dmg + actor.shield, card.breakDmg)
            }
            CardEffectKind.COUNTER_STANCE -> {
                gainHeroShield(actorIdx, card.value)
                updateHero(actorIdx) { it.copy(thorns = it.thorns + 5) }
                gainHeroAggro(actorIdx, 220, 2)
                emitHaptic(HapticEvent.SHIELD)
            }
            CardEffectKind.IRON_FORTRESS -> {
                gainAllHeroesShield(card.value)
                updateHero(actorIdx) { it.copy(thorns = it.thorns + 6) }
                healAndReviveAll(6)
                emitHaptic(HapticEvent.SHIELD)
            }
            // SUN BARD (5 Targeted Ally Buffs!)
            CardEffectKind.BARD_WAR_ANTHEM -> {
                applyDamageAndBreak(tIdx, card, calcCardDmg(card, 2), card.breakDmg)
                gainHeroStr(allyIdx, card.value)
                gainHeroShield(allyIdx, 6)
                addLog(t("${actor.displayName(lang())} บัพ $allyName (+${card.value} ATK)", "${actor.displayName(lang())} buffed $allyName (+${card.value} ATK)"))
            }
            CardEffectKind.BARD_AEGIS_HYMN -> {
                gainHeroShield(allyIdx, card.value)
                gainHeroAggro(allyIdx, 320, 2)
                emitHaptic(HapticEvent.SHIELD)
                addLog(t("กางโล่ $allyName (+${card.value} 🛡️)", "Shielded $allyName (+${card.value} 🛡️)"))
            }
            CardEffectKind.BARD_TEMPO_CHORUS -> {
                advanceHeroTurn(allyIdx, min(60, card.value))
                updateHero(allyIdx) { it.copy(doubleCast = it.doubleCast + 1) }
                addLog(t("เร่งเทิร์น $allyName + Echo ×2", "Hasted $allyName + Echo ×2"))
            }
            CardEffectKind.BARD_GUARDIAN_BALLAD -> {
                gainHeroParry(allyIdx, 1, card.value, 300)
                emitHaptic(HapticEvent.SHIELD)
                addLog(t("มอบ Parry ให้ $allyName", "Gave $allyName PARRY ×1"))
            }
            CardEffectKind.BARD_RADIANT_CHORD -> {
                healOrReviveHero(allyIdx, card.value)
                gainHeroShield(allyIdx, 10)
                gainHeroStr(allyIdx, 3)
                emitHaptic(HapticEvent.SHIELD)
                addLog(t("ฟื้นฟู $allyName (+${card.value} HP)", "Healed $allyName (+${card.value} HP)"))
            }
            // VENOM
            CardEffectKind.POISON_STRIKE -> {
                applyDamageAndBreak(tIdx, card, dmg, card.breakDmg)
                val es = state.enemies.toMutableList()
                es.getOrNull(tIdx)?.let { if (it.hp > 0) es[tIdx] = it.copy(poison = it.poison + 4) }
                state = state.copy(enemies = es)
            }
            CardEffectKind.HASTE_STRIKE -> {
                applyDamageAndBreak(tIdx, card, dmg, card.breakDmg)
                updateHero(actorIdx) { it.copy(nextTurnBoost = min(0.35, it.nextTurnBoost + 0.22)) }
            }
            CardEffectKind.CATALYST_POISON -> {
                val es = state.enemies.toMutableList()
                es.getOrNull(tIdx)?.let { if (it.hp > 0) es[tIdx] = it.copy(poison = (it.poison + 3) * 2) }
                state = state.copy(enemies = es)
            }
            CardEffectKind.VENOM_MIST_AOE -> {
                hitAllEnemies(card, dmg, card.breakDmg)
                state = state.copy(enemies = state.enemies.map { if (it.hp > 0) it.copy(poison = it.poison + 4) else it })
            }
            CardEffectKind.DETONATE_POISON -> {
                val p = state.enemies.getOrNull(tIdx)?.poison ?: 0
                applyDamageAndBreak(tIdx, card, dmg + p * 2, card.breakDmg)
            }
            // CHRONO
            CardEffectKind.TIME_DELAY_STRIKE -> {
                applyDamageAndBreak(tIdx, card, dmg, card.breakDmg)
                delayEnemyTurn(tIdx, 25)
            }
            CardEffectKind.ALLY_ADVANCE_SHIELD -> {
                advanceHeroTurn(allyIdx, min(40, card.value))
                gainHeroShield(allyIdx, 8)
            }
            CardEffectKind.TEMPO_OVERDRIVE -> {
                drawHeroCards(actorIdx, 2)
                updateHero(actorIdx) { it.copy(nextTurnBoost = min(0.35, it.nextTurnBoost + 0.22)) }
                state = state.copy(ep = min(state.maxEp, state.ep + 1))
            }
            CardEffectKind.CHRONO_SNIPE -> {
                val es = state.enemies.toMutableList()
                es.getOrNull(tIdx)?.let { es[tIdx] = it.copy(block = 0) }
                state = state.copy(enemies = es)
                applyDamageAndBreak(tIdx, card, dmg, card.breakDmg)
                delayEnemyTurn(tIdx, 22)
            }
            // CLERIC
            CardEffectKind.SMITE_LIGHT_HEAL -> {
                applyDamageAndBreak(tIdx, card, dmg, card.breakDmg)
                val lowIdx = state.party.withIndex().filter { it.value.isAlive }.minByOrNull { it.value.hp }?.index ?: actorIdx
                healOrReviveHero(lowIdx, 5)
            }
            CardEffectKind.HOLY_BARRIER_STRIKE -> {
                applyDamageAndBreak(tIdx, card, dmg, card.breakDmg)
                gainHeroShield(allyIdx, 8)
                state = state.copy(ep = min(state.maxEp, state.ep + 1))
            }
            CardEffectKind.LIGHT_HEAL_BUFF -> {
                healOrReviveHero(allyIdx, card.value)
                gainHeroStr(allyIdx, 2)
            }
            CardEffectKind.DIVINE_STRIKE_BUFF -> {
                applyDamageAndBreak(tIdx, card, dmg, card.breakDmg)
                gainAllHeroesStr(2)
            }
            CardEffectKind.RADIANT_NOVA -> {
                hitAllEnemies(card, dmg, card.breakDmg)
                healAndReviveAll(9)
            }
            // PYRO
            CardEffectKind.FIRE_SLASH -> {
                applyDamageAndBreak(tIdx, card, dmg, card.breakDmg)
                val es = state.enemies.toMutableList()
                es.getOrNull(tIdx)?.let { if (it.hp > 0) es[tIdx] = it.copy(burn = it.burn + 2) }
                state = state.copy(enemies = es)
            }
            CardEffectKind.FIREBALL_AOE -> {
                hitAllEnemies(card, dmg, card.breakDmg)
                state = state.copy(enemies = state.enemies.map { if (it.hp > 0) it.copy(burn = it.burn + 3) else it })
            }
            CardEffectKind.FLAME_POWER -> {
                gainAllHeroesStr(card.value)
                drawHeroCards(actorIdx, 1)
            }
            CardEffectKind.BURN_IGNITE -> {
                applyDamageAndBreak(tIdx, card, dmg, card.breakDmg)
                val es = state.enemies.toMutableList()
                es.getOrNull(tIdx)?.let { if (it.hp > 0) es[tIdx] = it.copy(burn = it.burn + 5) }
                state = state.copy(enemies = es)
            }
            CardEffectKind.INFERNO_DETONATE -> {
                state.enemies.indices.forEach { i ->
                    val e = state.enemies[i]
                    if (e.hp > 0) applyDamageAndBreak(i, card, dmg + e.burn * 2, card.breakDmg)
                }
            }
            // RANGER
            CardEffectKind.PIERCE_SHOT -> {
                val es = state.enemies.toMutableList()
                es.getOrNull(tIdx)?.let { es[tIdx] = it.copy(block = 0) }
                state = state.copy(enemies = es)
                applyDamageAndBreak(tIdx, card, dmg, card.breakDmg)
            }
            CardEffectKind.DOUBLE_SHOT -> {
                applyDamageAndBreak(tIdx, card, dmg, card.breakDmg)
                ensureValidTarget()
                applyDamageAndBreak(state.targetEnemyIdx, card, dmg, card.breakDmg)
            }
            CardEffectKind.SNARE_DELAY_AOE -> {
                hitAllEnemies(card, dmg, card.breakDmg)
                state.enemies.indices.forEach { i -> delayEnemyTurn(i, 22) }
                state = state.copy(enemies = state.enemies.map { if (it.hp > 0) it.copy(vulnerable = it.vulnerable + 1) else it })
            }
            CardEffectKind.MARK_PREY -> {
                applyDamageAndBreak(tIdx, card, dmg, card.breakDmg)
                val es = state.enemies.toMutableList()
                es.getOrNull(tIdx)?.let { if (it.hp > 0) es[tIdx] = it.copy(vulnerable = it.vulnerable + 2) }
                state = state.copy(enemies = es)
                drawHeroCards(actorIdx, 1)
            }
            CardEffectKind.HEADSHOT_EXECUTE -> {
                val e = state.enemies.getOrNull(tIdx)
                val mult = if (e != null && e.hp < e.maxHp * 0.45) 2 else 1
                applyDamageAndBreak(tIdx, card, dmg * mult, card.breakDmg)
            }
            // VAMPIRE
            CardEffectKind.BLOOD_DRAIN -> {
                applyDamageAndBreak(tIdx, card, dmg, card.breakDmg)
                healOrReviveHero(actorIdx, 7)
            }
            CardEffectKind.CRIMSON_PACT -> {
                updateHero(actorIdx) { it.copy(hp = max(1, it.hp - 4)) }
                gainAllHeroesStr(card.value)
                state = state.copy(ap = state.ap + 1)
                drawHeroCards(actorIdx, 1)
            }
            CardEffectKind.BLOOD_REVENGE -> {
                val missing = (heroStats(actor).maxHp - actor.hp).coerceAtLeast(0)
                applyDamageAndBreak(tIdx, card, dmg + missing, card.breakDmg)
            }
            CardEffectKind.SANGUINE_NOVA -> {
                hitAllEnemies(card, dmg, card.breakDmg)
                healAndReviveAll(7)
            }
            CardEffectKind.BLOOD_SHIELD -> {
                updateHero(actorIdx) { it.copy(hp = max(1, it.hp - 3)) }
                gainHeroShield(actorIdx, card.value)
            }
            // FROST
            CardEffectKind.FROST_NOVA_DELAY -> {
                hitAllEnemies(card, dmg, card.breakDmg)
                state.enemies.indices.forEach { i -> delayEnemyTurn(i, 22) }
            }
            CardEffectKind.SHATTER_BREAK_X2 -> {
                val broken = state.enemies.getOrNull(tIdx)?.broken == true
                applyDamageAndBreak(tIdx, card, if (broken) dmg * 2 else dmg, card.breakDmg)
            }
            CardEffectKind.GLACIAL_WALL -> {
                gainHeroShield(actorIdx, card.value)
                val es = state.enemies.toMutableList()
                es.getOrNull(tIdx)?.let { if (it.hp > 0) es[tIdx] = it.copy(weakened = it.weakened + 2) }
                state = state.copy(enemies = es)
            }
            CardEffectKind.ABSOLUTE_ZERO_BREAK -> {
                applyDamageAndBreak(tIdx, card, dmg, card.breakDmg, ignoreWeak = true)
                delayEnemyTurn(tIdx, 30)
            }
            // MECHA
            CardEffectKind.DEPLOY_TURRET -> {
                updateHero(actorIdx) { it.copy(turretPower = it.turretPower + card.value) }
            }
            CardEffectKind.PLASMA_SHOT_SHIELD -> {
                applyDamageAndBreak(tIdx, card, dmg, card.breakDmg)
                gainHeroShield(actorIdx, 5)
            }
            CardEffectKind.OVERCLOCK_DRAW -> {
                gainHeroShield(actorIdx, card.value)
                drawHeroCards(actorIdx, 1)
            }
            CardEffectKind.DRONE_BARRAGE -> {
                val per = dmg + actor.turretPower
                hitAllEnemies(card, per, card.breakDmg)
                hitAllEnemies(card, per, card.breakDmg)
            }
            CardEffectKind.EMP_SHOCK -> {
                hitAllEnemies(card, dmg, card.breakDmg)
                state = state.copy(enemies = state.enemies.map { if (it.hp > 0) it.copy(weakened = it.weakened + 2) else it })
            }
            // REAPER
            CardEffectKind.SOUL_REAP_KILL_BUFF -> {
                val wasAlive = (state.enemies.getOrNull(tIdx)?.hp ?: 0) > 0
                applyDamageAndBreak(tIdx, card, dmg, card.breakDmg)
                if (wasAlive && (state.enemies.getOrNull(tIdx)?.hp ?: 0) <= 0) gainAllHeroesStr(3)
            }
            CardEffectKind.VOID_SLASH_AOE -> {
                state = state.copy(enemies = state.enemies.map { it.copy(block = 0) })
                hitAllEnemies(card, dmg, card.breakDmg)
            }
            CardEffectKind.DARK_HARVEST_EP -> {
                state = state.copy(ep = min(state.maxEp, state.ep + card.value))
                drawHeroCards(actorIdx, 2)
            }
            CardEffectKind.SHADOW_STEP -> {
                applyDamageAndBreak(tIdx, card, dmg, card.breakDmg)
                updateHero(actorIdx) { it.copy(nextTurnBoost = min(0.35, it.nextTurnBoost + 0.25)) }
                gainHeroShield(actorIdx, 5)
            }
            CardEffectKind.DEATH_SENTENCE -> {
                val e = state.enemies.getOrNull(tIdx)
                val execDmg = if (e != null && e.hp <= e.maxHp * 0.25) e.hp + e.block + 99 else dmg
                applyDamageAndBreak(tIdx, card, execDmg, card.breakDmg)
            }
            // NEUTRAL (21)
            CardEffectKind.NEUTRAL_QUICK_STEP -> {
                applyDamageAndBreak(tIdx, card, dmg, card.breakDmg)
                updateHero(actorIdx) { it.copy(nextTurnBoost = min(0.35, it.nextTurnBoost + 0.25)) }
            }
            CardEffectKind.NEUTRAL_GUARD_WALL -> {
                gainHeroShield(actorIdx, card.value)
                healOrReviveHero(actorIdx, 4)
            }
            CardEffectKind.NEUTRAL_FIRST_AID -> healOrReviveHero(allyIdx, card.value)
            CardEffectKind.NEUTRAL_TACTICAL_DRAW -> {
                drawHeroCards(actorIdx, card.value)
                gainHeroShield(actorIdx, 5)
            }
            CardEffectKind.NEUTRAL_TIME_CHAIN -> {
                applyDamageAndBreak(tIdx, card, dmg, card.breakDmg)
                delayEnemyTurn(tIdx, 22)
            }
            CardEffectKind.NEUTRAL_BATON_PASS -> {
                advanceHeroTurn(allyIdx, 30)
                gainHeroShield(allyIdx, card.value)
            }
            CardEffectKind.NEUTRAL_ARMOR_BOMB -> applyDamageAndBreak(tIdx, card, dmg, card.breakDmg, ignoreWeak = true)
            CardEffectKind.NEUTRAL_BATTLE_CRY -> {
                gainAllHeroesStr(card.value)
                state = state.copy(ep = min(state.maxEp, state.ep + 1))
            }
            CardEffectKind.NEUTRAL_WEAKEN_DART -> {
                applyDamageAndBreak(tIdx, card, dmg, card.breakDmg)
                val es = state.enemies.toMutableList()
                es.getOrNull(tIdx)?.let { if (it.hp > 0) es[tIdx] = it.copy(weakened = it.weakened + 2, vulnerable = it.vulnerable + 2) }
                state = state.copy(enemies = es)
            }
            CardEffectKind.NEUTRAL_IRON_SKIN -> {
                gainHeroShield(actorIdx, card.value)
                updateHero(actorIdx) { it.copy(thorns = it.thorns + 4) }
            }
            CardEffectKind.NEUTRAL_VENOM_FLASK -> {
                state = state.copy(enemies = state.enemies.map { if (it.hp > 0) it.copy(poison = it.poison + card.value, burn = it.burn + 3) else it })
            }
            CardEffectKind.NEUTRAL_SOUL_SPARK -> {
                state = state.copy(ep = min(state.maxEp, state.ep + card.value))
                drawHeroCards(actorIdx, 1)
            }
            CardEffectKind.NEUTRAL_ADRENALINE -> {
                state = state.copy(ap = state.ap + card.value)
                drawHeroCards(actorIdx, 1)
            }
            CardEffectKind.NEUTRAL_ECHO_MIRROR -> updateHero(actorIdx) { it.copy(doubleCast = it.doubleCast + 1) }
            CardEffectKind.NEUTRAL_RIFT_BLADE -> applyDamageAndBreak(tIdx, card, dmg, card.breakDmg, ignoreWeak = true)
            CardEffectKind.NEUTRAL_TIME_REWIND -> {
                state.enemies.indices.forEach { i -> delayEnemyTurn(i, 25) }
                healAndReviveAll(card.value)
            }
            CardEffectKind.NEUTRAL_AEGIS_DOME -> {
                gainAllHeroesShield(card.value)
                drawHeroCards(actorIdx, 1)
            }
            CardEffectKind.NEUTRAL_OVERLOAD_BURST -> {
                state = state.copy(enemies = state.enemies.map { it.copy(block = 0) })
                hitAllEnemies(card, dmg, card.breakDmg)
                updateHero(actorIdx) { it.copy(nextTurnBoost = min(0.35, it.nextTurnBoost + 0.20)) }
            }
            CardEffectKind.NEUTRAL_PARRY_GUARD -> {
                gainHeroParry(allyIdx, 1, card.value, 280)
                emitHaptic(HapticEvent.SHIELD)
            }
            CardEffectKind.NEUTRAL_RIPOSTE_BLADE -> {
                applyDamageAndBreak(tIdx, card, dmg, card.breakDmg)
                gainHeroParry(actorIdx, 1, card.value, 240)
            }
            CardEffectKind.NEUTRAL_PERFECT_COUNTER -> {
                gainHeroParry(actorIdx, 2, card.value, 400)
                gainHeroShield(actorIdx, 8)
                emitHaptic(HapticEvent.SHIELD)
            }
        }
    }

    // ==============================================
    // END HERO TURN & 2-PHASE ENEMY TURN (TELEGRAPH + IMPACT + PARRY!)
    // ==============================================
    fun endHeroTurn(): Boolean {
        if (!state.isPlayerTurn) return false
        val idx = state.activeHeroIdx
        val party = state.party.toMutableList()
        val h = party[idx]
        val st = heroStats(h)
        val nextAv = (10000.0 / st.spd) * (1.0 - h.nextTurnBoost.coerceIn(0.0, 0.35))
        party[idx] = h.copy(discardPile = h.discardPile + state.hand, av = nextAv, nextTurnBoost = 0.0)
        state = state.copy(
            party = party,
            hand = emptyList(),
            inlineAllyPickHandIdx = -1,
            inlineAllyPickCard = null
        )
        return advanceTimelineToNextActor()
    }

    private fun pickWeightedHeroTarget(): Int {
        val living = state.party.withIndex().filter { it.value.isAlive }
        if (living.isEmpty()) return -1
        val total = living.sumOf { it.value.effectiveAggro() }.coerceAtLeast(1)
        var r = rng.nextInt(total)
        for (entry in living) {
            r -= entry.value.effectiveAggro()
            if (r < 0) return entry.index
        }
        return living.first().index
    }

    private fun startEnemyTurn(enemyIdx: Int) {
        val es = state.enemies.toMutableList()
        var e = es[enemyIdx]
        // Tick Poison & Burn DoT at start of enemy turn
        var hp = e.hp
        var blk = e.block
        if (e.poison > 0) hp = max(0, hp - e.poison)
        if (e.burn > 0 && hp > 0) {
            val bDmg = e.burn
            val abs = min(blk, bDmg)
            blk -= abs
            hp = max(0, hp - (bDmg - abs))
        }
        e = e.copy(
            hp = hp,
            block = blk,
            poison = max(0, e.poison - 1),
            burn = max(0, e.burn - 1),
            vulnerable = max(0, e.vulnerable - 1),
            weakened = max(0, e.weakened - 1),
            tauntTurns = max(0, e.tauntTurns - 1)
        )
        es[enemyIdx] = e
        state = state.copy(enemies = es)
        if (hp <= 0) {
            checkBattleOver()
            return
        }

        val intent = e.currentIntent()
        val targetHeroIdx = if (intent.type in setOf(EnemyIntentType.ATTACK, EnemyIntentType.ATTACK_BLOCK)) {
            pickWeightedHeroTarget()
        } else -1
        val eName = e.displayName(lang())
        val telegraph = when {
            e.broken -> t("💥 $eName ชะงักฟื้นเกราะ!", "💥 $eName recovers!")
            intent.type == EnemyIntentType.TAUNT_SHIELD -> t("🧲 $eName ยั่วยุ + โล่ ${intent.block}!", "🧲 $eName TAUNT + 🛡️${intent.block}!")
            intent.type == EnemyIntentType.HEAL_ALLIES -> t("💚 $eName ฮีลพวก +${intent.heal}!", "💚 $eName heals +${intent.heal}!")
            intent.type == EnemyIntentType.BUFF_ALLIES -> t("📣 $eName บัพพวก +${intent.buffAtk} ATK!", "📣 $eName buffs +${intent.buffAtk} ATK!")
            intent.type == EnemyIntentType.SUMMON_MINION -> t("🐣 $eName เรียกลูกน้อง!", "🐣 $eName summons minion!")
            intent.type == EnemyIntentType.AOE_ATTACK -> t("⚔️ $eName โจมตีทั้งทีม!", "⚔️ $eName AOE ATTACK!")
            else -> {
                val hName = state.party.getOrNull(targetHeroIdx)?.displayName(lang()) ?: ""
                t("⚔️ $eName เล็ง $hName!", "⚔️ $eName → $hName!")
            }
        }
        state = state.copy(
            isPlayerTurn = false,
            actingEnemyIdx = enemyIdx,
            enemyTelegraphTargetIdx = targetHeroIdx,
            enemyTelegraphText = telegraph,
            lastHitHeroIndices = emptySet(),
            lastHitHeroMap = emptyMap(),
            lastHitHeroBadge = null,
            lastHitWasBlocked = false,
            turnQueue = computeTurnQueue()
        )
    }

    fun executeEnemyImpact() {
        val eIdx = state.actingEnemyIdx
        val es = state.enemies.toMutableList()
        val e = es.getOrNull(eIdx) ?: return
        if (e.hp <= 0) return

        if (e.broken) {
            es[eIdx] = e.copy(broken = false, tenacity = e.maxTenacity, av = 10000.0 / e.spd)
            state = state.copy(enemies = es)
            return
        }

        val intent = e.currentIntent()
        when (intent.type) {
            EnemyIntentType.TAUNT_SHIELD -> {
                es[eIdx] = e.copy(block = e.block + intent.block, tauntTurns = 2)
                state = state.copy(enemies = es)
                addLog(t("${e.displayName(lang())} ยั่วยุ (2T) + 🛡️${intent.block}", "${e.displayName(lang())} TAUNT (2T) + 🛡️${intent.block}"), true)
            }
            EnemyIntentType.HEAL_ALLIES -> {
                val healed = es.map { ally ->
                    if (ally.hp > 0) ally.copy(hp = min(ally.maxHp, ally.hp + intent.heal), block = ally.block + intent.block) else ally
                }
                state = state.copy(enemies = healed)
                addLog(t("${e.displayName(lang())} ฮีลพวก +${intent.heal}", "${e.displayName(lang())} healed allies +${intent.heal}"), true)
            }
            EnemyIntentType.BUFF_ALLIES -> {
                val buffed = es.map { ally ->
                    if (ally.hp > 0) ally.copy(strength = ally.strength + intent.buffAtk, av = max(0.0, ally.av * (1.0 - intent.buffHastePct / 100.0))) else ally
                }
                state = state.copy(enemies = buffed)
                addLog(t("${e.displayName(lang())} บัพพวก +${intent.buffAtk} ATK", "${e.displayName(lang())} buffed +${intent.buffAtk} ATK"), true)
            }
            EnemyIntentType.SUMMON_MINION -> {
                val living = es.count { it.hp > 0 }
                if (living < MAX_ENEMIES && intent.summonId != null) {
                    val m = spawnEnemy(intent.summonId, 1.0 + (state.floor - 1) * 0.06, 0, 0, 0, 0)
                    es.add(m)
                    state = state.copy(enemies = es)
                    addLog(t("${e.displayName(lang())} เรียก ${m.displayName(lang())}!", "${e.displayName(lang())} summoned ${m.displayName(lang())}!"), true)
                }
            }
            EnemyIntentType.ATTACK, EnemyIntentType.ATTACK_BLOCK, EnemyIntentType.AOE_ATTACK -> {
                if (intent.block > 0) {
                    es[eIdx] = e.copy(block = e.block + intent.block)
                    state = state.copy(enemies = es)
                }
                val raw = max(2, ((intent.damage + e.strength) * if (e.weakened > 0) 0.75 else 1.0).roundToInt())
                val targets = if (intent.type == EnemyIntentType.AOE_ATTACK) {
                    state.party.withIndex().filter { it.value.isAlive }.map { it.index }
                } else listOf(state.enemyTelegraphTargetIdx).filter { it in state.party.indices && state.party[it].isAlive }
                applyEnemyHitsToHeroes(eIdx, raw, targets)
            }
        }
        val latest = state.enemies.toMutableList()
        latest.getOrNull(eIdx)?.let { cur ->
            latest[eIdx] = cur.copy(intentIdx = cur.intentIdx + 1, av = 10000.0 / cur.spd)
        }
        state = state.copy(enemies = latest)
    }

    private fun applyEnemyHitsToHeroes(eIdx: Int, dmgPerTarget: Int, targets: List<Int>) {
        val party = state.party.toMutableList()
        val enemies = state.enemies.toMutableList()
        val hitMap = mutableMapOf<Int, String>()
        var totalLost = 0
        var parries = 0

        for (hIdx in targets) {
            var h = party[hIdx]
            if (!h.isAlive) continue
            // 1. PARRY!
            if (h.parryCount > 0) {
                parries++
                val counterDmg = h.parryDmg + heroStats(h).atk + h.tempStr
                h = h.copy(parryCount = h.parryCount - 1)
                party[hIdx] = h
                hitMap[hIdx] = "PARRY -$counterDmg"
                enemies.getOrNull(eIdx)?.let { atkE ->
                    if (atkE.hp > 0) {
                        val nTen = max(0, atkE.tenacity - 1)
                        val broke = !atkE.broken && nTen == 0
                        enemies[eIdx] = atkE.copy(
                            hp = max(0, atkE.hp - counterDmg),
                            tenacity = nTen,
                            broken = atkE.broken || broke,
                            tauntTurns = if (broke) 0 else atkE.tauntTurns
                        )
                    }
                }
                continue
            }
            // 2. Per-Hero Shield
            var rem = dmgPerTarget
            var sh = h.shield
            if (sh > 0) {
                val abs = min(sh, rem)
                sh -= abs
                rem -= abs
            }
            if (rem > 0) {
                totalLost += rem
                h = h.copy(hp = max(0, h.hp - rem), shield = sh)
                hitMap[hIdx] = "-$rem"
            } else {
                h = h.copy(shield = sh)
                hitMap[hIdx] = "🛡️BLK"
            }
            party[hIdx] = h
            // 3. Per-Hero Thorns
            if (h.thorns > 0) {
                enemies.getOrNull(eIdx)?.let { atkE ->
                    if (atkE.hp > 0) enemies[eIdx] = atkE.copy(hp = max(0, atkE.hp - h.thorns))
                }
            }
        }
        val wasBlocked = totalLost == 0
        val badge = hitMap.values.firstOrNull() ?: if (wasBlocked) "🛡️BLK" else "-$totalLost"
        state = state.copy(
            party = party,
            enemies = enemies,
            ep = min(state.maxEp, state.ep + parries),
            lastHitHeroIndices = hitMap.keys,
            lastHitHeroMap = hitMap,
            lastHitHeroBadge = badge,
            lastHitWasBlocked = wasBlocked,
            enemyTelegraphText = when {
                parries > 0 -> "⚔️ PARRY! ($badge)"
                wasBlocked -> t("🛡️ กันได้หมด!", "🛡️ BLOCKED!")
                else -> t("💥 โดนตี -$totalLost!", "💥 Hit -$totalLost!")
            }
        )
        emitHaptic(if (parries > 0 || !wasBlocked) HapticEvent.HEAVY else HapticEvent.SHIELD)
    }

    fun finishEnemyTurnAndAdvance(): Boolean {
        if (checkBattleOver()) return false
        return advanceTimelineToNextActor()
    }

    // ==============================================
    // IN-RUN ITEM BAG (USE / CRAFT / 24-RECIPE BOOK) & ALL 34 ITEMS!
    // ==============================================
    fun openOverlay(overlay: Overlay) {
        state = state.copy(overlay = overlay, lastCraftBanner = null)
        emitHaptic(HapticEvent.LIGHT)
    }

    fun openPotionModal(tab: String = "use") {
        state = state.copy(
            overlay = Overlay.POTIONS,
            potionModalTab = tab,
            craftSelectedSlots = emptyList(),
            lastCraftBanner = null
        )
        emitHaptic(HapticEvent.LIGHT)
    }

    fun setPotionModalTab(tab: String) {
        state = state.copy(potionModalTab = tab, craftSelectedSlots = emptyList(), lastCraftBanner = null)
        emitHaptic(HapticEvent.LIGHT)
    }

    fun quickPickBagRecipe(s1: Int, s2: Int) {
        state = state.copy(potionModalTab = "craft", craftSelectedSlots = listOf(s1, s2), lastCraftBanner = null)
        emitHaptic(HapticEvent.LIGHT)
    }

    fun toggleCraftSlot(slotIdx: Int) {
        val item = state.potions.getOrNull(slotIdx) ?: return
        if (item.tier >= 2) { emitHaptic(HapticEvent.HEAVY); return }
        val cur = state.craftSelectedSlots.toMutableList()
        if (slotIdx in cur) cur.remove(slotIdx)
        else if (cur.size < 2) cur.add(slotIdx)
        else { cur.removeAt(0); cur.add(slotIdx) }
        state = state.copy(craftSelectedSlots = cur, lastCraftBanner = null)
        emitHaptic(HapticEvent.LIGHT)
    }

    fun executeCraftSelected(): Boolean {
        if (state.craftSelectedSlots.size != 2) return false
        val s1 = state.craftSelectedSlots[0]
        val s2 = state.craftSelectedSlots[1]
        if (s1 == s2) return false
        val pots = state.potions.toMutableList()
        val a = pots.getOrNull(s1) ?: return false
        val b = pots.getOrNull(s2) ?: return false
        val res = ItemDatabase.getCraftResult(a, b) ?: return false

        val keep = min(s1, s2)
        val free = max(s1, s2)
        pots[keep] = res
        pots[free] = null
        val isNew = markRecipeDiscovered(res.id)
        state = state.copy(
            potions = pots,
            craftSelectedSlots = emptyList(),
            potionModalTab = "use",
            lastCraftBanner = CraftBanner(a.icon, b.icon, res, isNew)
        )
        addLog(
            if (isNew) t("✨ ปลดล็อกสูตรใหม่! ${res.displayName(lang())}", "✨ NEW RECIPE! ${res.displayName(lang())}")
            else t("⚗️ คราฟ ${res.displayName(lang())}", "Crafted ${res.displayName(lang())}")
        )
        saveActiveRun()
        emitHaptic(HapticEvent.WIN)
        return true
    }

    fun discardPotion(slotIdx: Int) {
        val pots = state.potions.toMutableList()
        if (pots.getOrNull(slotIdx) == null) return
        pots[slotIdx] = null
        state = state.copy(potions = pots, craftSelectedSlots = state.craftSelectedSlots.filter { it != slotIdx })
        saveActiveRun()
        emitHaptic(HapticEvent.LIGHT)
    }

    fun usePotion(slotIdx: Int): Boolean {
        val p = state.potions.getOrNull(slotIdx) ?: return false
        val pots = state.potions.toMutableList()
        pots[slotIdx] = null
        state = state.copy(potions = pots, overlay = Overlay.NONE, lastCraftBanner = null)

        val actorIdx = state.activeHeroIdx
        val fireCard = createCardInstance("fireSlash")
        val poisonCard = createCardInstance("venomKnife")
        val neutCard = createCardInstance("quickStep")

        when (p.id) {
            // 10 Tier-1 Base Items
            "healPot" -> healAndReviveAll(20)
            "cleansePot" -> {
                state.party.indices.forEach { i ->
                    if (!state.party[i].isAlive) healOrReviveHero(i, 0, 0.55)
                    else healOrReviveHero(i, 12)
                }
                state = state.copy(ep = min(state.maxEp, state.ep + 2))
            }
            "shieldPot" -> gainAllHeroesShield(16)
            "parryPot" -> state.party.indices.forEach { i ->
                if (state.party[i].isAlive) {
                    gainHeroParry(i, 1, 14)
                    updateHero(i) { it.copy(thorns = it.thorns + 2) }
                }
            }
            "breakPot" -> hitAllEnemies(fireCard, 16, 2, ignoreWeak = true)
            "venomPot" -> state = state.copy(enemies = state.enemies.map { if (it.hp > 0) it.copy(poison = it.poison + 6, vulnerable = it.vulnerable + 2) else it })
            "infernoPot" -> {
                hitAllEnemies(fireCard, 12, 1, false)
                state = state.copy(enemies = state.enemies.map { if (it.hp > 0) it.copy(burn = it.burn + 6, weakened = it.weakened + 2) else it })
            }
            "hastePot" -> { state = state.copy(ap = state.ap + 2); drawHeroCards(actorIdx, 2) }
            "atkPot" -> { gainAllHeroesStr(3); updateHero(actorIdx) { it.copy(doubleCast = it.doubleCast + 1) } }
            "egoPot" -> state = state.copy(ep = min(state.maxEp, state.ep + 5))

            // 10 Tier-2 ★+ Super Items
            "superHeal" -> { healAndReviveAll(42); gainAllHeroesShield(10) }
            "superCleanse" -> {
                state.party.indices.forEach { i ->
                    if (!state.party[i].isAlive) healOrReviveHero(i, 0, 1.0)
                    else healOrReviveHero(i, 25)
                }
                state = state.copy(ep = min(state.maxEp, state.ep + 4))
            }
            "superShield" -> {
                gainAllHeroesShield(36)
                state.party.indices.forEach { i -> if (state.party[i].isAlive) updateHero(i) { it.copy(thorns = it.thorns + 4) } }
            }
            "superParry" -> state.party.indices.forEach { i ->
                if (state.party[i].isAlive) {
                    gainHeroParry(i, 2, 20)
                    updateHero(i) { it.copy(thorns = it.thorns + 5) }
                }
            }
            "superBreak" -> hitAllEnemies(fireCard, 36, 4, ignoreWeak = true)
            "superVenom" -> {
                hitAllEnemies(poisonCard, 10, 1, false)
                state = state.copy(enemies = state.enemies.map { if (it.hp > 0) it.copy(poison = it.poison + 14, vulnerable = it.vulnerable + 3) else it })
            }
            "superInferno" -> {
                hitAllEnemies(fireCard, 26, 2, false)
                state = state.copy(enemies = state.enemies.map { if (it.hp > 0) it.copy(burn = it.burn + 14, weakened = it.weakened + 3) else it })
            }
            "superHaste" -> { state = state.copy(ap = state.ap + 3, ep = min(state.maxEp, state.ep + 2)); drawHeroCards(actorIdx, 3) }
            "superAtk" -> { gainAllHeroesStr(7); updateHero(actorIdx) { it.copy(doubleCast = it.doubleCast + 1) } }
            "superEgo" -> state = state.copy(ep = min(state.maxEp, state.ep + 10), ap = state.ap + 1)

            // 14 Tier-2 ★ Cross-Type Hybrids
            "paladinBrew" -> {
                healAndReviveAll(28); gainAllHeroesShield(24)
                state.party.indices.forEach { i -> gainHeroParry(i, 1, 14) }
            }
            "phoenixTears" -> {
                state.party.indices.forEach { i ->
                    if (!state.party[i].isAlive) healOrReviveHero(i, 0, 0.80)
                    else healOrReviveHero(i, 30)
                }
                gainAllHeroesShield(14)
            }
            "soulNectar" -> {
                healAndReviveAll(26)
                state = state.copy(ep = min(state.maxEp, state.ep + 6), ap = state.ap + 1)
            }
            "mirrorAegis" -> {
                gainAllHeroesShield(24)
                state.party.indices.forEach { i ->
                    if (state.party[i].isAlive) {
                        gainHeroParry(i, 2, 16)
                        updateHero(i) { it.copy(thorns = it.thorns + 5) }
                    }
                }
            }
            "bastionBlast" -> {
                gainAllHeroesShield(22)
                hitAllEnemies(neutCard, 22, 2, ignoreWeak = true)
            }
            "duelistDraught" -> {
                gainAllHeroesStr(5)
                state.party.indices.forEach { i -> gainHeroParry(i, 2, 20) }
                updateHero(actorIdx) { it.copy(doubleCast = it.doubleCast + 1) }
            }
            "plagueNova" -> {
                hitAllEnemies(poisonCard, 24, 2, ignoreWeak = true)
                state = state.copy(enemies = state.enemies.map { if (it.hp > 0) it.copy(poison = it.poison + 10, vulnerable = it.vulnerable + 3) else it })
            }
            "meteorBomb" -> {
                hitAllEnemies(fireCard, 34, 3, ignoreWeak = true)
                state = state.copy(enemies = state.enemies.map { if (it.hp > 0) it.copy(burn = it.burn + 8) else it })
            }
            "toxicPyre" -> {
                hitAllEnemies(fireCard, 18, 1, false)
                state = state.copy(enemies = state.enemies.map { if (it.hp > 0) it.copy(poison = it.poison + 10, burn = it.burn + 10, vulnerable = it.vulnerable + 2, weakened = it.weakened + 2) else it })
            }
            "chronoOverdrive" -> {
                state = state.copy(ap = state.ap + 2)
                drawHeroCards(actorIdx, 3)
                gainAllHeroesStr(5)
                updateHero(actorIdx) { it.copy(doubleCast = it.doubleCast + 1) }
            }
            "astralSurge" -> {
                state = state.copy(ap = state.ap + 3, ep = min(state.maxEp, state.ep + 6))
                drawHeroCards(actorIdx, 2)
            }
            "overlordSerum" -> {
                gainAllHeroesStr(6)
                state = state.copy(ep = min(state.maxEp, state.ep + 6))
                updateHero(actorIdx) { it.copy(doubleCast = it.doubleCast + 1) }
            }
            "blitzCharge" -> {
                hitAllEnemies(fireCard, 22, 3, ignoreWeak = true)
                state = state.copy(ap = state.ap + 2)
                drawHeroCards(actorIdx, 2)
            }
            "omniElixir" -> {
                state = state.copy(ap = state.ap + 2, ep = min(state.maxEp, state.ep + 3))
                gainAllHeroesShield(16)
                hitAllEnemies(neutCard, 22, 1, false)
            }
        }
        addLog(t("ใช้ไอเทม ${p.displayName(lang())}", "Used ${p.displayName(lang())}"))
        emitHaptic(HapticEvent.SHIELD)
        checkBattleOver()
        saveActiveRun()
        return true
    }

    // ==============================================
    // EGO TIER SCALING (×1 / ×2 / ×3, MAX EP 20)
    // ==============================================
    fun currentEgoCost(hero: HeroState): Int = min(state.maxEp, hero.egoCost * state.egoTier)
    fun currentEgoMult(): Double = when (state.egoTier) {
        1 -> 1.0
        2 -> 1.6
        else -> 2.3
    }

    fun castEgoSkill(heroIdx: Int): Boolean {
        if (!state.isPlayerTurn || state.egoUsedThisTurn) return false
        val h = state.party.getOrNull(heroIdx) ?: return false
        if (!h.isAlive) return false
        val cost = currentEgoCost(h)
        if (state.ep < cost) return false
        val mult = currentEgoMult()
        fun sc(v: Int) = (v * mult).roundToInt()

        state = state.copy(
            ep = state.ep - cost,
            egoTier = min(3, state.egoTier + 1),
            egoUsedThisTurn = true,
            overlay = Overlay.NONE
        )
        val c = createCardInstance("ironStrike")
        when (h.id) {
            "ironclad" -> {
                gainAllHeroesShield(sc(16))
                gainHeroParry(heroIdx, 1, sc(16), 400)
                updateHero(heroIdx) { it.copy(thorns = it.thorns + sc(5)) }
                hitAllEnemies(c, sc(12), 1, true)
            }
            "bard" -> {
                gainAllHeroesStr(sc(4)); gainAllHeroesShield(sc(12)); healAndReviveAll(sc(12))
                hitAllEnemies(c.copy(elem = Element.LIGHT), sc(12), 1, false)
            }
            "venom" -> {
                hitAllEnemies(c.copy(elem = Element.POISON), sc(8), 1, false)
                state = state.copy(enemies = state.enemies.map { if (it.hp > 0) it.copy(poison = it.poison + sc(6)) else it })
            }
            "pyro" -> {
                hitAllEnemies(c.copy(elem = Element.FIRE), sc(20), 2, false)
                state = state.copy(enemies = state.enemies.map { if (it.hp > 0) it.copy(burn = it.burn + sc(5)) else it })
            }
            "cleric" -> {
                hitAllEnemies(c.copy(elem = Element.LIGHT), sc(14), 1, false)
                healAndReviveAll(sc(18))
            }
            "ranger" -> {
                ensureValidTarget()
                applyDamageAndBreak(state.targetEnemyIdx, c, sc(20), 3, true)
                val es = state.enemies.toMutableList()
                es.getOrNull(state.targetEnemyIdx)?.let { es[state.targetEnemyIdx] = it.copy(vulnerable = it.vulnerable + 2) }
                state = state.copy(enemies = es)
            }
            "chrono" -> {
                hitAllEnemies(c.copy(elem = Element.VOLT), sc(10), 1, false)
                state.enemies.indices.forEach { i -> delayEnemyTurn(i, 30) }
                drawHeroCards(state.activeHeroIdx, 1)
            }
            "frost" -> {
                hitAllEnemies(c.copy(elem = Element.VOLT), sc(16), 2, true)
                state.enemies.indices.forEach { i -> delayEnemyTurn(i, 25) }
            }
            "mecha" -> {
                updateHero(heroIdx) { it.copy(turretPower = it.turretPower + sc(5)) }
                hitAllEnemies(c.copy(elem = Element.FIRE), sc(10), 1, false)
                gainAllHeroesShield(sc(10))
            }
            "vampire" -> {
                hitAllEnemies(c.copy(elem = Element.POISON), sc(18), 1, false)
                healAndReviveAll(sc(14))
            }
            "reaper" -> {
                ensureValidTarget()
                val e = state.enemies.getOrNull(state.targetEnemyIdx)
                val d = if (e != null && e.hp <= e.maxHp * 0.30) e.hp + e.block + 99 else sc(26)
                applyDamageAndBreak(state.targetEnemyIdx, c.copy(elem = Element.LIGHT), d, 2, true)
            }
        }
        addLog("🌟 ${h.displayName(lang())}: ${h.displayEgoName(lang())}!")
        emitHaptic(HapticEvent.WIN)
        checkBattleOver()
        return true
    }

    // ==============================================
    // LONG-PRESS READERS (CARD / UNIT DETAIL) & EPIPHANY
    // ==============================================
    fun openCardDetail(card: CardInstance) {
        state = state.copy(inspectCard = card, overlay = Overlay.CARD_DETAIL)
        emitHaptic(HapticEvent.LIGHT)
    }

    fun openUnitDetail(isHero: Boolean, idx: Int) {
        state = state.copy(inspectUnitIsHero = isHero, inspectUnitIdx = idx, overlay = Overlay.UNIT_DETAIL)
        emitHaptic(HapticEvent.LIGHT)
    }

    fun closeOverlay() {
        state = state.copy(overlay = Overlay.NONE, inspectLockedHeroId = null, lastCraftBanner = null)
    }

    private fun openEpiphanyOverlay(heroIdx: Int, card: CardInstance) {
        val opts = listOf(
            EpiphanyOption("power", t("💥 พลัง +5", "💥 Power +5"), t("ค่าหลักการ์ด +5 ถาวร", "Permanent +5 value")),
            EpiphanyOption("cost", t("⚡ ลดค่าร่าย -1", "⚡ Cost -1"), t("ใช้ AP น้อยลง (ต่ำสุด 0)", "Lower AP cost (min 0)")),
            EpiphanyOption("draw", t("🃏 จั่ว +1 & 🌟+1", "🃏 Draw+1 & EP+1"), t("ร่ายแล้วจั่วการ์ดและชาร์จ Ego", "Draw 1 card & +1 EP"))
        )
        state = state.copy(
            overlay = Overlay.EPIPHANY,
            pendingEpiphanyHeroIdx = heroIdx,
            pendingEpiphanyCard = card,
            epiphanyOptions = opts
        )
    }

    fun chooseEpiphany(optionId: String) {
        val card = state.pendingEpiphanyCard ?: return
        val hIdx = state.pendingEpiphanyHeroIdx
        val evolved = when (optionId) {
            "cost" -> card.copy(cost = max(0, card.cost - 1), evolved = true, epiphanyLit = false)
            "draw" -> card.copy(drawBonus = card.drawBonus + 1, epBonus = card.epBonus + 1, evolved = true, epiphanyLit = false)
            else -> card.copy(value = card.value + 5, evolved = true, epiphanyLit = false)
        }
        updateHero(hIdx) { h ->
            h.copy(
                deck = h.deck.map { if (it.uid == card.uid) evolved else it },
                discardPile = h.discardPile.map { if (it.uid == card.uid) evolved else it }
            )
        }
        state = state.copy(overlay = Overlay.NONE, pendingEpiphanyCard = null)
        emitHaptic(HapticEvent.WIN)
    }

    // ==============================================
    // VICTORY, DEFEAT, FARM CLEAR, GEAR & EXTRACTION
    // ==============================================
    private fun checkBattleOver(): Boolean {
        if (state.party.all { !it.isAlive }) {
            handleDefeat()
            return true
        }
        if (state.enemies.isNotEmpty() && state.enemies.all { it.hp <= 0 }) {
            handleVictory()
            return true
        }
        return false
    }

    private fun handleDefeat() {
        val extracted = extractRunItemsToStash(bonusRandomItem = false)
        val shardsEarned = if (state.isFarmRun) 2 else max(4, (state.floor * 3 * EnemyDatabase.difficulty(state.ascension).shardMult).roundToInt())
        val m = state.meta
        persistMeta(m.copy(shards = m.shards + shardsEarned, bestFloor = max(m.bestFloor, state.floor)))
        clearSavedRun()
        state = state.copy(
            screen = Screen.END,
            overlay = Overlay.NONE,
            endWon = false,
            endShardsEarned = shardsEarned,
            extractedItemsCount = extracted
        )
        emitHaptic(HapticEvent.HEAVY)
    }

    private fun handleVictory() {
        val wasElite = state.enemies.any { it.elite }
        val wasBoss = state.enemies.any { it.boss }

        if (state.isFarmRun) {
            val spec = GearDatabase.farmTier(state.farmTier)
            val m = state.meta
            val dropCount = spec.drops + if (spec.bonus2ndChance > 0 && rng.nextDouble() < spec.bonus2ndChance) 1 else 0
            val loot = List(dropCount) {
                GearDatabase.randomLoot(
                    act = spec.act, isElite = true, uid = nextGearUid++, rng = rng,
                    isFarm = true, farmStreak = state.farmStreak,
                    rareLuckLevel = m.talents.rareLuck,
                    minTier = spec.minGearTier, maxTierOverride = spec.maxGearTier
                )
            }
            val extracted = extractRunItemsToStash(bonusRandomItem = true)
            persistMeta(
                m.copy(
                    shards = m.shards + spec.shards,
                    stats = m.stats.copy(totalFarmClears = m.stats.totalFarmClears + 1)
                )
            )
            state = state.copy(
                screen = Screen.FARM_TOWER,
                farmStreak = state.farmStreak + 1,
                pendingLootGear = loot.firstOrNull(),
                pendingLootQueue = loot.drop(1),
                overlay = if (loot.isNotEmpty()) Overlay.LOOT_GEAR else Overlay.NONE,
                extractedItemsCount = extracted
            )
            feedback(t("เคลียร์หอฟาร์ม +${spec.shards}💎 +ไอเทมเข้าคลัง!", "Farm Clear +${spec.shards}💎 +Item Extracted!"), 0xFF34D399)
            emitHaptic(HapticEvent.WIN)
            return
        }

        // Normal Spire Victory
        val diff = EnemyDatabase.difficulty(state.ascension)
        val goldPct = state.party.sumOf { heroStats(it).goldPct }
        val goldGain = max(6, ((state.enemies.sumOf { it.gold }) * (1.0 + goldPct / 100.0)).roundToInt())
        val postHeal = max(2, 6 - diff.postHealPenalty + if (state.relics.any { it.id == "bossVital" }) 8 else 0)
        val healedParty = state.party.map { h ->
            val mx = heroStats(h).maxHp
            val nextHp = if (!h.isAlive) max(1, (mx * 0.25).roundToInt()) else min(mx, h.hp + postHeal)
            h.copy(hp = nextHp, level = h.level + if (wasBoss) 1 else 0)
        }

        val m = state.meta
        val newStats = m.stats.copy(
            totalElitesKilled = m.stats.totalElitesKilled + if (wasElite) 1 else 0,
            act1Cleared = m.stats.act1Cleared || (wasBoss && state.floor == 5),
            act2Cleared = m.stats.act2Cleared || (wasBoss && state.floor == 10),
            gameCleared = m.stats.gameCleared || (wasBoss && state.floor == 15),
            hardWins = m.stats.hardWins + if (wasBoss && state.floor == 15 && state.ascension >= 3) 1 else 0,
            hellWins = m.stats.hellWins + if (wasBoss && state.floor == 15 && state.ascension >= 4) 1 else 0
        )
        persistMeta(m.copy(bestFloor = max(m.bestFloor, state.floor), stats = newStats))

        // Spire Clear at Floor 15!
        if (!state.endless && state.floor >= 15 && wasBoss) {
            val shardsEarned = (55 * diff.shardMult).roundToInt()
            val extracted = extractRunItemsToStash(bonusRandomItem = true)
            persistMeta(state.meta.copy(shards = state.meta.shards + shardsEarned, wins = state.meta.wins + 1))
            clearSavedRun()
            state = state.copy(
                party = healedParty,
                gold = state.gold + goldGain,
                screen = Screen.END,
                overlay = Overlay.NONE,
                endWon = true,
                endShardsEarned = shardsEarned,
                extractedItemsCount = extracted
            )
            emitHaptic(HapticEvent.WIN)
            return
        }

        // Boss Relic choice at Floor 5 & 10
        if (wasBoss && (state.floor == 5 || state.floor == 10)) {
            val owned = state.relics.map { it.id }.toSet()
            val choices = EnemyDatabase.BOSS_RELICS.filter { it.id !in owned }.shuffled(rng).take(3)
            state = state.copy(
                party = healedParty,
                gold = state.gold + goldGain,
                screen = Screen.BOSS_RELIC,
                bossRelicChoices = choices,
                bossRelicAct = getAct()
            )
            saveActiveRun()
            emitHaptic(HapticEvent.WIN)
            return
        }

        // Build 3 Reward Cards + optional Gear drop + optional Item drop
        val heroCards = state.party.flatMap { h -> HeroDatabase.BY_ID[h.id]?.signatureCards ?: emptyList() }.shuffled(rng).take(2)
        val neutId = CardDatabase.ALL_NEUTRAL_IDS[rng.nextInt(CardDatabase.ALL_NEUTRAL_IDS.size)]
        val upgradedChance = state.meta.talents.rareLuck * 0.08
        val rewardCards = (heroCards + neutId).map { createCardInstance(it, upgraded = rng.nextDouble() < upgradedChance) }

        val pots = state.potions.toMutableList()
        var droppedItemMsg = ""
        val freeSlot = pots.indexOfFirst { it == null }
        if (freeSlot >= 0 && (wasElite || rng.nextDouble() < 0.35)) {
            val item = ItemDatabase.BASE_ITEMS[rng.nextInt(ItemDatabase.BASE_ITEMS.size)].copy()
            pots[freeSlot] = item
            droppedItemMsg = " • +${item.icon}"
        }

        val lootGear = if (wasElite || rng.nextDouble() < 0.45) {
            GearDatabase.randomLoot(
                act = getAct(), isElite = wasElite, uid = nextGearUid++, rng = rng,
                diff = state.ascension, isEndless = state.endless,
                rareLuckLevel = state.meta.talents.rareLuck
            )
        } else null

        state = state.copy(
            party = healedParty,
            gold = state.gold + goldGain,
            potions = pots,
            elitesKilled = state.elitesKilled + if (wasElite) 1 else 0,
            screen = Screen.REWARD,
            rewardBanner = t("ชนะ! +$goldGain🪙 • ฮีล +$postHeal$droppedItemMsg", "Victory! +$goldGain🪙 • Heal +$postHeal$droppedItemMsg"),
            rewardCards = rewardCards,
            pendingLootGear = lootGear,
            overlay = if (lootGear != null) Overlay.LOOT_GEAR else Overlay.NONE
        )
        saveActiveRun()
        emitHaptic(HapticEvent.WIN)
    }

    // ==============================================
    // GEAR EQUIP / STASH / SELL / SALVAGE
    // ==============================================
    fun openLootGearOverlay(gear: GearItem) {
        state = state.copy(pendingLootGear = gear, pendingLootBagIndex = -1, overlay = Overlay.LOOT_GEAR)
    }

    private fun finishLootOverlay() {
        val q = state.pendingLootQueue
        if (q.isNotEmpty()) {
            state = state.copy(pendingLootGear = q.first(), pendingLootQueue = q.drop(1), overlay = Overlay.LOOT_GEAR)
        } else {
            state = state.copy(pendingLootGear = null, pendingLootBagIndex = -1, overlay = Overlay.NONE)
        }
        syncPartyGearToMeta()
    }

    fun equipPendingLootToHero(heroIdx: Int) {
        val gear = state.pendingLootGear ?: return
        val party = state.party.toMutableList()
        val h = party.getOrNull(heroIdx) ?: return
        val old = h.gearFor(gear.slot)
        val newBag = state.bag.toMutableList()
        if (old.templateId !in setOf("wIron", "aLeather", "bCloth")) newBag.add(old)
        party[heroIdx] = h.withGear(gear.slot, gear)
        val m = state.meta
        persistMeta(m.copy(stats = m.stats.copy(totalGearActions = m.stats.totalGearActions + 1)))
        state = state.copy(party = party, bag = newBag)
        finishLootOverlay()
        saveActiveRun()
        emitHaptic(HapticEvent.SHIELD)
    }

    fun stashPendingLoot() {
        val gear = state.pendingLootGear ?: return
        state = state.copy(bag = state.bag + gear)
        finishLootOverlay()
        saveActiveRun()
    }

    fun sellPendingLoot() {
        val gear = state.pendingLootGear ?: return
        val m = state.meta
        if (state.isFarmRun) {
            persistMeta(m.copy(shards = m.shards + gear.salvageShards(), stats = m.stats.copy(totalGearActions = m.stats.totalGearActions + 1)))
        } else {
            persistMeta(m.copy(stats = m.stats.copy(totalGearActions = m.stats.totalGearActions + 1)))
            state = state.copy(gold = state.gold + gear.sellPrice)
        }
        finishLootOverlay()
        saveActiveRun()
        emitHaptic(HapticEvent.LIGHT)
    }

    fun swapBagGearToHero(heroIdx: Int, bagIdx: Int) {
        val bag = state.bag.toMutableList()
        val gear = bag.getOrNull(bagIdx) ?: return
        val party = state.party.toMutableList()
        val h = party.getOrNull(heroIdx) ?: return
        val old = h.gearFor(gear.slot)
        val oldMax = heroStats(h).maxHp
        bag.removeAt(bagIdx)
        if (old.templateId !in setOf("wIron", "aLeather", "bCloth")) bag.add(bagIdx.coerceAtMost(bag.size), old)
        val updatedRaw = h.withGear(gear.slot, gear)
        val newMax = heroStats(updatedRaw).maxHp
        val updated = if (updatedRaw.hp > 0) updatedRaw.copy(hp = (updatedRaw.hp + max(0, newMax - oldMax)).coerceAtMost(newMax)) else updatedRaw
        party[heroIdx] = updated
        val m = state.meta
        val isPerm = state.isFarmRun || state.screen == Screen.HOME || state.screen == Screen.FARM_TOWER
        persistMeta(
            m.copy(
                gearVault = if (isPerm) bag else m.gearVault,
                stats = m.stats.copy(totalGearActions = m.stats.totalGearActions + 1)
            )
        )
        state = state.copy(party = party, bag = bag)
        syncPartyGearToMeta()
        saveActiveRun()
        emitHaptic(HapticEvent.SHIELD)
    }

    fun cardUpgradeCost(card: CardInstance): Int? {
        if (card.upgraded) return null
        return if (card.rarity == CardRarity.RARE) 32 else 22
    }

    fun upgradeCardFromDeck(heroIdx: Int, cardUid: Int) {
        if (!state.isPlayerTurn && state.screen == Screen.BATTLE) return
        val h = state.party.getOrNull(heroIdx) ?: return
        val target = h.deck.firstOrNull { it.uid == cardUid } ?: return
        val cost = cardUpgradeCost(target) ?: return
        if (state.gold < cost) return

        fun up(c: CardInstance): CardInstance =
            if (c.uid == cardUid && !c.upgraded) c.copy(upgraded = true, value = c.value + if (c.type == CardType.ATTACK) 3 else 2) else c

        updateHero(heroIdx) { hero ->
            hero.copy(
                deck = hero.deck.map { up(it) },
                drawPile = hero.drawPile.map { up(it) },
                discardPile = hero.discardPile.map { up(it) }
            )
        }
        state = state.copy(
            gold = max(0, state.gold - cost),
            hand = state.hand.map { up(it) }
        )
        addLog("⚒️ ${target.displayName(state.lang)}+ (-${cost}🪙)")
        saveActiveRun()
        emitHaptic(HapticEvent.WIN)
    }

    fun sellBagGear(bagIdx: Int) {
        val bag = state.bag.toMutableList()
        val gear = bag.getOrNull(bagIdx) ?: return
        bag.removeAt(bagIdx)
        val m = state.meta
        if (state.isFarmRun || state.screen == Screen.HOME || state.screen == Screen.FARM_TOWER) {
            persistMeta(m.copy(shards = m.shards + gear.salvageShards(), gearVault = bag, stats = m.stats.copy(totalGearActions = m.stats.totalGearActions + 1)))
            state = state.copy(bag = bag)
        } else {
            persistMeta(m.copy(gearVault = bag, stats = m.stats.copy(totalGearActions = m.stats.totalGearActions + 1)))
            state = state.copy(bag = bag, gold = state.gold + gear.sellPrice)
        }
        saveActiveRun()
        emitHaptic(HapticEvent.LIGHT)
    }

    // ==============================================
    // REWARDS, PATH, CAMPFIRE, SHOP (3 ITEMS!), EVENT, ENDLESS
    // ==============================================
    fun openAssignNeutralCard(card: CardInstance, shopIdx: Int = -1, price: Int = 0) {
        state = state.copy(
            pendingNeutralCard = card,
            pendingNeutralShopIdx = shopIdx,
            pendingNeutralShopPrice = price,
            overlay = Overlay.ASSIGN_NEUTRAL
        )
    }

    fun assignPendingNeutralCardToHero(heroIdx: Int) {
        val card = state.pendingNeutralCard ?: return
        updateHero(heroIdx) { it.copy(deck = it.deck + card) }
        val shop = state.shopState
        val newShop = if (shop != null && state.pendingNeutralShopIdx in shop.neutralCards.indices) {
            val list = shop.neutralCards.toMutableList()
            list[state.pendingNeutralShopIdx] = null
            shop.copy(neutralCards = list)
        } else shop
        state = state.copy(
            gold = state.gold - state.pendingNeutralShopPrice,
            shopState = newShop,
            pendingNeutralCard = null,
            pendingNeutralShopIdx = -1,
            pendingNeutralShopPrice = 0,
            overlay = Overlay.NONE
        )
        if (state.screen == Screen.REWARD) nextFloorChoice()
        else saveActiveRun()
        emitHaptic(HapticEvent.WIN)
    }

    fun pickRewardCard(idx: Int) {
        val card = state.rewardCards.getOrNull(idx) ?: return
        if (card.neutral) {
            openAssignNeutralCard(card)
            return
        }
        val ownerIdx = state.party.indexOfFirst { it.id == card.ownerHeroId }.takeIf { it >= 0 } ?: 0
        updateHero(ownerIdx) { it.copy(deck = it.deck + card) }
        nextFloorChoice()
    }

    fun skipReward() = nextFloorChoice()

    fun pickBossRelic(relic: BossRelic) {
        var nextAp = state.maxAp
        var nextDraw = state.cardsPerTurn
        var party = state.party
        when (relic.id) {
            "bossAp" -> nextAp += 1
            "bossDraw" -> nextDraw += 1
            "bossVital" -> party = party.map { it.copy(hp = it.hp + 12) }
        }
        state = state.copy(relics = state.relics + relic, maxAp = nextAp, cardsPerTurn = nextDraw, party = party)
        emitHaptic(HapticEvent.WIN)
        nextFloorChoice()
    }

    fun nextFloorChoice() {
        val nextFloor = state.floor + 1
        val isBossFloor = !state.endless && (nextFloor == 5 || nextFloor == 10 || nextFloor == 15)
        val opts = if (isBossFloor) {
            listOf(PathOption(RoomType.BOSS, "👑", t("บอสประจำ Act", "Act Boss"), t("ศึกบอสใหญ่ + Relic!", "Boss Fight + Boss Relic!")))
        } else {
            val pool = mutableListOf(
                PathOption(RoomType.NORMAL, "⚔️", t("สู้มอนสเตอร์", "Battle"), t("รับการ์ด + ทอง + โอกาสดรอป", "Cards + Gold + Drops")),
                PathOption(RoomType.ELITE, "💀", t("มอนสเตอร์ Elite", "Elite"), t("ดรอปอุปกรณ์ + ไอเทมชัวร์!", "Guaranteed Gear + Item!")),
                PathOption(RoomType.SHOP, "🛒", t("ร้านค้า & อัปการ์ด", "Shop & Forge"), t("ซื้อไอเทม 3 ชนิด / การ์ด / อัป+", "3 Items / Cards / Upgrade+")),
                PathOption(RoomType.CAMPFIRE, "🔥", t("กองไฟพักผ่อน", "Campfire"), t("ฮีลทั้งทีม 40% หรือ อัปการ์ด+", "Heal 40% or Upgrade Card+")),
                PathOption(RoomType.EVENT, "❓", t("เหตุการณ์ปริศนา", "Mystery Event"), t("ลุ้นโชค ไอเทม หรือ ทอง", "Risk & Reward"))
            )
            listOf(pool[0]) + pool.drop(1).shuffled(rng).take(2)
        }
        state = state.copy(floor = nextFloor, screen = Screen.PATH, overlay = Overlay.NONE, pathOptions = opts)
        saveActiveRun()
    }

    fun choosePath(opt: PathOption) {
        when (opt.roomType) {
            RoomType.NORMAL, RoomType.ELITE, RoomType.BOSS -> startBattle(opt.roomType)
            RoomType.CAMPFIRE -> state = state.copy(screen = Screen.CAMPFIRE)
            RoomType.EVENT -> state = state.copy(screen = Screen.EVENT, activeEventId = rng.nextInt(3))
            RoomType.SHOP -> openShop()
        }
    }

    fun campfireRest() {
        val healed = state.party.map { h ->
            val mx = heroStats(h).maxHp
            h.copy(hp = min(mx, h.hp + max(8, (mx * 0.40).roundToInt())))
        }
        state = state.copy(party = healed)
        emitHaptic(HapticEvent.SHIELD)
        nextFloorChoice()
    }

    private fun openShop() {
        val cards = CardDatabase.ALL_NEUTRAL_IDS.shuffled(rng).take(3).map { createCardInstance(it) }
        val gear = GearDatabase.randomLoot(getAct(), isElite = false, uid = nextGearUid++, rng = rng, diff = state.ascension, isEndless = state.endless, rareLuckLevel = state.meta.talents.rareLuck)
        val pots = ItemDatabase.BASE_ITEMS.shuffled(rng).take(3).map { it.copy() }
        state = state.copy(
            screen = Screen.SHOP,
            shopState = ShopState(neutralCards = cards, gearOffer = gear, potionOffers = pots)
        )
    }

    fun buyShopNeutralCard(slotIdx: Int) {
        val shop = state.shopState ?: return
        val card = shop.neutralCards.getOrNull(slotIdx) ?: return
        val price = CardDatabase.BY_ID[card.id]?.shopPrice ?: 24
        if (state.gold < price) return
        openAssignNeutralCard(card, shopIdx = slotIdx, price = price)
    }

    fun buyShopGear() {
        val shop = state.shopState ?: return
        val gear = shop.gearOffer ?: return
        if (state.gold < gear.buyPrice) return
        state = state.copy(
            gold = state.gold - gear.buyPrice,
            shopState = shop.copy(gearOffer = null)
        )
        openLootGearOverlay(gear)
    }

    fun buyShopPotion(slotIdx: Int = 0): Boolean {
        val shop = state.shopState ?: return false
        val item = shop.potionOffers.getOrNull(slotIdx) ?: return false
        if (state.gold < item.price) return false
        val pots = state.potions.toMutableList()
        val free = pots.indexOfFirst { it == null }
        if (free < 0) {
            feedback(t("กระเป๋าเต็ม! เปิดคราฟรวมได้", "Bag Full! Craft to free slot"), 0xFFF59E0B)
            emitHaptic(HapticEvent.HEAVY)
            return false
        }
        pots[free] = item.copy()
        val nextOffers = shop.potionOffers.toMutableList()
        nextOffers[slotIdx] = null
        state = state.copy(gold = state.gold - item.price, potions = pots, shopState = shop.copy(potionOffers = nextOffers))
        saveActiveRun()
        emitHaptic(HapticEvent.WIN)
        return true
    }

    fun openCardPicker(mode: String, returnToShop: Boolean = false) {
        if (returnToShop && mode == "upgrade" && state.gold < (state.shopState?.upgradePrice ?: 24)) return
        if (returnToShop && mode == "remove" && (state.shopState?.removedUsed == true || state.gold < (state.shopState?.removePrice ?: 28))) return
        state = state.copy(screen = Screen.CARD_PICKER, cardPickerMode = mode, cardPickerReturnToShop = returnToShop)
    }

    fun pickCardInPicker(heroIdx: Int, cardUid: Int) {
        val h = state.party.getOrNull(heroIdx) ?: return
        if (state.cardPickerMode == "upgrade") {
            updateHero(heroIdx) { hero ->
                hero.copy(deck = hero.deck.map { c ->
                    if (c.uid == cardUid && !c.upgraded) c.copy(upgraded = true, value = c.value + if (c.type == CardType.ATTACK) 3 else 2) else c
                })
            }
            if (state.cardPickerReturnToShop) {
                val cost = state.shopState?.upgradePrice ?: 24
                state = state.copy(gold = max(0, state.gold - cost), screen = Screen.SHOP)
            } else nextFloorChoice()
        } else {
            if (h.deck.size <= 3) return
            updateHero(heroIdx) { hero -> hero.copy(deck = hero.deck.filterNot { it.uid == cardUid }) }
            val cost = state.shopState?.removePrice ?: 28
            state = state.copy(
                gold = max(0, state.gold - cost),
                shopState = state.shopState?.copy(removedUsed = true),
                screen = Screen.SHOP
            )
        }
        emitHaptic(HapticEvent.WIN)
        saveActiveRun()
    }

    fun cancelCardPicker() {
        state = state.copy(screen = if (state.cardPickerReturnToShop) Screen.SHOP else Screen.CAMPFIRE)
    }

    fun chooseEventOption(choiceIndex: Int) {
        when (choiceIndex) {
            0 -> {
                val pots = state.potions.toMutableList()
                val free = pots.indexOfFirst { it == null }
                if (free >= 0) pots[free] = ItemDatabase.BASE_ITEMS[rng.nextInt(ItemDatabase.BASE_ITEMS.size)].copy()
                state = state.copy(potions = pots, gold = state.gold + 14)
            }
            1 -> {
                healAndReviveAll(18)
            }
        }
        emitHaptic(HapticEvent.SHIELD)
        nextFloorChoice()
    }

    fun enterEndlessMode() {
        val repacked = packLoadoutForRun()
        state = state.copy(endless = true, potions = repacked, screen = Screen.PATH)
        nextFloorChoice()
    }

    companion object {
        const val MAX_ENEMIES = 6
    }
}
