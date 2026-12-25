package com.chronospire.wear.model

import kotlinx.serialization.Serializable

@Serializable
enum class AppLang {
    EN,
    TH
}

fun tr(lang: AppLang, th: String, en: String): String = if (lang == AppLang.TH) th else en

@Serializable
enum class Element(val icon: String, val labelTh: String, val labelEn: String) {
    PHYS("⚔️", "กายภาพ", "Phys"),
    POISON("☠️", "พิษ", "Poison"),
    VOLT("⚡", "สายฟ้า", "Volt"),
    LIGHT("✨", "แสง", "Light"),
    FIRE("🔥", "ไฟ", "Fire"),
    NEUTRAL("🌐", "ทั่วไป", "Neutral");

    fun label(lang: AppLang): String = tr(lang, labelTh, labelEn)
}

@Serializable
enum class CardType {
    ATTACK,
    SKILL,
    POWER
}

@Serializable
enum class CardRarity {
    COMMON,
    UNCOMMON,
    RARE
}

@Serializable
enum class GearSlot(val labelTh: String, val labelEn: String) {
    WEAPON("อาวุธ", "Weapon"),
    ARMOR("เกราะ", "Armor"),
    BOOTS("รองเท้า", "Boots");

    fun label(lang: AppLang): String = tr(lang, labelTh, labelEn)
}

@Serializable
enum class GearTier(val tierNum: Int, val label: String, val colorHex: Long, val prefix: String) {
    COMMON(1, "Common", 0xFF94A3B8, ""),
    RARE(2, "Rare", 0xFF38BDF8, ""),
    EPIC(3, "Epic", 0xFFC084FC, "✦"),
    LEGENDARY(4, "Legend", 0xFFFACC15, "★"),
    MYTHIC(5, "Mythic ★", 0xFFFB7185, "👑");

    companion object {
        fun fromNum(n: Int): GearTier = entries.firstOrNull { it.tierNum == n.coerceIn(1, 5) } ?: COMMON
    }
}

@Serializable
data class GearAffix(
    val key: String,
    val value: Int
) {
    fun format(lang: AppLang): String = when (key) {
        "atkPct" -> "ATK+$value%"
        "hpPct" -> "HP+$value%"
        "crit" -> tr(lang, "คริ+$value%", "CRIT+$value%")
        "spdFlat" -> "SPD+$value"
        "startShield" -> tr(lang, "โล่เริ่ม+$value", "Start🛡️+$value")
        "parryDmg" -> tr(lang, "สวน+$value", "Parry+$value")
        "goldPct" -> tr(lang, "ทอง+$value%", "Gold+$value%")
        "startEp" -> "EP+$value"
        else -> "$key+$value"
    }
}

@Serializable
data class GearItem(
    val uid: Int,
    val templateId: String,
    val name: String,
    val nameEn: String = "",
    val slot: GearSlot,
    val tier: GearTier,
    val atk: Int = 0,
    val spd: Int = 0,
    val hp: Int = 0,
    val blk: Int = 0,
    val sellPrice: Int = 10,
    val buyPrice: Int = 24,
    val affixes: List<GearAffix> = emptyList()
) {
    fun displayName(lang: AppLang): String {
        val base = if (lang == AppLang.EN && nameEn.isNotBlank()) nameEn else name
        return if (tier.prefix.isNotEmpty() && !base.startsWith(tier.prefix)) "${tier.prefix}$base" else base
    }

    fun salvageShards(): Int {
        val base = when (tier.tierNum) {
            5 -> 65
            4 -> 34
            3 -> 18
            2 -> 9
            else -> 4
        }
        return base + affixes.size * 3
    }

    fun summary(lang: AppLang = AppLang.EN): String {
        val parts = mutableListOf<String>()
        if (atk > 0) parts.add("⚔️+$atk")
        if (spd > 0) parts.add("💨+$spd")
        if (hp > 0) parts.add("❤️+$hp")
        if (blk > 0) parts.add("🛡️+$blk")
        if (affixes.isNotEmpty()) parts.add("[${affixes.joinToString("•") { it.format(lang) }}]")
        return parts.joinToString(" ")
    }
}

@Serializable
data class HeroGearLoadout(
    val weapon: GearItem,
    val armor: GearItem,
    val boots: GearItem
)

