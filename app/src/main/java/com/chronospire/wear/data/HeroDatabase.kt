package com.chronospire.wear.data

import com.chronospire.wear.model.AppLang
import com.chronospire.wear.model.Element
import com.chronospire.wear.model.HeroTemplate
import com.chronospire.wear.model.MetaProgress
import com.chronospire.wear.model.tr

/**
 * 11 Heroes (v26 parity):
 * - 4 Starters: Ironclad (Tank/Parry), Sun Bard (Target Buffer), Venom (Assassin), Pyro (AoE Fire)
 * - 7 Unlockables via hard milestones OR buyable anytime with Diamonds 💎
 */
object HeroDatabase {
    val ALL: List<HeroTemplate> = listOf(
        HeroTemplate(
            id = "ironclad", nameTh = "อัศวิน", nameEn = "Ironclad", elem = Element.PHYS,
            hp = 46, atk = 3, spd = 94, baseAggro = 150,
            passiveNameTh = "เกราะเหล็กกล้า", passiveNameEn = "Iron Bastion",
            passiveDescTh = "แทงก์ & Parry (เป้า 150): เริ่มสู้โล่ +6, หนาม +2 & ดึงเป้าตีสวน!",
            passiveDescEn = "Tank & Parry (Aggro 150): Start +6 Shield, +2 Thorns & Counter!",
            egoCost = 4, egoNameTh = "ปราการพิทักษ์", egoNameEn = "Iron Bastion",
            egoDescTh = "ทุกคนโล่+16 • ตัวเองหนาม+5, Parry×1, เป้า+400 & ตีหมู่ 12!",
            egoDescEn = "🛡️+16 ALL • Self ✴️+5, PARRY×1, Aggro+400 & ⚔️12 ALL",
            signatureCards = listOf("ironStrike", "ironWall", "ironParry", "shieldSlam", "counterStance", "ironFortress"),
            starterDeck = listOf("ironStrike", "ironStrike", "ironWall", "ironParry", "counterStance", "shieldSlam"),
            isStarter = true, shardCost = 0
        ),
        HeroTemplate(
            id = "bard", nameTh = "กวีสุริยะ", nameEn = "Sun Bard", elem = Element.LIGHT,
            hp = 38, atk = 2, spd = 116, baseAggro = 95,
            passiveNameTh = "ลำนำสุริยะ", passiveNameEn = "Solar Aria",
            passiveDescTh = "สายบัพเลือกเป้า (เป้า 95): แจก ATK / โล่ / Parry / Echo×2 & ฮีลรายตัว!",
            passiveDescEn = "Target Buffer (Aggro 95): Grant chosen ally ATK, Shield, Parry, Echo×2 & Heal!",
            egoCost = 4, egoNameTh = "ซิมโฟนีสุริยะ", egoNameEn = "Solar Hymn",
            egoDescTh = "ทุกคน ATK+4, โล่+12, ฮีล+12 & ยิงแสงหมู่ 12!",
            egoDescEn = "💪+4 • 🛡️+12 • ❤️+12 • ✨12 ALL",
            signatureCards = listOf("warAnthem", "aegisHymn", "tempoChorus", "guardianBallad", "radiantChord"),
            starterDeck = listOf("warAnthem", "warAnthem", "aegisHymn", "tempoChorus", "guardianBallad", "radiantChord"),
            isStarter = true, shardCost = 0
        ),
        HeroTemplate(
            id = "venom", nameTh = "นักฆ่าพิษ", nameEn = "Venom", elem = Element.POISON,
            hp = 34, atk = 4, spd = 128, baseAggro = 80,
            passiveNameTh = "เงาอสรพิษ", passiveNameEn = "Viper Shadow",
            passiveDescTh = "ออกเทิร์นไวสุด (เป้า 80) + ระเบิดพิษทวีคูณ!",
            passiveDescEn = "Fastest SPD (Aggro 80) + Poison Catalyst & Detonate!",
            egoCost = 4, egoNameTh = "ฝนพิษมรณะ", egoNameEn = "Venom Rain",
            egoDescTh = "ตีหมู่ 8 + พิษ 6 & ◆-1!",
            egoDescEn = "☠️8 ALL • ☠️+6 • ◆",
            signatureCards = listOf("venomKnife", "toxicDagger", "catalyst", "venomMist", "detonatePoison"),
            starterDeck = listOf("venomKnife", "venomKnife", "toxicDagger", "toxicDagger", "venomMist", "catalyst"),
            isStarter = true, shardCost = 0
        ),
        HeroTemplate(
            id = "pyro", nameTh = "จอมเวทเพลิง", nameEn = "Pyro", elem = Element.FIRE,
            hp = 33, atk = 4, spd = 104, baseAggro = 85,
            passiveNameTh = "เปลวเพลิงผลาญ", passiveNameEn = "Blaze Core",
            passiveDescTh = "เผาไหม้ 🔥 ต่อเนื่อง + บอลไฟหมู่สุดแรง!",
            passiveDescEn = "High AoE Fire & Burn Detonation!",
            egoCost = 4, egoNameTh = "อุกกาบาตถล่ม", egoNameEn = "Meteor",
            egoDescTh = "ตีหมู่ 20 + เผา 5 + ◆-2!",
            egoDescEn = "🔥20 ALL • 🔥+5 • ◆◆",
            signatureCards = listOf("fireSlash", "fireballAoE", "flameBurst", "burnIgnite", "infernoDetonate"),
            starterDeck = listOf("fireSlash", "fireSlash", "burnIgnite", "flameBurst", "fireSlash", "fireballAoE"),
            isStarter = true, shardCost = 0
        ),
        // === 7 UNLOCKABLES (HARD MILESTONE OR 💎 PURCHASE) ===
        HeroTemplate(
            id = "cleric", nameTh = "นักบวชแสง", nameEn = "Cleric", elem = Element.LIGHT,
            hp = 40, atk = 3, spd = 108, baseAggro = 110,
            passiveNameTh = "นักรบแสง", passiveNameEn = "Battle Cleric",
            passiveDescTh = "ตีแสงแรงพร้อมเลือกฮีล/กางโล่ให้เพื่อน & ชุบชีวิตได้!",
            passiveDescEn = "Light striker with targeted heals, shields & revive!",
            egoCost = 4, egoNameTh = "แสงฟื้นคืนชีพ", egoNameEn = "Revive Nova",
            egoDescTh = "ตีหมู่ 14, ฮีลทุกคน +18 & ชุบเพื่อน!",
            egoDescEn = "✨14 ALL • ❤️+18 ALL • REVIVE",
            signatureCards = listOf("smiteLight", "holyBarrier", "lightHeal", "divineBless", "radiantNova"),
            starterDeck = listOf("smiteLight", "smiteLight", "holyBarrier", "holyBarrier", "lightHeal", "divineBless"),
            isStarter = false, shardCost = 260
        ),
        HeroTemplate(
            id = "ranger", nameTh = "พรานเงา", nameEn = "Ranger", elem = Element.PHYS,
            hp = 36, atk = 4, spd = 122, baseAggro = 80,
            passiveNameTh = "สายตาเหยี่ยว", passiveNameEn = "Hawk Eye",
            passiveDescTh = "ยิงทะลุโล่ + ทุบเกราะไว & ปลิดชีพเลือดต่ำ!",
            passiveDescEn = "Shield-piercing precision shots & low-HP execute!",
            egoCost = 4, egoNameTh = "พายุศรทะลวง", egoNameEn = "Arrow Storm",
            egoDescTh = "ตี 20 + ◆-3 & เปราะ 2 เทิร์น!",
            egoDescEn = "⚔️20 • ◆◆◆ • 💢2T",
            signatureCards = listOf("pierceShot", "doubleShot", "snareDelay", "markPrey", "headshotExec"),
            starterDeck = listOf("pierceShot", "pierceShot", "markPrey", "snareDelay", "pierceShot", "doubleShot"),
            isStarter = false, shardCost = 360
        ),
        HeroTemplate(
            id = "chrono", nameTh = "จอมเวทเวลา", nameEn = "Chrono", elem = Element.VOLT,
            hp = 35, atk = 3, spd = 112, baseAggro = 85,
            passiveNameTh = "คุมห้วงเวลา", passiveNameEn = "Time Weaver",
            passiveDescTh = "เลือกดึงเพื่อนขึ้นคิว & หน่วงเทิร์นศัตรู!",
            passiveDescEn = "Advance ally turns & delay enemy action value!",
            egoCost = 4, egoNameTh = "หยุดมิติเวลา", egoNameEn = "Time Stop",
            egoDescTh = "ตีหมู่ 10 + ผลักคิวมอน 30% & จั่ว +1!",
            egoDescEn = "⚡10 ALL • ⏪30% • 🃏+1",
            signatureCards = listOf("voltBolt", "timeDelay", "chronoSurge", "tempoOverdrive", "chronoSnipe"),
            starterDeck = listOf("voltBolt", "voltBolt", "timeDelay", "timeDelay", "chronoSurge", "chronoSnipe"),
            isStarter = false, shardCost = 480
        ),
        HeroTemplate(
            id = "frost", nameTh = "ราชินีเหมันต์", nameEn = "Frost", elem = Element.VOLT,
            hp = 36, atk = 4, spd = 110, baseAggro = 90,
            passiveNameTh = "เยือกแข็ง", passiveNameEn = "Permafrost",
            passiveDescTh = "ทุบเบรก ◆ แรง & ซ้ำมอนแตกเกราะ ×2!",
            passiveDescEn = "Heavy Break shred + ×2 Shatter bonus on Broken foes!",
            egoCost = 4, egoNameTh = "พายุน้ำแข็ง", egoNameEn = "Blizzard",
            egoDescTh = "ตีหมู่ 16 + ผลักคิว 25% & ◆-2!",
            egoDescEn = "❄️16 ALL • ⏪25% • ◆◆",
            signatureCards = listOf("iceLance", "frostNova", "shatterStrike", "glacialWall", "absoluteZero"),
            starterDeck = listOf("iceLance", "iceLance", "glacialWall", "shatterStrike", "iceLance", "frostNova"),
            isStarter = false, shardCost = 600
        ),
        HeroTemplate(
            id = "mecha", nameTh = "วิศวกรจักรกล", nameEn = "Mecha", elem = Element.FIRE,
            hp = 42, atk = 3, spd = 100, baseAggro = 115,
            passiveNameTh = "ป้อมอัตโนมัติ", passiveNameEn = "Auto-Turret",
            passiveDescTh = "ตั้งป้อมยิงซ้ำฟรีทุกการ์ดที่ร่าย!",
            passiveDescEn = "Deploy turrets that auto-fire after every card played!",
            egoCost = 4, egoNameTh = "โอเวอร์คล็อก", egoNameEn = "Overclock",
            egoDescTh = "ป้อม +5, ตีหมู่ 10 & ทุกคนโล่+10!",
            egoDescEn = "🤖+5 • 🔥10 ALL • 🛡️+10 ALL",
            signatureCards = listOf("deployTurret", "plasmaShot", "overclockShield", "droneBarrage", "empShock"),
            starterDeck = listOf("plasmaShot", "plasmaShot", "overclockShield", "empShock", "plasmaShot", "deployTurret"),
            isStarter = false, shardCost = 750
        ),
        HeroTemplate(
            id = "vampire", nameTh = "แวมไพร์", nameEn = "Vampire", elem = Element.POISON,
            hp = 38, atk = 4, spd = 114, baseAggro = 110,
            passiveNameTh = "กระหายโลหิต", passiveNameEn = "Bloodlust",
            passiveDescTh = "ยิ่งเลือดลดยิ่งตีแรง & ดูดเลือดฟื้นทีม!",
            passiveDescEn = "Sacrifice HP for power & lifesteal back!",
            egoCost = 4, egoNameTh = "พิธีกรรมโลหิต", egoNameEn = "Blood Rite",
            egoDescTh = "ตีหมู่ 18 & ดูดเลือดฟื้นทั้งทีม +14!",
            egoDescEn = "🩸18 ALL • ❤️+14 ALL",
            signatureCards = listOf("bloodDrain", "crimsonPact", "bloodRevenge", "sanguineNova", "bloodShield"),
            starterDeck = listOf("bloodDrain", "bloodDrain", "bloodShield", "crimsonPact", "sanguineNova", "bloodRevenge"),
            isStarter = false, shardCost = 980
        ),
        HeroTemplate(
            id = "reaper", nameTh = "ยมทูตเวลา", nameEn = "Reaper", elem = Element.LIGHT,
            hp = 34, atk = 5, spd = 124, baseAggro = 80,
            passiveNameTh = "พิพากษา", passiveNameEn = "Execution",
            passiveDescTh = "พลังโจมตีสูงสุด & ประหารมอนเลือดต่ำ!",
            passiveDescEn = "Highest base ATK & instant execute on low-HP enemies!",
            egoCost = 4, egoNameTh = "พิพากษาวิญญาณ", egoNameEn = "Reap Soul",
            egoDescTh = "ตี 26 (มอน <30% HP ตายทันที!)",
            egoDescEn = "💀26 (Execute <30% HP)",
            signatureCards = listOf("soulReap", "voidSlash", "darkHarvest", "shadowStep", "deathSentence"),
            starterDeck = listOf("soulReap", "soulReap", "shadowStep", "darkHarvest", "soulReap", "voidSlash"),
            isStarter = false, shardCost = 1400
        )
    )

