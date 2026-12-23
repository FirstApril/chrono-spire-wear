package com.chronospire.wear.data

import com.chronospire.wear.model.GearItem
import com.chronospire.wear.model.GearSlot
import com.chronospire.wear.model.GearTier
import kotlin.random.Random

/**
 * Clean Gear System: Equip/Swap or Sell ONLY (no enhance grinding!).
 * 18 distinct pieces across 4 Tiers (Common, Rare, Epic, Legendary).
 */
object GearDatabase {
    private data class GearBlueprint(
        val id: String,
        val name: String,
        val slot: GearSlot,
        val tier: GearTier,
        val atk: Int = 0,
        val spd: Int = 0,
        val hp: Int = 0,
        val blk: Int = 0,
        val sellPrice: Int,
        val buyPrice: Int
    )

    private val BLUEPRINTS = listOf(
        // Weapons (6)
        GearBlueprint("wIron", "ดาบเหล็ก", GearSlot.WEAPON, GearTier.COMMON, atk = 2, sellPrice = 14, buyPrice = 24),
        GearBlueprint("wSteel", "มีดเงินคม", GearSlot.WEAPON, GearTier.COMMON, atk = 3, spd = 4, sellPrice = 18, buyPrice = 28),
        GearBlueprint("wRune", "ดาบรูนสายฟ้า", GearSlot.WEAPON, GearTier.RARE, atk = 5, spd = 8, sellPrice = 24, buyPrice = 36),
        GearBlueprint("wVamp", "เคียวโลหิต", GearSlot.WEAPON, GearTier.EPIC, atk = 7, hp = 8, sellPrice = 32, buyPrice = 46),
        GearBlueprint("wDragon", "ดาบเพลิงมังกร", GearSlot.WEAPON, GearTier.EPIC, atk = 9, spd = 6, sellPrice = 34, buyPrice = 48),
        GearBlueprint("wChrono", "คทาจอมเวลา", GearSlot.WEAPON, GearTier.LEGENDARY, atk = 8, spd = 18, sellPrice = 45, buyPrice = 62),

        // Armors (6)
        GearBlueprint("aLeather", "เกราะหนัง", GearSlot.ARMOR, GearTier.COMMON, hp = 6, blk = 2, sellPrice = 14, buyPrice = 24),
        GearBlueprint("aChain", "เกราะโซ่เบา", GearSlot.ARMOR, GearTier.COMMON, hp = 10, blk = 4, sellPrice = 18, buyPrice = 28),
        GearBlueprint("aKnight", "เกราะอัศวิน", GearSlot.ARMOR, GearTier.RARE, hp = 16, blk = 6, sellPrice = 24, buyPrice = 36),
        GearBlueprint("aShadow", "ผ้าคลุมเงา", GearSlot.ARMOR, GearTier.EPIC, hp = 14, blk = 5, spd = 10, sellPrice = 32, buyPrice = 46),
        GearBlueprint("aTitan", "เกราะไททัน", GearSlot.ARMOR, GearTier.EPIC, atk = 2, hp = 26, blk = 10, sellPrice = 36, buyPrice = 50),
        GearBlueprint("aAegis", "เกราะเทพเอจิส", GearSlot.ARMOR, GearTier.LEGENDARY, atk = 3, hp = 32, blk = 14, sellPrice = 46, buyPrice = 64),

        // Boots (6 — Directly boosts ATB Speed!)
        GearBlueprint("bCloth", "รองเท้าหนัง", GearSlot.BOOTS, GearTier.COMMON, spd = 8, sellPrice = 14, buyPrice = 24),
        GearBlueprint("bScout", "รองเท้านักสำรวจ", GearSlot.BOOTS, GearTier.COMMON, spd = 14, hp = 4, sellPrice = 18, buyPrice = 28),
        GearBlueprint("bWind", "รองเท้าลมกรด", GearSlot.BOOTS, GearTier.RARE, atk = 1, spd = 22, sellPrice = 24, buyPrice = 36),
        GearBlueprint("bPhantom", "รองเท้าภูตเงา", GearSlot.BOOTS, GearTier.EPIC, atk = 3, spd = 28, sellPrice = 32, buyPrice = 46),
        GearBlueprint("bStorm", "รองเท้าพายุสายฟ้า", GearSlot.BOOTS, GearTier.EPIC, atk = 2, spd = 34, blk = 3, sellPrice = 36, buyPrice = 50),
        GearBlueprint("bHermes", "ปีกแห่งกาลเวลา", GearSlot.BOOTS, GearTier.LEGENDARY, atk = 4, spd = 42, hp = 8, blk = 3, sellPrice = 48, buyPrice = 66)
    )

    private val BY_ID = BLUEPRINTS.associateBy { it.id }

    fun create(templateId: String, uid: Int): GearItem {
        val b = BY_ID[templateId] ?: BLUEPRINTS.first()
        return GearItem(
            uid = uid,
            templateId = b.id,
            name = b.name,
            slot = b.slot,
            tier = b.tier,
            atk = b.atk,
            spd = b.spd,
            hp = b.hp,
            blk = b.blk,
            sellPrice = b.sellPrice,
            buyPrice = b.buyPrice
        )
    }

    fun starterGear(slot: GearSlot, uid: Int): GearItem = when (slot) {
        GearSlot.WEAPON -> create("wIron", uid)
        GearSlot.ARMOR -> create("aLeather", uid)
        GearSlot.BOOTS -> create("bCloth", uid)
    }

    fun randomLoot(act: Int, isElite: Boolean, uid: Int, rng: Random = Random.Default): GearItem {
        val allowedTiers = when {
            act == 1 && !isElite -> listOf(GearTier.COMMON, GearTier.RARE)
            act == 1 && isElite -> listOf(GearTier.RARE, GearTier.EPIC)
            act == 2 && !isElite -> listOf(GearTier.RARE, GearTier.EPIC)
            act == 2 && isElite -> listOf(GearTier.EPIC, GearTier.LEGENDARY)
            else -> listOf(GearTier.EPIC, GearTier.LEGENDARY)
        }
        val pool = BLUEPRINTS.filter { it.tier in allowedTiers && it.id !in setOf("wIron", "aLeather", "bCloth") }
        val chosen = pool[rng.nextInt(pool.size)]
        return create(chosen.id, uid)
    }

    fun statDiffSummary(candidate: GearItem, current: GearItem): String {
        val parts = mutableListOf<String>()
        fun add(icon: String, diff: Int) {
            if (diff > 0) parts.add("$icon+$diff▲")
            else if (diff < 0) parts.add("$icon$diff▼")
        }
        add("⚔️", candidate.atk - current.atk)
        add("💨", candidate.spd - current.spd)
        add("❤️", candidate.hp - current.hp)
        add("🛡️", candidate.blk - current.blk)
        return if (parts.isEmpty()) "เท่าเดิม" else parts.joinToString(" ")
    }
}