@Serializable
data class CardInstance(
    val uid: Int,
    val id: String,
    val ownerHeroId: String? = null,
    val neutral: Boolean = false,
    val elem: Element = Element.NEUTRAL,
    val rarity: CardRarity = CardRarity.COMMON,
    val name: String,
    val nameEn: String = "",
    val cost: Int,
    val type: CardType,
    val value: Int,
    val breakDmg: Int = 0,
    val targetAlly: Boolean = false,
    val canTargetDead: Boolean = false,
    val upgraded: Boolean = false,
    val evolved: Boolean = false,
    val epiphanyLit: Boolean = false,
    val drawBonus: Int = 0,
    val epBonus: Int = 0,
    val assistBonus: Int = 0,
    val bonusVal: Int = 0
) {
    fun displayName(lang: AppLang): String {
        val raw = if (lang == AppLang.EN && nameEn.isNotBlank()) nameEn else name
        val suffix = buildString {
            if (upgraded && !raw.endsWith("+") && !raw.endsWith("★")) append("+")
            if (evolved && !raw.endsWith("★")) append("★")
        }
        return raw + suffix
    }
}

enum class CardEffectKind {
    STRIKE,
    SHIELD,
    IRON_PARRY,
    SHIELD_SLAM,
    COUNTER_STANCE,
    IRON_FORTRESS,
    // Sun Bard (5)
    BARD_WAR_ANTHEM,
    BARD_AEGIS_HYMN,
    BARD_TEMPO_CHORUS,
    BARD_GUARDIAN_BALLAD,
    BARD_RADIANT_CHORD,
    // Venom
    POISON_STRIKE,
    HASTE_STRIKE,
    CATALYST_POISON,
    VENOM_MIST_AOE,
    DETONATE_POISON,
    // Chrono
    VOLT_BREAK,
    TIME_DELAY_STRIKE,
    ALLY_ADVANCE_SHIELD,
    TEMPO_OVERDRIVE,
    CHRONO_SNIPE,
    // Cleric
    SMITE_LIGHT_HEAL,
    LIGHT_HEAL_BUFF,
    HOLY_BARRIER_STRIKE,
    DIVINE_STRIKE_BUFF,
    RADIANT_NOVA,
    // Pyro
    FIRE_SLASH,
    FIREBALL_AOE,
    FLAME_POWER,
    BURN_IGNITE,
    INFERNO_DETONATE,
    // Ranger
    PIERCE_SHOT,
    DOUBLE_SHOT,
    SNARE_DELAY_AOE,
    MARK_PREY,
    HEADSHOT_EXECUTE,
    // Vampire
    BLOOD_DRAIN,
    CRIMSON_PACT,
    BLOOD_REVENGE,
    SANGUINE_NOVA,
    BLOOD_SHIELD,
    // Frost
    ICE_LANCE,
    FROST_NOVA_DELAY,
    SHATTER_BREAK_X2,
    GLACIAL_WALL,
    ABSOLUTE_ZERO_BREAK,
    // Mecha
    DEPLOY_TURRET,
    PLASMA_SHOT_SHIELD,
    OVERCLOCK_DRAW,
    DRONE_BARRAGE,
    EMP_SHOCK,
    // Reaper
    SOUL_REAP_KILL_BUFF,
    VOID_SLASH_AOE,
    DARK_HARVEST_EP,
    SHADOW_STEP,
    DEATH_SENTENCE,
    // Neutral / Generic Cards (21)
    NEUTRAL_QUICK_STEP,
    NEUTRAL_GUARD_WALL,
    NEUTRAL_FIRST_AID,
    NEUTRAL_TACTICAL_DRAW,
    NEUTRAL_TIME_CHAIN,
    NEUTRAL_BATON_PASS,
    NEUTRAL_ARMOR_BOMB,
    NEUTRAL_BATTLE_CRY,
    NEUTRAL_WEAKEN_DART,
    NEUTRAL_IRON_SKIN,
    NEUTRAL_VENOM_FLASK,
    NEUTRAL_SOUL_SPARK,
    NEUTRAL_ADRENALINE,
    NEUTRAL_ECHO_MIRROR,
    NEUTRAL_RIFT_BLADE,
    NEUTRAL_TIME_REWIND,
    NEUTRAL_AEGIS_DOME,
    NEUTRAL_OVERLOAD_BURST,
    NEUTRAL_PARRY_GUARD,
    NEUTRAL_RIPOSTE_BLADE,
    NEUTRAL_PERFECT_COUNTER
}

