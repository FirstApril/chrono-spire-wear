package com.chronospire.wear.data

import com.chronospire.wear.model.Element
import com.chronospire.wear.model.HeroTemplate
import com.chronospire.wear.model.MetaProgress

/**
 * 10 Heroes:
 * - Start with ONLY 3 starter heroes (Ironclad, Venom, Pyro)
 * - Other 7 heroes unlock FREE via gameplay milestones OR buy anytime with Diamonds (Shards)!
 * - Every hero (including Cleric!) deals reliable damage + has a unique playstyle.
 */
object HeroDatabase {
    val ALL: List<HeroTemplate> = listOf(
        // === 3 STARTER HEROES ===
        HeroTemplate(
            id = "ironclad",
            name = "อัศวิน",
            elem = Element.PHYS,
            hp = 46, atk = 3, spd = 94,
            passiveName = "เกราะเหล็กกล้า",
            passiveDesc = "เริ่มสู้ได้โล่ +6 & หนามสะท้อน +2",
            egoCost = 3,
            egoName = "ปราการพิทักษ์",
            egoDesc = "🛡️+24, หนาม +5 & ⚔️12 หมู่!",
            signatureCards = listOf("ironStrike", "ironWall", "shieldSlam", "counterStance", "ironFortress"),
            starterDeck = listOf("ironStrike", "ironStrike", "ironStrike", "ironWall", "counterStance", "shieldSlam"),
            isStarter = true, shardCost = 0
        ),
        HeroTemplate(
            id = "venom",
            name = "นักฆ่าพิษ",
            elem = Element.POISON,
            hp = 34, atk = 4, spd = 128,
            passiveName = "เงาอสรพิษ",
            passiveDesc = "ออกเทิร์นไวสุด! ปิดเกมด้วยพิษทวีคูณ",
            egoCost = 3,
            egoName = "ฝนพิษมรณะ",
            egoDesc = "⚔️8 หมู่ + ☠️พิษ 6 & ◆-1!",
            signatureCards = listOf("venomKnife", "toxicDagger", "catalyst", "venomMist", "detonatePoison"),
            starterDeck = listOf("venomKnife", "venomKnife", "toxicDagger", "toxicDagger", "venomMist", "catalyst"),
            isStarter = true, shardCost = 0
        ),
        HeroTemplate(
            id = "pyro",
            name = "จอมเวทเพลิง",
            elem = Element.FIRE,
            hp = 33, atk = 4, spd = 104,
            passiveName = "เปลวเพลิงผลาญ",
            passiveDesc = "เผาไหม้ 🔥 ต่อเนื่อง + ระเบิดหมู่สุดแรง",
            egoCost = 4,
            egoName = "อุกกาบาตถล่ม",
            egoDesc = "🔥22 หมู่ + เผา 5 + ทุบเบรก ◆-2!",
            signatureCards = listOf("fireSlash", "fireballAoE", "flameBurst", "burnIgnite", "infernoDetonate"),
            starterDeck = listOf("fireSlash", "fireSlash", "burnIgnite", "flameBurst", "fireSlash", "fireballAoE"),
            isStarter = true, shardCost = 0
        ),

        // === 7 UNLOCKABLE HEROES (MILESTONE OR BUY WITH 💎) ===
        HeroTemplate(
            id = "cleric",
            name = "นักบวชแสง",
            elem = Element.LIGHT,
            hp = 40, atk = 3, spd = 108,
            passiveName = "นักรบแห่งแสง",
            passiveDesc = "ตีธาตุแสงแรงพร้อมฟื้นเลือด & ชุบเพื่อนได้!",
            egoCost = 3,
            egoName = "แสงฟื้นคืนชีพ",
            egoDesc = "✨14 หมู่, ฮีลทุกคน +18 & ชุบเพื่อน!",
            signatureCards = listOf("smiteLight", "holyBarrier", "lightHeal", "divineBless", "radiantNova"),
            starterDeck = listOf("smiteLight", "smiteLight", "holyBarrier", "holyBarrier", "lightHeal", "divineBless"),
            isStarter = false, shardCost = 35
        ),
        HeroTemplate(
            id = "ranger",
            name = "พรานเงา",
            elem = Element.PHYS,
            hp = 36, atk = 4, spd = 122,
            passiveName = "สายตาเหยี่ยว",
            passiveDesc = "ยิงทะลุโล่ + ทุบเกราะไว + ปลิดชีพ",
            egoCost = 3,
            egoName = "พายุศรทะลวง",
            egoDesc = "⚔️20 + ◆-3 & 💥เปราะ 2 เทิร์น!",
            signatureCards = listOf("pierceShot", "doubleShot", "snareDelay", "markPrey", "headshotExec"),
            starterDeck = listOf("pierceShot", "pierceShot", "markPrey", "snareDelay", "pierceShot", "doubleShot"),
            isStarter = false, shardCost = 45
        ),
        HeroTemplate(
            id = "chrono",
            name = "จอมเวทเวลา",
            elem = Element.VOLT,
            hp = 35, atk = 4, spd = 118,
            passiveName = "คุมห้วงเวลา",
            passiveDesc = "ผลักคิวศัตรูถอย & ดึงเพื่อนขึ้นเทิร์น",
            egoCost = 4,
            egoName = "หยุดมิติเวลา",
            egoDesc = "⚡12 หมู่ + ผลักคิวมอน 55% & จั่ว +1!",
            signatureCards = listOf("voltBolt", "timeDelay", "chronoSurge", "tempoOverdrive", "chronoSnipe"),
            starterDeck = listOf("voltBolt", "voltBolt", "timeDelay", "timeDelay", "chronoSurge", "chronoSnipe"),
            isStarter = false, shardCost = 60
        ),
        HeroTemplate(
            id = "frost",
            name = "ราชินีเหมันต์",
            elem = Element.VOLT,
            hp = 36, atk = 4, spd = 110,
            passiveName = "เยือกแข็ง",
            passiveDesc = "ทุบเบรก ◆ แรง & ซ้ำมอนแตกเกราะ ×2",
            egoCost = 3,
            egoName = "พายุน้ำแข็ง",
            egoDesc = "❄️16 หมู่ + ผลักคิว 40% & ◆-2!",
            signatureCards = listOf("iceLance", "frostNova", "shatterStrike", "glacialWall", "absoluteZero"),
            starterDeck = listOf("iceLance", "iceLance", "glacialWall", "shatterStrike", "iceLance", "frostNova"),
            isStarter = false, shardCost = 75
        ),
        HeroTemplate(
            id = "mecha",
            name = "วิศวกรจักรกล",
            elem = Element.FIRE,
            hp = 42, atk = 3, spd = 100,
            passiveName = "ป้อมอัตโนมัติ",
            passiveDesc = "ตั้งป้อมยิงซ้ำฟรีทุกครั้งที่ทีมร่ายการ์ด",
            egoCost = 4,
            egoName = "โอเวอร์คล็อก",
            egoDesc = "⚙️ป้อม +5, 🔥10 หมู่ & 🛡️+16!",
            signatureCards = listOf("deployTurret", "plasmaShot", "overclockShield", "droneBarrage", "empShock"),
            starterDeck = listOf("plasmaShot", "plasmaShot", "overclockShield", "empShock", "plasmaShot", "deployTurret"),
            isStarter = false, shardCost = 90
        ),
        HeroTemplate(
            id = "vampire",
            name = "แวมไพร์",
            elem = Element.POISON,
            hp = 38, atk = 4, spd = 114,
            passiveName = "กระหายโลหิต",
            passiveDesc = "แลกเลือดเอาพลัง & ดูดเลือดฟื้นตัวเอง/ทีม",
            egoCost = 3,
            egoName = "พิธีกรรมโลหิต",
            egoDesc = "🩸18 หมู่ & ดูดเลือดฟื้นทั้งทีม +14!",
            signatureCards = listOf("bloodDrain", "crimsonPact", "bloodRevenge", "sanguineNova", "bloodShield"),
            starterDeck = listOf("bloodDrain", "bloodDrain", "bloodShield", "crimsonPact", "sanguineNova", "bloodRevenge"),
            isStarter = false, shardCost = 110
        ),
        HeroTemplate(
            id = "reaper",
            name = "ยมทูตเวลา",
            elem = Element.LIGHT,
            hp = 34, atk = 5, spd = 124,
            passiveName = "พิพากษา",
            passiveDesc = "พลังโจมตีสูงสุด & สังหารมอนเลือดต่ำ",
            egoCost = 4,
            egoName = "พิพากษาวิญญาณ",
            egoDesc = "⚔️28 (มอน <30% HP ตายทันที!)",
            signatureCards = listOf("soulReap", "voidSlash", "darkHarvest", "shadowStep", "deathSentence"),
            starterDeck = listOf("soulReap", "soulReap", "shadowStep", "darkHarvest", "soulReap", "voidSlash"),
            isStarter = false, shardCost = 150
        )
    )

