package com.chronospire.wear.engine

import com.chronospire.wear.data.CardDatabase
import com.chronospire.wear.data.EnemyDatabase
import com.chronospire.wear.data.GearDatabase
import com.chronospire.wear.data.HeroDatabase
import com.chronospire.wear.model.*
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Pure-Kotlin Speed Turn-Based (ATB) + Per-Hero Personal Deck Game Engine.
 * Zero Android dependencies so all combat, shop, gear, and deck logic is unit-testable on JVM.
 */
class GameEngine(
    initialMeta: MetaProgress = MetaProgress(),
    initialSavedRun: RunSaveData? = null,
    private val rng: Random = Random.Default
) {
    companion object {
        const val BASE_AV = 10000.0
    }

    private var nextCardUid = 1
    private var nextGearUid = 1
    private var nextEnemyUid = 1
    private var nextFeedbackId = 1

    private var ui: GameUiState = GameUiState(
        meta = initialMeta,
        hasSavedRun = initialSavedRun != null,
        savedRunFloor = initialSavedRun?.floor ?: 1,
        selectedAscension = 1
    )

    private var savedRunCache: RunSaveData? = initialSavedRun
    private var lootAfterAction: (() -> Unit)? = null
    private var neutralAfterAction: (() -> Unit)? = null

    var onHaptic: ((HapticEvent) -> Unit)? = null
    var onPersistMeta: ((MetaProgress) -> Unit)? = null
    var onPersistRun: ((RunSaveData?) -> Unit)? = null

    val state: GameUiState get() = ui

    // ==============================================
    // HERO STATS & CARD DISPLAY HELPERS
    // ==============================================
    fun heroStats(h: HeroState): HeroStats {
        val atkBonus = if (hasRelic("bossMight")) 4 else 0
        return HeroStats(
            hp = h.baseHp + (h.level - 1) * 4 + h.weapon.hp + h.armor.hp + h.boots.hp,
            atk = h.baseAtk + (h.level - 1) + ui.meta.talents.might + atkBonus + h.weapon.atk + h.armor.atk + h.boots.atk,
            spd = h.baseSpd + (h.level - 1) * 3 + ui.meta.talents.speed * 6 + h.weapon.spd + h.armor.spd + h.boots.spd,
            blk = h.weapon.blk + h.armor.blk + h.boots.blk
        )
    }

    fun calcTeamMaxHp(party: List<HeroState> = ui.party, bonusMaxHp: Int = ui.bonusMaxHp): Int {
        if (party.isEmpty()) return 86
        return party.sumOf { heroStats(it).hp } + ui.meta.talents.vitality * 10 + bonusMaxHp
    }

    fun activeHero(): HeroState? = ui.party.getOrNull(ui.activeHeroIdx) ?: ui.party.firstOrNull()

    fun hasRelic(id: String): Boolean = ui.relics.any { it.id == id }

    fun calcCardDamage(card: CardInstance, extraBase: Int = 0): Int {
        val actor = activeHero()
        val atk = actor?.let { heroStats(it).atk } ?: 2
        var dmg = max(0, card.value + extraBase + atk + ui.teamTempStr)
        val target = getTargetEnemy()
        if (target != null) {
            if (target.broken || target.vulnerable > 0) dmg = floor(dmg * 1.35).toInt()
            val effElem = if (card.neutral && actor != null) actor.elem else card.elem
            if (ui.synergies.any { it.contains("3 ธาตุ") } && effElem in target.weak) {
                dmg = floor(dmg * 1.2).toInt()
            }
        }
        return dmg
    }

    fun cardHeroLabel(card: CardInstance): String {
        val tmpl = CardDatabase.BY_ID[card.id] ?: return "${card.value}"
        return when (tmpl.effect) {
            CardEffectKind.STRIKE, CardEffectKind.VOLT_BREAK, CardEffectKind.ICE_LANCE -> "⚔️ ${calcCardDamage(card)}"
            CardEffectKind.SHIELD, CardEffectKind.NEUTRAL_IRON_SKIN -> "🛡️ +${card.value}"
            CardEffectKind.SHIELD_SLAM -> "🛡️→⚔️ ${calcCardDamage(card, ui.teamShield)}"
            CardEffectKind.COUNTER_STANCE -> "🛡️+${card.value} 🌵+5"
            CardEffectKind.IRON_FORTRESS -> "🛡️+${card.value} 🌵+6"
            CardEffectKind.POISON_STRIKE -> "☠️${calcCardDamage(card)} +พิษ4"
            CardEffectKind.HASTE_STRIKE -> "☠️${calcCardDamage(card)} 💨+22%"
            CardEffectKind.CATALYST_POISON -> "☠️ ×${card.value} +พิษ3"
            CardEffectKind.VENOM_MIST_AOE -> "☠️${calcCardDamage(card)} หมู่"
            CardEffectKind.DETONATE_POISON -> "💥☠️ ระเบิดพิษ!"
            CardEffectKind.TIME_DELAY_STRIKE -> "⚡${calcCardDamage(card)} ⏪45%"
            CardEffectKind.ALLY_ADVANCE_SHIELD -> "⏩เพื่อน+40% 🛡️7"
            CardEffectKind.TEMPO_OVERDRIVE -> "🃏+2 ⏩40% 🌟+1"
            CardEffectKind.CHRONO_SNIPE -> "⚡${calcCardDamage(card)} ⏪35%"
            CardEffectKind.LIGHT_HEAL -> "❤️+${card.value} 💜-22"
            CardEffectKind.HOLY_BARRIER_EP -> "🛡️+${card.value} 🌟+1"
            CardEffectKind.DIVINE_STRIKE_BUFF -> "✨${calcCardDamage(card)} 💪+2"
            CardEffectKind.PURIFY_CLEANSE -> "💜-${card.value}% 🃏+1"
            CardEffectKind.RADIANT_NOVA -> "✨${calcCardDamage(card)} หมู่ ❤️+10"
            CardEffectKind.FIRE_SLASH -> "🔥${calcCardDamage(card)} +🔥2"
            CardEffectKind.FIREBALL_AOE -> "🔥${calcCardDamage(card)} หมู่"
            CardEffectKind.FLAME_POWER -> "💪+${card.value} 🃏+1"
            CardEffectKind.BURN_IGNITE -> "🔥${calcCardDamage(card)} +🔥5"
            CardEffectKind.INFERNO_DETONATE -> "☄️${calcCardDamage(card)} ระเบิด🔥!"
            CardEffectKind.PIERCE_SHOT -> "⚔️${calcCardDamage(card)} ◆◆"
            CardEffectKind.DOUBLE_SHOT -> "⚔️${calcCardDamage(card)} × 2"
            CardEffectKind.SNARE_DELAY_AOE -> "⏪หมู่ 💥เปราะ"
            CardEffectKind.MARK_PREY -> "🎯${calcCardDamage(card)} 💥 🃏+1"
            CardEffectKind.HEADSHOT_EXECUTE -> "🎯${calcCardDamage(card)} (×2<45%)"
            CardEffectKind.BLOOD_DRAIN -> "🩸${calcCardDamage(card)} ❤️+7"
            CardEffectKind.CRIMSON_PACT -> "⚡+1 💪+${card.value} 🃏+1"
            CardEffectKind.STRESS_FEAST -> "🩸${calcCardDamage(card, ui.teamStress / 5)}"
            CardEffectKind.SANGUINE_NOVA -> "🩸${calcCardDamage(card)} หมู่ ดูดเลือด"
            CardEffectKind.BLOOD_SHIELD -> "🛡️+${card.value + 1} (-3HP)"
            CardEffectKind.FROST_NOVA_DELAY -> "❄️${calcCardDamage(card)} หมู่ ⏪"
            CardEffectKind.SHATTER_BREAK_X2 -> "❄️${calcCardDamage(card)} (×2Break)"
            CardEffectKind.GLACIAL_WALL -> "🛡️+${card.value} 📉อ่อน"
            CardEffectKind.ABSOLUTE_ZERO_BREAK -> "❄️${calcCardDamage(card)} ◆◆◆ ⏪"
            CardEffectKind.DEPLOY_TURRET -> "⚙️ ป้อม +${card.value}"
            CardEffectKind.PLASMA_SHOT_SHIELD -> "🔥${calcCardDamage(card)} 🛡️+5"
            CardEffectKind.OVERCLOCK_DRAW -> "🛡️+${card.value} 🃏+1"
            CardEffectKind.DRONE_BARRAGE -> "⚙️${calcCardDamage(card, ui.turretPower)}×2หมู่"
            CardEffectKind.EMP_SHOCK -> "⚡${calcCardDamage(card)} หมู่ 📉"
            CardEffectKind.SOUL_REAP_KILL_BUFF -> "💀⚔️ ${calcCardDamage(card)}"
            CardEffectKind.VOID_SLASH_AOE -> "🌌${calcCardDamage(card)} หมู่"
            CardEffectKind.DARK_HARVEST_EP -> "🌟+${card.value}EP 🃏+2"
            CardEffectKind.SHADOW_STEP -> "💀${calcCardDamage(card)} ⏩35%"
            CardEffectKind.DEATH_SENTENCE -> "💀${calcCardDamage(card)} (<25%ตาย)"
            // Neutral Cards
            CardEffectKind.NEUTRAL_QUICK_STEP -> "🌐⚔️${calcCardDamage(card)} ⏩35%"
            CardEffectKind.NEUTRAL_GUARD_WALL -> "🌐🛡️+${card.value} 💜-10"
            CardEffectKind.NEUTRAL_FIRST_AID -> "🌐❤️+${card.value} 💜-15"
            CardEffectKind.NEUTRAL_TACTICAL_DRAW -> "🌐🃏+${card.value} 🛡️+5"
            CardEffectKind.NEUTRAL_TIME_CHAIN -> "🌐⚔️${calcCardDamage(card)} ⏪40%"
            CardEffectKind.NEUTRAL_BATON_PASS -> "🌐⏩เพื่อน+45% 🛡️${card.value}"
            CardEffectKind.NEUTRAL_ARMOR_BOMB -> "🌐💣${calcCardDamage(card)} ◆◆"
            CardEffectKind.NEUTRAL_BATTLE_CRY -> "🌐💪+${card.value} 🌟+1EP"
            CardEffectKind.NEUTRAL_WEAKEN_DART -> "🌐⚔️${calcCardDamage(card)} 📉💥"
            CardEffectKind.NEUTRAL_VENOM_FLASK -> "🌐☠️4 🔥3 หมู่"
            CardEffectKind.NEUTRAL_SOUL_SPARK -> "🌐🌟+${card.value}EP 🃏+1"
            CardEffectKind.NEUTRAL_ADRENALINE -> "★⚡+1AP 🃏+1"
            CardEffectKind.NEUTRAL_ECHO_MIRROR -> "★🪞 ร่ายซ้ำ ×2"
            CardEffectKind.NEUTRAL_RIFT_BLADE -> "★🌌${calcCardDamage(card)} ◆◆◆"
            CardEffectKind.NEUTRAL_TIME_REWIND -> "★⏪45% 💜-${card.value}%"
            CardEffectKind.NEUTRAL_AEGIS_DOME -> "★🛡️+${card.value} 🃏+1"
            CardEffectKind.NEUTRAL_OVERLOAD_BURST -> "★⚡${calcCardDamage(card)} หมู่ ⏩"
            CardEffectKind.TRAUMA_CLEAR -> "🧠 คลายสติ +2EP"
        }
    }

    fun createCardInstance(templateId: String, upgraded: Boolean = false): CardInstance {
        val t = CardDatabase.BY_ID[templateId] ?: CardDatabase.ALL.first()
        return CardInstance(
            uid = nextCardUid++,
            id = t.id,
            ownerHeroId = t.ownerHeroId,
            neutral = t.neutral,
            elem = t.elem,
            rarity = t.rarity,
            name = if (upgraded) "${t.name}+" else t.name,
            cost = t.cost,
            type = t.type,
            value = if (upgraded) (t.value * 1.35).roundToInt() else t.value,
            breakDmg = t.breakDmg,
            upgraded = upgraded
        )
    }

    // ==============================================
    // HOME, PARTY SELECTION & TALENTS
    // ==============================================
    fun openHome() {
        ui = ui.copy(screen = Screen.HOME, overlay = Overlay.NONE)
    }

    fun toggleHeroSelection(heroId: String) {
        val tmpl = HeroDatabase.BY_ID[heroId] ?: return
        if (!HeroDatabase.isUnlocked(tmpl, ui.meta)) {
            onHaptic?.invoke(HapticEvent.HEAVY)
            emitFeedback("🔒 ${HeroDatabase.unlockProgressText(tmpl, ui.meta)}", 0xFFF43F5E)
            return
        }
        val cur = ui.selectedPartyIds.toMutableList()
        if (heroId in cur) {
            if (cur.size > 1) cur.remove(heroId)
        } else {
            if (cur.size >= 3) cur.removeAt(0)
            cur.add(heroId)
        }
        onHaptic?.invoke(HapticEvent.LIGHT)
        ui = ui.copy(selectedPartyIds = cur)
    }

    fun changeAscension(delta: Int) {
        val next = (ui.selectedAscension + delta).coerceIn(1, ui.meta.maxAscension)
        if (next != ui.selectedAscension) onHaptic?.invoke(HapticEvent.LIGHT)
        ui = ui.copy(selectedAscension = next)
    }

    fun openTalents() {
        ui = ui.copy(screen = Screen.TALENTS, overlay = Overlay.NONE)
    }

    fun buyTalent(talentId: String) {
        val def = EnemyDatabase.TALENTS.find { it.id == talentId } ?: return
        val curLv = getTalentLevel(talentId)
        if (curLv >= def.maxLevel) return
        val cost = def.baseCost + curLv * def.stepCost
        if (ui.meta.shards < cost) return

        val t = ui.meta.talents
        val updatedTalents = when (talentId) {
            "vitality" -> t.copy(vitality = t.vitality + 1)
            "might" -> t.copy(might = t.might + 1)
            "speed" -> t.copy(speed = t.speed + 1)
            "resolve" -> t.copy(resolve = t.resolve + 1)
            "greed" -> t.copy(greed = t.greed + 1)
            else -> t
        }
        val newMeta = ui.meta.copy(shards = ui.meta.shards - cost, talents = updatedTalents)
        ui = ui.copy(meta = newMeta)
        onPersistMeta?.invoke(newMeta)
        onHaptic?.invoke(HapticEvent.WIN)
    }

    fun getTalentLevel(talentId: String): Int = when (talentId) {
        "vitality" -> ui.meta.talents.vitality
        "might" -> ui.meta.talents.might
        "speed" -> ui.meta.talents.speed
        "resolve" -> ui.meta.talents.resolve
        "greed" -> ui.meta.talents.greed
        else -> 0
    }

    private fun computeSynergies(party: List<HeroState>): List<String> {
        val elems = party.map { it.elem }.toSet()
        val avgSpd = party.map { it.baseSpd }.average()
        val hasDef = party.any { it.id == "ironclad" || it.id == "cleric" }
        val res = mutableListOf<String>()
        if (elems.size == 3) res.add("🌈 3 ธาตุ (+20% ตีแพ้ทาง)")
        if (avgSpd >= 115.0) res.add("💨 ทีมไว (+10% โอกาสคริ)")
        if (hasDef) res.add("🛡️ ทีมสมดุล (-15% Stress)")
        return res
    }

    // ==============================================
    // LAUNCH & RESUME RUN
    // ==============================================
    fun launchRun() {
        if (ui.selectedPartyIds.size != 3) return
        savedRunCache = null
        onPersistRun?.invoke(null)

        val party = ui.selectedPartyIds.map { id ->
            val t = HeroDatabase.BY_ID[id]!!
            HeroState(
                id = t.id,
                name = t.name,
                elem = t.elem,
                baseHp = t.hp,
                baseAtk = t.atk,
                baseSpd = t.spd,
                egoCost = t.egoCost,
                egoName = t.egoName,
                egoDesc = t.egoDesc,
                level = 1,
                xp = 0,
                weapon = GearDatabase.starterGear(GearSlot.WEAPON, nextGearUid++),
                armor = GearDatabase.starterGear(GearSlot.ARMOR, nextGearUid++),
                boots = GearDatabase.starterGear(GearSlot.BOOTS, nextGearUid++),
                deck = t.starterDeck.map { cid -> createCardInstance(cid) }
            )
        }

        val maxHp = calcTeamMaxHp(party, 0)
        ui = ui.copy(
            ascension = ui.selectedAscension,
            floor = 1,
            endless = false,
            gold = 45 + ui.meta.talents.greed * 20,
            elitesKilled = 0,
            maxAp = 2,
            ap = 2,
            cardsPerTurn = 4,
            ep = 1,
            teamHp = maxHp,
            teamMaxHp = maxHp,
            bonusMaxHp = 0,
            teamShield = 0,
            teamStress = 0,
            teamTempStr = 0,
            teamThorns = 0,
            doubleCast = 0,
            turretPower = 0,
            party = party,
            synergies = computeSynergies(party),
            bag = listOf(GearDatabase.create("bWind", nextGearUid++)),
            potions = listOf(EnemyDatabase.POTIONS[0], null),
            relics = emptyList(),
            shopState = null,
            hasSavedRun = true,
            savedRunFloor = 1,
            overlay = Overlay.NONE
        )
        persistActiveRun()
        startBattle(RoomType.NORMAL)
    }

    fun resumeSavedRun() {
        val s = savedRunCache ?: return
        nextCardUid = max(nextCardUid, (s.party.flatMap { it.deck }.maxOfOrNull { it.uid } ?: 0) + 1)
        nextGearUid = max(nextGearUid, (s.bag.maxOfOrNull { it.uid } ?: 0) + 20)
        val relics = s.relicIds.mapNotNull { EnemyDatabase.BOSS_RELIC_BY_ID[it] }
        ui = ui.copy(
            ascension = s.ascension,
            floor = s.floor,
            endless = s.endless,
            gold = s.gold,
            elitesKilled = s.elitesKilled,
            maxAp = s.maxAp,
            cardsPerTurn = s.cardsPerTurn,
            teamHp = s.teamHp,
            bonusMaxHp = s.bonusMaxHp,
            teamStress = s.teamStress,
            party = s.party,
            synergies = computeSynergies(s.party),
            bag = s.bag,
            potions = s.potions,
            relics = relics,
            shopState = null,
            overlay = Overlay.NONE
        )
        ui = ui.copy(teamMaxHp = calcTeamMaxHp())
        if (s.floor <= 1) startBattle(RoomType.NORMAL)
        else {
            ui = ui.copy(floor = s.floor - 1)
            nextFloorChoice()
        }
    }

    private fun persistActiveRun() {
        if (ui.screen == Screen.END || ui.party.isEmpty()) return
        val slimParty = ui.party.map { it.copy(drawPile = emptyList(), discardPile = emptyList(), av = 100.0, nextTurnBoost = 0.0) }
        val data = RunSaveData(
            ascension = ui.ascension,
            floor = ui.floor,
            endless = ui.endless,
            gold = ui.gold,
            elitesKilled = ui.elitesKilled,
            maxAp = ui.maxAp,
            cardsPerTurn = ui.cardsPerTurn,
            teamHp = ui.teamHp,
            bonusMaxHp = ui.bonusMaxHp,
            teamStress = ui.teamStress,
            party = slimParty,
            bag = ui.bag,
            potions = ui.potions,
            relicIds = ui.relics.map { it.id }
        )
        savedRunCache = data
        ui = ui.copy(hasSavedRun = true, savedRunFloor = ui.floor)
        onPersistRun?.invoke(data)
    }

    fun getAct(floor: Int = ui.floor): Int = when {
        floor <= 5 -> 1
        floor <= 10 -> 2
        else -> 3
    }

    // ==============================================
    // TRUE SPEED-BASED ATB BATTLE ENGINE
    // ==============================================
    private fun spawnEnemy(id: String, scale: Double, bonusStr: Int): EnemyState {
        val t = EnemyDatabase.BY_ID[id] ?: EnemyDatabase.ALL.first()
        val hp = (t.baseHp * scale).roundToInt()
        val spd = t.spd + (ui.ascension - 1) * 4
        return EnemyState(
            uid = nextEnemyUid++,
            templateId = t.id,
            name = t.name,
            hp = hp,
            maxHp = hp,
            spd = spd,
            av = BASE_AV / max(40, spd),
            tenacity = t.tenacity,
            maxTenacity = t.tenacity,
            weak = t.weak,
            strength = bonusStr,
            gold = t.gold,
            elite = t.elite,
            boss = t.boss,
            pattern = t.pattern
        )
    }

    fun startBattle(roomType: RoomType) {
        val act = getAct(ui.floor)
        val scale = (1.0 + (ui.floor - 1) * 0.09) * (1.0 + (ui.ascension - 1) * 0.16) * (if (ui.endless) 1.25 else 1.0)
        val bonusStr = ((ui.floor - 1) / 3) + (ui.ascension - 1)

        val spawned = mutableListOf<EnemyState>()
        when (roomType) {
            RoomType.BOSS -> {
                val id = when (act) { 1 -> "boss1"; 2 -> "boss2"; else -> "boss3" }
                spawned.add(spawnEnemy(id, scale, bonusStr))
            }
            RoomType.ELITE -> {
                val mainId = when (act) { 1 -> "bramble"; 2 -> "golem"; else -> "wraith" }
                val helperId = when (act) { 1 -> "wolf"; 2 -> "assassin"; else -> "darkPriest" }
                spawned.add(spawnEnemy(mainId, scale, bonusStr))
                spawned.add(spawnEnemy(helperId, scale * 0.65, bonusStr))
            }
            else -> {
                val pool = when (act) {
                    1 -> listOf("goblin", "slime", "spider", "wolf")
                    2 -> listOf("flame", "gargoyle", "assassin")
                    else -> listOf("keeper", "darkPriest", "drake")
                }
                pool.shuffled(rng).take(2).forEach { spawned.add(spawnEnemy(it, scale, bonusStr)) }
            }
        }

        val readyParty = ui.party.mapIndexed { i, h ->
            val spd = heroStats(h).spd
            h.copy(
                drawPile = h.deck.map { it.copy(epiphanyLit = false) }.shuffled(rng),
                discardPile = emptyList(),
                av = (BASE_AV / max(40, spd)) - i * 0.01,
                nextTurnBoost = 0.0
            )
        }
        val readyEnemies = spawned.mapIndexed { i, e -> e.copy(av = e.av + 0.5 + i * 0.2) }

        val ironcladPassiveShield = if (readyParty.any { it.id == "ironclad" }) 5 else 0
        val relicShield = if (hasRelic("bossShield")) 14 else 0
        val startShield = readyParty.sumOf { heroStats(it).blk } + ironcladPassiveShield + relicShield
        val startThorns = (if (readyParty.any { it.id == "ironclad" }) 2 else 0) + (if (hasRelic("bossShield")) 3 else 0)

        ui = ui.copy(
            screen = Screen.BATTLE,
            overlay = Overlay.NONE,
            party = readyParty,
            enemies = readyEnemies,
            targetEnemyIdx = 0,
            actingEnemyIdx = -1,
            teamShield = startShield,
            teamTempStr = 0,
            teamThorns = startThorns,
            doubleCast = 0,
            turretPower = 0,
            ep = 1,
            hand = emptyList(),
            teamMaxHp = calcTeamMaxHp(readyParty)
        )
        advanceToNextTurn()
    }

    /**
     * Advances the Speed ATB clock to whichever living unit (Hero or Enemy) has the lowest Action Value.
     * Returns true if the next actor is an Enemy (so the ViewModel can animate enemy action after a brief delay).
     */
    fun advanceToNextTurn(): Boolean {
        if (ui.screen != Screen.BATTLE) return false
        if (ui.enemies.isNotEmpty() && ui.enemies.all { it.hp <= 0 }) {
            handleVictory()
            return false
        }

        data class UnitTick(val isHero: Boolean, val idx: Int, val av: Double, val spd: Int)
        val ticks = mutableListOf<UnitTick>()
        ui.party.forEachIndexed { i, h -> ticks.add(UnitTick(true, i, h.av, heroStats(h).spd)) }
        ui.enemies.forEachIndexed { i, e -> if (e.hp > 0) ticks.add(UnitTick(false, i, e.av, e.spd)) }
        ticks.sortWith(compareBy<UnitTick> { it.av }.thenByDescending { it.spd })

        val next = ticks.first()
        val dt = next.av
        val newParty = ui.party.map { it.copy(av = max(0.0, it.av - dt)) }
        val newEnemies = ui.enemies.map { if (it.hp > 0) it.copy(av = max(0.0, it.av - dt)) else it }
        ui = ui.copy(party = newParty, enemies = newEnemies)

        return if (next.isHero) {
            startHeroTurn(next.idx)
            false
        } else {
            ui = ui.copy(
                isPlayerTurn = false,
                actingEnemyIdx = next.idx,
                hand = emptyList()
            )
            refreshTurnQueue()
            true
        }
    }

    private fun startHeroTurn(heroIdx: Int) {
        ui = ui.copy(
            isPlayerTurn = true,
            activeHeroIdx = heroIdx,
            actingEnemyIdx = -1,
            ap = ui.maxAp,
            doubleCast = 0,
            hand = emptyList()
        )
        drawActiveHeroCards(ui.cardsPerTurn)

        // 30% chance to spark Epiphany on 1 un-evolved non-trauma card in hand
        val cands = ui.hand.mapIndexedNotNull { idx, c -> if (c.type != CardType.TRAUMA && !c.evolved) idx else null }
        if (cands.isNotEmpty() && rng.nextDouble() < 0.30) {
            val pickIdx = cands[rng.nextInt(cands.size)]
            val updatedHand = ui.hand.toMutableList()
            updatedHand[pickIdx] = updatedHand[pickIdx].copy(epiphanyLit = true)
            ui = ui.copy(hand = updatedHand)
            emitFeedback("💡 ตื่นรู้!", 0xFFFDE047)
        }

        ensureValidTarget()
        refreshTurnQueue()
    }

    private fun drawActiveHeroCards(count: Int) {
        val heroIdx = ui.activeHeroIdx
        var hero = ui.party.getOrNull(heroIdx) ?: return
        var draw = hero.drawPile.toMutableList()
        var discard = hero.discardPile.toMutableList()
        val hand = ui.hand.toMutableList()

        repeat(count) {
            if (hand.size >= 7) return@repeat
            if (draw.isEmpty()) {
                if (discard.isEmpty()) return@repeat
                draw = discard.shuffled(rng).toMutableList()
                discard = mutableListOf()
            }
            hand.add(draw.removeAt(draw.lastIndex))
        }
        hero = hero.copy(drawPile = draw, discardPile = discard)
        updateHeroAt(heroIdx, hero)
        ui = ui.copy(hand = hand)
    }

    fun getTurnOrderPreview(count: Int = 5): List<TurnQueueEntry> {
        data class Sim(val isHero: Boolean, val idx: Int, val id: String, val name: String, val spd: Int, var av: Double, val active: Boolean)
        val sims = mutableListOf<Sim>()
        ui.party.forEachIndexed { i, h ->
            sims.add(Sim(true, i, h.id, h.name, heroStats(h).spd, h.av, ui.isPlayerTurn && ui.activeHeroIdx == i))
        }
        ui.enemies.forEachIndexed { i, e ->
            if (e.hp > 0) sims.add(Sim(false, i, e.templateId, e.name, e.spd, e.av, !ui.isPlayerTurn && ui.actingEnemyIdx == i))
        }
        if (sims.isEmpty()) return emptyList()

        val result = mutableListOf<TurnQueueEntry>()
        val current = sims.find { it.active }
        if (current != null) {
            result.add(TurnQueueEntry(current.isHero, current.idx, current.id, current.name, current.spd, isNow = true))
            current.av = BASE_AV / max(40, current.spd)
        }
        while (result.size < count) {
            sims.sortWith(compareBy<Sim> { it.av }.thenByDescending { it.spd })
            val nxt = sims.first()
            val dt = nxt.av
            sims.forEach { it.av -= dt }
            result.add(TurnQueueEntry(nxt.isHero, nxt.idx, nxt.id, nxt.name, nxt.spd, isNow = false))
            nxt.av = BASE_AV / max(40, nxt.spd)
        }
        return result
    }

    private fun refreshTurnQueue() {
        ui = ui.copy(turnQueue = getTurnOrderPreview(5))
    }

    fun selectTargetEnemy(idx: Int) {
        if (!ui.isPlayerTurn) return
        val e = ui.enemies.getOrNull(idx) ?: return
        if (e.hp <= 0) return
        ui = ui.copy(targetEnemyIdx = idx)
        onHaptic?.invoke(HapticEvent.LIGHT)
    }

    fun getTargetEnemy(): EnemyState? {
        val current = ui.enemies.getOrNull(ui.targetEnemyIdx)
        if (current != null && current.hp > 0) return current
        return ui.enemies.firstOrNull { it.hp > 0 }
    }

    private fun ensureValidTarget() {
        val cur = ui.enemies.getOrNull(ui.targetEnemyIdx)
        if (cur == null || cur.hp <= 0) {
            val aliveIdx = ui.enemies.indexOfFirst { it.hp > 0 }
            if (aliveIdx >= 0) ui = ui.copy(targetEnemyIdx = aliveIdx)
        }
    }

    // ==============================================
    // PLAY CARD & EXECUTE ALL 69 SKILL EFFECTS
    // ==============================================
    fun playCard(handIndex: Int): Boolean {
        if (ui.screen != Screen.BATTLE || !ui.isPlayerTurn || ui.overlay != Overlay.NONE) return false
        val card = ui.hand.getOrNull(handIndex) ?: return false
        if (card.cost > ui.ap) {
            onHaptic?.invoke(HapticEvent.HEAVY)
            emitFeedback("⚡ พลังไม่พอ!", 0xFFFB7185)
            return false
        }

        val heroIdx = ui.activeHeroIdx
        val newHand = ui.hand.toMutableList()
        newHand.removeAt(handIndex)
        ui = ui.copy(ap = ui.ap - card.cost, hand = newHand)

        if (card.type != CardType.POWER && card.type != CardType.TRAUMA) {
            val h = ui.party[heroIdx]
            updateHeroAt(heroIdx, h.copy(discardPile = h.discardPile + card.copy(epiphanyLit = false)))
        }

        val tmpl = CardDatabase.BY_ID[card.id]!!
        val casts = if (ui.doubleCast > 0 && card.id != "echoMirror") {
            ui = ui.copy(doubleCast = ui.doubleCast - 1)
            2
        } else 1

        repeat(casts) {
            if (ui.enemies.all { it.hp <= 0 }) return@repeat
            executeCardEffect(card, tmpl)
        }

        // Epiphany Permanent Bonuses
        if (card.drawBonus > 0) drawActiveHeroCards(card.drawBonus)
        if (card.epBonus > 0) ui = ui.copy(ep = min(ui.maxEp, ui.ep + card.epBonus))
        if (card.assistBonus > 0 && ui.enemies.any { it.hp > 0 }) {
            ensureValidTarget()
            damageEnemyAt(ui.targetEnemyIdx, card, card.assistBonus, 0)
        }

        // Mecha Turret auto-fire
        if (ui.turretPower > 0 && ui.enemies.any { it.hp > 0 }) {
            ensureValidTarget()
            val idx = ui.targetEnemyIdx
            val t = ui.enemies[idx]
            updateEnemyAt(idx, t.copy(hp = max(0, t.hp - ui.turretPower)))
            emitFeedback("⚙️-${ui.turretPower}", 0xFFFBBF24)
        }

        ui = ui.copy(ep = min(ui.maxEp, ui.ep + 1))

        if (ui.enemies.all { it.hp <= 0 }) {
            handleVictory()
            return true
        }

        ensureValidTarget()
        refreshTurnQueue()

        // Mid-combat Epiphany evolution prompt
        if (card.epiphanyLit && !card.evolved && card.type != CardType.TRAUMA) {
            openEpiphany(heroIdx, card)
        }
        return true
    }

    private fun executeCardEffect(card: CardInstance, tmpl: CardTemplate) {
        val heroIdx = ui.activeHeroIdx
        val targetIdx = ui.targetEnemyIdx.takeIf { ui.enemies.getOrNull(it)?.hp ?: 0 > 0 }
            ?: ui.enemies.indexOfFirst { it.hp > 0 }.coerceAtLeast(0)

        when (tmpl.effect) {
            CardEffectKind.STRIKE, CardEffectKind.VOLT_BREAK, CardEffectKind.ICE_LANCE -> {
                damageEnemyAt(targetIdx, card, calcCardDamage(card), card.breakDmg)
            }
            CardEffectKind.SHIELD -> gainShield(card.value)
            CardEffectKind.SHIELD_SLAM -> damageEnemyAt(targetIdx, card, calcCardDamage(card, ui.teamShield), card.breakDmg)
            CardEffectKind.COUNTER_STANCE -> {
                gainShield(card.value)
                ui = ui.copy(teamThorns = ui.teamThorns + 5)
                emitFeedback("🛡️+${card.value} 🌵+5", 0xFF38BDF8)
            }
            CardEffectKind.IRON_FORTRESS -> {
                gainShield(card.value)
                reduceStress(18)
                ui = ui.copy(teamThorns = ui.teamThorns + 6)
            }
            CardEffectKind.POISON_STRIKE -> {
                damageEnemyAt(targetIdx, card, calcCardDamage(card), card.breakDmg)
                modifyEnemy(targetIdx) { it.copy(poison = it.poison + 4 + card.bonusVal) }
            }
            CardEffectKind.HASTE_STRIKE -> {
                damageEnemyAt(targetIdx, card, calcCardDamage(card), card.breakDmg)
                boostHeroNextTurn(heroIdx, 0.22)
            }
            CardEffectKind.CATALYST_POISON -> {
                modifyEnemy(targetIdx) { it.copy(poison = (it.poison + 3) * max(2, card.value)) }
                emitFeedback("☠️×${max(2, card.value)}!", 0xFF4ADE80)
                onHaptic?.invoke(HapticEvent.LIGHT)
            }
            CardEffectKind.VENOM_MIST_AOE -> {
                hitAllEnemies(card, calcCardDamage(card), card.breakDmg)
                ui.enemies.forEachIndexed { i, e -> if (e.hp > 0) updateEnemyAt(i, e.copy(poison = e.poison + 4)) }
            }
            CardEffectKind.DETONATE_POISON -> {
                val p = ui.enemies.getOrNull(targetIdx)?.poison ?: 0
                damageEnemyAt(targetIdx, card, calcCardDamage(card, p * 2), card.breakDmg)
                modifyEnemy(targetIdx) { it.copy(poison = max(0, it.poison / 2)) }
            }
            CardEffectKind.TIME_DELAY_STRIKE -> {
                damageEnemyAt(targetIdx, card, calcCardDamage(card), card.breakDmg)
                delayEnemyAt(targetIdx, 45)
            }
            CardEffectKind.ALLY_ADVANCE_SHIELD -> {
                boostNextAllyTurn(40)
                gainShield(7)
            }
            CardEffectKind.TEMPO_OVERDRIVE -> {
                drawActiveHeroCards(2)
                boostHeroNextTurn(heroIdx, 0.40)
                ui = ui.copy(ep = min(ui.maxEp, ui.ep + 1))
                emitFeedback("⏩เวลาเร่ง +40%!", 0xFF22D3EE)
            }
            CardEffectKind.CHRONO_SNIPE -> {
                modifyEnemy(targetIdx) { it.copy(block = 0) }
                damageEnemyAt(targetIdx, card, calcCardDamage(card), card.breakDmg)
                delayEnemyAt(targetIdx, 35)
            }
            CardEffectKind.LIGHT_HEAL -> {
                healTeam(card.value)
                reduceStress(22)
            }
            CardEffectKind.HOLY_BARRIER_EP -> {
                gainShield(card.value)
                ui = ui.copy(ep = min(ui.maxEp, ui.ep + 1))
            }
            CardEffectKind.DIVINE_STRIKE_BUFF -> {
                damageEnemyAt(targetIdx, card, calcCardDamage(card), card.breakDmg)
                ui = ui.copy(teamTempStr = ui.teamTempStr + 2)
                emitFeedback("💪+2 ทีม!", 0xFFFDE047)
            }
            CardEffectKind.PURIFY_CLEANSE -> {
                reduceStress(card.value)
                ui = ui.copy(hand = ui.hand.filter { it.type != CardType.TRAUMA })
                drawActiveHeroCards(1)
                emitFeedback("✨ ชำระล้าง!", 0xFFFDE047)
            }
            CardEffectKind.RADIANT_NOVA -> {
                hitAllEnemies(card, calcCardDamage(card), card.breakDmg)
                healTeam(10)
            }
            CardEffectKind.FIRE_SLASH -> {
                damageEnemyAt(targetIdx, card, calcCardDamage(card), card.breakDmg)
                modifyEnemy(targetIdx) { it.copy(burn = it.burn + 2) }
            }
            CardEffectKind.FIREBALL_AOE -> {
                hitAllEnemies(card, calcCardDamage(card), card.breakDmg)
                ui.enemies.forEachIndexed { i, e -> if (e.hp > 0) updateEnemyAt(i, e.copy(burn = e.burn + 3)) }
            }
            CardEffectKind.FLAME_POWER -> {
                ui = ui.copy(teamTempStr = ui.teamTempStr + card.value)
                drawActiveHeroCards(1)
                emitFeedback("💪+${card.value}!", 0xFFF97316)
            }
            CardEffectKind.BURN_IGNITE -> {
                damageEnemyAt(targetIdx, card, calcCardDamage(card), card.breakDmg)
                modifyEnemy(targetIdx) { it.copy(burn = it.burn + 5) }
            }
            CardEffectKind.INFERNO_DETONATE -> {
                ui.enemies.forEachIndexed { i, e ->
                    if (e.hp > 0) {
                        val bonus = e.burn * 2
                        damageEnemyAt(i, card, calcCardDamage(card, bonus), card.breakDmg)
                    }
                }
            }
            CardEffectKind.PIERCE_SHOT -> {
                modifyEnemy(targetIdx) { it.copy(block = 0) }
                damageEnemyAt(targetIdx, card, calcCardDamage(card), card.breakDmg)
            }
            CardEffectKind.DOUBLE_SHOT -> {
                val d = calcCardDamage(card)
                damageEnemyAt(targetIdx, card, d, card.breakDmg)
                if ((ui.enemies.getOrNull(targetIdx)?.hp ?: 0) > 0) {
                    damageEnemyAt(targetIdx, card, d, card.breakDmg)
                }
            }
            CardEffectKind.SNARE_DELAY_AOE -> {
                ui.enemies.forEachIndexed { i, e ->
                    if (e.hp > 0) {
                        delayEnemyAt(i, 35)
                        modifyEnemy(i) { it.copy(vulnerable = it.vulnerable + 2) }
                    }
                }
            }
            CardEffectKind.MARK_PREY -> {
                damageEnemyAt(targetIdx, card, calcCardDamage(card), card.breakDmg)
                modifyEnemy(targetIdx) { it.copy(vulnerable = it.vulnerable + 2) }
                drawActiveHeroCards(1)
            }
            CardEffectKind.HEADSHOT_EXECUTE -> {
                val e = ui.enemies.getOrNull(targetIdx)
                val mult = if (e != null && e.hp.toDouble() / e.maxHp <= 0.45) 2 else 1
                damageEnemyAt(targetIdx, card, calcCardDamage(card) * mult, card.breakDmg)
            }
            CardEffectKind.BLOOD_DRAIN -> {
                damageEnemyAt(targetIdx, card, calcCardDamage(card), card.breakDmg)
                healTeam(7)
            }
            CardEffectKind.CRIMSON_PACT -> {
                ui = ui.copy(teamHp = max(1, ui.teamHp - 5), ap = ui.ap + 1, teamTempStr = ui.teamTempStr + card.value)
                drawActiveHeroCards(1)
                emitFeedback("🩸⚡+1AP 💪+${card.value}", 0xFFFB7185)
            }
            CardEffectKind.STRESS_FEAST -> {
                val bonus = ui.teamStress / 5
                reduceStress(30)
                damageEnemyAt(targetIdx, card, calcCardDamage(card, bonus), card.breakDmg)
            }
            CardEffectKind.SANGUINE_NOVA -> {
                val aliveCount = ui.enemies.count { it.hp > 0 }
                hitAllEnemies(card, calcCardDamage(card), card.breakDmg)
                healTeam(aliveCount * 5)
            }
            CardEffectKind.BLOOD_SHIELD -> {
                ui = ui.copy(teamHp = max(1, ui.teamHp - 3))
                gainShield(card.value + 1)
            }
            CardEffectKind.FROST_NOVA_DELAY -> {
                hitAllEnemies(card, calcCardDamage(card), card.breakDmg)
                ui.enemies.forEachIndexed { i, e -> if (e.hp > 0) delayEnemyAt(i, 35) }
            }
            CardEffectKind.SHATTER_BREAK_X2 -> {
                val e = ui.enemies.getOrNull(targetIdx)
                val mult = if (e?.broken == true) 2 else 1
                damageEnemyAt(targetIdx, card, calcCardDamage(card) * mult, card.breakDmg)
            }
            CardEffectKind.GLACIAL_WALL -> {
                gainShield(card.value)
                modifyEnemy(targetIdx) { it.copy(weakened = it.weakened + 2) }
            }
            CardEffectKind.ABSOLUTE_ZERO_BREAK -> {
                damageEnemyAt(targetIdx, card, calcCardDamage(card), card.breakDmg, ignoreWeakCheck = true)
                delayEnemyAt(targetIdx, 50)
            }
            CardEffectKind.DEPLOY_TURRET -> {
                ui = ui.copy(turretPower = ui.turretPower + card.value)
                emitFeedback("⚙️ ป้อม+${card.value}!", 0xFFFBBF24)
            }
            CardEffectKind.PLASMA_SHOT_SHIELD -> {
                damageEnemyAt(targetIdx, card, calcCardDamage(card), card.breakDmg)
                gainShield(5)
            }
            CardEffectKind.OVERCLOCK_DRAW -> {
                gainShield(card.value)
                drawActiveHeroCards(1)
            }
            CardEffectKind.DRONE_BARRAGE -> {
                val d = calcCardDamage(card, ui.turretPower)
                hitAllEnemies(card, d, card.breakDmg)
                if (ui.enemies.any { it.hp > 0 }) hitAllEnemies(card, d, card.breakDmg)
            }
            CardEffectKind.EMP_SHOCK -> {
                hitAllEnemies(card, calcCardDamage(card), card.breakDmg)
                ui.enemies.forEachIndexed { i, e -> if (e.hp > 0) modifyEnemy(i) { it.copy(weakened = it.weakened + 2) } }
            }
            CardEffectKind.SOUL_REAP_KILL_BUFF -> {
                damageEnemyAt(targetIdx, card, calcCardDamage(card), card.breakDmg)
                if ((ui.enemies.getOrNull(targetIdx)?.hp ?: 1) <= 0) {
                    ui = ui.copy(teamTempStr = ui.teamTempStr + 3)
                    emitFeedback("💀 +3 ATK!", 0xFFE879F9)
                }
            }
            CardEffectKind.VOID_SLASH_AOE -> {
                ui.enemies.forEachIndexed { i, e -> if (e.hp > 0) updateEnemyAt(i, e.copy(block = 0)) }
                hitAllEnemies(card, calcCardDamage(card), card.breakDmg)
            }
            CardEffectKind.DARK_HARVEST_EP -> {
                ui = ui.copy(ep = min(ui.maxEp, ui.ep + card.value))
                drawActiveHeroCards(2)
            }
            CardEffectKind.SHADOW_STEP -> {
                damageEnemyAt(targetIdx, card, calcCardDamage(card), card.breakDmg)
                boostHeroNextTurn(heroIdx, 0.35)
                gainShield(5)
            }
            CardEffectKind.DEATH_SENTENCE -> {
                val e = ui.enemies.getOrNull(targetIdx)
                if (e != null && e.hp.toDouble() / e.maxHp <= 0.25) {
                    updateEnemyAt(targetIdx, e.copy(hp = 0))
                    emitFeedback("💀 ประหาร!", 0xFFE879F9)
                    onHaptic?.invoke(HapticEvent.HEAVY)
                } else {
                    damageEnemyAt(targetIdx, card, calcCardDamage(card), card.breakDmg)
                }
            }
            // ==================== 18 NEUTRAL SHOP CARDS ====================
            CardEffectKind.NEUTRAL_QUICK_STEP -> {
                damageEnemyAt(targetIdx, card, calcCardDamage(card), card.breakDmg)
                boostHeroNextTurn(heroIdx, 0.35)
            }
            CardEffectKind.NEUTRAL_GUARD_WALL -> {
                gainShield(card.value)
                reduceStress(10)
            }
            CardEffectKind.NEUTRAL_FIRST_AID -> {
                healTeam(card.value)
                reduceStress(15)
            }
            CardEffectKind.NEUTRAL_TACTICAL_DRAW -> {
                drawActiveHeroCards(card.value)
                gainShield(5)
            }
            CardEffectKind.NEUTRAL_TIME_CHAIN -> {
                damageEnemyAt(targetIdx, card, calcCardDamage(card), card.breakDmg)
                delayEnemyAt(targetIdx, 40)
            }
            CardEffectKind.NEUTRAL_BATON_PASS -> {
                boostNextAllyTurn(45)
                gainShield(card.value)
            }
            CardEffectKind.NEUTRAL_ARMOR_BOMB -> {
                damageEnemyAt(targetIdx, card, calcCardDamage(card), card.breakDmg, ignoreWeakCheck = true)
            }
            CardEffectKind.NEUTRAL_BATTLE_CRY -> {
                ui = ui.copy(teamTempStr = ui.teamTempStr + card.value, ep = min(ui.maxEp, ui.ep + 1))
                emitFeedback("💪+${card.value} 🌟+1EP", 0xFFFDE047)
            }
            CardEffectKind.NEUTRAL_WEAKEN_DART -> {
                damageEnemyAt(targetIdx, card, calcCardDamage(card), card.breakDmg)
                modifyEnemy(targetIdx) { it.copy(weakened = it.weakened + 2, vulnerable = it.vulnerable + 2) }
            }
            CardEffectKind.NEUTRAL_IRON_SKIN -> {
                gainShield(card.value)
                ui = ui.copy(teamThorns = ui.teamThorns + 4)
            }
            CardEffectKind.NEUTRAL_VENOM_FLASK -> {
                ui.enemies.forEachIndexed { i, e -> if (e.hp > 0) updateEnemyAt(i, e.copy(poison = e.poison + 4, burn = e.burn + 3)) }
                emitFeedback("☠️4 🔥3 หมู่!", 0xFF4ADE80)
            }
            CardEffectKind.NEUTRAL_SOUL_SPARK -> {
                ui = ui.copy(ep = min(ui.maxEp, ui.ep + card.value))
                drawActiveHeroCards(1)
            }
            CardEffectKind.NEUTRAL_ADRENALINE -> {
                ui = ui.copy(ap = ui.ap + 1)
                drawActiveHeroCards(1)
                emitFeedback("⚡+1 AP!", 0xFF22D3EE)
            }
            CardEffectKind.NEUTRAL_ECHO_MIRROR -> {
                ui = ui.copy(doubleCast = ui.doubleCast + card.value)
                emitFeedback("🪞 ร่ายซ้ำ ×2!", 0xFFFDE047)
            }
            CardEffectKind.NEUTRAL_RIFT_BLADE -> {
                damageEnemyAt(targetIdx, card, calcCardDamage(card), card.breakDmg, ignoreWeakCheck = true)
            }
            CardEffectKind.NEUTRAL_TIME_REWIND -> {
                ui.enemies.forEachIndexed { i, e -> if (e.hp > 0) delayEnemyAt(i, 45) }
                reduceStress(card.value)
            }
            CardEffectKind.NEUTRAL_AEGIS_DOME -> {
                gainShield(card.value)
                drawActiveHeroCards(1)
            }
            CardEffectKind.NEUTRAL_OVERLOAD_BURST -> {
                ui.enemies.forEachIndexed { i, e -> if (e.hp > 0) updateEnemyAt(i, e.copy(block = 0)) }
                hitAllEnemies(card, calcCardDamage(card), card.breakDmg)
                boostHeroNextTurn(heroIdx, 0.30)
            }
            CardEffectKind.TRAUMA_CLEAR -> {
                ui = ui.copy(ep = min(ui.maxEp, ui.ep + 2))
                emitFeedback("✨ ฟื้นสติ +2EP!", 0xFFC084FC)
            }
        }
    }

    private fun damageEnemyAt(idx: Int, card: CardInstance, rawDmg: Int, breakPower: Int, ignoreWeakCheck: Boolean = false) {
        val e = ui.enemies.getOrNull(idx) ?: return
        if (e.hp <= 0) return

        val actor = activeHero()
        val critChance = 0.08 + if (ui.synergies.any { it.contains("ทีมไว") }) 0.10 else 0.0
        val isCrit = rng.nextDouble() < critChance
        var dmg = if (isCrit) (rawDmg * 1.35).roundToInt() else rawDmg

        var blk = e.block
        if (blk > 0) {
            val abs = min(blk, dmg)
            blk -= abs
            dmg -= abs
        }
        val newHp = max(0, e.hp - dmg)
        var updated = e.copy(hp = newHp, block = blk)
        emitFeedback(if (isCrit) "💥-$dmg!" else "-$dmg", if (isCrit) 0xFFFDE047 else 0xFFFB7185)
        onHaptic?.invoke(HapticEvent.LIGHT)

        val effElem = if (card.neutral && actor != null) actor.elem else card.elem
        val hitsWeak = ignoreWeakCheck || effElem in updated.weak
        if (updated.hp > 0 && breakPower > 0 && !updated.broken && hitsWeak) {
            val newTen = max(0, updated.tenacity - breakPower)
            if (newTen == 0) {
                val unitAv = BASE_AV / max(40, updated.spd)
                updated = updated.copy(tenacity = 0, broken = true, av = updated.av + unitAv * 0.5)
                updateEnemyAt(idx, updated)
                reduceStress(15)
                drawActiveHeroCards(1)
                recordBreak()
                onHaptic?.invoke(HapticEvent.HEAVY)
                emitFeedback("💥 BREAK! ⏪50%", 0xFFFDE047)
                return
            } else {
                updated = updated.copy(tenacity = newTen)
            }
        }
        updateEnemyAt(idx, updated)
    }

    private fun hitAllEnemies(card: CardInstance, dmg: Int, breakPower: Int, ignoreWeakCheck: Boolean = false) {
        ui.enemies.forEachIndexed { i, e ->
            if (e.hp > 0) damageEnemyAt(i, card, dmg, breakPower, ignoreWeakCheck)
        }
    }

    private fun delayEnemyAt(idx: Int, pct: Int) {
        val e = ui.enemies.getOrNull(idx) ?: return
        if (e.hp <= 0) return
        val unitAv = BASE_AV / max(40, e.spd)
        updateEnemyAt(idx, e.copy(av = e.av + unitAv * (pct / 100.0)))
        emitFeedback("⏪ถอย $pct%!", 0xFF38BDF8)
    }

    private fun boostHeroNextTurn(heroIdx: Int, amount: Double) {
        val h = ui.party.getOrNull(heroIdx) ?: return
        updateHeroAt(heroIdx, h.copy(nextTurnBoost = min(0.60, h.nextTurnBoost + amount)))
    }

    private fun boostNextAllyTurn(pct: Int) {
        val curIdx = ui.activeHeroIdx
        val target = ui.party.mapIndexed { i, h -> i to h }
            .filter { it.first != curIdx }
            .minByOrNull { it.second.av } ?: return
        val unitAv = BASE_AV / max(40, heroStats(target.second).spd)
        updateHeroAt(target.first, target.second.copy(av = max(1.0, target.second.av - unitAv * (pct / 100.0))))
        emitFeedback("⏩${target.second.name} ขึ้นคิว!", 0xFF22D3EE)
    }

    // ==============================================
    // END HERO TURN & EXECUTE ENEMY TURN
    // ==============================================
    fun endHeroTurn(): Boolean {
        if (ui.screen != Screen.BATTLE || !ui.isPlayerTurn || ui.overlay != Overlay.NONE) return false
        val idx = ui.activeHeroIdx
        val h = ui.party[idx]
        val newDiscard = h.discardPile + ui.hand.map { it.copy(epiphanyLit = false) }
        val spd = heroStats(h).spd
        val boost = min(0.60, h.nextTurnBoost)
        val newAv = (BASE_AV / max(40, spd)) * (1.0 - boost)
        updateHeroAt(idx, h.copy(discardPile = newDiscard, av = newAv, nextTurnBoost = 0.0))
        ui = ui.copy(hand = emptyList())
        return advanceToNextTurn()
    }

    /**
     * Resolves the currently acting enemy's turn, then advances ATB clock.
     * Returns true if another enemy acts immediately next.
     */
    fun resolveEnemyTurn(): Boolean {
        if (ui.screen != Screen.BATTLE || ui.isPlayerTurn) return false
        val idx = ui.actingEnemyIdx
        var e = ui.enemies.getOrNull(idx)
        if (e == null || e.hp <= 0) return advanceToNextTurn()

        e = e.copy(block = 0, vulnerable = max(0, e.vulnerable - 1))

        // Poison & Burn DoTs tick on the enemy's own turn!
        val dotDmg = e.poison + e.burn
        if (dotDmg > 0) {
            e = e.copy(
                hp = max(0, e.hp - dotDmg),
                poison = max(0, e.poison - 1),
                burn = max(0, e.burn - 1)
            )
            updateEnemyAt(idx, e)
            emitFeedback("☠️🔥-$dotDmg", 0xFF4ADE80)
            if (e.hp <= 0) {
                if (ui.enemies.all { it.hp <= 0 }) {
                    handleVictory()
                    return false
                }
                return advanceToNextTurn()
            }
        }

        val wasBroken = e.broken
        val intent = e.currentIntent()
        val wasWeakened = e.weakened > 0
        e = e.copy(
            intentIdx = e.intentIdx + 1,
            broken = false,
            tenacity = if (wasBroken) e.maxTenacity else e.tenacity,
            weakened = max(0, e.weakened - 1)
        )

        var mult = if (wasBroken) 0.70 else 1.0
        if (wasWeakened) mult *= 0.75

        if (intent.type == EnemyIntentType.HEAL_ALLIES) {
            ui = ui.copy(enemies = ui.enemies.map { a -> if (a.hp > 0) a.copy(hp = min(a.maxHp, a.hp + intent.heal)) else a })
            emitFeedback("💚+${intent.heal}", 0xFF4ADE80)
        }
        if (intent.block > 0) e = e.copy(block = e.block + intent.block)

        val totalDmg = max(2, ((intent.damage + e.strength) * mult).roundToInt())
        var dmgLeft = totalDmg
        var shield = ui.teamShield
        if (shield > 0) {
            val blocked = min(shield, dmgLeft)
            shield -= blocked
            dmgLeft -= blocked
        }
        // Soft shield decay (35%) after absorbing an enemy attack
        shield = floor(shield * 0.65).toInt()
        ui = ui.copy(teamShield = shield)

        // Thorns reflect back to attacking enemy!
        if (ui.teamThorns > 0 && e.hp > 0) {
            e = e.copy(hp = max(0, e.hp - ui.teamThorns))
        }

        if (dmgLeft > 0) {
            val nextHp = max(0, ui.teamHp - dmgLeft)
            ui = ui.copy(teamHp = nextHp)
            onHaptic?.invoke(HapticEvent.HEAVY)
            emitFeedback("-$dmgLeft HP!", 0xFFEF4444)
            addStress((intent.stress * mult).roundToInt())
        } else {
            onHaptic?.invoke(HapticEvent.SHIELD)
            emitFeedback("🛡️ BLOCK!", 0xFF38BDF8)
        }

        e = e.copy(av = BASE_AV / max(40, e.spd))
        updateEnemyAt(idx, e)

        if (ui.teamHp <= 0) {
            finishRun(won = false)
            return false
        }
        if (ui.enemies.all { it.hp <= 0 }) {
            handleVictory()
            return false
        }

        ui = ui.copy(actingEnemyIdx = -1)
        return advanceToNextTurn()
    }

    // ==============================================
    // EPIPHANY, EGO SKILLS & POTIONS
    // ==============================================
    private fun openEpiphany(heroIdx: Int, card: CardInstance) {
        val pool = listOf(
            EpiphanyOption("draw", "🃏 เสริมจั่ว (+1 ใบ)", "ร่ายใบนี้แล้วจั่วเพิ่ม +1 ใบถาวร!"),
            EpiphanyOption("cost", "⚡ ลดคอสต์ -1 AP!", "ร่ายง่ายขึ้นถาวรตลอดรัน!"),
            EpiphanyOption("ep", "🌟 ชาร์จ Ego +2 EP", "ร่ายแล้วได้ +2 EP & พลัง +4!"),
            EpiphanyOption("assist", "🤝 ตีประสาน +7", "ร่ายแล้วทีมยิงซ้ำฟรี +7 ดาเมจ!")
        ).shuffled(rng).take(2)
        ui = ui.copy(
            overlay = Overlay.EPIPHANY,
            pendingEpiphanyHeroIdx = heroIdx,
            pendingEpiphanyCard = card,
            epiphanyOptions = pool
        )
    }

    fun chooseEpiphany(optionId: String) {
        val card = ui.pendingEpiphanyCard ?: return
        val hIdx = ui.pendingEpiphanyHeroIdx
        val evolved = when (optionId) {
            "draw" -> card.copy(drawBonus = card.drawBonus + 1)
            "cost" -> card.copy(cost = max(0, card.cost - 1))
            "ep" -> card.copy(epBonus = card.epBonus + 2, value = card.value + 4)
            else -> card.copy(assistBonus = card.assistBonus + 7)
        }.copy(evolved = true, epiphanyLit = false, name = if (card.name.startsWith("★")) card.name else "★${card.name}")

        val hero = ui.party[hIdx]
        val replace: (List<CardInstance>) -> List<CardInstance> = { list -> list.map { if (it.uid == card.uid) evolved else it } }
        updateHeroAt(hIdx, hero.copy(deck = replace(hero.deck), discardPile = replace(hero.discardPile), drawPile = replace(hero.drawPile)))
        ui = ui.copy(overlay = Overlay.NONE, pendingEpiphanyCard = null)
        onHaptic?.invoke(HapticEvent.WIN)
        persistActiveRun()
    }

    fun openOverlay(overlay: Overlay) {
        ui = ui.copy(overlay = overlay)
    }

    fun closeOverlay() {
        ui = ui.copy(overlay = Overlay.NONE)
    }

    fun usePotion(slotIndex: Int) {
        if (ui.screen != Screen.BATTLE || !ui.isPlayerTurn) return
        val p = ui.potions.getOrNull(slotIndex) ?: return
        val nextPots = ui.potions.toMutableList()
        nextPots[slotIndex] = null
        ui = ui.copy(potions = nextPots, overlay = Overlay.NONE)
        onHaptic?.invoke(HapticEvent.SHIELD)

        when (p.id) {
            "healPot" -> { healTeam(24); reduceStress(15) }
            "calmPot" -> { reduceStress(50); ui = ui.copy(hand = ui.hand.filter { it.type != CardType.TRAUMA }) }
            "hastePot" -> { ui = ui.copy(ap = ui.ap + 1); drawActiveHeroCards(2) }
            "breakPot" -> hitAllEnemies(createCardInstance("armorBreakBomb"), 15, 2, ignoreWeakCheck = true)
            "shieldPot" -> gainShield(18)
            "egoPot" -> ui = ui.copy(ep = min(ui.maxEp, ui.ep + 3))
        }
        if (ui.enemies.all { it.hp <= 0 }) handleVictory()
        else refreshTurnQueue()
    }

    fun castEgoSkill(heroIdx: Int) {
        if (ui.screen != Screen.BATTLE || !ui.isPlayerTurn) return
        val h = ui.party.getOrNull(heroIdx) ?: return
        if (ui.ep < h.egoCost) return

        ui = ui.copy(ep = ui.ep - h.egoCost, overlay = Overlay.NONE)
        onHaptic?.invoke(HapticEvent.HEAVY)
        emitFeedback("🌟 ${h.egoName}!", 0xFFFDE047)

        val atk = heroStats(h).atk
        val dummy = CardInstance(0, "ego", h.id, false, h.elem, CardRarity.RARE, h.egoName, 0, CardType.ATTACK, 0)
        ensureValidTarget()
        val tIdx = ui.targetEnemyIdx

        when (h.id) {
            "ironclad" -> { gainShield(24); ui = ui.copy(teamThorns = ui.teamThorns + 5); reduceStress(25) }
            "venom" -> ui.enemies.forEachIndexed { i, e -> if (e.hp > 0) { modifyEnemy(i) { it.copy(poison = it.poison + 6) }; damageEnemyAt(i, dummy, 4, 1) } }
            "chrono" -> { drawActiveHeroCards(1); ui.enemies.forEachIndexed { i, e -> if (e.hp > 0) delayEnemyAt(i, 55) } }
            "cleric" -> { healTeam(24); reduceStress(45) }
            "pyro" -> { hitAllEnemies(dummy, 22 + atk, 2); ui.enemies.forEachIndexed { i, e -> if (e.hp > 0) modifyEnemy(i) { it.copy(burn = it.burn + 5) } } }
            "ranger" -> { modifyEnemy(tIdx) { it.copy(vulnerable = it.vulnerable + 2) }; damageEnemyAt(tIdx, dummy, 18 + atk, 3) }
            "vampire" -> { hitAllEnemies(dummy, 16 + atk, 1); healTeam(18) }
            "frost" -> { hitAllEnemies(dummy, 14 + atk, 2); ui.enemies.forEachIndexed { i, e -> if (e.hp > 0) delayEnemyAt(i, 40) } }
            "mecha" -> { ui = ui.copy(turretPower = ui.turretPower + 5); gainShield(16) }
            "reaper" -> {
                val e = ui.enemies.getOrNull(tIdx)
                if (e != null) {
                    modifyEnemy(tIdx) { it.copy(block = 0) }
                    if (e.hp.toDouble() / e.maxHp <= 0.30) updateEnemyAt(tIdx, e.copy(hp = 0))
                    else damageEnemyAt(tIdx, dummy, 26 + atk, 2)
                }
            }
        }
        if (ui.enemies.all { it.hp <= 0 }) handleVictory()
        else refreshTurnQueue()
    }

    // ==============================================
    // SIMPLE GEAR: EQUIP / SWAP OR SELL ONLY (NO ENHANCE!)
    // ==============================================
    fun openLootGearOverlay(gear: GearItem, bagIndex: Int = -1, onDone: (() -> Unit)? = null) {
        lootAfterAction = onDone
        ui = ui.copy(overlay = Overlay.LOOT_GEAR, pendingLootGear = gear, pendingLootBagIndex = bagIndex)
    }

    fun equipPendingLootToHero(heroIdx: Int) {
        val gear = ui.pendingLootGear ?: return
        val h = ui.party.getOrNull(heroIdx) ?: return
        val oldGear = h.gearFor(gear.slot)
        val newBag = ui.bag.toMutableList()
        if (ui.pendingLootBagIndex >= 0 && ui.pendingLootBagIndex < newBag.size) {
            newBag.removeAt(ui.pendingLootBagIndex)
        }
        newBag.add(oldGear)
        updateHeroAt(heroIdx, h.withGear(gear.slot, gear))

        val newMaxHp = calcTeamMaxHp()
        ui = ui.copy(
            bag = newBag,
            teamMaxHp = newMaxHp,
            teamHp = min(newMaxHp, ui.teamHp + max(0, gear.hp - oldGear.hp)),
            overlay = Overlay.NONE,
            pendingLootGear = null,
            pendingLootBagIndex = -1
        )
        recordGearAction()
        onHaptic?.invoke(HapticEvent.WIN)
        refreshTurnQueue()
        persistActiveRun()
        val cb = lootAfterAction; lootAfterAction = null; cb?.invoke()
    }

    fun stashPendingLoot() {
        val gear = ui.pendingLootGear ?: return
        val newBag = if (ui.pendingLootBagIndex < 0) ui.bag + gear else ui.bag
        ui = ui.copy(bag = newBag, overlay = Overlay.NONE, pendingLootGear = null, pendingLootBagIndex = -1)
        persistActiveRun()
        val cb = lootAfterAction; lootAfterAction = null; cb?.invoke()
    }

    fun sellPendingLoot() {
        val gear = ui.pendingLootGear ?: return
        val newBag = ui.bag.toMutableList()
        if (ui.pendingLootBagIndex >= 0 && ui.pendingLootBagIndex < newBag.size) {
            newBag.removeAt(ui.pendingLootBagIndex)
        }
        ui = ui.copy(
            bag = newBag,
            gold = ui.gold + gear.sellPrice,
            overlay = Overlay.NONE,
            pendingLootGear = null,
            pendingLootBagIndex = -1
        )
        recordGearAction()
        onHaptic?.invoke(HapticEvent.LIGHT)
        emitFeedback("+${gear.sellPrice}🪙", 0xFFFBBF24)
        persistActiveRun()
        val cb = lootAfterAction; lootAfterAction = null; cb?.invoke()
    }

    fun swapBagGearToHero(heroIdx: Int, bagIndex: Int) {
        val gear = ui.bag.getOrNull(bagIndex) ?: return
        val h = ui.party.getOrNull(heroIdx) ?: return
        val oldGear = h.gearFor(gear.slot)
        val newBag = ui.bag.toMutableList()
        newBag[bagIndex] = oldGear
        updateHeroAt(heroIdx, h.withGear(gear.slot, gear))
        val newMaxHp = calcTeamMaxHp()
        ui = ui.copy(bag = newBag, teamMaxHp = newMaxHp, teamHp = min(newMaxHp, ui.teamHp))
        recordGearAction()
        onHaptic?.invoke(HapticEvent.LIGHT)
        refreshTurnQueue()
        persistActiveRun()
    }

    fun sellBagGear(bagIndex: Int) {
        val gear = ui.bag.getOrNull(bagIndex) ?: return
        val newBag = ui.bag.toMutableList()
        newBag.removeAt(bagIndex)
        ui = ui.copy(bag = newBag, gold = ui.gold + gear.sellPrice)
        recordGearAction()
        onHaptic?.invoke(HapticEvent.LIGHT)
        emitFeedback("ขาย +${gear.sellPrice}🪙", 0xFFFBBF24)
        persistActiveRun()
    }

    // ==============================================
    // 🌐 NEUTRAL CARD ASSIGNMENT (1-TAP TO ANY HERO DECK!)
    // ==============================================
    fun openAssignNeutralCard(card: CardInstance, shopIdx: Int = -1, shopPrice: Int = 0, onDone: (() -> Unit)? = null) {
        neutralAfterAction = onDone
        ui = ui.copy(
            overlay = Overlay.ASSIGN_NEUTRAL,
            pendingNeutralCard = card,
            pendingNeutralShopIdx = shopIdx,
            pendingNeutralShopPrice = shopPrice
        )
    }

    fun assignPendingNeutralCardToHero(heroIdx: Int) {
        val card = ui.pendingNeutralCard ?: return
        val h = ui.party.getOrNull(heroIdx) ?: return
        updateHeroAt(heroIdx, h.copy(deck = h.deck + card))

        var nextGold = ui.gold
        var nextShop = ui.shopState
        if (ui.pendingNeutralShopIdx >= 0 && nextShop != null) {
            nextGold -= ui.pendingNeutralShopPrice
            val nextList = nextShop.neutralCards.toMutableList()
            nextList[ui.pendingNeutralShopIdx] = null
            nextShop = nextShop.copy(neutralCards = nextList)
        }

        ui = ui.copy(
            gold = nextGold,
            shopState = nextShop,
            overlay = Overlay.NONE,
            pendingNeutralCard = null,
            pendingNeutralShopIdx = -1,
            pendingNeutralShopPrice = 0
        )
        onHaptic?.invoke(HapticEvent.WIN)
        emitFeedback("🌐 → ${h.name}!", 0xFF22D3EE)
        persistActiveRun()
        val cb = neutralAfterAction; neutralAfterAction = null; cb?.invoke()
    }

    // ==============================================
    // VICTORY, REWARDS, MAP, SHOP, CAMPFIRE, EVENTS
    // ==============================================
    private fun handleVictory() {
        if (ui.screen in setOf(Screen.REWARD, Screen.BOSS_RELIC, Screen.END)) return
        onHaptic?.invoke(HapticEvent.WIN)

        // Strip Trauma cards from every hero deck
        val cleanParty = ui.party.map { h -> h.copy(deck = h.deck.filter { it.type != CardType.TRAUMA }) }
        val goldGain = ui.enemies.sumOf { it.gold }
        val isElite = ui.enemies.any { it.elite }
        val xpGain = if (isElite) 35 else if (ui.floor % 5 == 0) 50 else 22

        var hpGainFromLevels = 0
        val leveledParty = cleanParty.map { h ->
            var lv = h.level
            var xp = h.xp + xpGain
            while (xp >= lv * 40) {
                xp -= lv * 40
                lv++
                hpGainFromLevels += 4
            }
            h.copy(level = lv, xp = xp)
        }
        val newMaxHp = calcTeamMaxHp(leveledParty)
        val newMeta = ui.meta.copy(
            bestFloor = max(ui.meta.bestFloor, ui.floor),
            stats = ui.meta.stats.copy(act1Cleared = ui.meta.stats.act1Cleared || ui.floor >= 5)
        )
        ui = ui.copy(
            party = leveledParty,
            gold = ui.gold + goldGain,
            elitesKilled = ui.elitesKilled + if (isElite) 1 else 0,
            teamMaxHp = newMaxHp,
            teamHp = min(newMaxHp, ui.teamHp + hpGainFromLevels),
            meta = newMeta
        )
        onPersistMeta?.invoke(newMeta)

        if (!ui.endless && ui.floor == 15) {
            finishRun(won = true)
            return
        }
        if (!ui.endless && (ui.floor == 5 || ui.floor == 10)) {
            openBossRelicDraft(if (ui.floor == 5) 1 else 2)
            return
        }

        val showRewards: () -> Unit = {
            val notes = mutableListOf("+$goldGain🪙", "+${xpGain}XP")
            if (rng.nextDouble() < 0.45) {
                giveRandomPotion()?.let { notes.add("🧪${it.icon}") }
            }
            // Draft 2 Hero Signature Cards (from all 5 signature skills of party heroes!) + 1 Neutral Card!
            val heroPool = ui.party.flatMap { HeroDatabase.BY_ID[it.id]?.signatureCards ?: emptyList() }.distinct()
            val heroPicks = heroPool.shuffled(rng).take(2)
            val neutralPool = if (isElite) CardDatabase.ALL_NEUTRAL_IDS else CardDatabase.NEUTRAL_COMMON_IDS
            val neutralPick = neutralPool[rng.nextInt(neutralPool.size)]
            val upgradeChance = if (isElite) 0.35 else 0.14
            val choices = (heroPicks + neutralPick).map { id -> createCardInstance(id, rng.nextDouble() < upgradeChance) }

            ui = ui.copy(
                screen = Screen.REWARD,
                overlay = Overlay.NONE,
                rewardBanner = notes.joinToString(" • "),
                rewardCards = choices
            )
            persistActiveRun()
        }

        if (isElite || rng.nextDouble() < 0.65) {
            val loot = GearDatabase.randomLoot(getAct(), isElite, nextGearUid++, rng)
            openLootGearOverlay(loot, bagIndex = -1, onDone = showRewards)
        } else {
            showRewards()
        }
    }

    fun pickRewardCard(index: Int) {
        val card = ui.rewardCards.getOrNull(index) ?: return
        if (card.neutral) {
            openAssignNeutralCard(card, onDone = { nextFloorChoice() })
        } else {
            val hIdx = ui.party.indexOfFirst { it.id == card.ownerHeroId }.coerceAtLeast(0)
            val h = ui.party[hIdx]
            updateHeroAt(hIdx, h.copy(deck = h.deck + card))
            onHaptic?.invoke(HapticEvent.LIGHT)
            nextFloorChoice()
        }
    }

    fun skipReward() {
        ui = ui.copy(gold = ui.gold + 15)
        onHaptic?.invoke(HapticEvent.LIGHT)
        nextFloorChoice()
    }

    private fun openBossRelicDraft(act: Int) {
        healTeam((ui.teamMaxHp * 0.5).roundToInt())
        reduceStress(100)
        val pool = EnemyDatabase.BOSS_RELICS.filter { r -> !hasRelic(r.id) }.shuffled(rng).take(2)
        ui = ui.copy(screen = Screen.BOSS_RELIC, overlay = Overlay.NONE, bossRelicAct = act, bossRelicChoices = pool)
        persistActiveRun()
    }

    fun pickBossRelic(relic: BossRelic) {
        val nextRelics = ui.relics + relic
        ui = ui.copy(relics = nextRelics)
        when (relic.id) {
            "bossDraw" -> ui = ui.copy(cardsPerTurn = ui.cardsPerTurn + 1)
            "bossAp" -> ui = ui.copy(maxAp = ui.maxAp + 1)
            "bossCalm" -> ui = ui.copy(bonusMaxHp = ui.bonusMaxHp + 24, teamHp = ui.teamHp + 24)
            "bossWind" -> ui = ui.copy(party = ui.party.map { it.copy(baseSpd = it.baseSpd + 24) })
        }
        ui = ui.copy(teamMaxHp = calcTeamMaxHp())
        onHaptic?.invoke(HapticEvent.WIN)
        nextFloorChoice()
    }

    fun nextFloorChoice() {
        val nextFloor = ui.floor + 1
        ui = ui.copy(floor = nextFloor, overlay = Overlay.NONE, shopState = null)
        persistActiveRun()

        if (nextFloor % 5 == 0) {
            startBattle(RoomType.BOSS)
            return
        }

        val pos = ((nextFloor - 1) % 5) + 1
        val opts = when (pos) {
            4 -> listOf(
                PathOption(RoomType.CAMPFIRE, "🔥", "แคมป์ก่อนบอส", "ฟื้นเลือด+คลายเครียด หรือ อัปการ์ด"),
                PathOption(RoomType.SHOP, "🛒", "ร้านค้า (🌐การ์ดทั่วไป)", "ซื้อการ์ดทั่วไป / อุปกรณ์ / ยา (🪙${ui.gold})")
            )
            3 -> listOf(
                PathOption(RoomType.ELITE, "💀", "บุกห้อง Elite!", "การันตีดรอปของดี + การ์ด Rare!"),
                PathOption(RoomType.EVENT, "❓", "เหตุการณ์สุ่ม", "หีบสมบัติ / น้ำพุ / การ์ดทั่วไป Rare")
            )
            else -> listOf(
                PathOption(RoomType.NORMAL, "👹", "ห้องมอนสเตอร์ (2 ตัว)", "เก็บ XP + ทอง + ดรอปอุปกรณ์"),
                PathOption(RoomType.SHOP, "🛒", "ร้านค้าพเนจร", "ซื้อ 🌐 การ์ดทั่วไป / ของ / ยา"),
                PathOption(RoomType.ELITE, "💀", "ห้อง Elite (เสี่ยงสูง)", "การันตีดรอปของระดับสูง!"),
                PathOption(RoomType.EVENT, "❓", "เหตุการณ์สุ่ม", "สุ่มของดี / น้ำพุ / นักปรุงยา")
            ).shuffled(rng).take(2)
        }
        ui = ui.copy(screen = Screen.PATH, pathOptions = opts)
    }

    fun choosePath(option: PathOption) {
        onHaptic?.invoke(HapticEvent.LIGHT)
        when (option.roomType) {
            RoomType.NORMAL, RoomType.ELITE, RoomType.BOSS -> startBattle(option.roomType)
            RoomType.CAMPFIRE -> ui = ui.copy(screen = Screen.CAMPFIRE, overlay = Overlay.NONE)
            RoomType.SHOP -> openShop()
            RoomType.EVENT -> ui = ui.copy(screen = Screen.EVENT, overlay = Overlay.NONE, activeEventId = rng.nextInt(3))
        }
    }

    fun campfireRest() {
        healTeam((ui.teamMaxHp * 0.45).roundToInt())
        reduceStress(50)
        onHaptic?.invoke(HapticEvent.SHIELD)
        nextFloorChoice()
    }

    fun openCardPicker(mode: String, returnToShop: Boolean = false) {
        ui = ui.copy(screen = Screen.CARD_PICKER, overlay = Overlay.NONE, cardPickerMode = mode, cardPickerReturnToShop = returnToShop)
    }

    fun pickCardInPicker(heroIdx: Int, cardUid: Int) {
        val h = ui.party.getOrNull(heroIdx) ?: return
        if (ui.cardPickerMode == "upgrade") {
            val nextDeck = h.deck.map { c ->
                if (c.uid == cardUid && !c.upgraded) c.copy(upgraded = true, name = "${c.name}+", value = (c.value * 1.35).roundToInt() + 1)
                else c
            }
            updateHeroAt(heroIdx, h.copy(deck = nextDeck))
            onHaptic?.invoke(HapticEvent.WIN)
            nextFloorChoice()
        } else {
            val nextDeck = h.deck.filter { it.uid != cardUid }
            updateHeroAt(heroIdx, h.copy(deck = nextDeck))
            val sh = ui.shopState
            if (ui.cardPickerReturnToShop && sh != null) {
                ui = ui.copy(gold = ui.gold - sh.removePrice, shopState = sh.copy(removedUsed = true), screen = Screen.SHOP)
            } else {
                nextFloorChoice()
            }
            onHaptic?.invoke(HapticEvent.LIGHT)
        }
        persistActiveRun()
    }

    fun cancelCardPicker() {
        if (ui.cardPickerReturnToShop) ui = ui.copy(screen = Screen.SHOP)
        else nextFloorChoice()
    }

    private fun openShop() {
        val act = getAct()
        val commons = CardDatabase.NEUTRAL_COMMON_IDS.shuffled(rng).take(2)
        val rare = CardDatabase.NEUTRAL_RARE_IDS[rng.nextInt(CardDatabase.NEUTRAL_RARE_IDS.size)]
        val shop = ShopState(
            neutralCards = (commons + rare).map { createCardInstance(it) },
            gearOffer = GearDatabase.randomLoot(act, isElite = true, nextGearUid++, rng),
            potionOffer = EnemyDatabase.POTIONS[rng.nextInt(EnemyDatabase.POTIONS.size)]
        )
        ui = ui.copy(screen = Screen.SHOP, overlay = Overlay.NONE, shopState = shop)
    }

    fun buyShopNeutralCard(slotIdx: Int) {
        val sh = ui.shopState ?: return
        val card = sh.neutralCards.getOrNull(slotIdx) ?: return
        val price = CardDatabase.BY_ID[card.id]?.shopPrice ?: 24
        if (ui.gold < price) return
        openAssignNeutralCard(card, shopIdx = slotIdx, shopPrice = price)
    }

    fun buyShopGear() {
        val sh = ui.shopState ?: return
        val g = sh.gearOffer ?: return
        if (ui.gold < g.buyPrice) return
        ui = ui.copy(gold = ui.gold - g.buyPrice, shopState = sh.copy(gearOffer = null))
        openLootGearOverlay(g, bagIndex = -1)
    }

    fun buyShopPotion() {
        val sh = ui.shopState ?: return
        val p = sh.potionOffer ?: return
        val freeSlot = ui.potions.indexOfFirst { it == null }
        if (freeSlot < 0 || ui.gold < p.price) return
        val nextPots = ui.potions.toMutableList()
        nextPots[freeSlot] = p
        ui = ui.copy(gold = ui.gold - p.price, potions = nextPots, shopState = sh.copy(potionOffer = null))
        onHaptic?.invoke(HapticEvent.SHIELD)
        persistActiveRun()
    }

    fun chooseEventOption(choiceIndex: Int) {
        when (ui.activeEventId) {
            0 -> { // Ancient Armory
                if (choiceIndex == 0) {
                    val epic = GearDatabase.randomLoot(3, true, nextGearUid++, rng)
                    openLootGearOverlay(epic, bagIndex = -1, onDone = { nextFloorChoice() })
                } else {
                    ui = ui.copy(gold = ui.gold + 45)
                    onHaptic?.invoke(HapticEvent.WIN)
                    nextFloorChoice()
                }
            }
            1 -> { // Spring of Sanity
                if (choiceIndex == 0) {
                    healTeam(26); reduceStress(100); onHaptic?.invoke(HapticEvent.SHIELD); nextFloorChoice()
                } else {
                    val rid = CardDatabase.NEUTRAL_RARE_IDS[rng.nextInt(CardDatabase.NEUTRAL_RARE_IDS.size)]
                    openAssignNeutralCard(createCardInstance(rid), onDone = { nextFloorChoice() })
                }
            }
            else -> { // Wandering Alchemist
                if (choiceIndex == 0) {
                    giveRandomPotion(); giveRandomPotion(); onHaptic?.invoke(HapticEvent.SHIELD); nextFloorChoice()
                } else {
                    val leveled = ui.party.map { h ->
                        var lv = h.level; var xp = h.xp + 50
                        while (xp >= lv * 40) { xp -= lv * 40; lv++ }
                        h.copy(level = lv, xp = xp)
                    }
                    ui = ui.copy(party = leveled, teamMaxHp = calcTeamMaxHp(leveled))
                    onHaptic?.invoke(HapticEvent.WIN)
                    nextFloorChoice()
                }
            }
        }
    }

    private fun finishRun(won: Boolean) {
        savedRunCache = null
        onPersistRun?.invoke(null)
        val shards = ((ui.floor * 5 + ui.elitesKilled * 12 + if (won) 50 else 0) * (1.0 + (ui.ascension - 1) * 0.35)).roundToInt()
        val nextMaxAsc = if (won && ui.ascension == ui.meta.maxAscension && ui.meta.maxAscension < 5) ui.meta.maxAscension + 1 else ui.meta.maxAscension
        val newMeta = ui.meta.copy(
            shards = ui.meta.shards + shards,
            wins = ui.meta.wins + if (won) 1 else 0,
            maxAscension = nextMaxAsc,
            stats = ui.meta.stats.copy(gameCleared = ui.meta.stats.gameCleared || won)
        )
        ui = ui.copy(
            screen = Screen.END,
            overlay = Overlay.NONE,
            meta = newMeta,
            hasSavedRun = false,
            endWon = won,
            endShardsEarned = shards,
            selectedAscension = nextMaxAsc
        )
        onPersistMeta?.invoke(newMeta)
        onHaptic?.invoke(if (won) HapticEvent.WIN else HapticEvent.HEAVY)
    }

    fun enterEndlessMode() {
        ui = ui.copy(endless = true)
        healTeam((ui.teamMaxHp * 0.5).roundToInt())
        reduceStress(100)
        onHaptic?.invoke(HapticEvent.WIN)
        nextFloorChoice()
    }

    // ==============================================
    // INTERNAL HELPERS
    // ==============================================
    private fun healTeam(amount: Int) {
        val actual = min(ui.teamMaxHp - ui.teamHp, amount)
        if (actual > 0) {
            ui = ui.copy(teamHp = ui.teamHp + actual)
            emitFeedback("❤️+$actual", 0xFF4ADE80)
        }
    }

    private fun gainShield(amount: Int) {
        ui = ui.copy(teamShield = ui.teamShield + amount)
        onHaptic?.invoke(HapticEvent.SHIELD)
        emitFeedback("🛡️+$amount", 0xFF38BDF8)
    }

    private fun reduceStress(amount: Int) {
        ui = ui.copy(teamStress = max(0, ui.teamStress - amount))
    }

    private fun addStress(raw: Int) {
        val synRes = if (ui.synergies.any { it.contains("ทีมสมดุล") }) 0.15 else 0.0
        val resist = 1.0 - ui.meta.talents.resolve * 0.12 - (if (hasRelic("bossCalm")) 0.40 else 0.0) - synRes
        val amt = max(4, (raw * max(0.25, resist)).roundToInt())
        val next = min(100, ui.teamStress + amt)
        if (next >= 100) {
            val victimIdx = rng.nextInt(ui.party.size)
            val v = ui.party[victimIdx]
            updateHeroAt(victimIdx, v.copy(discardPile = v.discardPile + createCardInstance("trauma")))
            ui = ui.copy(teamStress = 35)
            emitFeedback("🧠 จิตแตก!", 0xFFE879F9)
        } else {
            ui = ui.copy(teamStress = next)
        }
    }

    private fun giveRandomPotion(): PotionItem? {
        val idx = ui.potions.indexOfFirst { it == null }
        if (idx < 0) return null
        val p = EnemyDatabase.POTIONS[rng.nextInt(EnemyDatabase.POTIONS.size)]
        val next = ui.potions.toMutableList()
        next[idx] = p
        ui = ui.copy(potions = next)
        return p
    }

    private fun recordBreak() {
        val m = ui.meta.copy(stats = ui.meta.stats.copy(totalBreaks = ui.meta.stats.totalBreaks + 1))
        ui = ui.copy(meta = m)
        onPersistMeta?.invoke(m)
    }

    private fun recordGearAction() {
        val m = ui.meta.copy(stats = ui.meta.stats.copy(totalGearActions = ui.meta.stats.totalGearActions + 1))
        ui = ui.copy(meta = m)
        onPersistMeta?.invoke(m)
    }

    private fun updateHeroAt(index: Int, updated: HeroState) {
        val next = ui.party.toMutableList()
        if (index in next.indices) {
            next[index] = updated
            ui = ui.copy(party = next)
        }
    }

    private fun updateEnemyAt(index: Int, updated: EnemyState) {
        val next = ui.enemies.toMutableList()
        if (index in next.indices) {
            next[index] = updated
            ui = ui.copy(enemies = next)
        }
    }

    private fun modifyEnemy(index: Int, transform: (EnemyState) -> EnemyState) {
        val e = ui.enemies.getOrNull(index) ?: return
        if (e.hp > 0) updateEnemyAt(index, transform(e))
    }

    private fun emitFeedback(text: String, colorHex: Long) {
        ui = ui.copy(lastFeedback = FloatingFeedback(nextFeedbackId++, text, colorHex), bannerMessage = text)
    }
}
