package com.chronospire.wear.data

import com.chronospire.wear.model.CardEffectKind
import com.chronospire.wear.model.CardRarity
import com.chronospire.wear.model.CardTemplate
import com.chronospire.wear.model.CardType
import com.chronospire.wear.model.Element

/**
 * 69 Total Cards / Skills:
 * - 50 Hero-Exclusive Signature Skills (5 per Hero x 10 Heroes)
 * - 18 Neutral / Generic Shop & Reward Cards (12 Common/Uncommon + 6 Rare)
 * - 1 Stress Breakdown Trauma Card
 */
object CardDatabase {
    val ALL: List<CardTemplate> = listOf(
        // ==================== 1. IRONCLAD (5) ====================
        CardTemplate("ironStrike", "ironclad", false, Element.PHYS, CardRarity.COMMON, "ฟันเหล็ก", 1, CardType.ATTACK, 8, 1, CardEffectKind.STRIKE, "ตี + ทุบเบรก ◆"),
        CardTemplate("ironWall", "ironclad", false, Element.PHYS, CardRarity.COMMON, "โล่ปราการ", 1, CardType.SKILL, 11, 0, CardEffectKind.SHIELD, "กางโล่ทีมรอรับดาเมจมอน"),
        CardTemplate("shieldSlam", "ironclad", false, Element.PHYS, CardRarity.UNCOMMON, "กระแทกโล่หนัก", 2, CardType.ATTACK, 9, 2, CardEffectKind.SHIELD_SLAM, "ตีแรงบวกค่าเกราะทีม + ◆◆!"),
        CardTemplate("counterStance", "ironclad", false, Element.PHYS, CardRarity.UNCOMMON, "ตั้งรับสวนกลับ", 1, CardType.SKILL, 7, 0, CardEffectKind.COUNTER_STANCE, "🛡️+7 & หนามสะท้อน +5 ตลอดด่าน!"),
        CardTemplate("ironFortress", "ironclad", false, Element.PHYS, CardRarity.RARE, "ป้อมปราการเหล็ก", 2, CardType.POWER, 16, 0, CardEffectKind.IRON_FORTRESS, "🛡️+16, หนาม +6 & ลด Stress 18%!"),

        // ==================== 2. VENOM (5) ====================
        CardTemplate("venomKnife", "venom", false, Element.POISON, CardRarity.COMMON, "มีดอาบพิษ", 1, CardType.ATTACK, 6, 1, CardEffectKind.POISON_STRIKE, "ตีธาตุพิษ + แปะพิษ 4"),
        CardTemplate("toxicDagger", "venom", false, Element.POISON, CardRarity.COMMON, "แทงเร็ว", 1, CardType.ATTACK, 6, 1, CardEffectKind.HASTE_STRIKE, "ตี + เทิร์นหน้ามาไวขึ้น 22%!"),
        CardTemplate("catalyst", "venom", false, Element.POISON, CardRarity.UNCOMMON, "เร่งพิษ×2", 2, CardType.SKILL, 2, 0, CardEffectKind.CATALYST_POISON, "ใส่พิษ +3 แล้วคูณพิษ ×2!"),
        CardTemplate("venomMist", "venom", false, Element.POISON, CardRarity.UNCOMMON, "หมอกพิษหมู่", 1, CardType.ATTACK, 4, 1, CardEffectKind.VENOM_MIST_AOE, "ตีหมู่ + แปะพิษ 4 ทุกตัว!"),
        CardTemplate("detonatePoison", "venom", false, Element.POISON, CardRarity.RARE, "ระเบิดพิษปลิดชีพ", 2, CardType.ATTACK, 8, 2, CardEffectKind.DETONATE_POISON, "จุดระเบิดพิษบนเป้าหมาย ×2 ทันที!"),

        // ==================== 3. CHRONO (5) ====================
        CardTemplate("voltBolt", "chrono", false, Element.VOLT, CardRarity.COMMON, "สายฟ้าฟาด", 1, CardType.ATTACK, 9, 2, CardEffectKind.VOLT_BREAK, "ตีสายฟ้า + ทุบเบรก ◆◆"),
        CardTemplate("timeDelay", "chrono", false, Element.VOLT, CardRarity.COMMON, "หน่วงเวลา", 1, CardType.ATTACK, 6, 1, CardEffectKind.TIME_DELAY_STRIKE, "ตี + ผลักคิวเทิร์นมอนถอย 45%!"),
        CardTemplate("chronoSurge", "chrono", false, Element.VOLT, CardRarity.UNCOMMON, "เร่งมิติทีม", 1, CardType.SKILL, 40, 0, CardEffectKind.ALLY_ADVANCE_SHIELD, "ดึงเพื่อนขึ้นเทิร์น +40% & 🛡️+7"),
        CardTemplate("tempoOverdrive", "chrono", false, Element.VOLT, CardRarity.RARE, "เร่งเวลาสูงสุด", 1, CardType.SKILL, 1, 0, CardEffectKind.TEMPO_OVERDRIVE, "จั่ว +2 ใบ, เทิร์นหน้าไว 40% & 🌟+1EP!"),
        CardTemplate("chronoSnipe", "chrono", false, Element.VOLT, CardRarity.UNCOMMON, "ศรเวลาทะลุ", 2, CardType.ATTACK, 14, 2, CardEffectKind.CHRONO_SNIPE, "ตีแรงทะลุโล่ + ผลักคิวมอน 35%!"),

        // ==================== 4. CLERIC (5) ====================
        CardTemplate("lightHeal", "cleric", false, Element.LIGHT, CardRarity.COMMON, "แสงรักษา", 1, CardType.SKILL, 12, 0, CardEffectKind.LIGHT_HEAL, "ฮีลทีม ❤️+12 & 💜-22%"),
        CardTemplate("holyBarrier", "cleric", false, Element.LIGHT, CardRarity.COMMON, "เกราะแสง", 1, CardType.SKILL, 9, 0, CardEffectKind.HOLY_BARRIER_EP, "กางโล่ + ชาร์จ Ego +1 EP"),
        CardTemplate("divineBless", "cleric", false, Element.LIGHT, CardRarity.UNCOMMON, "พิพากษาแสง", 2, CardType.ATTACK, 14, 2, CardEffectKind.DIVINE_STRIKE_BUFF, "ตีแสงแรง + ทีม 💪+2 ถาวรด่านนี้!"),
        CardTemplate("purifyCleanse", "cleric", false, Element.LIGHT, CardRarity.UNCOMMON, "ชำระจิตใจ", 1, CardType.SKILL, 30, 0, CardEffectKind.PURIFY_CLEANSE, "💜-30%, ล้างใบจิตแตก & จั่ว +1 ใบ!"),
        CardTemplate("radiantNova", "cleric", false, Element.LIGHT, CardRarity.RARE, "ระเบิดแสงศักดิ์สิทธิ์", 2, CardType.ATTACK, 12, 2, CardEffectKind.RADIANT_NOVA, "ตีแสงหมู่ + ฮีลทีม ❤️+10!"),

        // ==================== 5. PYRO (5) ====================
        CardTemplate("fireSlash", "pyro", false, Element.FIRE, CardRarity.COMMON, "ดาบเพลิง", 1, CardType.ATTACK, 10, 1, CardEffectKind.FIRE_SLASH, "ตีธาตุไฟแรง + เผาไหม้ 🔥2"),
        CardTemplate("fireballAoE", "pyro", false, Element.FIRE, CardRarity.UNCOMMON, "บอลเพลิงหมู่", 2, CardType.ATTACK, 13, 2, CardEffectKind.FIREBALL_AOE, "เผาทุกตัว + 🔥3 + ทุบเบรกหมู่!"),
        CardTemplate("flameBurst", "pyro", false, Element.FIRE, CardRarity.COMMON, "ปะทุเพลิง", 1, CardType.POWER, 3, 0, CardEffectKind.FLAME_POWER, "ทีม 💪+3 ถาวรด่านนี้ + จั่ว 1 ใบ"),
        CardTemplate("burnIgnite", "pyro", false, Element.FIRE, CardRarity.COMMON, "จุดไฟเผาผลาญ", 1, CardType.ATTACK, 6, 1, CardEffectKind.BURN_IGNITE, "ตีไฟ + แปะเผาไหม้ 🔥5!"),
        CardTemplate("infernoDetonate", "pyro", false, Element.FIRE, CardRarity.RARE, "นรกเพลิงกัลป์", 2, CardType.ATTACK, 11, 2, CardEffectKind.INFERNO_DETONATE, "ตีหมู่ + ระเบิดเผาไหม้ 🔥 ทุกตัว ×2!"),

        // ==================== 6. RANGER (5) ====================
        CardTemplate("pierceShot", "ranger", false, Element.PHYS, CardRarity.COMMON, "ศรเจาะเกราะ", 1, CardType.ATTACK, 9, 2, CardEffectKind.PIERCE_SHOT, "ทำลายโล่มอน + ทุบเบรก ◆◆!"),
        CardTemplate("doubleShot", "ranger", false, Element.PHYS, CardRarity.UNCOMMON, "พายุศรคู่", 2, CardType.ATTACK, 9, 1, CardEffectKind.DOUBLE_SHOT, "ยิง 2 นัดรวด + ทุบเบรก 2 รอบ!"),
        CardTemplate("snareDelay", "ranger", false, Element.PHYS, CardRarity.COMMON, "กับดักหน่วง", 1, CardType.SKILL, 35, 0, CardEffectKind.SNARE_DELAY_AOE, "ผลักคิวมอนหมู่ 35% + 💥เปราะ!"),
        CardTemplate("markPrey", "ranger", false, Element.PHYS, CardRarity.COMMON, "ล็อกเป้าจุดตาย", 1, CardType.ATTACK, 6, 1, CardEffectKind.MARK_PREY, "ตี + เปราะ 2 เทิร์น + จั่ว +1 ใบ!"),
        CardTemplate("headshotExec", "ranger", false, Element.PHYS, CardRarity.RARE, "ศรปลิดชีพ", 2, CardType.ATTACK, 16, 2, CardEffectKind.HEADSHOT_EXECUTE, "ถ้ามอนเลือด <45% ตีแรง 2 เท่า!"),

        // ==================== 7. VAMPIRE (5) ====================
        CardTemplate("bloodDrain", "vampire", false, Element.POISON, CardRarity.COMMON, "คมเขี้ยวดูดเลือด", 1, CardType.ATTACK, 8, 1, CardEffectKind.BLOOD_DRAIN, "โจมตี + ดูดเลือดฟื้นทีม ❤️+7!"),
        CardTemplate("crimsonPact", "vampire", false, Element.POISON, CardRarity.COMMON, "พันธะโลหิต", 1, CardType.SKILL, 3, 0, CardEffectKind.CRIMSON_PACT, "เสีย 5 HP → คืน ⚡+1 AP, 💪+3 & จั่ว 1!"),
        CardTemplate("stressFeast", "vampire", false, Element.POISON, CardRarity.UNCOMMON, "กลืนกินความกลัว", 2, CardType.ATTACK, 12, 2, CardEffectKind.STRESS_FEAST, "กิน Stress เปลี่ยนเป็นดาเมจมหาศาล!"),
        CardTemplate("sanguineNova", "vampire", false, Element.POISON, CardRarity.RARE, "คลื่นโลหิตหมู่", 2, CardType.ATTACK, 11, 1, CardEffectKind.SANGUINE_NOVA, "ตีหมู่ + ดูดเลือด ❤️+5 ต่อมอนที่โดน!"),
        CardTemplate("bloodShield", "vampire", false, Element.POISON, CardRarity.COMMON, "ม่านโลหิต", 1, CardType.SKILL, 12, 0, CardEffectKind.BLOOD_SHIELD, "เสีย 3 HP → รับโล่หนา 🛡️+13!"),

        // ==================== 8. FROST QUEEN (5) ====================
        CardTemplate("iceLance", "frost", false, Element.VOLT, CardRarity.COMMON, "หอกน้ำแข็ง", 1, CardType.ATTACK, 9, 2, CardEffectKind.ICE_LANCE, "ตีธาตุสายฟ้า + ทุบเบรก ◆◆"),
        CardTemplate("frostNova", "frost", false, Element.VOLT, CardRarity.UNCOMMON, "พายุเหมันต์", 2, CardType.ATTACK, 10, 1, CardEffectKind.FROST_NOVA_DELAY, "ตีหมู่ + ผลักคิวมอนทุกตัวถอย 35%!"),
        CardTemplate("shatterStrike", "frost", false, Element.VOLT, CardRarity.COMMON, "ทุบผลึกแตก", 1, CardType.ATTACK, 9, 1, CardEffectKind.SHATTER_BREAK_X2, "ถ้ามอนติด BREAK ตีแรง 2 เท่า!"),
        CardTemplate("glacialWall", "frost", false, Element.VOLT, CardRarity.COMMON, "กำแพงน้ำแข็ง", 1, CardType.SKILL, 10, 0, CardEffectKind.GLACIAL_WALL, "🛡️+10 & ทำให้มอนเป้าหมายอ่อนแรง 📉!"),
        CardTemplate("absoluteZero", "frost", false, Element.VOLT, CardRarity.RARE, "ศูนย์องศาสัมบูรณ์", 2, CardType.ATTACK, 14, 3, CardEffectKind.ABSOLUTE_ZERO_BREAK, "ทุบเบรก ◆◆◆ ทะลุธาตุ + ผลักคิว 50%!"),

        // ==================== 9. MECHA ENGINEER (5) ====================
        CardTemplate("deployTurret", "mecha", false, Element.FIRE, CardRarity.UNCOMMON, "วางป้อมปืน", 2, CardType.POWER, 4, 0, CardEffectKind.DEPLOY_TURRET, "ป้อมยิงออโต้ทุกการ์ดที่ทีมร่าย!"),
        CardTemplate("plasmaShot", "mecha", false, Element.FIRE, CardRarity.COMMON, "ปืนพลาสม่า", 1, CardType.ATTACK, 9, 2, CardEffectKind.PLASMA_SHOT_SHIELD, "ยิงไฟแรง + รับเกราะ 🛡️+5"),
        CardTemplate("overclockShield", "mecha", false, Element.FIRE, CardRarity.COMMON, "เกราะโอเวอร์คล็อก", 1, CardType.SKILL, 10, 0, CardEffectKind.OVERCLOCK_DRAW, "🛡️+10 + จั่วการ์ด 1 ใบ"),
        CardTemplate("droneBarrage", "mecha", false, Element.FIRE, CardRarity.RARE, "ฝูงโดรนถล่ม", 2, CardType.ATTACK, 7, 1, CardEffectKind.DRONE_BARRAGE, "ยิงหมู่ 2 รอบ (+ดาเมจป้อมทั้งหมด)!"),
        CardTemplate("empShock", "mecha", false, Element.FIRE, CardRarity.COMMON, "คลื่น EMP", 1, CardType.ATTACK, 6, 2, CardEffectKind.EMP_SHOCK, "ตีหมู่ + ทุบเบรก ◆◆ + มอนอ่อนแรง 📉!"),

        // ==================== 10. VOID REAPER (5) ====================
        CardTemplate("soulReap", "reaper", false, Element.LIGHT, CardRarity.COMMON, "เคียวเกี่ยววิญญาณ", 1, CardType.ATTACK, 11, 2, CardEffectKind.SOUL_REAP_KILL_BUFF, "ฆ่าได้: ทีม 💪+3 ถาวรด่านนี้!"),
        CardTemplate("voidSlash", "reaper", false, Element.LIGHT, CardRarity.UNCOMMON, "ผ่าสุญญากาศ", 2, CardType.ATTACK, 16, 2, CardEffectKind.VOID_SLASH_AOE, "ทำลายโล่มอนทั้งหมด + ฟันหมู่!"),
        CardTemplate("darkHarvest", "reaper", false, Element.LIGHT, CardRarity.COMMON, "เก็บเกี่ยวเงา", 1, CardType.SKILL, 2, 0, CardEffectKind.DARK_HARVEST_EP, "ชาร์จ Ego +2 & จั่วการ์ด 2 ใบ"),
        CardTemplate("shadowStep", "reaper", false, Element.LIGHT, CardRarity.COMMON, "ก้าวข้ามมิติ", 1, CardType.ATTACK, 8, 1, CardEffectKind.SHADOW_STEP, "ตี + เทิร์นหน้าไว 35% & 🛡️+5!"),
        CardTemplate("deathSentence", "reaper", false, Element.LIGHT, CardRarity.RARE, "คำพิพากษาตาย", 2, CardType.ATTACK, 20, 2, CardEffectKind.DEATH_SENTENCE, "ตีสุดแรง! มอน <25% HP ตายทันที!"),

        // ==================== 18 NEUTRAL / GENERIC SHOP CARDS (🌐 การ์ดทั่วไป) ====================
        // 12 Common / Uncommon Neutral Cards
        CardTemplate("quickStep", null, true, Element.NEUTRAL, CardRarity.COMMON, "ก้าวพริบตา", 1, CardType.ATTACK, 7, 1, CardEffectKind.NEUTRAL_QUICK_STEP, "ทั่วไป • ตี + เทิร์นหน้าไวขึ้น 35%!", 22),
        CardTemplate("guardWall", null, true, Element.NEUTRAL, CardRarity.COMMON, "โล่ฉุกเฉิน", 1, CardType.SKILL, 10, 0, CardEffectKind.NEUTRAL_GUARD_WALL, "ทั่วไป • โล่ทีม +10 & คลายเครียด 10%", 20),
        CardTemplate("firstAid", null, true, Element.NEUTRAL, CardRarity.COMMON, "ปฐมพยาบาล", 1, CardType.SKILL, 12, 0, CardEffectKind.NEUTRAL_FIRST_AID, "ทั่วไป • ฮีลทีม ❤️+12 & 💜-15%", 22),
        CardTemplate("tacticalDraw", null, true, Element.NEUTRAL, CardRarity.COMMON, "แผนสำรอง", 0, CardType.SKILL, 2, 0, CardEffectKind.NEUTRAL_TACTICAL_DRAW, "ทั่วไป 0 AP • จั่ว +2 ใบ & 🛡️+5", 24),
        CardTemplate("timeChain", null, true, Element.NEUTRAL, CardRarity.COMMON, "โซ่หน่วงเวลา", 1, CardType.ATTACK, 6, 1, CardEffectKind.NEUTRAL_TIME_CHAIN, "ทั่วไป • ตี + ผลักคิวมอนถอย 40%!", 24),
        CardTemplate("batonPass", null, true, Element.NEUTRAL, CardRarity.COMMON, "ส่งไม้ต่อ", 1, CardType.SKILL, 8, 0, CardEffectKind.NEUTRAL_BATON_PASS, "ทั่วไป • ดึงเพื่อนขึ้นเทิร์น 45% + 🛡️8", 24),
        CardTemplate("armorBreakBomb", null, true, Element.NEUTRAL, CardRarity.UNCOMMON, "ระเบิดเจาะเกราะ", 2, CardType.ATTACK, 12, 2, CardEffectKind.NEUTRAL_ARMOR_BOMB, "ทั่วไป • ทุบเกราะ ◆◆ ทะลุทุกธาตุ!", 26),
        CardTemplate("battleCry", null, true, Element.NEUTRAL, CardRarity.UNCOMMON, "เสียงคำรามศึก", 1, CardType.POWER, 3, 0, CardEffectKind.NEUTRAL_BATTLE_CRY, "ทั่วไป • ทีม 💪+3 ถาวร & 🌟+1 EP", 26),
        CardTemplate("weakenDart", null, true, Element.NEUTRAL, CardRarity.COMMON, "ลูกดอกลดพลัง", 1, CardType.ATTACK, 5, 1, CardEffectKind.NEUTRAL_WEAKEN_DART, "ทั่วไป • มอนตีเบา -25% & เปราะ 2 เทิร์น!", 22),
        CardTemplate("ironSkin", null, true, Element.NEUTRAL, CardRarity.UNCOMMON, "ผิวเหล็กหนาม", 1, CardType.SKILL, 8, 0, CardEffectKind.NEUTRAL_IRON_SKIN, "ทั่วไป • 🛡️+8 & หนามสะท้อน +4!", 24),
        CardTemplate("venomFlask", null, true, Element.NEUTRAL, CardRarity.COMMON, "ขวดพิษพกพา", 1, CardType.SKILL, 4, 0, CardEffectKind.NEUTRAL_VENOM_FLASK, "ทั่วไป • ปาพิษ ☠️4 + เผา 🔥3 ทุกตัว!", 24),
        CardTemplate("soulSpark", null, true, Element.NEUTRAL, CardRarity.COMMON, "ประกายวิญญาณ", 1, CardType.SKILL, 2, 0, CardEffectKind.NEUTRAL_SOUL_SPARK, "ทั่วไป • 🌟+2 EP & จั่ว +1 ใบ", 24),

        // 6 Rare Neutral Cards
        CardTemplate("adrenaline", null, true, Element.NEUTRAL, CardRarity.RARE, "เร่งชีพจร", 0, CardType.SKILL, 1, 0, CardEffectKind.NEUTRAL_ADRENALINE, "Rare • 0 AP! คืน ⚡+1 AP & จั่ว +1!", 34),
        CardTemplate("echoMirror", null, true, Element.NEUTRAL, CardRarity.RARE, "สะท้อนเวลา", 1, CardType.SKILL, 1, 0, CardEffectKind.NEUTRAL_ECHO_MIRROR, "Rare • การ์ดใบถัดไปร่ายซ้ำ ×2 รอบ!", 36),
        CardTemplate("riftBlade", null, true, Element.NEUTRAL, CardRarity.RARE, "ดาบผ่ามิติ", 2, CardType.ATTACK, 18, 3, CardEffectKind.NEUTRAL_RIFT_BLADE, "Rare • ตีหนัก + ทุบเบรก ◆◆◆ ทะลุธาตุ!", 38),
        CardTemplate("timeRewind", null, true, Element.NEUTRAL, CardRarity.RARE, "ย้อนกาลเวลา", 1, CardType.SKILL, 35, 0, CardEffectKind.NEUTRAL_TIME_REWIND, "Rare • ผลักมอนทุกตัว 45% & 💜-35%!", 34),
        CardTemplate("aegisDome", null, true, Element.NEUTRAL, CardRarity.RARE, "โดมเอจิส", 2, CardType.SKILL, 22, 0, CardEffectKind.NEUTRAL_AEGIS_DOME, "Rare • โล่ทีมมหาศาล 🛡️+22 & จั่ว +1!", 34),
        CardTemplate("overloadBurst", null, true, Element.NEUTRAL, CardRarity.RARE, "ปลดปล่อยโอเวอร์โหลด", 2, CardType.ATTACK, 16, 2, CardEffectKind.NEUTRAL_OVERLOAD_BURST, "Rare • ตีหมู่แรงทะลุโล่ + เทิร์นหน้าไว 30%!", 38),

        // ==================== STRESS BREAKDOWN TRAUMA (1) ====================
        CardTemplate("trauma", null, false, Element.NEUTRAL, CardRarity.COMMON, "จิตแตกสลาย", 1, CardType.TRAUMA, 0, 0, CardEffectKind.TRAUMA_CLEAR, "จ่าย 1 AP ล้างใบนี้ → คืน 🌟+2 EP!", 0)
    )

    val BY_ID: Map<String, CardTemplate> = ALL.associateBy { it.id }
    val NEUTRAL_COMMON_IDS: List<String> = ALL.filter { it.neutral && it.rarity != CardRarity.RARE }.map { it.id }
    val NEUTRAL_RARE_IDS: List<String> = ALL.filter { it.neutral && it.rarity == CardRarity.RARE }.map { it.id }
    val ALL_NEUTRAL_IDS: List<String> = ALL.filter { it.neutral }.map { it.id }
}