    val BY_ID: Map<String, HeroTemplate> = ALL.associateBy { it.id }

    fun isUnlocked(hero: HeroTemplate, meta: MetaProgress): Boolean {
        if (hero.isStarter) return true
        if (hero.id in meta.purchasedHeroIds) return true
        return when (hero.id) {
            "cleric" -> meta.bestFloor >= 3
            "ranger" -> meta.stats.totalElitesKilled >= 1
            "chrono" -> meta.stats.act1Cleared || meta.bestFloor >= 5
            "frost" -> meta.stats.totalBreaks >= 5
            "mecha" -> meta.stats.totalGearActions >= 5
            "vampire" -> meta.stats.act2Cleared || meta.bestFloor >= 10
            "reaper" -> meta.stats.gameCleared
            else -> true
        }
    }

    fun unlockConditionText(hero: HeroTemplate, meta: MetaProgress): String = when (hero.id) {
        "cleric" -> "ผ่านชั้น 3 (${minOf(3, meta.bestFloor)}/3)"
        "ranger" -> "ชนะ Elite 1 ครั้ง (${minOf(1, meta.stats.totalElitesKilled)}/1)"
        "chrono" -> "ผ่านชั้น 5 (${minOf(5, meta.bestFloor)}/5)"
        "frost" -> "BREAK 5 ครั้ง (${minOf(5, meta.stats.totalBreaks)}/5)"
        "mecha" -> "เปลี่ยน/ขายของ (${minOf(5, meta.stats.totalGearActions)}/5)"
        "vampire" -> "ผ่านชั้น 10 (${minOf(10, meta.bestFloor)}/10)"
        "reaper" -> "พิชิตชั้น 15 จบรัน"
        else -> "ตัวละครเริ่มต้น"
    }
}
