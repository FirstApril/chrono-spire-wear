package com.chronospire.wear.data

import com.chronospire.wear.model.Element
import com.chronospire.wear.model.HeroTemplate
import com.chronospire.wear.model.MetaProgress

object HeroDatabase {
    val ALL: List<HeroTemplate> = listOf(
        HeroTemplate(
            id = "ironclad",
            name = "อัศวิน",
            elem = Element.PHYS,
            hp = 36, atk = 2, spd = 94,
            passiveName = "เกราะเหล็กกล้า",
            passiveDesc = "เริ่มสู้ได้โล่ทีม +5 & หนามสะท้อน",
            egoCost = 3,
            egoName = "ปราการพิทักษ์",
            egoDesc = "🛡️+24, หนาม +5 & 💜-25%",
            signatureCards = listOf("ironStrike", "ironWall", "shieldSlam", "counterStance", "ironFortress"),
            starterDeck = listOf("ironStrike", "ironStrike", "ironWall", "ironWall", "counterStance", "shieldSlam")
        ),
        HeroTemplate(
            id = "venom",
            name = "นักฆ่าพิษ",
            elem = Element.POISON,
            hp = 26, atk = 3, spd = 128,
            passiveName = "เงาอสรพิษ",
            passiveDesc = "ออกเทิร์นไวสุด! ปิดเกมด้วยพิษทวีคูณ",
            egoCost = 3,
            egoName = "ฝนพิษมรณะ",
            egoDesc = "ศัตรูทุกตัว ☠️+6 & ◆-1",
            signatureCards = listOf("venomKnife", "toxicDagger", "catalyst", "venomMist", "detonatePoison"),
            starterDeck = listOf("venomKnife", "venomKnife", "toxicDagger", "toxicDagger", "venomMist", "catalyst")
        ),
        HeroTemplate(
            id = "chrono",
            name = "จอมเวทเวลา",
            elem = Element.VOLT,
            hp = 26, atk = 3, spd = 118,
            passiveName = "คุมห้วงเวลา",
            passiveDesc = "ผลักคิวศัตรูถอย & ดึงเพื่อนขึ้นเทิร์น",
            egoCost = 4,
            egoName = "หยุดมิติเวลา",
            egoDesc = "ผลักคิวมอนทุกตัว +55% & จั่ว +1!",
            signatureCards = listOf("voltBolt", "timeDelay", "chronoSurge", "tempoOverdrive", "chronoSnipe"),
            starterDeck = listOf("voltBolt", "voltBolt", "timeDelay", "timeDelay", "chronoSurge", "chronoSnipe")
        ),
        HeroTemplate(
            id = "cleric",
            name = "นักบวชแสง",
            elem = Element.LIGHT,
            hp = 31, atk = 1, spd = 106,
            passiveName = "พรแห่งแสง",
            passiveDesc = "ฟื้น HP & ล้างความเครียด 💜 ยอดเยี่ยม",
            egoCost = 3,
            egoName = "แสงชำระล้าง",
            egoDesc = "❤️+24 & ล้าง Stress -45%!",
            signatureCards = listOf("lightHeal", "holyBarrier", "divineBless", "purifyCleanse", "radiantNova"),
            starterDeck = listOf("holyBarrier", "holyBarrier", "lightHeal", "lightHeal", "purifyCleanse", "divineBless")
        ),
        HeroTemplate(
            id = "pyro",
            name = "จอมเวทเพลิง",
            elem = Element.FIRE,
            hp = 25, atk = 4, spd = 102,
            passiveName = "เปลวเพลิงผลาญ",
            passiveDesc = "เผาไหม้ 🔥 ต่อเนื่อง + ระเบิดหมู่สุดแรง",
            egoCost = 4,
            egoName = "อุกกาบาตถล่ม",
            egoDesc = "🔥22 หมู่ + เผา 5 + ทุบเบรก ◆-2!",
            signatureCards = listOf("fireSlash", "fireballAoE", "flameBurst", "burnIgnite", "infernoDetonate"),
            starterDeck = listOf("fireSlash", "fireSlash", "burnIgnite", "flameBurst", "fireSlash", "fireballAoE")
        ),
        HeroTemplate(
            id = "ranger",
            name = "พรานเงา",
            elem = Element.PHYS,
            hp = 28, atk = 3, spd = 122,
            passiveName = "สายตาเหยี่ยว",
            passiveDesc = "ยิงทะลุโล่ + ทุบเกราะไว + ลอบสังหาร",
            egoCost = 3,
            egoName = "พายุศรทะลวง",
            egoDesc = "⚔️18 + ◆-3 & 💥เปราะ 2 เทิร์น!",
            signatureCards = listOf("pierceShot", "doubleShot", "snareDelay", "markPrey", "headshotExec"),
            starterDeck = listOf("pierceShot", "pierceShot", "markPrey", "snareDelay", "pierceShot", "doubleShot")
        ),
        HeroTemplate(
            id = "vampire",
            name = "แวมไพร์",
            elem = Element.POISON,
            hp = 29, atk = 4, spd = 114,
            passiveName = "กระหายโลหิต",
            passiveDesc = "แลกเลือดเอาพลัง & ดูดเลือดคืนทีม",
            egoCost = 3,
            egoName = "พิธีกรรมโลหิต",
            egoDesc = "⚔️16 หมู่ & ดูดเลือด ❤️+18!",
            signatureCards = listOf("bloodDrain", "crimsonPact", "stressFeast", "sanguineNova", "bloodShield"),
            starterDeck = listOf("bloodDrain", "bloodDrain", "bloodShield", "crimsonPact", "sanguineNova", "stressFeast"),
            unlockHint = "ผ่านชั้น 5"
        ),
        HeroTemplate(
            id = "frost",
            name = "ราชินีเหมันต์",
            elem = Element.VOLT,
            hp = 27, atk = 3, spd = 110,
            passiveName = "เยือกแข็ง",
            passiveDesc = "ทุบเบรก ◆ แรง & ซ้ำมอนแตกเกราะ ×2",
            egoCost = 3,
            egoName = "พายุน้ำแข็ง",
            egoDesc = "❄️14 หมู่ + ผลักคิว 40% & ◆-2!",
            signatureCards = listOf("iceLance", "frostNova", "shatterStrike", "glacialWall", "absoluteZero"),
            starterDeck = listOf("iceLance", "iceLance", "glacialWall", "shatterStrike", "iceLance", "frostNova"),
            unlockHint = "BREAK 5 ครั้ง"
        ),
        HeroTemplate(
            id = "mecha",
            name = "วิศวกรจักรกล",
            elem = Element.FIRE,
            hp = 32, atk = 3, spd = 100,
            passiveName = "ป้อมอัตโนมัติ",
            passiveDesc = "ตั้งป้อมยิงซ้ำฟรีทุกครั้งที่ทีมร่ายการ์ด",
            egoCost = 4,
            egoName = "โอเวอร์คล็อก",
            egoDesc = "⚙️ป้อม +5 & 🛡️+16!",
            signatureCards = listOf("deployTurret", "plasmaShot", "overclockShield", "droneBarrage", "empShock"),
            starterDeck = listOf("plasmaShot", "plasmaShot", "overclockShield", "empShock", "plasmaShot", "deployTurret"),
            unlockHint = "เปลี่ยน/ขายของ 4 ครั้ง"
        ),
        HeroTemplate(
            id = "reaper",
            name = "ยมทูตเวลา",
            elem = Element.LIGHT,
            hp = 25, atk = 5, spd = 124,
            passiveName = "พิพากษา",
            passiveDesc = "พลังโจมตีสูงสุด & สังหารมอนเลือดต่ำ",
            egoCost = 4,
            egoName = "พิพากษาวิญญาณ",
            egoDesc = "⚔️26 (มอน <30% HP ตายทันที!)",
            signatureCards = listOf("soulReap", "voidSlash", "darkHarvest", "shadowStep", "deathSentence"),
            starterDeck = listOf("soulReap", "soulReap", "shadowStep", "darkHarvest", "soulReap", "voidSlash"),
            unlockHint = "ชนะชั้น 15 หรือ 150💎"
        )
    )

    val BY_ID: Map<String, HeroTemplate> = ALL.associateBy { it.id }

    fun isUnlocked(hero: HeroTemplate, meta: MetaProgress): Boolean = when (hero.id) {
        "vampire" -> meta.stats.act1Cleared || meta.bestFloor >= 5
        "frost" -> meta.stats.totalBreaks >= 5
        "mecha" -> meta.stats.totalGearActions >= 4
        "reaper" -> meta.stats.gameCleared || meta.shards >= 150
        else -> true
    }

    fun unlockProgressText(hero: HeroTemplate, meta: MetaProgress): String = when (hero.id) {
        "vampire" -> "ผ่านชั้น 5 (${minOf(5, meta.bestFloor)}/5)"
        "frost" -> "BREAK 5 ครั้ง (${minOf(5, meta.stats.totalBreaks)}/5)"
        "mecha" -> "เปลี่ยน/ขายของ (${minOf(4, meta.stats.totalGearActions)}/4)"
        "reaper" -> "ชนะชั้น 15 หรือ 150💎"
        else -> ""
    }
}
