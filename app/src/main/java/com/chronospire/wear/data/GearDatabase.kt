package com.chronospire.wear.data

import com.chronospire.wear.model.*
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * v26 Permanent Gear System:
 * - 18 Gear Blueprints across 5 strictly capped rarities (Common -> Mythic ★)
 * - 8 Random Stat Affixes (atkPct, hpPct, crit, spdFlat, startShield, parryDmg, goldPct, startEp)
 * - Strict Spire rarity cap per Difficulty & Act (no Mythic/Legend on Floor 1!)
 * - 5 Gear Farm Tower Tiers (T1..T5)
 */
object GearDatabase {
    private data class GearBlueprint(
        val id: String,
        val nameTh: String,
        val nameEn: String,
        val slot: GearSlot,
        val baseTier: GearTier,
        val atk: Int = 0,
        val spd: Int = 0,
        val hp: Int = 0,
        val blk: Int = 0,
        val sellPrice: Int,
        val buyPrice: Int
    )

    private val BLUEPRINTS = listOf(
        // Weapons (6)
        GearBlueprint("wIron", "ดาบเหล็ก", "Iron Blade", GearSlot.WEAPON, GearTier.COMMON, atk = 2, sellPrice = 7, buyPrice = 24),
        GearBlueprint("wSteel", "มีดเงินคม", "Silver Knife", GearSlot.WEAPON, GearTier.COMMON, atk = 3, spd = 4, sellPrice = 9, buyPrice = 28),
        GearBlueprint("wRune", "ดาบรูนสายฟ้า", "Rune Blade", GearSlot.WEAPON, GearTier.RARE, atk = 5, spd = 8, sellPrice = 13, buyPrice = 36),
        GearBlueprint("wVamp", "เคียวโลหิต", "Blood Scythe", GearSlot.WEAPON, GearTier.EPIC, atk = 7, hp = 8, sellPrice = 18, buyPrice = 46),
        GearBlueprint("wDragon", "ดาบเพลิงมังกร", "Dragon Blade", GearSlot.WEAPON, GearTier.EPIC, atk = 9, spd = 6, sellPrice = 20, buyPrice = 48),
        GearBlueprint("wChrono", "คทาจอมเวลา", "Chrono Staff", GearSlot.WEAPON, GearTier.LEGENDARY, atk = 8, spd = 18, sellPrice = 26, buyPrice = 62),
        // Armors (6)
        GearBlueprint("aLeather", "เกราะหนัง", "Leather", GearSlot.ARMOR, GearTier.COMMON, hp = 6, blk = 2, sellPrice = 7, buyPrice = 24),
        GearBlueprint("aChain", "เกราะโซ่เบา", "Chainmail", GearSlot.ARMOR, GearTier.COMMON, hp = 10, blk = 4, sellPrice = 9, buyPrice = 28),
        GearBlueprint("aKnight", "เกราะอัศวิน", "Knight Plate", GearSlot.ARMOR, GearTier.RARE, hp = 16, blk = 6, sellPrice = 13, buyPrice = 36),
        GearBlueprint("aShadow", "ผ้าคลุมเงา", "Shadow Cloak", GearSlot.ARMOR, GearTier.EPIC, hp = 14, blk = 5, spd = 10, sellPrice = 18, buyPrice = 46),
        GearBlueprint("aTitan", "เกราะไททัน", "Titan Plate", GearSlot.ARMOR, GearTier.EPIC, atk = 2, hp = 26, blk = 10, sellPrice = 20, buyPrice = 50),
        GearBlueprint("aAegis", "เกราะเทพเอจิส", "Aegis Plate", GearSlot.ARMOR, GearTier.LEGENDARY, atk = 3, hp = 32, blk = 14, sellPrice = 27, buyPrice = 64),
        // Boots (6)
        GearBlueprint("bCloth", "รองเท้าหนัง", "Cloth Boots", GearSlot.BOOTS, GearTier.COMMON, spd = 8, sellPrice = 7, buyPrice = 24),
        GearBlueprint("bScout", "รองเท้านักสำรวจ", "Scout Boots", GearSlot.BOOTS, GearTier.COMMON, spd = 14, hp = 4, sellPrice = 9, buyPrice = 28),
        GearBlueprint("bWind", "รองเท้าลมกรด", "Wind Boots", GearSlot.BOOTS, GearTier.RARE, atk = 1, spd = 22, sellPrice = 13, buyPrice = 36),
        GearBlueprint("bPhantom", "รองเท้าภูตเงา", "Shadow Boots", GearSlot.BOOTS, GearTier.EPIC, atk = 3, spd = 28, sellPrice = 18, buyPrice = 46),
        GearBlueprint("bStorm", "รองเท้าพายุ", "Storm Boots", GearSlot.BOOTS, GearTier.EPIC, atk = 2, spd = 34, blk = 3, sellPrice = 20, buyPrice = 50),
        GearBlueprint("bHermes", "ปีกแห่งกาลเวลา", "Chrono Wings", GearSlot.BOOTS, GearTier.LEGENDARY, atk = 4, spd = 42, hp = 8, blk = 3, sellPrice = 28, buyPrice = 66)
    )