    val BY_ID: Map<String, HeroTemplate> = ALL.associateBy { it.id }

    fun isUnlocked(hero: HeroTemplate, meta: MetaProgress): Boolean {
        if (hero.isStarter) return true
        if (hero.id in meta.purchasedHeroIds) return true
        return when (hero.id) {
            "cleric" -> meta.wins >= 2
            "ranger" -> meta.stats.totalElitesKilled >= 25
            "chrono" -> meta.stats.hardWins >= 1
            "frost" -> meta.stats.totalBreaks >= 120 && meta.wins >= 1
            "mecha" -> meta.stats.totalFarmClears >= 25
            "vampire" -> meta.stats.hardWins >= 3 || meta.bestFloor >= 25
            "reaper" -> meta.stats.hellWins >= 1 || meta.bestFloor >= 35
            else -> true
        }
    }

    fun unlockConditionText(hero: HeroTemplate, meta: MetaProgress, lang: AppLang = meta.lang): String = when (hero.id) {
        "cleric" -> tr(lang, "พิชิตหอปกติ 2 รอบ (${minOf(2, meta.wins)}/2)", "Clear Spire ×2 (${minOf(2, meta.wins)}/2)")
        "ranger" -> tr(lang, "ชนะ Elite 25 ครั้ง (${minOf(25, meta.stats.totalElitesKilled)}/25)", "25 Elites (${minOf(25, meta.stats.totalElitesKilled)}/25)")
        "chrono" -> tr(lang, "พิชิตโหมดยาก 1 รอบ (${minOf(1, meta.stats.hardWins)}/1)", "Clear Hard ×1 (${minOf(1, meta.stats.hardWins)}/1)")
        "frost" -> tr(lang, "BREAK 120 ครั้ง (${minOf(120, meta.stats.totalBreaks)}/120)", "120 Breaks (${minOf(120, meta.stats.totalBreaks)}/120)")
        "mecha" -> tr(lang, "เคลียร์หอฟาร์ม 25 รอบ (${minOf(25, meta.stats.totalFarmClears)}/25)", "25 Farm Clears (${minOf(25, meta.stats.totalFarmClears)}/25)")
        "vampire" -> tr(lang, "โหมดยาก 3 รอบ (${minOf(3, meta.stats.hardWins)}/3) / F25", "Hard ×3 (${minOf(3, meta.stats.hardWins)}/3) or F25")
        "reaper" -> tr(lang, "โหมดนรก 1 รอบ (${minOf(1, meta.stats.hellWins)}/1) / F35", "Hell ×1 (${minOf(1, meta.stats.hellWins)}/1) or F35")
        else -> tr(lang, "ตัวละครเริ่มต้น", "Starter Hero")
    }
}