data class CardTemplate(
    val id: String,
    val ownerHeroId: String?,
    val neutral: Boolean,
    val elem: Element,
    val rarity: CardRarity,
    val nameTh: String,
    val nameEn: String,
    val cost: Int,
    val type: CardType,
    val value: Int,
    val breakDmg: Int,
    val effect: CardEffectKind,
    val subTextTh: String,
    val subTextEn: String,
    val shopPrice: Int = 24,
    val targetAlly: Boolean = false,
    val canTargetDead: Boolean = false
) {
    fun subText(lang: AppLang): String = tr(lang, subTextTh, subTextEn)
}

data class HeroTemplate(
    val id: String,
    val nameTh: String,
    val nameEn: String,
    val elem: Element,
    val hp: Int,
    val atk: Int,
    val spd: Int,
    val baseAggro: Int,
    val passiveNameTh: String,
    val passiveNameEn: String,
    val passiveDescTh: String,
    val passiveDescEn: String,
    val egoCost: Int,
    val egoNameTh: String,
    val egoNameEn: String,
    val egoDescTh: String,
    val egoDescEn: String,
    val signatureCards: List<String>,
    val starterDeck: List<String>,
    val isStarter: Boolean = false,
    val shardCost: Int = 0
) {
    fun name(lang: AppLang): String = tr(lang, nameTh, nameEn)
    fun passiveDesc(lang: AppLang): String = tr(lang, passiveDescTh, passiveDescEn)
    fun egoName(lang: AppLang): String = tr(lang, egoNameTh, egoNameEn)
    fun egoDesc(lang: AppLang): String = tr(lang, egoDescTh, egoDescEn)
}

@Serializable
data class HeroStats(
    val maxHp: Int,
    val atk: Int,
    val spd: Int,
    val blk: Int,
    val crit: Int = 6,
    val startShield: Int = 0,
    val parryBonus: Int = 0,
    val goldPct: Int = 0,
    val startEp: Int = 0
)

@Serializable
data class HeroState(
    val id: String,
    val name: String,
    val nameEn: String = "",
    val elem: Element,
    val baseHp: Int,
    val baseAtk: Int,
    val baseSpd: Int,
    val baseAggro: Int = 95,
    val hp: Int,
    val egoCost: Int,
    val egoName: String,
    val egoNameEn: String = "",
    val egoDesc: String,
    val egoDescEn: String = "",
    val level: Int = 1,
    val xp: Int = 0,
    val weapon: GearItem,
    val armor: GearItem,
    val boots: GearItem,
    val deck: List<CardInstance>,
    val drawPile: List<CardInstance> = emptyList(),
    val discardPile: List<CardInstance> = emptyList(),
    val av: Double = 100.0,
    val nextTurnBoost: Double = 0.0,
    // Per-Hero individual combat buffs (v22+)
    val shield: Int = 0,
    val tempStr: Int = 0,
    val thorns: Int = 0,
    val parryCount: Int = 0,
    val parryDmg: Int = 0,
    val aggroBonus: Int = 0,
    val aggroTurns: Int = 0,
    val doubleCast: Int = 0,
    val turretPower: Int = 0
) {
    val isAlive: Boolean get() = hp > 0

    fun displayName(lang: AppLang): String = if (lang == AppLang.EN && nameEn.isNotBlank()) nameEn else name
    fun displayEgoName(lang: AppLang): String = if (lang == AppLang.EN && egoNameEn.isNotBlank()) egoNameEn else egoName
    fun displayEgoDesc(lang: AppLang): String = if (lang == AppLang.EN && egoDescEn.isNotBlank()) egoDescEn else egoDesc

    fun effectiveAggro(): Int = (baseAggro + if (aggroTurns > 0) aggroBonus else 0).coerceAtLeast(20)

    fun gearFor(slot: GearSlot): GearItem = when (slot) {
        GearSlot.WEAPON -> weapon
        GearSlot.ARMOR -> armor
        GearSlot.BOOTS -> boots
    }

    fun withGear(slot: GearSlot, item: GearItem): HeroState = when (slot) {
        GearSlot.WEAPON -> copy(weapon = item)
        GearSlot.ARMOR -> copy(armor = item)
        GearSlot.BOOTS -> copy(boots = item)
    }
}

