package com.chronospire.wear.data

import com.chronospire.wear.model.BossRelic
import com.chronospire.wear.model.Element
import com.chronospire.wear.model.EnemyIntent
import com.chronospire.wear.model.EnemyIntentType
import com.chronospire.wear.model.EnemyTemplate
import com.chronospire.wear.model.PotionItem

object EnemyDatabase {
    val ALL: List<EnemyTemplate> = listOf(
        // Act 1
        EnemyTemplate(
            "goblin", "กอบลิน", 56, 104, 3, listOf(Element.FIRE, Element.PHYS), 16,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.ATTACK, 11, stress = 15, label = "⚔️11"),
                EnemyIntent(EnemyIntentType.ATTACK_BLOCK, 9, block = 10, stress = 12, label = "⚔️9🛡️10")
            )
        ),
        EnemyTemplate(
            "slime", "สไลม์พิษ", 62, 96, 3, listOf(Element.VOLT, Element.LIGHT), 17,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.STRESS_ATTACK, 10, stress = 20, label = "⚔️10💜"),
                EnemyIntent(EnemyIntentType.ATTACK, 13, stress = 16, label = "⚔️13")
            )
        ),
        EnemyTemplate(
            "spider", "แมงมุมเงา", 52, 114, 3, listOf(Element.FIRE, Element.LIGHT), 18,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.STRESS_ATTACK, 10, stress = 22, label = "🕸️10💜"),
                EnemyIntent(EnemyIntentType.ATTACK, 12, stress = 16, label = "⚔️12")
            )
        ),
        EnemyTemplate(
            "wolf", "หมาป่าทมิฬ", 48, 118, 2, listOf(Element.FIRE, Element.POISON), 18,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.ATTACK, 11, stress = 16, label = "⚡⚔️11"),
                EnemyIntent(EnemyIntentType.ATTACK, 14, stress = 18, label = "⚡⚔️14")
            )
        ),
        EnemyTemplate(
            "bramble", "อัศวินหนาม (Elite)", 115, 108, 4, listOf(Element.FIRE, Element.VOLT), 38, elite = true,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.ATTACK_BLOCK, 13, block = 14, stress = 20, label = "🌵13🛡️14"),
                EnemyIntent(EnemyIntentType.ATTACK, 19, stress = 24, label = "💥19!")
            )
        ),
        EnemyTemplate(
            "boss1", "ราชาสไลม์ (BOSS)", 175, 110, 4, listOf(Element.FIRE, Element.VOLT), 65, boss = true,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.STRESS_ATTACK, 14, stress = 24, label = "☠️14💜"),
                EnemyIntent(EnemyIntentType.ATTACK_BLOCK, 15, block = 15, stress = 20, label = "⚔️15🛡️15"),
                EnemyIntent(EnemyIntentType.ATTACK, 21, stress = 26, label = "💥21!")
            )
        ),
        // Act 2
        EnemyTemplate(
            "flame", "ภูตเพลิง", 76, 112, 4, listOf(Element.POISON, Element.VOLT), 22,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.ATTACK, 15, stress = 18, label = "🔥15"),
                EnemyIntent(EnemyIntentType.STRESS_ATTACK, 13, stress = 24, label = "🔥13💜")
            )
        ),
        EnemyTemplate(
            "gargoyle", "กากอยล์ศิลา", 84, 94, 4, listOf(Element.PHYS, Element.VOLT), 24,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.ATTACK_BLOCK, 13, block = 16, stress = 16, label = "🪨13🛡️16"),
                EnemyIntent(EnemyIntentType.ATTACK, 18, stress = 20, label = "⚔️18")
            )
        ),
        EnemyTemplate(
            "assassin", "นักฆ่าเงา", 68, 124, 3, listOf(Element.LIGHT, Element.FIRE), 25,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.STRESS_ATTACK, 13, stress = 24, label = "⚡13💜"),
                EnemyIntent(EnemyIntentType.ATTACK, 17, stress = 20, label = "⚡⚔️17")
            )
        ),
        EnemyTemplate(
            "golem", "โกเลมเหล็ก (Elite)", 132, 90, 4, listOf(Element.VOLT, Element.PHYS), 44, elite = true,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.ATTACK_BLOCK, 15, block = 16, stress = 20, label = "⚔️15🛡️16"),
                EnemyIntent(EnemyIntentType.ATTACK, 23, stress = 24, label = "💥23!")
            )
        ),
        EnemyTemplate(
            "boss2", "จักรพรรดิจักรกล (BOSS)", 225, 114, 5, listOf(Element.VOLT, Element.PHYS, Element.POISON), 80, boss = true,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.ATTACK_BLOCK, 18, block = 18, stress = 22, label = "⚡18🛡️18"),
                EnemyIntent(EnemyIntentType.ATTACK, 25, stress = 28, label = "💥25!")
            )
        ),
        // Act 3
        EnemyTemplate(
            "keeper", "ผู้พิทักษ์เวลา", 96, 116, 4, listOf(Element.PHYS, Element.FIRE), 30,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.STRESS_ATTACK, 17, stress = 26, label = "⏳17💜"),
                EnemyIntent(EnemyIntentType.ATTACK, 21, stress = 22, label = "⚔️21")
            )
        ),
        EnemyTemplate(
            "darkPriest", "นักบวชมืด", 88, 108, 4, listOf(Element.LIGHT, Element.POISON), 32,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.HEAL_ALLIES, 13, heal = 22, stress = 24, label = "💜13+ฮีล"),
                EnemyIntent(EnemyIntentType.STRESS_ATTACK, 16, stress = 28, label = "🔮16💜")
            )
        ),
        EnemyTemplate(
            "drake", "มังกรเพลิงน้อย", 104, 112, 4, listOf(Element.VOLT, Element.POISON), 34,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.ATTACK, 20, stress = 22, label = "🔥20"),
                EnemyIntent(EnemyIntentType.ATTACK_BLOCK, 17, block = 16, stress = 22, label = "🔥17🛡️16")
            )
        ),
        EnemyTemplate(
            "wraith", "จอมมารเวลา (Elite)", 148, 122, 5, listOf(Element.LIGHT, Element.FIRE), 52, elite = true,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.STRESS_ATTACK, 17, stress = 30, label = "💜17!!"),
                EnemyIntent(EnemyIntentType.ATTACK, 24, stress = 24, label = "⚔️24")
            )
        ),
        EnemyTemplate(
            "boss3", "มังกรโครโน่ (FINAL)", 295, 118, 5, listOf(Element.FIRE, Element.VOLT, Element.LIGHT, Element.POISON, Element.PHYS), 120, boss = true,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.STRESS_ATTACK, 19, stress = 28, label = "🔥19💜"),
                EnemyIntent(EnemyIntentType.ATTACK_BLOCK, 21, block = 20, stress = 24, label = "⚔️21🛡️20"),
                EnemyIntent(EnemyIntentType.ATTACK, 30, stress = 30, label = "☄️30!!")
            )
        )
    )

    val BY_ID: Map<String, EnemyTemplate> = ALL.associateBy { it.id }

    val POTIONS: List<PotionItem> = listOf(
        PotionItem("healPot", "❤️", "ยาฟื้นเลือด", 22, "❤️+24 & 💜-15%"),
        PotionItem("calmPot", "💜", "ยาคลายเครียด", 20, "💜-50% & ล้างใบจิตแตก"),
        PotionItem("hastePot", "⚡", "ยาเร่งความเร็ว", 22, "⚡+1 AP & จั่ว +2 ใบ!"),
        PotionItem("breakPot", "💣", "ระเบิดทุบเกราะ", 25, "⚔️15 หมู่ & ◆-2 ทุกตัว"),
        PotionItem("shieldPot", "🛡️", "ยาเกราะเหล็ก", 20, "รับโล่ทีม 🛡️+18 ทันที"),
        PotionItem("egoPot", "🌟", "น้ำอมฤต Ego", 24, "ชาร์จ 🌟+3 EP ทันที!")
    )

    val BOSS_RELICS: List<BossRelic> = listOf(
        BossRelic("bossDraw", "🃏", "ดวงตาโครโน่", "แต่ละตัวจั่วเพิ่มเป็น 5 ใบทุกเทิร์น!"),
        BossRelic("bossAp", "⚡", "แกนพลังงานนิรันดร์", "Max AP +1 ถาวร (3/3 ทุกเทิร์นฮีโร่!)"),
        BossRelic("bossCalm", "💎", "ผลึกใจนิ่ง", "ลด Stress 40% & +24 Max HP!"),
        BossRelic("bossWind", "🪽", "ปีกแห่งกาลเวลา", "ทั้งทีม 💨 SPD +24 (ออกเทิร์นแซงมอน!)"),
        BossRelic("bossMight", "🔥", "หัวใจมังกรเพลิง", "ทั้งทีม ATK +4 ถาวร!"),
        BossRelic("bossShield", "🛡️", "ตราอัศวินโบราณ", "เริ่มทุกไฟต์รับโล่ทีม +14 & หนาม +3!")
    )

    val BOSS_RELIC_BY_ID: Map<String, BossRelic> = BOSS_RELICS.associateBy { it.id }

    data class TalentDef(
        val id: String,
        val icon: String,
        val name: String,
        val maxLevel: Int,
        val baseCost: Int,
        val stepCost: Int,
        val desc: (Int) -> String
    )

    val TALENTS: List<TalentDef> = listOf(
        TalentDef("vitality", "❤️", "เลือดทีมถาวร", 5, 20, 15) { lv -> "Team Max HP +${lv * 10}" },
        TalentDef("might", "💪", "พลังทีมถาวร", 4, 30, 25) { lv -> "ทั้งทีม ATK +$lv" },
        TalentDef("speed", "💨", "ความเร็วทีมถาวร", 4, 30, 25) { lv -> "ทั้งทีม SPD +${lv * 6} (ออกเทิร์นไวขึ้น!)" },
        TalentDef("resolve", "💜", "จิตใจแข็งแกร่ง", 4, 25, 20) { lv -> "ลด Stress -${lv * 12}%" },
        TalentDef("greed", "🪙", "ทุนเริ่มต้น", 4, 20, 15) { lv -> "เริ่มรันทอง +${lv * 20} 🪙" }
    )
}