    private val BY_ID = BLUEPRINTS.associateBy { it.id }

    private data class AffixSpec(val key: String, val min: Int, val max: Int)

    private val AFFIX_POOL = listOf(
        AffixSpec("atkPct", 4, 14),
        AffixSpec("hpPct", 5, 18),
        AffixSpec("crit", 4, 14),
        AffixSpec("spdFlat", 3, 12),
        AffixSpec("startShield", 4, 14),
        AffixSpec("parryDmg", 4, 14),
        AffixSpec("goldPct", 10, 28),
        AffixSpec("startEp", 1, 2)
    )

    val FARM_TIERS: List<FarmTierSpec> = listOf(
        FarmTierSpec(1, 1, "T1: ป่าฝึกหัด (🟢 ง่าย)", "T1: Grove (🟢 Easy)", "ลิมิต [Common–Rare] • 1–2 ชิ้น + 6💎", "Cap [Common–Rare] • 1–2 Gear + 6💎", 0.9, 0, -2, 0, 0, 6, 1, 0.30, 1, 2),
        FarmTierSpec(2, 2, "T2: หอเหล็กกล้า (🔵 ปกติ)", "T2: Iron Keep (🔵 Normal)", "ลิมิต [Common–Epic] • HP×1.6 + 12💎", "Cap [Common–Epic] • HP×1.6 + 12💎", 1.6, 4, 6, 6, 0, 12, 1, 0.55, 1, 3),
        FarmTierSpec(3, 2, "T3: ป้อมมังกร (🟠 ยาก)", "T3: Dragon Fort (🟠 Hard)", "ลิมิต [Rare–Legend] • 2 ชิ้น + 24💎", "Cap [Rare–Legend] • 2 Gear + 24💎", 2.6, 9, 14, 12, 1, 24, 2, 0.0, 2, 4),
        FarmTierSpec(4, 3, "T4: วิหารกาลเวลา (🟠 ยากมาก)", "T4: Chrono Vault (🟠 Very Hard)", "ลิมิต [Epic–Legend] • 2 ชิ้น + 42💎", "Cap [Epic–Legend] • 2 Gear + 42💎", 4.2, 16, 24, 20, 1, 42, 2, 0.0, 3, 4),
        FarmTierSpec(5, 3, "T5: ขุมนรก Mythic (🔴 นรก)", "T5: Mythic Abyss (🔴 Hell)", "ปลด [Epic–Mythic ★] • 2 ชิ้น + 70💎", "Unlock [Epic–Mythic ★] • 2 Gear + 70💎", 6.5, 26, 36, 30, 2, 70, 2, 0.0, 3, 5)
    )

    fun farmTier(tier: Int): FarmTierSpec = FARM_TIERS.firstOrNull { it.tier == tier } ?: FARM_TIERS.first()

    fun getSpireMaxGearTier(act: Int, isElite: Boolean, diff: Int, isEndless: Boolean): Int {
        if (diff <= 1) return 2
        if (diff == 2) {
            if (act <= 1) return 2
            if (act == 2) return 3
            return if (isElite || isEndless) 4 else 3
        }
        if (diff == 3) {
            if (act <= 1) return 3
            if (act == 2) return if (isElite) 4 else 3
            return if (isEndless) 5 else 4
        }
        if (act <= 1) return 3
        if (act == 2) return 4
        return 5
    }

    fun create(templateId: String, uid: Int): GearItem {
        val b = BY_ID[templateId] ?: BLUEPRINTS.first()
        return GearItem(
            uid = uid,
            templateId = b.id,
            name = b.nameTh,
            nameEn = b.nameEn,
            slot = b.slot,
            tier = b.baseTier,
            atk = b.atk,
            spd = b.spd,
            hp = b.hp,
            blk = b.blk,
            sellPrice = b.sellPrice,
            buyPrice = b.buyPrice,
            affixes = emptyList()
        )
    }

    fun starterGear(slot: GearSlot, uid: Int): GearItem = when (slot) {
        GearSlot.WEAPON -> create("wIron", uid)
        GearSlot.ARMOR -> create("aLeather", uid)
        GearSlot.BOOTS -> create("bCloth", uid)
    }

    fun starterLoadout(uidAlloc: () -> Int): HeroGearLoadout = HeroGearLoadout(
        weapon = starterGear(GearSlot.WEAPON, uidAlloc()),
        armor = starterGear(GearSlot.ARMOR, uidAlloc()),
        boots = starterGear(GearSlot.BOOTS, uidAlloc())
    )