@Serializable
enum class EnemyRole(val icon: String, val labelTh: String, val labelEn: String) {
    TANK("🛡️", "แทงก์", "Tank"),
    HEALER("💚", "ฮีล", "Healer"),
    BUFFER("📣", "บัพ", "Buffer"),
    SUMMONER("🐣", "เรียก", "Summon"),
    DPS("⚔️", "โจมตี", "DPS"),
    BOSS("👑", "บอส", "Boss");

    fun label(lang: AppLang): String = tr(lang, labelTh, labelEn)
}

@Serializable
enum class EnemyIntentType {
    ATTACK,
    ATTACK_BLOCK,
    AOE_ATTACK,
    TAUNT_SHIELD,
    HEAL_ALLIES,
    BUFF_ALLIES,
    SUMMON_MINION
}

@Serializable
data class EnemyIntent(
    val type: EnemyIntentType,
    val damage: Int = 0,
    val block: Int = 0,
    val heal: Int = 0,
    val buffAtk: Int = 0,
    val buffHastePct: Int = 0,
    val summonId: String? = null,
    val label: String
)

data class EnemyTemplate(
    val id: String,
    val nameTh: String,
    val nameEn: String,
    val role: EnemyRole,
    val baseHp: Int,
    val spd: Int,
    val tenacity: Int,
    val weak: List<Element>,
    val gold: Int,
    val elite: Boolean = false,
    val boss: Boolean = false,
    val pattern: List<EnemyIntent>
)

@Serializable
data class EnemyState(
    val uid: Int,
    val templateId: String,
    val name: String,
    val nameEn: String = "",
    val role: EnemyRole = EnemyRole.DPS,
    val hp: Int,
    val maxHp: Int,
    val block: Int = 0,
    val spd: Int,
    val av: Double,
    val tenacity: Int,
    val maxTenacity: Int,
    val broken: Boolean = false,
    val tauntTurns: Int = 0,
    val weak: List<Element>,
    val strength: Int = 0,
    val poison: Int = 0,
    val burn: Int = 0,
    val vulnerable: Int = 0,
    val weakened: Int = 0,
    val gold: Int,
    val elite: Boolean = false,
    val boss: Boolean = false,
    val pattern: List<EnemyIntent>,
    val intentIdx: Int = 0
) {
    fun currentIntent(): EnemyIntent = pattern[intentIdx % pattern.size]
    fun displayName(lang: AppLang): String = if (lang == AppLang.EN && nameEn.isNotBlank()) nameEn else name
}

@Serializable
data class PotionItem(
    val id: String,
    val cat: String = "heal",
    val tier: Int = 1,
    val icon: String,
    val name: String,
    val nameEn: String = "",
    val price: Int = 20,
    val desc: String,
    val descEn: String = ""
) {
    fun displayName(lang: AppLang): String = if (lang == AppLang.EN && nameEn.isNotBlank()) nameEn else name
    fun displayDesc(lang: AppLang): String = if (lang == AppLang.EN && descEn.isNotBlank()) descEn else desc
}

enum class RecipeKind {
    SUPER,
    HYBRID,
    WILD
}

data class AlchemyRecipe(
    val id: String,
    val kind: RecipeKind,
    val a: String?,
    val b: String?
)

data class CraftBanner(
    val aIcon: String,
    val bIcon: String,
    val result: PotionItem,
    val isNew: Boolean
)

@Serializable
data class BossRelic(
    val id: String,
    val icon: String,
    val name: String,
    val nameEn: String = "",
    val desc: String,
    val descEn: String = ""
) {
    fun displayName(lang: AppLang): String = if (lang == AppLang.EN && nameEn.isNotBlank()) nameEn else name
    fun displayDesc(lang: AppLang): String = if (lang == AppLang.EN && descEn.isNotBlank()) descEn else desc
}

enum class RoomType {
    NORMAL,
    ELITE,
    BOSS,
    CAMPFIRE,
    SHOP,
    EVENT
}

data class PathOption(
    val roomType: RoomType,
    val icon: String,
    val title: String,
    val subtitle: String
)

data class TurnQueueEntry(
    val isHero: Boolean,
    val index: Int,
    val id: String,
    val name: String,
    val spd: Int,
    val isNow: Boolean
)

data class EpiphanyOption(
    val id: String,
    val title: String,
    val subtitle: String
)

