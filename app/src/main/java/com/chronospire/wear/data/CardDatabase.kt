package com.chronospire.wear.data

import com.chronospire.wear.model.CardEffectKind
import com.chronospire.wear.model.CardRarity
import com.chronospire.wear.model.CardTemplate
import com.chronospire.wear.model.CardType
import com.chronospire.wear.model.Element

/**
 * 77 Total Cards / Skills (v26 parity):
 * - 56 Hero Signature Skills across 11 Heroes (incl. Ironclad Parry + Sun Bard 5 targeted buffs)
 * - 21 Neutral / Shop Cards (incl. Parry Ward, Riposte, Perfect Counter)
 */
object CardDatabase {
    val ALL: List<CardTemplate> = listOf(
        // ==================== 1. IRONCLAD (6) ====================
        CardTemplate("ironStrike", "ironclad", false, Element.PHYS, CardRarity.COMMON, "ฟันเหล็ก", "Iron Slash", 1, CardType.ATTACK, 8, 1, CardEffectKind.STRIKE, "ตี + ทุบเบรก ◆", "Strike + 1 Break ◆"),
        CardTemplate("ironWall", "ironclad", false, Element.PHYS, CardRarity.COMMON, "โล่ปราการ", "Iron Wall", 1, CardType.SKILL, 12, 0, CardEffectKind.SHIELD, "โล่ตัวเอง + ดึงเป้า +240!", "Self Shield + Aggro +240!"),
        CardTemplate("ironParry", "ironclad", false, Element.PHYS, CardRarity.COMMON, "ตั้งการ์ดปัดสวน", "Parry", 1, CardType.SKILL, 14, 1, CardEffectKind.IRON_PARRY, "Parry×1 สวน + โล่+4 + ดึงเป้า!", "Parry×1 + 🛡️4 + Aggro +320!"),
        CardTemplate("shieldSlam", "ironclad", false, Element.PHYS, CardRarity.UNCOMMON, "กระแทกโล่หนัก", "Shield Slam", 2, CardType.ATTACK, 9, 2, CardEffectKind.SHIELD_SLAM, "ตีแรงบวกค่าโล่ + ◆◆!", "Strike + Shield Bonus + ◆◆"),
        CardTemplate("counterStance", "ironclad", false, Element.PHYS, CardRarity.UNCOMMON, "ตั้งรับสวนกลับ", "Counter", 1, CardType.SKILL, 8, 0, CardEffectKind.COUNTER_STANCE, "🛡️+8 & หนาม +5 & ดึงเป้า!", "🛡️+8 • ✴️+5 • Aggro+220"),
        CardTemplate("ironFortress", "ironclad", false, Element.PHYS, CardRarity.RARE, "ป้อมปราการเหล็ก", "Fortress", 2, CardType.POWER, 14, 0, CardEffectKind.IRON_FORTRESS, "ทุกคน 🛡️+14 & ตัวเอง ✴️+6!", "All 🛡️+14 • Self ✴️+6 • ❤️+6"),

        // ==================== 2. SUN BARD (5 — TARGET ALLY!) ====================
        CardTemplate("warAnthem", "bard", false, Element.LIGHT, CardRarity.COMMON, "เพลงปลุกใจ", "War Song", 1, CardType.ATTACK, 4, 1, CardEffectKind.BARD_WAR_ANTHEM, "ตี + เลือกเพื่อน ATK+ & โล่+6!", "Hit + Ally ATK+ & 🛡️+6", targetAlly = true),
        CardTemplate("aegisHymn", "bard", false, Element.LIGHT, CardRarity.COMMON, "เกราะทอง", "Aegis Hymn", 1, CardType.SKILL, 14, 0, CardEffectKind.BARD_AEGIS_HYMN, "เลือกเพื่อน: โล่หนา + เป้า +320!", "Ally thick 🛡️ & Aggro+320", targetAlly = true),
        CardTemplate("tempoChorus", "bard", false, Element.LIGHT, CardRarity.UNCOMMON, "เร่งจังหวะ", "Tempo Song", 1, CardType.SKILL, 35, 0, CardEffectKind.BARD_TEMPO_CHORUS, "เลือกเพื่อน: ดึงคิว + Echo ×2!", "Ally ⏩Turn & Echo ×2!", targetAlly = true),
        CardTemplate("guardianBallad", "bard", false, Element.LIGHT, CardRarity.UNCOMMON, "ลำนำปัดสวน", "Parry Song", 1, CardType.SKILL, 14, 1, CardEffectKind.BARD_GUARDIAN_BALLAD, "เลือกเพื่อน: Parry×1 + เป้า+300!", "Ally PARRY×1 & Aggro+300", targetAlly = true),
        CardTemplate("radiantChord", "bard", false, Element.LIGHT, CardRarity.RARE, "แสงฟื้นฟู", "Radiant", 2, CardType.SKILL, 16, 0, CardEffectKind.BARD_RADIANT_CHORD, "เลือกเพื่อน (ชุบได้!): ❤️ + 🛡️10 + 💪3", "Heal/Revive Ally + 🛡️10 + 💪3", targetAlly = true, canTargetDead = true),

        // ==================== 3. VENOM (5) ====================
        CardTemplate("venomKnife", "venom", false, Element.POISON, CardRarity.COMMON, "มีดอาบพิษ", "Venom Cut", 1, CardType.ATTACK, 6, 1, CardEffectKind.POISON_STRIKE, "ตีธาตุพิษ + แปะพิษ 4", "Poison Strike + ☠️4"),
        CardTemplate("toxicDagger", "venom", false, Element.POISON, CardRarity.COMMON, "แทงเร็ว", "Quick Stab", 1, CardType.ATTACK, 6, 1, CardEffectKind.HASTE_STRIKE, "ตี + เทิร์นหน้ามาไว 22%!", "Strike + 22% Self Haste"),
        CardTemplate("catalyst", "venom", false, Element.POISON, CardRarity.UNCOMMON, "เร่งพิษ×2", "Catalyst", 2, CardType.SKILL, 2, 0, CardEffectKind.CATALYST_POISON, "ใส่พิษ +3 แล้วคูณพิษ ×2!", "+3 Poison then ×2 Poison!"),
        CardTemplate("venomMist", "venom", false, Element.POISON, CardRarity.UNCOMMON, "หมอกพิษหมู่", "Venom Mist", 1, CardType.ATTACK, 5, 1, CardEffectKind.VENOM_MIST_AOE, "ตีหมู่ + แปะพิษ 4 ทุกตัว!", "AoE + ☠️4 all enemies"),
        CardTemplate("detonatePoison", "venom", false, Element.POISON, CardRarity.RARE, "ระเบิดพิษปลิดชีพ", "Detonate", 2, CardType.ATTACK, 8, 2, CardEffectKind.DETONATE_POISON, "จุดระเบิดพิษบนเป้าหมาย ×2!", "Burst target's Poison ×2!"),

        // ==================== 4. CHRONO (5) ====================
        CardTemplate("voltBolt", "chrono", false, Element.VOLT, CardRarity.COMMON, "สายฟ้าฟาด", "Volt Bolt", 1, CardType.ATTACK, 9, 2, CardEffectKind.VOLT_BREAK, "ตีสายฟ้า + ทุบเบรก ◆◆", "Volt Strike + ◆◆ Break"),
        CardTemplate("timeDelay", "chrono", false, Element.VOLT, CardRarity.COMMON, "หน่วงเวลา", "Time Delay", 1, CardType.ATTACK, 6, 1, CardEffectKind.TIME_DELAY_STRIKE, "ตี + ผลักคิวมอนถอย 25%!", "Hit + Delay enemy 25%"),
        CardTemplate("chronoSurge", "chrono", false, Element.VOLT, CardRarity.UNCOMMON, "เร่งมิติ", "Chrono Push", 1, CardType.SKILL, 28, 0, CardEffectKind.ALLY_ADVANCE_SHIELD, "เลือกเพื่อน: ดึงคิว +28% & 🛡️+8", "Ally ⏩+28% & 🛡️+8", targetAlly = true),
        CardTemplate("tempoOverdrive", "chrono", false, Element.VOLT, CardRarity.RARE, "เร่งเวลาสูงสุด", "Overdrive", 1, CardType.SKILL, 1, 0, CardEffectKind.TEMPO_OVERDRIVE, "จั่ว +2 ใบ, ไว +22% & 🌟+1EP!", "Draw +2, ⏩22% & 🌟+1EP"),
        CardTemplate("chronoSnipe", "chrono", false, Element.VOLT, CardRarity.UNCOMMON, "ศรเวลาทะลุ", "Time Snipe", 2, CardType.ATTACK, 14, 2, CardEffectKind.CHRONO_SNIPE, "ตีแรงทะลุโล่ + ผลักคิว 22%!", "Pierce Block + ⏪22%"),

        // ==================== 5. CLERIC (5) ====================
        CardTemplate("smiteLight", "cleric", false, Element.LIGHT, CardRarity.COMMON, "ทัณฑ์แสง", "Light Smite", 1, CardType.ATTACK, 9, 1, CardEffectKind.SMITE_LIGHT_HEAL, "ตีแสง + ทุบเบรก ◆ & ฮีลเพื่อน +5!", "Hit + ◆ & Heal lowest +5"),
        CardTemplate("holyBarrier", "cleric", false, Element.LIGHT, CardRarity.COMMON, "โล่แสงพิพากษา", "Holy Ward", 1, CardType.ATTACK, 6, 1, CardEffectKind.HOLY_BARRIER_STRIKE, "ตีแสง + เลือกเพื่อน 🛡️+8 & 🌟+1", "Hit + Ally 🛡️+8 & 🌟+1", targetAlly = true),
        CardTemplate("lightHeal", "cleric", false, Element.LIGHT, CardRarity.COMMON, "แสงรักษา", "Light Heal", 1, CardType.SKILL, 14, 0, CardEffectKind.LIGHT_HEAL_BUFF, "เลือกเพื่อน: ฮีลแรง +14 & 💪+2!", "Heal Ally +14 & 💪+2", targetAlly = true, canTargetDead = true),
        CardTemplate("divineBless", "cleric", false, Element.LIGHT, CardRarity.UNCOMMON, "พิพากษาแสง", "Divine Bolt", 2, CardType.ATTACK, 15, 2, CardEffectKind.DIVINE_STRIKE_BUFF, "ตีแสงหนัก + ◆◆ & ทีม 💪+2!", "Heavy Light + ◆◆ & All 💪+2"),
        CardTemplate("radiantNova", "cleric", false, Element.LIGHT, CardRarity.RARE, "ระเบิดแสงศักดิ์สิทธิ์", "Solar Nova", 2, CardType.ATTACK, 12, 2, CardEffectKind.RADIANT_NOVA, "ตีแสงหมู่ + ฮีลทุกคน ❤️+9!", "AoE Light + Heal All ❤️+9"),

        // ==================== 6. PYRO (5) ====================
        CardTemplate("fireSlash", "pyro", false, Element.FIRE, CardRarity.COMMON, "ดาบเพลิง", "Fire Slash", 1, CardType.ATTACK, 10, 1, CardEffectKind.FIRE_SLASH, "ตีธาตุไฟแรง + เผาไหม้ 🔥2", "Fire Strike + 🔥2 Burn"),
        CardTemplate("fireballAoE", "pyro", false, Element.FIRE, CardRarity.UNCOMMON, "บอลเพลิงหมู่", "Fireball", 2, CardType.ATTACK, 13, 2, CardEffectKind.FIREBALL_AOE, "เผาทุกตัว + 🔥3 + ทุบเบรกหมู่!", "AoE Fire + 🔥3 & ◆◆"),
        CardTemplate("flameBurst", "pyro", false, Element.FIRE, CardRarity.COMMON, "ปะทุเพลิง", "Flame Buff", 1, CardType.POWER, 3, 0, CardEffectKind.FLAME_POWER, "ทีม 💪+3 ถาวรด่านนี้ + จั่ว 1 ใบ", "All 💪+3 & Draw +1"),
        CardTemplate("burnIgnite", "pyro", false, Element.FIRE, CardRarity.COMMON, "จุดไฟเผาผลาญ", "Ignite", 1, CardType.ATTACK, 7, 1, CardEffectKind.BURN_IGNITE, "ตีไฟ + แปะเผาไหม้ 🔥5!", "Fire Hit + 🔥5 Burn"),
        CardTemplate("infernoDetonate", "pyro", false, Element.FIRE, CardRarity.RARE, "นรกเพลิงกัลป์", "Inferno", 2, CardType.ATTACK, 11, 2, CardEffectKind.INFERNO_DETONATE, "ตีหมู่ + ระเบิดเผาไหม้ 🔥 ทุกตัว ×2!", "AoE + Detonate all 🔥 ×2!"),

        // ==================== 7. RANGER (5) ====================
        CardTemplate("pierceShot", "ranger", false, Element.PHYS, CardRarity.COMMON, "ศรเจาะเกราะ", "Pierce Shot", 1, CardType.ATTACK, 9, 2, CardEffectKind.PIERCE_SHOT, "ทำลายโล่มอน + ทุบเบรก ◆◆!", "Break Block + ◆◆"),
        CardTemplate("doubleShot", "ranger", false, Element.PHYS, CardRarity.UNCOMMON, "พายุศรคู่", "Double Shot", 2, CardType.ATTACK, 9, 1, CardEffectKind.DOUBLE_SHOT, "ยิง 2 นัดรวด + ทุบเบรก 2 รอบ!", "2 Hits + 2× Break ◆"),
        CardTemplate("snareDelay", "ranger", false, Element.PHYS, CardRarity.COMMON, "กับดักหน่วง", "Snare Trap", 1, CardType.ATTACK, 4, 1, CardEffectKind.SNARE_DELAY_AOE, "ตีหมู่ + ผลักคิว 22% + 💥เปราะ!", "AoE + ⏪22% & 💢Vuln"),
        CardTemplate("markPrey", "ranger", false, Element.PHYS, CardRarity.COMMON, "ล็อกเป้าจุดตาย", "Mark Prey", 1, CardType.ATTACK, 6, 1, CardEffectKind.MARK_PREY, "ตี + เปราะ 2 เทิร์น + จั่ว +1!", "Hit + 💢2T & Draw +1"),
        CardTemplate("headshotExec", "ranger", false, Element.PHYS, CardRarity.RARE, "ศรปลิดชีพ", "Headshot", 2, CardType.ATTACK, 16, 2, CardEffectKind.HEADSHOT_EXECUTE, "ถ้ามอนเลือด <45% ตีแรง 2 เท่า!", "×2 DMG if foe <45% HP!"),

        // ==================== 8. VAMPIRE (5) ====================
        CardTemplate("bloodDrain", "vampire", false, Element.POISON, CardRarity.COMMON, "คมเขี้ยวดูดเลือด", "Blood Fang", 1, CardType.ATTACK, 8, 1, CardEffectKind.BLOOD_DRAIN, "โจมตี + ดูดเลือดฟื้นตัวเอง ❤️+7!", "Hit + Self Heal ❤️+7"),
        CardTemplate("crimsonPact", "vampire", false, Element.POISON, CardRarity.COMMON, "พันธะโลหิต", "Blood Pact", 1, CardType.SKILL, 3, 0, CardEffectKind.CRIMSON_PACT, "เสีย 4 HP → คืน ⚡+1 AP, 💪+3 & จั่ว 1!", "-4 HP → ⚡+1 AP, 💪+3 & 🃏+1"),
        CardTemplate("bloodRevenge", "vampire", false, Element.POISON, CardRarity.UNCOMMON, "คลั่งโลหิต", "Vengeance", 2, CardType.ATTACK, 12, 2, CardEffectKind.BLOOD_REVENGE, "ยิ่งเลือดลดยิ่งตีแรง (บวก HP ที่หาย)!", "+DMG from missing HP!"),
        CardTemplate("sanguineNova", "vampire", false, Element.POISON, CardRarity.RARE, "คลื่นโลหิตหมู่", "Blood Nova", 2, CardType.ATTACK, 11, 1, CardEffectKind.SANGUINE_NOVA, "ตีหมู่ + ดูดเลือดฟื้นทั้งทีม!", "AoE + Lifesteal All"),
        CardTemplate("bloodShield", "vampire", false, Element.POISON, CardRarity.COMMON, "ม่านโลหิต", "Blood Veil", 1, CardType.SKILL, 14, 0, CardEffectKind.BLOOD_SHIELD, "เสีย 3 HP → โล่หนา 🛡️+14!", "-3 HP → 🛡️+14 Self"),

        // ==================== 9. FROST QUEEN (5) ====================
        CardTemplate("iceLance", "frost", false, Element.VOLT, CardRarity.COMMON, "หอกน้ำแข็ง", "Ice Lance", 1, CardType.ATTACK, 9, 2, CardEffectKind.ICE_LANCE, "ตีธาตุสายฟ้า + ทุบเบรก ◆◆", "Volt Hit + ◆◆ Break"),
        CardTemplate("frostNova", "frost", false, Element.VOLT, CardRarity.UNCOMMON, "พายุเหมันต์", "Frost Nova", 2, CardType.ATTACK, 10, 1, CardEffectKind.FROST_NOVA_DELAY, "ตีหมู่ + ผลักคิวมอนทุกตัว 22%!", "AoE + Delay all 22%"),
        CardTemplate("shatterStrike", "frost", false, Element.VOLT, CardRarity.COMMON, "ทุบผลึกแตก", "Shatter", 1, CardType.ATTACK, 9, 1, CardEffectKind.SHATTER_BREAK_X2, "ถ้ามอนติด BREAK ตีแรง 2 เท่า!", "×2 DMG vs Broken foe!"),
        CardTemplate("glacialWall", "frost", false, Element.VOLT, CardRarity.COMMON, "กำแพงน้ำแข็ง", "Ice Wall", 1, CardType.SKILL, 10, 0, CardEffectKind.GLACIAL_WALL, "🛡️+10 & มอนเป้าหมายอ่อนแรง 📉!", "🛡️+10 & 📉Weak foe"),
        CardTemplate("absoluteZero", "frost", false, Element.VOLT, CardRarity.RARE, "ศูนย์องศาสัมบูรณ์", "Abs Zero", 2, CardType.ATTACK, 14, 3, CardEffectKind.ABSOLUTE_ZERO_BREAK, "ทุบเบรก ◆◆◆ ทะลุธาตุ + ⏪30%!", "◆◆◆ Ignore Weak + ⏪30%"),

        // ==================== 10. MECHA ENGINEER (5) ====================
        CardTemplate("deployTurret", "mecha", false, Element.FIRE, CardRarity.UNCOMMON, "วางป้อมปืน", "Turret", 2, CardType.POWER, 4, 0, CardEffectKind.DEPLOY_TURRET, "ป้อมยิงออโต้ทุกการ์ดที่ร่าย!", "Auto-turret +4 DMG/card"),
        CardTemplate("plasmaShot", "mecha", false, Element.FIRE, CardRarity.COMMON, "ปืนพลาสม่า", "Plasma", 1, CardType.ATTACK, 9, 2, CardEffectKind.PLASMA_SHOT_SHIELD, "ยิงไฟแรง + รับเกราะ 🛡️+5", "Fire Hit + 🛡️+5"),
        CardTemplate("overclockShield", "mecha", false, Element.FIRE, CardRarity.COMMON, "เกราะโอเวอร์คล็อก", "Overclock", 1, CardType.SKILL, 10, 0, CardEffectKind.OVERCLOCK_DRAW, "🛡️+10 + จั่วการ์ด 1 ใบ", "🛡️+10 & Draw +1"),
        CardTemplate("droneBarrage", "mecha", false, Element.FIRE, CardRarity.RARE, "ฝูงโดรนถล่ม", "Drone Swarm", 2, CardType.ATTACK, 7, 1, CardEffectKind.DRONE_BARRAGE, "ยิงหมู่ 2 รอบ (+ดาเมจป้อม)!", "AoE ×2 (+Turret DMG)"),
        CardTemplate("empShock", "mecha", false, Element.FIRE, CardRarity.COMMON, "คลื่น EMP", "EMP Shock", 1, CardType.ATTACK, 6, 2, CardEffectKind.EMP_SHOCK, "ตีหมู่ + ทุบเบรก ◆◆ + 📉อ่อนแรง!", "AoE + ◆◆ & 📉Weak"),

        // ==================== 11. VOID REAPER (5) ====================
        CardTemplate("soulReap", "reaper", false, Element.LIGHT, CardRarity.COMMON, "เคียวเกี่ยววิญญาณ", "Soul Reap", 1, CardType.ATTACK, 11, 2, CardEffectKind.SOUL_REAP_KILL_BUFF, "ฆ่าได้: ทีม 💪+3 ถาวรด่านนี้!", "On Kill: All 💪+3"),
        CardTemplate("voidSlash", "reaper", false, Element.LIGHT, CardRarity.UNCOMMON, "ผ่าสุญญากาศ", "Void Slash", 2, CardType.ATTACK, 16, 2, CardEffectKind.VOID_SLASH_AOE, "ทำลายโล่มอนทั้งหมด + ฟันหมู่!", "Strip Block + AoE"),
        CardTemplate("darkHarvest", "reaper", false, Element.LIGHT, CardRarity.COMMON, "เก็บเกี่ยวเงา", "Harvest", 1, CardType.SKILL, 2, 0, CardEffectKind.DARK_HARVEST_EP, "ชาร์จ Ego +2 & จั่วการ์ด 2 ใบ", "🌟+2 EP & Draw +2"),
        CardTemplate("shadowStep", "reaper", false, Element.LIGHT, CardRarity.COMMON, "ก้าวข้ามมิติ", "Shadow Step", 1, CardType.ATTACK, 8, 1, CardEffectKind.SHADOW_STEP, "ตี + เทิร์นหน้าไว 25% & 🛡️+5!", "Hit + ⏩25% & 🛡️+5"),
        CardTemplate("deathSentence", "reaper", false, Element.LIGHT, CardRarity.RARE, "คำพิพากษาตาย", "Execute", 2, CardType.ATTACK, 20, 2, CardEffectKind.DEATH_SENTENCE, "ตีสุดแรง! มอน <25% HP ตายทันที!", "Heavy Hit • Kill <25% HP"),

        // ==================== 21 NEUTRAL / SHOP CARDS ====================
        CardTemplate("quickStep", null, true, Element.NEUTRAL, CardRarity.COMMON, "ก้าวพริบตา", "Quick Step", 1, CardType.ATTACK, 7, 1, CardEffectKind.NEUTRAL_QUICK_STEP, "ทั่วไป • ตี + เทิร์นหน้าไว 25%!", "Neutral • Hit + ⏩25%", 22),
        CardTemplate("guardWall", null, true, Element.NEUTRAL, CardRarity.COMMON, "โล่ฉุกเฉิน", "Guard Wall", 1, CardType.SKILL, 11, 0, CardEffectKind.NEUTRAL_GUARD_WALL, "ทั่วไป • โล่ตัวเอง +11 & ฮีล +4", "Neutral • 🛡️+11 & ❤️+4", 20),
        CardTemplate("firstAid", null, true, Element.NEUTRAL, CardRarity.COMMON, "ปฐมพยาบาล", "First Aid", 1, CardType.SKILL, 14, 0, CardEffectKind.NEUTRAL_FIRST_AID, "ทั่วไป • เลือกฮีลเพื่อน +14!", "Neutral • Heal Ally +14", 22, targetAlly = true),
        CardTemplate("tacticalDraw", null, true, Element.NEUTRAL, CardRarity.COMMON, "แผนสำรอง", "Tactics", 0, CardType.SKILL, 2, 0, CardEffectKind.NEUTRAL_TACTICAL_DRAW, "ทั่วไป 0 AP • จั่ว +2 ใบ & 🛡️+5", "0 AP • Draw +2 & 🛡️+5", 24),
        CardTemplate("timeChain", null, true, Element.NEUTRAL, CardRarity.COMMON, "โซ่หน่วงเวลา", "Time Chain", 1, CardType.ATTACK, 6, 1, CardEffectKind.NEUTRAL_TIME_CHAIN, "ทั่วไป • ตี + ผลักคิวมอน 22%!", "Hit + Delay foe 22%", 24),
        CardTemplate("batonPass", null, true, Element.NEUTRAL, CardRarity.COMMON, "ส่งไม้ต่อ", "Baton Pass", 1, CardType.SKILL, 8, 0, CardEffectKind.NEUTRAL_BATON_PASS, "ทั่วไป • เลือกดึงเพื่อนขึ้นคิว + 🛡️8", "Ally ⏩30% & 🛡️+8", 24, targetAlly = true),
        CardTemplate("armorBreakBomb", null, true, Element.NEUTRAL, CardRarity.UNCOMMON, "ระเบิดเจาะเกราะ", "Break Bomb", 2, CardType.ATTACK, 12, 2, CardEffectKind.NEUTRAL_ARMOR_BOMB, "ทั่วไป • ทุบเกราะ ◆◆ ทะลุธาตุ!", "◆◆ Break Ignore Weak", 26),
        CardTemplate("battleCry", null, true, Element.NEUTRAL, CardRarity.UNCOMMON, "เสียงคำรามศึก", "Battle Cry", 1, CardType.POWER, 3, 0, CardEffectKind.NEUTRAL_BATTLE_CRY, "ทั่วไป • ทีม 💪+3 ถาวร & 🌟+1", "All 💪+3 & 🌟+1 EP", 26),
        CardTemplate("weakenDart", null, true, Element.NEUTRAL, CardRarity.COMMON, "ลูกดอกลดพลัง", "Weak Dart", 1, CardType.ATTACK, 5, 1, CardEffectKind.NEUTRAL_WEAKEN_DART, "ทั่วไป • 📉อ่อนแรง & 💢เปราะ 2T!", "Hit + 📉Weak & 💢Vuln 2T", 22),
        CardTemplate("ironSkin", null, true, Element.NEUTRAL, CardRarity.UNCOMMON, "ผิวเหล็กหนาม", "Iron Skin", 1, CardType.SKILL, 8, 0, CardEffectKind.NEUTRAL_IRON_SKIN, "ทั่วไป • 🛡️+8 & หนาม +4!", "🛡️+8 & ✴️+4 Thorns", 24),
        CardTemplate("venomFlask", null, true, Element.NEUTRAL, CardRarity.COMMON, "ขวดพิษพกพา", "Toxic Mix", 1, CardType.SKILL, 4, 0, CardEffectKind.NEUTRAL_VENOM_FLASK, "ทั่วไป • ปาพิษ ☠️4 + 🔥3 ทุกตัว!", "All foes ☠️+4 & 🔥+3", 24),
        CardTemplate("soulSpark", null, true, Element.NEUTRAL, CardRarity.COMMON, "ประกายวิญญาณ", "Soul Spark", 1, CardType.SKILL, 2, 0, CardEffectKind.NEUTRAL_SOUL_SPARK, "ทั่วไป • 🌟+2 EP & จั่ว +1 ใบ", "🌟+2 EP & Draw +1", 24),
        CardTemplate("parryGuard", null, true, Element.NEUTRAL, CardRarity.COMMON, "ปัดป้องตีสวน", "Parry Ward", 1, CardType.SKILL, 12, 1, CardEffectKind.NEUTRAL_PARRY_GUARD, "ทั่วไป • เลือกเพื่อน: Parry×1 + ดึงเป้า!", "Ally PARRY×1 & Aggro+280", 24, targetAlly = true),
        CardTemplate("riposteBlade", null, true, Element.NEUTRAL, CardRarity.COMMON, "ดาบสวนกลับ", "Riposte", 1, CardType.ATTACK, 9, 1, CardEffectKind.NEUTRAL_RIPOSTE_BLADE, "ทั่วไป • ฟัน + ตัวเอง Parry×1!", "Hit + Self PARRY×1", 26),
        // 7 Rare Neutral Cards
        CardTemplate("adrenaline", null, true, Element.NEUTRAL, CardRarity.RARE, "เร่งชีพจร", "Adrenaline", 0, CardType.SKILL, 1, 0, CardEffectKind.NEUTRAL_ADRENALINE, "Rare 0 AP • คืน ⚡+1 AP & จั่ว +1!", "0 AP • ⚡+1 AP & Draw +1", 34),
        CardTemplate("echoMirror", null, true, Element.NEUTRAL, CardRarity.RARE, "สะท้อนเวลา", "Echo Mirror", 1, CardType.SKILL, 1, 0, CardEffectKind.NEUTRAL_ECHO_MIRROR, "Rare • การ์ดใบถัดไปร่ายซ้ำ ×2!", "Next card casts ×2!", 36),
        CardTemplate("riftBlade", null, true, Element.NEUTRAL, CardRarity.RARE, "ดาบผ่ามิติ", "Rift Blade", 2, CardType.ATTACK, 18, 3, CardEffectKind.NEUTRAL_RIFT_BLADE, "Rare • ตีหนัก + ◆◆◆ ทะลุธาตุ!", "Heavy + ◆◆◆ Ignore Weak", 38),
        CardTemplate("timeRewind", null, true, Element.NEUTRAL, CardRarity.RARE, "ย้อนกาลเวลา", "Time Rewind", 1, CardType.SKILL, 10, 0, CardEffectKind.NEUTRAL_TIME_REWIND, "Rare • ผลักมอนทุกตัว 25% & ฮีล +10!", "Delay all 25% & Heal +10", 34),
        CardTemplate("aegisDome", null, true, Element.NEUTRAL, CardRarity.RARE, "โดมเอจิส", "Aegis Dome", 2, CardType.SKILL, 14, 0, CardEffectKind.NEUTRAL_AEGIS_DOME, "Rare • ทุกคน 🛡️+14 & จั่ว +1!", "All 🛡️+14 & Draw +1", 34),
        CardTemplate("overloadBurst", null, true, Element.NEUTRAL, CardRarity.RARE, "โอเวอร์โหลด", "Overload", 2, CardType.ATTACK, 16, 2, CardEffectKind.NEUTRAL_OVERLOAD_BURST, "Rare • ตีหมู่ทะลุโล่ + ⏩20%!", "Pierce AoE + ⏩20%", 38),
        CardTemplate("perfectCounter", null, true, Element.NEUTRAL, CardRarity.RARE, "สวนกลับสมบูรณ์", "Perf Counter", 2, CardType.SKILL, 20, 1, CardEffectKind.NEUTRAL_PERFECT_COUNTER, "Rare • ตัวเอง Parry×2 + 🛡️+8 + เป้า+400!", "Self PARRY×2 + 🛡️+8 + Aggro", 36)
    )

    val BY_ID: Map<String, CardTemplate> = ALL.associateBy { it.id }
    val NEUTRAL_COMMON_IDS: List<String> = ALL.filter { it.neutral && it.rarity != CardRarity.RARE }.map { it.id }
    val NEUTRAL_RARE_IDS: List<String> = ALL.filter { it.neutral && it.rarity == CardRarity.RARE }.map { it.id }
    val ALL_NEUTRAL_IDS: List<String> = ALL.filter { it.neutral }.map { it.id }
}