    fun randomLoot(
        act: Int,
        isElite: Boolean,
        uid: Int,
        rng: Random = Random.Default,
        diff: Int = 2,
        isEndless: Boolean = false,
        isFarm: Boolean = false,
        farmStreak: Int = 0,
        rareLuckLevel: Int = 0,
        minTier: Int = 1,
        maxTierOverride: Int? = null
    ): GearItem {
        val effMax = maxTierOverride ?: getSpireMaxGearTier(act, isElite, diff, isEndless)
        val effMin = minOf(effMax, max(1, minTier))
        val diffLuck = if (isFarm) 1.0 else EnemyDatabase.difficulty(diff).luckMult
        val luck = (1.0 + rareLuckLevel * 0.18) * diffLuck * (1.0 + farmStreak * 0.08)

        val mythicChance = if (effMax >= 5) minOf(0.28, (0.04 + (if (isElite) 0.03 else 0.0) + (if (isFarm) 0.06 else 0.0)) * luck) else 0.0
        val legendChance = if (effMax >= 4) minOf(0.40, (0.07 + (if (act >= 3) 0.05 else 0.0) + (if (isElite) 0.06 else 0.0) + (if (isFarm) 0.08 else 0.0)) * luck) else 0.0
        val epicChance = if (effMax >= 3) minOf(0.55, (0.14 + (if (act >= 2) 0.08 else 0.0) + (if (isElite) 0.12 else 0.0) + (if (isFarm) 0.12 else 0.0)) * luck) else 0.0
        val rareChance = if (effMax >= 2) minOf(0.75, (0.28 + (if (isElite) 0.18 else 0.0) + (if (isFarm) 0.18 else 0.0)) * luck) else 0.0

        val roll = rng.nextDouble()
        val rolledNum = when {
            roll < mythicChance -> 5
            roll < mythicChance + legendChance -> 4
            roll < mythicChance + legendChance + epicChance -> 3
            roll < mythicChance + legendChance + epicChance + rareChance -> 2
            else -> 1
        }.coerceIn(effMin, effMax)

        val rarTier = GearTier.fromNum(rolledNum)
        val multD = when (rolledNum) { 1 -> 1.0; 2 -> 1.12; 3 -> 1.24; 4 -> 1.40; else -> 1.65 }
        val minA = when (rolledNum) { 1 -> 0; 2 -> 1; 3 -> 2; 4 -> 2; else -> 3 }
        val maxA = when (rolledNum) { 1 -> 1; 2 -> 1; 3 -> 2; 4 -> 3; else -> 3 }
        val sellA = when (rolledNum) { 1 -> 0; 2 -> 4; 3 -> 10; 4 -> 18; else -> 30 }

        val baseTierCap = minOf(4, rolledNum)
        val eligible = BLUEPRINTS.filter {
            it.id !in setOf("wIron", "aLeather", "bCloth") &&
                it.baseTier.tierNum <= baseTierCap &&
                it.baseTier.tierNum >= max(1, baseTierCap - 1)
        }
        val base = if (eligible.isNotEmpty()) eligible[rng.nextInt(eligible.size)] else BLUEPRINTS[1]
        fun scale(v: Int): Int {
            if (v <= 0) return 0
            val variance = 0.90 + rng.nextDouble() * 0.26
            val factor = multD / (1.0 + (base.baseTier.tierNum - 1) * 0.12)
            return max(1, (v * factor * variance).roundToInt())
        }

        val affixCount = minA + if (maxA > minA && rng.nextBoolean()) 1 else 0
        val tierFrac = (rolledNum - 1) / 4.0
        val pickedAffixes = AFFIX_POOL.shuffled(rng).take(affixCount).map { spec ->
            val low = spec.min + ((spec.max - spec.min) * tierFrac * 0.45).toInt()
            val high = max(low, (spec.min + (spec.max - spec.min) * (0.45 + tierFrac * 0.55)).roundToInt())
            val v = if (high > low) rng.nextInt(low, high + 1) else low
            GearAffix(spec.key, v)
        }

        return GearItem(
            uid = uid,
            templateId = base.id,
            name = base.nameTh,
            nameEn = base.nameEn,
            slot = base.slot,
            tier = rarTier,
            atk = scale(base.atk),
            spd = scale(base.spd),
            hp = scale(base.hp),
            blk = scale(base.blk),
            sellPrice = base.sellPrice + sellA + pickedAffixes.size * 3,
            buyPrice = base.buyPrice + sellA * 2,
            affixes = pickedAffixes
        )
    }

    fun statDiffSummary(candidate: GearItem, current: GearItem, lang: AppLang = AppLang.EN): String {
        val parts = mutableListOf<String>()
        fun add(icon: String, diff: Int) {
            if (diff > 0) parts.add("$icon+$diff▲")
            else if (diff < 0) parts.add("$icon$diff▼")
        }
        add("⚔️", candidate.atk - current.atk)
        add("💨", candidate.spd - current.spd)
        add("❤️", candidate.hp - current.hp)
        add("🛡️", candidate.blk - current.blk)
        val afDiff = candidate.affixes.size - current.affixes.size
        if (afDiff > 0) parts.add("✦+$afDiff")
        else if (candidate.affixes.isNotEmpty()) parts.add("✦${candidate.affixes.size}")
        return if (parts.isEmpty()) tr(lang, "เท่าเดิม", "Same") else parts.joinToString(" ")
    }
}