data class ShopState(
    val neutralCards: List<CardInstance?>,
    val gearOffer: GearItem?,
    val potionOffers: List<PotionItem?>,
    val upgradePrice: Int = 24,
    val removePrice: Int = 28,
    val removedUsed: Boolean = false
)

data class BattleLogEntry(
    val id: Int,
    val text: String,
    val isEnemy: Boolean = false,
    val actorTag: String = "",
    val targetTag: String = ""
)

data class DifficultySpec(
    val id: Int,
    val icon: String,
    val nameTh: String,
    val nameEn: String,
    val capTh: String,
    val capEn: String,
    val hpMult: Double,
    val atkAdd: Int,
    val spdAdd: Int,
    val blockAdd: Int,
    val tenAdd: Int,
    val shardMult: Double,
    val luckMult: Double,
    val postHealPenalty: Int
) {
    fun name(lang: AppLang): String = tr(lang, nameTh, nameEn)
    fun cap(lang: AppLang): String = tr(lang, capTh, capEn)
}

data class FarmTierSpec(
    val tier: Int,
    val act: Int,
    val nameTh: String,
    val nameEn: String,
    val subTh: String,
    val subEn: String,
    val hpMult: Double,
    val atkAdd: Int,
    val spdAdd: Int,
    val blockAdd: Int,
    val tenAdd: Int,
    val shards: Int,
    val drops: Int,
    val bonus2ndChance: Double,
    val minGearTier: Int,
    val maxGearTier: Int
) {
    fun name(lang: AppLang): String = tr(lang, nameTh, nameEn)
    fun sub(lang: AppLang): String = tr(lang, subTh, subEn)
}

@Serializable
data class MetaStats(
    val totalBreaks: Int = 0,
    val totalGearActions: Int = 0,
    val totalElitesKilled: Int = 0,
    val totalFarmClears: Int = 0,
    val hardWins: Int = 0,
    val hellWins: Int = 0,
    val act1Cleared: Boolean = false,
    val act2Cleared: Boolean = false,
    val gameCleared: Boolean = false
)

@Serializable
data class MetaTalents(
    val vitality: Int = 0,
    val might: Int = 0,
    val speed: Int = 0,
    val fortress: Int = 0,
    val greed: Int = 0,
    val bagSlots: Int = 0,
    val rareLuck: Int = 0,
    val hpPct: Int = 0,
    val atkPct: Int = 0,
    val spdPct: Int = 0
)

@Serializable
data class MetaProgress(
    val lang: AppLang = AppLang.EN,
    val batterySaver: Boolean = false,
    val shards: Int = 40,
    val maxAscension: Int = 4,
    val wins: Int = 0,
    val bestFloor: Int = 0,
    val purchasedHeroIds: List<String> = emptyList(),
    val stats: MetaStats = MetaStats(),
    val talents: MetaTalents = MetaTalents(),
    val heroGear: Map<String, HeroGearLoadout> = emptyMap(),
    val gearVault: List<GearItem> = emptyList(),
    val itemVault: List<PotionItem> = emptyList(),
    val discoveredRecipes: List<String> = emptyList()
)

@Serializable
data class RunSaveData(
    val ascension: Int,
    val floor: Int,
    val endless: Boolean,
    val gold: Int,
    val elitesKilled: Int,
    val maxAp: Int,
    val cardsPerTurn: Int,
    val party: List<HeroState>,
    val bag: List<GearItem>,
    val potions: List<PotionItem?>,
    val relicIds: List<String>
)

enum class Screen {
    TITLE,
    HOME,
    TALENTS,
    FARM_TOWER,
    BATTLE,
    PATH,
    REWARD,
    BOSS_RELIC,
    EVENT,
    CAMPFIRE,
    SHOP,
    CARD_PICKER,
    END
}

enum class Overlay {
    NONE,
    POTIONS,
    ITEM_STASH,
    EGO,
    EPIPHANY,
    LOOT_GEAR,
    ASSIGN_NEUTRAL,
    PARTY_GEAR_DECK,
    HERO_UNLOCK,
    CARD_DETAIL,
    UNIT_DETAIL,
    STATUS_GUIDE,
    MINI_LOG
}

enum class HapticEvent {
    LIGHT,
    SHIELD,
    HEAVY,
    WIN
}

data class FloatingFeedback(
    val id: Int,
    val text: String,
    val colorHex: Long
)

