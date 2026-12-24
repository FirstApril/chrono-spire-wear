package com.chronospire.wear.data

import com.chronospire.wear.model.*

/**
 * 25 Role-Based Enemies + 4 Difficulty Modes + 6 Boss Relics + 10 Permanent Diamond Talents (v26 parity)
 */
object EnemyDatabase {
    val ALL: List<EnemyTemplate> = listOf(
        // ==================== ACT 1 ====================
        EnemyTemplate("goblinShield", "กอบลินโล่", "Shield Goblin", EnemyRole.TANK, 64, 92, 3, listOf(Element.FIRE, Element.VOLT), 5,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.TAUNT_SHIELD, block = 14, label = "TAUNT 🛡️14"),
                EnemyIntent(EnemyIntentType.ATTACK_BLOCK, damage = 8, block = 8, label = "⚔️8 🛡️8")
            )),
        EnemyTemplate("goblinShaman", "หมอผีกอบลิน", "Goblin Shaman", EnemyRole.HEALER, 34, 102, 2, listOf(Element.PHYS, Element.FIRE), 5,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.HEAL_ALLIES, heal = 15, block = 5, label = "💚+15"),
                EnemyIntent(EnemyIntentType.ATTACK, damage = 7, label = "🔮7")
            )),
        EnemyTemplate("goblinBanner", "กอบลินธงศึก", "Banner Goblin", EnemyRole.BUFFER, 38, 110, 2, listOf(Element.FIRE, Element.LIGHT), 6,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.BUFF_ALLIES, buffAtk = 2, buffHastePct = 25, label = "📣+2 ⏩"),
                EnemyIntent(EnemyIntentType.ATTACK, damage = 8, label = "⚔️8")
            )),
        EnemyTemplate("slimeMother", "แม่สไลม์", "Slime Mother", EnemyRole.SUMMONER, 54, 96, 3, listOf(Element.VOLT, Element.LIGHT), 6,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.SUMMON_MINION, summonId = "miniSlime", label = "🐣SUMMON"),
                EnemyIntent(EnemyIntentType.AOE_ATTACK, damage = 5, label = "☠️5 ALL")
            )),
        EnemyTemplate("wolf", "หมาป่าทมิฬ", "Dire Wolf", EnemyRole.DPS, 38, 120, 2, listOf(Element.FIRE, Element.POISON), 6,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.ATTACK, damage = 9, label = "⚔️9"),
                EnemyIntent(EnemyIntentType.ATTACK, damage = 12, label = "⚔️12")
            )),
        EnemyTemplate("spider", "แมงมุมเงา", "Shadow Spider", EnemyRole.DPS, 40, 114, 2, listOf(Element.FIRE, Element.LIGHT), 6,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.ATTACK, damage = 8, label = "🕸️8"),
                EnemyIntent(EnemyIntentType.AOE_ATTACK, damage = 5, label = "🕸️5 ALL")
            )),
        EnemyTemplate("bramble", "อัศวินหนาม", "Bramble Knight", EnemyRole.TANK, 108, 102, 4, listOf(Element.FIRE, Element.VOLT), 18, elite = true,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.TAUNT_SHIELD, block = 18, label = "TAUNT 🛡️18"),
                EnemyIntent(EnemyIntentType.AOE_ATTACK, damage = 8, label = "🌵8 ALL"),
                EnemyIntent(EnemyIntentType.ATTACK, damage = 15, label = "💥15!")
            )),
        EnemyTemplate("boss1", "ราชาสไลม์", "Slime King", EnemyRole.BOSS, 168, 108, 4, listOf(Element.FIRE, Element.VOLT), 32, boss = true,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.SUMMON_MINION, summonId = "miniSlime", label = "🐣SUMMON"),
                EnemyIntent(EnemyIntentType.AOE_ATTACK, damage = 8, label = "☠️8 ALL"),
                EnemyIntent(EnemyIntentType.ATTACK_BLOCK, damage = 14, block = 14, label = "⚔️14 🛡️14"),
                EnemyIntent(EnemyIntentType.ATTACK, damage = 19, label = "💥19!")
            )),

        // ==================== ACT 2 ====================
        EnemyTemplate("gargoyle", "กากอยล์ศิลา", "Stone Gargoyle", EnemyRole.TANK, 88, 90, 4, listOf(Element.PHYS, Element.VOLT), 7,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.TAUNT_SHIELD, block = 18, label = "TAUNT 🛡️18"),
                EnemyIntent(EnemyIntentType.ATTACK, damage = 13, label = "🪨13")
            )),
        EnemyTemplate("flamePriest", "นักบวชเพลิง", "Flame Priest", EnemyRole.HEALER, 48, 106, 3, listOf(Element.POISON, Element.VOLT), 7,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.HEAL_ALLIES, heal = 20, block = 6, label = "💚+20"),
                EnemyIntent(EnemyIntentType.AOE_ATTACK, damage = 7, label = "🔥7 ALL")
            )),
        EnemyTemplate("warDrummer", "มือกลองศึก", "War Drummer", EnemyRole.BUFFER, 54, 114, 3, listOf(Element.LIGHT, Element.PHYS), 8,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.BUFF_ALLIES, buffAtk = 3, buffHastePct = 30, label = "📣+3 ⏩"),
                EnemyIntent(EnemyIntentType.ATTACK, damage = 11, label = "🥁11")
            )),
        EnemyTemplate("mechFactory", "โดรนแม่ข่าย", "Drone Carrier", EnemyRole.SUMMONER, 68, 100, 3, listOf(Element.VOLT, Element.FIRE), 8,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.SUMMON_MINION, summonId = "miniDrone", label = "🐣SUMMON"),
                EnemyIntent(EnemyIntentType.ATTACK_BLOCK, damage = 10, block = 10, label = "⚡10 🛡️10")
            )),
        EnemyTemplate("assassin", "นักฆ่าเงา", "Void Assassin", EnemyRole.DPS, 52, 126, 3, listOf(Element.LIGHT, Element.FIRE), 9,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.ATTACK, damage = 12, label = "⚡12"),
                EnemyIntent(EnemyIntentType.ATTACK, damage = 16, label = "⚡16")
            )),
        EnemyTemplate("golem", "โกเลมเหล็ก", "Iron Golem", EnemyRole.TANK, 134, 88, 4, listOf(Element.VOLT, Element.PHYS), 22, elite = true,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.TAUNT_SHIELD, block = 22, label = "TAUNT 🛡️22"),
                EnemyIntent(EnemyIntentType.AOE_ATTACK, damage = 10, label = "💥10 ALL")
            )),
        EnemyTemplate("boss2", "จักรพรรดิจักรกล", "Mecha Emperor", EnemyRole.BOSS, 215, 112, 5, listOf(Element.VOLT, Element.PHYS, Element.POISON), 42, boss = true,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.SUMMON_MINION, summonId = "miniDrone", label = "🐣SUMMON"),
                EnemyIntent(EnemyIntentType.BUFF_ALLIES, buffAtk = 3, buffHastePct = 25, label = "📣+3 ALL"),
                EnemyIntent(EnemyIntentType.AOE_ATTACK, damage = 12, label = "💥12 ALL")
            )),

        // ==================== ACT 3 ====================
        EnemyTemplate("darkPaladin", "อัศวินทมิฬ", "Dark Paladin", EnemyRole.TANK, 108, 96, 4, listOf(Element.LIGHT, Element.FIRE), 10,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.TAUNT_SHIELD, block = 24, label = "TAUNT 🛡️24"),
                EnemyIntent(EnemyIntentType.ATTACK, damage = 16, label = "⚔️16")
            )),
        EnemyTemplate("darkPriest", "นักบวชมืด", "Dark Priest", EnemyRole.HEALER, 64, 108, 3, listOf(Element.LIGHT, Element.POISON), 10,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.HEAL_ALLIES, heal = 24, block = 10, label = "💚+24"),
                EnemyIntent(EnemyIntentType.AOE_ATTACK, damage = 9, label = "🔮9 ALL")
            )),
        EnemyTemplate("chronoHerald", "ผู้ประกาศเวลา", "Chrono Herald", EnemyRole.BUFFER, 68, 118, 3, listOf(Element.PHYS, Element.FIRE), 11,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.BUFF_ALLIES, buffAtk = 4, buffHastePct = 35, label = "📣+4 ⏩"),
                EnemyIntent(EnemyIntentType.AOE_ATTACK, damage = 10, label = "⏳10 ALL")
            )),
        EnemyTemplate("necromancer", "จอมเวทเงา", "Necromancer", EnemyRole.SUMMONER, 78, 104, 4, listOf(Element.LIGHT, Element.FIRE), 11,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.SUMMON_MINION, summonId = "shadowImp", label = "🐣SUMMON"),
                EnemyIntent(EnemyIntentType.AOE_ATTACK, damage = 11, label = "💀11 ALL")
            )),
        EnemyTemplate("drake", "มังกรเพลิงน้อย", "Fire Drake", EnemyRole.DPS, 84, 114, 4, listOf(Element.VOLT, Element.POISON), 12,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.ATTACK, damage = 18, label = "🔥18"),
                EnemyIntent(EnemyIntentType.AOE_ATTACK, damage = 11, label = "🔥11 ALL")
            )),
        EnemyTemplate("wraith", "จอมมารเวลา", "Time Wraith", EnemyRole.BOSS, 146, 120, 5, listOf(Element.LIGHT, Element.FIRE), 26, elite = true,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.SUMMON_MINION, summonId = "shadowImp", label = "🐣SUMMON"),
                EnemyIntent(EnemyIntentType.AOE_ATTACK, damage = 12, label = "💀12 ALL"),
                EnemyIntent(EnemyIntentType.ATTACK, damage = 22, label = "⚔️22")
            )),
        EnemyTemplate("boss3", "มังกรโครโน่", "Chrono Dragon", EnemyRole.BOSS, 285, 116, 5, listOf(Element.FIRE, Element.VOLT, Element.LIGHT, Element.POISON, Element.PHYS), 55, boss = true,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.SUMMON_MINION, summonId = "shadowImp", label = "🐣SUMMON"),
                EnemyIntent(EnemyIntentType.BUFF_ALLIES, buffAtk = 4, buffHastePct = 25, label = "📣+4 ALL"),
                EnemyIntent(EnemyIntentType.AOE_ATTACK, damage = 14, label = "🔥14 ALL"),
                EnemyIntent(EnemyIntentType.ATTACK, damage = 26, label = "☄️26!")
            )),

        // ==================== 3 SUMMONABLE MINIONS ====================
        EnemyTemplate("miniSlime", "ลูกสไลม์", "Mini Slime", EnemyRole.DPS, 24, 108, 1, listOf(Element.FIRE, Element.VOLT), 2,
            pattern = listOf(EnemyIntent(EnemyIntentType.ATTACK, damage = 6, label = "⚔️6"))),
        EnemyTemplate("miniDrone", "โดรนจิ๋ว", "Mini Drone", EnemyRole.DPS, 32, 122, 2, listOf(Element.VOLT, Element.PHYS), 3,
            pattern = listOf(EnemyIntent(EnemyIntentType.ATTACK, damage = 9, label = "⚡9"))),
        EnemyTemplate("shadowImp", "ภูตเงา", "Shadow Imp", EnemyRole.DPS, 40, 124, 2, listOf(Element.LIGHT, Element.FIRE), 4,
            pattern = listOf(EnemyIntent(EnemyIntentType.ATTACK, damage = 11, label = "💀11")))
    )

    val BY_ID: Map<String, EnemyTemplate> = ALL.associateBy { it.id }

    val DIFFICULTIES: List<DifficultySpec> = listOf(
        DifficultySpec(1, "🟢", "ง่าย", "Easy", "สุด Rare", "Cap Rare", 0.85, 0, -4, 0, 0, 0.70, 0.85, -1),
        DifficultySpec(2, "🔵", "ปกติ", "Normal", "สุด Epic", "Cap Epic", 1.00, 0, 0, 0, 0, 1.00, 1.00, 0),
        DifficultySpec(3, "🟠", "ยาก", "Hard", "สุด Legend", "Cap Legend", 1.85, 7, 14, 10, 1, 1.85, 1.25, 2),
        DifficultySpec(4, "🔴", "นรก", "Hell", "ปลด Mythic!", "Mythic ★", 3.40, 18, 28, 22, 2, 3.20, 1.55, 3)
    )

    fun difficulty(id: Int): DifficultySpec = DIFFICULTIES.firstOrNull { it.id == id } ?: DIFFICULTIES[1]

    val BOSS_RELICS: List<BossRelic> = listOf(
        BossRelic("bossDraw", "🃏", "ดวงตาโครโน่", "Chrono Eye", "แต่ละตัวจั่วเพิ่มเป็น 5 ใบทุกเทิร์น!", "Draw +1 card every turn!"),
        BossRelic("bossAp", "⚡", "แกนพลังงานนิรันดร์", "Eternal Core", "Max AP +1 ถาวร (3/3 ทุกเทิร์น!)", "Max AP +1 permanently!"),
        BossRelic("bossVital", "❤️", "ผลึกชีวิตนิรันดร์", "Life Crystal", "ทุกคน Max HP +12 & ชนะด่านฮีล +8!", "All Max HP +12 & +8 post-battle heal!"),
        BossRelic("bossWind", "🪽", "ปีกแห่งกาลเวลา", "Chrono Wings", "ทั้งทีม 💨 SPD +24 (ออกเทิร์นแซงมอน!)", "All Squad SPD +24!"),
        BossRelic("bossMight", "🔥", "หัวใจมังกรเพลิง", "Dragon Heart", "ทั้งทีม ATK +4 ถาวร!", "All Squad ATK +4!"),
        BossRelic("bossShield", "🛡️", "ตราอัศวินโบราณ", "Ancient Sigil", "เริ่มทุกไฟต์รับโล่ทีม +14 & หนาม +3!", "Start battle 🛡️+14 & ✴️+3 ALL!")
    )

    val BOSS_RELIC_BY_ID: Map<String, BossRelic> = BOSS_RELICS.associateBy { it.id }

    data class TalentDef(
        val id: String,
        val icon: String,
        val nameTh: String,
        val nameEn: String,
        val maxLevel: Int,
        val baseCost: Int = 0,
        val stepCost: Int = 0,
        val fixedCosts: List<Int>? = null,
        val endgame: Boolean = false,
        val descTh: (Int) -> String,
        val descEn: (Int) -> String
    ) {
        fun name(lang: AppLang): String = tr(lang, nameTh, nameEn)
        fun desc(lv: Int, lang: AppLang): String = if (lang == AppLang.TH) descTh(lv) else descEn(lv)
        fun costForLevel(lv: Int): Int = fixedCosts?.getOrElse(lv) { fixedCosts.last() } ?: (baseCost + lv * stepCost)
    }

    val TALENTS: List<TalentDef> = listOf(
        TalentDef("vitality", "❤️", "เลือดฮีโร่ถาวร", "Max HP", 5, 25, 20, descTh = { "ทุกตัว Max HP +${it * 5}" }, descEn = { "All Heroes Max HP +${it * 5}" }),
        TalentDef("might", "💪", "พลังโจมตีถาวร", "Base ATK", 4, 35, 30, descTh = { "ทั้งทีม ATK +$it" }, descEn = { "All Heroes ATK +$it" }),
        TalentDef("speed", "💨", "ความเร็วถาวร", "Base SPD", 4, 35, 30, descTh = { "ทั้งทีม SPD +${it * 6}" }, descEn = { "All Heroes SPD +${it * 6}" }),
        TalentDef("fortress", "🛡️", "โล่เปิดไฟต์", "Start Shield", 4, 30, 25, descTh = { "เริ่มสู้รับโล่ +${it * 4}" }, descEn = { "Start Battle 🛡️+${it * 4}" }),
        TalentDef("greed", "🪙", "ทุนเริ่มต้น", "Start Gold", 4, 25, 20, descTh = { "เริ่มรันทอง +${it * 12}🪙" }, descEn = { "Start Run +${it * 12}🪙" }),
        TalentDef("bagSlots", "🎒", "ช่องกระเป๋าไอเทม", "Item Bag Slots", 5, 25, 20, descTh = { "ช่องไอเทม ${3 + it} ช่อง (สูงสุด 8)" }, descEn = { "Item Bag: ${3 + it} slots (max 8)" }),
        TalentDef("rareLuck", "🍀", "โชคดรอปแรร์", "Rare Luck", 5, fixedCosts = listOf(150, 340, 620, 1000, 1500), endgame = true, descTh = { "โอกาสแรร์/Mythic +${it * 18}%" }, descEn = { "Rare/Mythic Drop +${it * 18}%" }),
        TalentDef("hpPct", "💖", "พลังชีวิต %", "HP %", 5, fixedCosts = listOf(160, 360, 650, 1050, 1600), endgame = true, descTh = { "ทั้งทีม Max HP +${it * 10}%" }, descEn = { "Squad Max HP +${it * 10}%" }),
        TalentDef("atkPct", "🔥", "พลังโจมตี %", "ATK %", 5, fixedCosts = listOf(180, 400, 720, 1150, 1750), endgame = true, descTh = { "ทั้งทีม ATK +${it * 8}%" }, descEn = { "Squad ATK +${it * 8}%" }),
        TalentDef("spdPct", "⚡", "ความเร็ว %", "SPD %", 5, fixedCosts = listOf(200, 440, 780, 1250, 1900), endgame = true, descTh = { "ทั้งทีม SPD +${it * 5}%" }, descEn = { "Squad SPD +${it * 5}%" })
    )
}
