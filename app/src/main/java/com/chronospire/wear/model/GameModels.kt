package com.chronospire.wear.model

import kotlinx.serialization.Serializable

@Serializable
enum class Element(val icon: String, val label: String) {
    PHYS("⚔️", "กายภาพ"),
    POISON("☠️", "พิษ"),
    VOLT("⚡", "สายฟ้า"),
    LIGHT("✨", "แสง"),
    FIRE("🔥", "ไฟ"),
    NEUTRAL("🌐", "ทั่วไป")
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
enum class GearSlot(val label: String) {
    WEAPON("อาวุธ"),
    ARMOR("เกราะ"),
    BOOTS("รองเท้า SPD")
}

@Serializable
enum class GearTier(val tierNum: Int, val label: String, val colorHex: Long) {
    COMMON(1, "Common", 0xFF94A3B8),
    RARE(2, "Rare", 0xFF38BDF8),
    EPIC(3, "Epic", 0xFFC084FC),
    LEGENDARY(4, "Legendary", 0xFFFACC15)
}

@Serializable
data class GearItem(
    val uid: Int,
    val templateId: String,
    val name: String,
    val slot: GearSlot,
    val tier: GearTier,
    val atk: Int = 0,
    val spd: Int = 0,
    val hp: Int = 0,
    val blk: Int = 0,
    val sellPrice: Int = 18,
    val buyPrice: Int = 34
) {
    fun summary(): String {
        val parts = mutableListOf<String>()
        if (atk > 0) parts.add("⚔️+$atk")
        if (spd > 0) parts.add("💨+$spd")
        if (hp > 0) parts.add("❤️+$hp")
        if (blk > 0) parts.add("🛡️+$blk")
        return parts.joinToString(" ")
    }
}

@Serializable
data class CardInstance(
    val uid: Int,
    val id: String,
    val ownerHeroId: String? = null,
    val neutral: Boolean = false,
    val elem: Element = Element.NEUTRAL,
    val rarity: CardRarity = CardRarity.COMMON,
    val name: String,
    val cost: Int,
    val type: CardType,
    val value: Int,
    val breakDmg: Int = 0,
    val upgraded: Boolean = false,
    val evolved: Boolean = false,
    val epiphanyLit: Boolean = false,
    val drawBonus: Int = 0,
    val epBonus: Int = 0,
    val assistBonus: Int = 0,
    val bonusVal: Int = 0
)

enum class CardEffectKind {
    STRIKE,
    SHIELD,
    SHIELD_SLAM,
    COUNTER_STANCE,
    IRON_FORTRESS,
    POISON_STRIKE,
    HASTE_STRIKE,
    CATALYST_POISON,
    VENOM_MIST_AOE,
    DETONATE_POISON,
    VOLT_BREAK,
    TIME_DELAY_STRIKE,
    ALLY_ADVANCE_SHIELD,
    TEMPO_OVERDRIVE,
    CHRONO_SNIPE,
    SMITE_LIGHT_HEAL,
    LIGHT_HEAL_BUFF,
    HOLY_BARRIER_STRIKE,
    DIVINE_STRIKE_BUFF,
    RADIANT_NOVA,
    FIRE_SLASH,
    FIREBALL_AOE,
    FLAME_POWER,
    BURN_IGNITE,
    INFERNO_DETONATE,
    PIERCE_SHOT,
    DOUBLE_SHOT,
    SNARE_DELAY_AOE,
    MARK_PREY,
    HEADSHOT_EXECUTE,
    BLOOD_DRAIN,
    CRIMSON_PACT,
    BLOOD_REVENGE,
    SANGUINE_NOVA,
    BLOOD_SHIELD,
    ICE_LANCE,
    FROST_NOVA_DELAY,
    SHATTER_BREAK_X2,
    GLACIAL_WALL,
    ABSOLUTE_ZERO_BREAK,
    DEPLOY_TURRET,
    PLASMA_SHOT_SHIELD,
    OVERCLOCK_DRAW,
    DRONE_BARRAGE,
    EMP_SHOCK,
    SOUL_REAP_KILL_BUFF,
    VOID_SLASH_AOE,
    DARK_HARVEST_EP,
    SHADOW_STEP,
    DEATH_SENTENCE,
    // Neutral / Generic Cards (18)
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
    NEUTRAL_OVERLOAD_BURST
}

data class CardTemplate(
    val id: String,
    val ownerHeroId: String?,
    val neutral: Boolean,
    val elem: Element,
    val rarity: CardRarity,
    val name: String,
    val cost: Int,
    val type: CardType,
    val value: Int,
    val breakDmg: Int,
    val effect: CardEffectKind,
    val subText: String,
    val shopPrice: Int = 24
)

data class HeroTemplate(
    val id: String,
    val name: String,
    val elem: Element,
    val hp: Int,
    val atk: Int,
    val spd: Int,
    val passiveName: String,
    val passiveDesc: String,
    val egoCost: Int,
    val egoName: String,
    val egoDesc: String,
    val signatureCards: List<String>,
    val starterDeck: List<String>,
    val isStarter: Boolean = false,
    val shardCost: Int = 0
)

@Serializable
data class HeroStats(
    val maxHp: Int,
    val atk: Int,
    val spd: Int,
    val blk: Int
)

@Serializable
data class HeroState(
    val id: String,
    val name: String,
    val elem: Element,
    val baseHp: Int,
    val baseAtk: Int,
    val baseSpd: Int,
    val hp: Int,
    val egoCost: Int,
    val egoName: String,
    val egoDesc: String,
    val level: Int = 1,
    val xp: Int = 0,
    val weapon: GearItem,
    val armor: GearItem,
    val boots: GearItem,
    val deck: List<CardInstance>,
    val drawPile: List<CardInstance> = emptyList(),
    val discardPile: List<CardInstance> = emptyList(),
    val av: Double = 100.0,
    val nextTurnBoost: Double = 0.0
) {
    val isAlive: Boolean get() = hp > 0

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
enum class EnemyIntentType {
    ATTACK,
    ATTACK_BLOCK,
    AOE_ATTACK,
    HEAL_ALLIES
}

@Serializable
data class EnemyIntent(
    val type: EnemyIntentType,
    val damage: Int,
    val block: Int = 0,
    val heal: Int = 0,
    val label: String
)

data class EnemyTemplate(
    val id: String,
    val name: String,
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
    val hp: Int,
    val maxHp: Int,
    val block: Int = 0,
    val spd: Int,
    val av: Double,
    val tenacity: Int,
    val maxTenacity: Int,
    val broken: Boolean = false,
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
}

@Serializable
data class PotionItem(
    val id: String,
    val icon: String,
    val name: String,
    val price: Int,
    val desc: String
)

@Serializable
data class BossRelic(
    val id: String,
    val icon: String,
    val name: String,
    val desc: String
)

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
    val potionOffer: PotionItem?,
    val removePrice: Int = 24,
    val removedUsed: Boolean = false
)

@Serializable
data class MetaStats(
    val totalBreaks: Int = 0,
    val totalGearActions: Int = 0,
    val totalElitesKilled: Int = 0,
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
    val greed: Int = 0
)

@Serializable
data class MetaProgress(
    val shards: Int = 40,
    val maxAscension: Int = 1,
    val wins: Int = 0,
    val bestFloor: Int = 0,
    val purchasedHeroIds: List<String> = emptyList(),
    val stats: MetaStats = MetaStats(),
    val talents: MetaTalents = MetaTalents()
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
    HOME,
    TALENTS,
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
    EGO,
    EPIPHANY,
    LOOT_GEAR,
    ASSIGN_NEUTRAL,
    PARTY_GEAR_DECK,
    HERO_UNLOCK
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
    val screen: Screen = Screen.HOME,
    val overlay: Overlay = Overlay.NONE,
    val meta: MetaProgress = MetaProgress(),
    val hasSavedRun: Boolean = false,
    val savedRunFloor: Int = 1,
    val selectedPartyIds: List<String> = listOf("ironclad", "venom", "pyro"),
    val selectedAscension: Int = 1,
    val inspectLockedHeroId: String? = null,
    // Active Run
    val ascension: Int = 1,
    val floor: Int = 1,
    val maxFloors: Int = 15,
    val endless: Boolean = false,
    val gold: Int = 45,
    val elitesKilled: Int = 0,
    val isPlayerTurn: Boolean = true,
    val activeHeroIdx: Int = 0,
    val actingEnemyIdx: Int = -1,
    val enemyTelegraphTargetIdx: Int = -1,
    val enemyTelegraphText: String? = null,
    val lastHitHeroIndices: Set<Int> = emptySet(),
    val lastHitHeroBadge: String? = null,
    val lastHitWasBlocked: Boolean = false,
    val lastHitEnemyIndices: Set<Int> = emptySet(),
    val lastHitEnemyBadge: String? = null,
    val ap: Int = 2,
    val maxAp: Int = 2,
    val cardsPerTurn: Int = 4,
    val ep: Int = 1,
    val maxEp: Int = 6,
    val teamShield: Int = 0,
    val teamTempStr: Int = 0,
    val teamThorns: Int = 0,
    val doubleCast: Int = 0,
    val turretPower: Int = 0,
    val targetEnemyIdx: Int = 0,
    val party: List<HeroState> = emptyList(),
    val bag: List<GearItem> = emptyList(),
    val potions: List<PotionItem?> = listOf(null, null),
    val relics: List<BossRelic> = emptyList(),
    val hand: List<CardInstance> = emptyList(),
    val enemies: List<EnemyState> = emptyList(),
    val turnQueue: List<TurnQueueEntry> = emptyList(),
    val synergies: List<String> = emptyList(),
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
)
