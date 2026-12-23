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
                EnemyIntent(EnemyIntentType.ATTACK, 10, label = "⚔️10"),
                EnemyIntent(EnemyIntentType.ATTACK_BLOCK, 8, block = 10, label = "⚔️8🛡️10")
            )
        ),
        EnemyTemplate(
            "slime", "สไลม์พิษ", 62, 96, 3, listOf(Element.VOLT, Element.LIGHT), 17,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.AOE_ATTACK, 6, label = "☠️6หมู่"),
                EnemyIntent(EnemyIntentType.ATTACK, 12, label = "⚔️12")
            )
        ),
        EnemyTemplate(
            "spider", "แมงมุมเงา", 52, 114, 3, listOf(Element.FIRE, Element.LIGHT), 18,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.ATTACK, 9, label = "🕸️9"),
                EnemyIntent(EnemyIntentType.ATTACK, 12, label = "⚔️12")
            )
        ),
        EnemyTemplate(
            "wolf", "หมาป่าทมิฬ", 48, 118, 2, listOf(Element.FIRE, Element.POISON), 18,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.ATTACK, 10, label = "⚡⚔️10"),
                EnemyIntent(EnemyIntentType.ATTACK, 13, label = "⚡⚔️13")
            )
        ),
        EnemyTemplate(
            "bramble", "อัศวินหนาม", 112, 108, 4, listOf(Element.FIRE, Element.VOLT), 38, elite = true,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.ATTACK_BLOCK, 12, block = 14, label = "🌵12🛡️14"),
                EnemyIntent(EnemyIntentType.AOE_ATTACK, 9, label = "💥9หมู่")
            )
        ),
        EnemyTemplate(
            "boss1", "ราชาสไลม์", 172, 110, 4, listOf(Element.FIRE, Element.VOLT), 65, boss = true,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.AOE_ATTACK, 8, label = "☠️8หมู่"),
                EnemyIntent(EnemyIntentType.ATTACK_BLOCK, 14, block = 15, label = "⚔️14🛡️15"),
                EnemyIntent(EnemyIntentType.ATTACK, 20, label = "💥20!")
            )
        ),
        // Act 2
        EnemyTemplate(
            "flame", "ภูตเพลิง", 76, 112, 4, listOf(Element.POISON, Element.VOLT), 22,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.ATTACK, 14, label = "🔥14"),
                EnemyIntent(EnemyIntentType.AOE_ATTACK, 8, label = "🔥8หมู่")
            )
        ),
        EnemyTemplate(
            "gargoyle", "กากอยล์ศิลา", 84, 94, 4, listOf(Element.PHYS, Element.VOLT), 24,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.ATTACK_BLOCK, 12, block = 16, label = "🪨12🛡️16"),
                EnemyIntent(EnemyIntentType.ATTACK, 17, label = "⚔️17")
            )
        ),
        EnemyTemplate(
            "assassin", "นักฆ่าเงา", 68, 124, 3, listOf(Element.LIGHT, Element.FIRE), 25,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.ATTACK, 13, label = "⚡13"),
                EnemyIntent(EnemyIntentType.ATTACK, 16, label = "⚡⚔️16")
            )
        ),
        EnemyTemplate(
            "golem", "โกเลมเหล็ก", 132, 90, 4, listOf(Element.VOLT, Element.PHYS), 44, elite = true,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.ATTACK_BLOCK, 14, block = 16, label = "⚔️14🛡️16"),
                EnemyIntent(EnemyIntentType.AOE_ATTACK, 11, label = "💥11หมู่")
            )
        ),
        EnemyTemplate(
            "boss2", "จักรพรรดิจักรกล", 220, 114, 5, listOf(Element.VOLT, Element.PHYS, Element.POISON), 80, boss = true,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.ATTACK_BLOCK, 17, block = 18, label = "⚡17🛡️18"),
                EnemyIntent(EnemyIntentType.AOE_ATTACK, 12, label = "💥12หมู่")
            )
        ),
        // Act 3
        EnemyTemplate(
            "keeper", "ผู้พิทักษ์เวลา", 96, 116, 4, listOf(Element.PHYS, Element.FIRE), 30,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.AOE_ATTACK, 10, label = "⏳10หมู่"),
                EnemyIntent(EnemyIntentType.ATTACK, 19, label = "⚔️19")
            )
        ),
        EnemyTemplate(
            "darkPriest", "นักบวชมืด", 88, 108, 4, listOf(Element.LIGHT, Element.POISON), 32,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.HEAL_ALLIES, 12, heal = 22, label = "🔮12+ฮีล"),
                EnemyIntent(EnemyIntentType.AOE_ATTACK, 9, label = "🔮9หมู่")
            )
        ),
        EnemyTemplate(
            "drake", "มังกรเพลิงน้อย", 104, 112, 4, listOf(Element.VOLT, Element.POISON), 34,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.ATTACK, 18, label = "🔥18"),
                EnemyIntent(EnemyIntentType.ATTACK_BLOCK, 15, block = 16, label = "🔥15🛡️16")
            )
        ),
        EnemyTemplate(
            "wraith", "จอมมารเวลา", 148, 122, 5, listOf(Element.LIGHT, Element.FIRE), 52, elite = true,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.AOE_ATTACK, 12, label = "💀12หมู่"),
                EnemyIntent(EnemyIntentType.ATTACK, 22, label = "⚔️22")
            )
        ),
        EnemyTemplate(
            "boss3", "มังกรโครโน่", 290, 118, 5, listOf(Element.FIRE, Element.VOLT, Element.LIGHT, Element.POISON, Element.PHYS), 120, boss = true,
            pattern = listOf(
                EnemyIntent(EnemyIntentType.AOE_ATTACK, 13, label = "🔥13หมู่"),
                EnemyIntent(EnemyIntentType.ATTACK_BLOCK, 20, block = 20, label = "⚔️20🛡️20"),
                EnemyIntent(EnemyIntentType.ATTACK, 28, label = "☄️28!!")
            )
        )
    )

    val BY_ID: Map<String, EnemyTemplate> = ALL.associateBy { it.id }

    val POTIONS: List<PotionItem> = listOf(
        PotionItem("healPot", "❤️", "ยาฟื้นเลือดทีม", 22, "ฮีลทุกคน +18 (ชุบเพื่อน!)"),
        PotionItem("atkPot", "🔥", "ยาคลั่งพลัง", 20, "ทั้งทีม 💪+3 ตลอดด่านนี้!"),
        PotionItem("hastePot", "⚡", "ยาเร่งความเร็ว", 22, "⚡+1 AP & จั่ว +2 ใบ!"),
        PotionItem("breakPot", "💣", "ระเบิดทุบเกราะ", 25, "⚔️15 หมู่ & ◆-2 ทุกตัว"),
        PotionItem("shieldPot", "🛡️", "ยาเกราะเหล็ก", 20, "รับโล่ทีม 🛡️+18 ทันที"),
        PotionItem("egoPot", "🌟", "น้ำอมฤต Ego", 24, "ชาร์จ 🌟+3 EP ทันที!")
    )

    val BOSS_RELICS: List<BossRelic> = listOf(
        BossRelic("bossDraw", "🃏", "ดวงตาโครโน่", "แต่ละตัวจั่วเพิ่มเป็น 5 ใบทุกเทิร์น!"),
        BossRelic("bossAp", "⚡", "แกนพลังงานนิรันดร์", "Max AP +1 ถาวร (3/3 ทุกเทิร์นฮีโร่!)"),
        BossRelic("bossVital", "❤️", "ผลึกชีวิตนิรันดร์", "ทุกคน Max HP +12 & ชนะด่านฮีล +8!"),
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
        TalentDef("vitality", "❤️", "เลือดฮีโร่ถาวร", 5, 20, 15) { lv -> "ฮีโร่ทุกตัว Max HP +${lv * 5}" },
        TalentDef("might", "💪", "พลังโจมตีถาวร", 4, 30, 25) { lv -> "ทั้งทีม ATK +$lv" },
        TalentDef("speed", "💨", "ความเร็วถาวร", 4, 30, 25) { lv -> "ทั้งทีม SPD +${lv * 6} (ออกเทิร์นไวขึ้น!)" },
        TalentDef("fortress", "🛡️", "โล่เปิดไฟต์", 4, 25, 20) { lv -> "เริ่มสู้รับโล่ทีม +${lv * 4}" },
        TalentDef("greed", "🪙", "ทุนเริ่มต้น", 4, 20, 15) { lv -> "เริ่มรันทอง +${lv * 20} 🪙" }
    )
}