data class GameUiState(
    val screen: Screen = Screen.TITLE,
    val overlay: Overlay = Overlay.NONE,
    val meta: MetaProgress = MetaProgress(),
    val hasSavedRun: Boolean = false,
    val savedRunFloor: Int = 1,
    val selectedPartyIds: List<String> = listOf("ironclad", "bard", "pyro"),
    val selectedAscension: Int = 2,
    val inspectLockedHeroId: String? = null,
    // Active Run Mode
    val isFarmRun: Boolean = false,
    val farmTier: Int = 1,
    val farmStreak: Int = 0,
    val ascension: Int = 2,
    val floor: Int = 1,
    val maxFloors: Int = 15,
    val endless: Boolean = false,
    val gold: Int = 30,
    val elitesKilled: Int = 0,
    val isPlayerTurn: Boolean = true,
    val activeHeroIdx: Int = 0,
    val actingEnemyIdx: Int = -1,
    val enemyTelegraphTargetIdx: Int = -1,
    val enemyTelegraphText: String? = null,
    val lastHitHeroIndices: Set<Int> = emptySet(),
    val lastHitHeroMap: Map<Int, String> = emptyMap(),
    val lastHitHeroBadge: String? = null,
    val lastHitWasBlocked: Boolean = false,
    val lastHitEnemyIndices: Set<Int> = emptySet(),
    val lastHitEnemyBadge: String? = null,
    val blockedTauntEnemyIdx: Int = -1,
    val ap: Int = 2,
    val maxAp: Int = 2,
    val cardsPerTurn: Int = 4,
    val ep: Int = 1,
    val maxEp: Int = 20,
    val egoTier: Int = 1,
    val egoUsedThisTurn: Boolean = false,
    val targetEnemyIdx: Int = 0,
    // In-place left-rail ally targeting
    val inlineAllyPickHandIdx: Int = -1,
    val inlineAllyPickCard: CardInstance? = null,
    val party: List<HeroState> = emptyList(),
    val bag: List<GearItem> = emptyList(),
    val potions: List<PotionItem?> = listOf(null, null, null),
    val relics: List<BossRelic> = emptyList(),
    val hand: List<CardInstance> = emptyList(),
    val enemies: List<EnemyState> = emptyList(),
    val turnQueue: List<TurnQueueEntry> = emptyList(),
    val synergies: List<String> = emptyList(),
    // Item Bag & Stash & 24-Recipe Discovery state
    val potionModalTab: String = "use",
    val craftSelectedSlots: List<Int> = emptyList(),
    val stashModalTab: String = "pack",
    val stashSelectedIndices: List<Int> = emptyList(),
    val stashCraftSel: List<Int> = emptyList(),
    val lastCraftBanner: CraftBanner? = null,
    val extractedItemsCount: Int = 0,
    // Inspection / Detail Reader state
    val inspectCard: CardInstance? = null,
    val inspectUnitIsHero: Boolean = false,
    val inspectUnitIdx: Int = 0,
    val battleLog: List<BattleLogEntry> = emptyList(),
    // Context Screens & Overlays
    val pathOptions: List<PathOption> = emptyList(),
    val rewardBanner: String = "",
    val rewardCards: List<CardInstance> = emptyList(),
    val bossRelicChoices: List<BossRelic> = emptyList(),
    val bossRelicAct: Int = 1,
    val shopState: ShopState? = null,
    val activeEventId: Int = 0,
    val pendingLootGear: GearItem? = null,
    val pendingLootBagIndex: Int = -1,
    val pendingLootQueue: List<GearItem> = emptyList(),
    val pendingNeutralCard: CardInstance? = null,
    val pendingNeutralShopIdx: Int = -1,
    val pendingNeutralShopPrice: Int = 0,
    val pendingEpiphanyHeroIdx: Int = 0,
    val pendingEpiphanyCard: CardInstance? = null,
    val epiphanyOptions: List<EpiphanyOption> = emptyList(),
    val cardPickerMode: String = "upgrade",
    val cardPickerReturnToShop: Boolean = false,
    val endWon: Boolean = false,
    val endShardsEarned: Int = 0,
    val bannerMessage: String = "",
    val lastFeedback: FloatingFeedback? = null
) {
    val lang: AppLang get() = meta.lang
    val batterySaver: Boolean get() = meta.batterySaver
}
