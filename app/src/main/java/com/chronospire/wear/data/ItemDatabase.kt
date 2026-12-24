package com.chronospire.wear.data

import com.chronospire.wear.model.AlchemyRecipe
import com.chronospire.wear.model.PotionItem
import com.chronospire.wear.model.RecipeKind

/**
 * v26 Item & Alchemy Crafting Database:
 * - 10 Tier-1 Base Consumables across 5 categories
 * - 24 Tier-2 Crafted Items (10 Same+Same ★+ Super + 14 Cross-Type ★ Hybrids)
 * - 24 Ordered Alchemy Recipes with permanent Discovery Book tracking
 */
object ItemDatabase {

    val BASE_ITEMS: List<PotionItem> = listOf(
        // HEAL / SUPPORT
        PotionItem("healPot", "heal", 1, "❤️", "ยาเลือดทีม", "Team Heal", 20, "ฮีลทุกคน +20 (ชุบเพื่อน!)", "❤️+20 ALL • REVIVE"),
        PotionItem("cleansePot", "heal", 1, "💧", "น้ำค้างชุบชีวิต", "Revive Dew", 24, "ชุบ KO 55% HP + ฮีล +12 & 🌟+2", "✨REVIVE 55% • ❤️+12 • 🌟+2"),
        // DEFENSE / COUNTER
        PotionItem("shieldPot", "def", 1, "🛡️", "ยาเกราะเหล็ก", "Team Shield", 18, "รับโล่ทั้งทีม 🛡️+16 ทันที", "🛡️+16 ALL"),
        PotionItem("parryPot", "def", 1, "🔰", "ยันต์ปัดสวน", "Parry Charm", 24, "ทั้งทีม Parry×1 (สวน 14+ATK) & ✴️+2", "PARRY ×1 ALL • ✴️+2"),
        // OFFENSE / DEBUFF
        PotionItem("breakPot", "atk", 1, "💣", "ระเบิดทุบเกราะ", "Break Bomb", 22, "⚔️16 หมู่ & ทุบเบรก ◆-2 ทุกตัว", "⚔️16 ALL • ◆◆"),
        PotionItem("venomPot", "debuff", 1, "☠️", "ขวดพิษกรด", "Venom Flask", 20, "ติดพิษ ☠️+6 & เปราะ 💢2T ทุกตัว", "☠️+6 ALL • 💢2T ALL"),
        PotionItem("infernoPot", "debuff", 1, "🔥", "ระเบิดเพลิง", "Fire Grenade", 22, "🔥12 หมู่ + เผา 🔥+6 & อ่อน 📉2T", "🔥12 ALL • 🔥+6 • 📉2T"),
        // TEMPO / UTILITY
        PotionItem("hastePot", "tempo", 1, "⚡", "ยาเร่ง AP", "AP Surge", 22, "⚡+2 AP & จั่วการ์ด +2 ใบ!", "⚡+2 AP • 🃏+2"),
        PotionItem("atkPot", "tempo", 1, "💪", "ยาคลั่งพลัง", "Fury Elixir", 20, "ทั้งทีม 💪+3 & Echo ×2!", "💪+3 ALL • ECHO ×2"),
        PotionItem("egoPot", "tempo", 1, "🌟", "ผลึก Ego", "Ego Crystal", 22, "ชาร์จ 🌟+5 EP ทันที!", "🌟+5 EP")
    )

    val BASE_BY_ID: Map<String, PotionItem> = BASE_ITEMS.associateBy { it.id }

    val CRAFTED_ITEMS: Map<String, PotionItem> = listOf(
        // 10 Same + Same ★+ Super Upgrades
        PotionItem("superHeal", "heal", 2, "💖", "ยาฟื้นฟูขั้นสุด ★+", "Grand Elixir ★+", 45, "ฮีลทุกคน +42 (ชุบ!) & โล่ทีม 🛡️+10", "❤️+42 ALL • REVIVE • 🛡️+10 ALL"),
        PotionItem("superCleanse", "heal", 2, "🪽", "น้ำค้างฟีนิกซ์ ★+", "Phoenix Dew ★+", 48, "ชุบทุกคน 100% HP + ฮีล +25 & 🌟+4", "✨REVIVE 100% • ❤️+25 • 🌟+4"),
        PotionItem("superShield", "def", 2, "🏰", "ยาปราการเหล็ก ★+", "Fortress Tonic ★+", 44, "ทั้งทีม 🛡️+36 & หนาม ✴️+4", "🛡️+36 ALL • ✴️+4 ALL"),
        PotionItem("superParry", "def", 2, "⚔️", "ตราสวนสมบูรณ์ ★+", "Counter Sigil ★+", 48, "ทั้งทีม Parry×2 (20+ATK) & ✴️+5", "PARRY ×2 ALL (20+ATK) • ✴️+5"),
        PotionItem("superBreak", "atk", 2, "💥", "ระเบิดโนวา ★+", "Nova Bomb ★+", 46, "⚔️36 หมู่ & ทุบเบรก ◆-4 ทุกตัว!", "⚔️36 ALL • ◆◆◆◆"),
        PotionItem("superVenom", "debuff", 2, "🧪", "ขวดพิษมรณะ ★+", "Blight Flask ★+", 44, "⚔️10 หมู่ + พิษ ☠️+14 & เปราะ 💢3T", "⚔️10 ALL • ☠️+14 • 💢3T"),
        PotionItem("superInferno", "debuff", 2, "☄️", "ระเบิดเพลิงนรก ★+", "Hellfire Bomb ★+", 46, "🔥26 หมู่ + เผา 🔥+14 & อ่อน 📉3T", "🔥26 ALL • 🔥+14 • 📉3T"),
        PotionItem("superHaste", "tempo", 2, "⚡", "แกนโอเวอร์ไดรฟ์ ★+", "Overdrive Core ★+", 46, "⚡+3 AP + จั่ว +3 ใบ & 🌟+2 EP!", "⚡+3 AP • 🃏+3 • 🌟+2"),
        PotionItem("superAtk", "tempo", 2, "👑", "เซรั่มไททัน ★+", "Titan Serum ★+", 46, "ทั้งทีม 💪+7 & Echo ×2!", "💪+7 ALL • ECHO ×2"),
        PotionItem("superEgo", "tempo", 2, "✨", "ผลึกดารา Ego ★+", "Astral Core ★+", 46, "ชาร์จ 🌟+10 EP & ⚡+1 AP!", "🌟+10 EP • ⚡+1 AP"),
        // 14 Cross-Type ★ Hybrids
        PotionItem("paladinBrew", "heal", 2, "⚜️", "น้ำยาพาลาดิน ★", "Paladin Brew ★", 48, "ฮีล +28 + โล่ +24 + Parry×1 ทั้งทีม!", "❤️+28 • 🛡️+24 • PARRY ×1 ALL"),
        PotionItem("phoenixTears", "heal", 2, "🔥", "น้ำตาฟีนิกซ์ ★", "Phoenix Tears ★", 50, "ชุบเพื่อน 80% + ฮีล +30 & โล่ทีม 🛡️+14!", "✨REVIVE 80% • ❤️+30 • 🛡️+14 ALL"),
        PotionItem("soulNectar", "heal", 2, "💠", "น้ำทิพย์วิญญาณ ★", "Soul Nectar ★", 48, "ฮีลทั้งทีม +26 + 🌟+6 EP & ⚡+1 AP!", "❤️+26 ALL • 🌟+6 EP • ⚡+1 AP"),
        PotionItem("mirrorAegis", "def", 2, "🪞", "เกราะสะท้อน ★", "Mirror Aegis ★", 48, "ทั้งทีม Parry×2 + 🛡️+24 & หนาม ✴️+5!", "PARRY ×2 ALL • 🛡️+24 • ✴️+5"),
        PotionItem("bastionBlast", "def", 2, "🛡️", "ปราการระเบิด ★", "Bastion Blast ★", 48, "โล่ทีม 🛡️+22 + ⚔️22 หมู่ & ทุบเบรก ◆-2!", "🛡️+22 ALL • ⚔️22 ALL • ◆◆"),
        PotionItem("duelistDraught", "def", 2, "🤺", "ยาจอมยุทธ์สวน ★", "Duelist Draught ★", 48, "Parry×2 (20+ATK) + 💪+5 & Echo ×2!", "PARRY ×2 (20+ATK) • 💪+5 ALL • ECHO ×2"),
        PotionItem("plagueNova", "debuff", 2, "☣️", "โนวาพิษมรณะ ★", "Plague Nova ★", 48, "⚔️24 หมู่ + ☠️+10 + 💢3T & เบรก ◆-2!", "⚔️24 ALL • ☠️+10 • 💢3T • ◆◆"),
        PotionItem("meteorBomb", "atk", 2, "🌠", "ระเบิดอุกกาบาต ★", "Meteor Bomb ★", 50, "🔥34 หมู่ + เผา 🔥+8 & ทุบเบรก ◆-3!", "🔥34 ALL • 🔥+8 • ◆◆◆"),
        PotionItem("toxicPyre", "debuff", 2, "🌋", "เพลิงพิษเผาผลาญ ★", "Toxic Pyre ★", 50, "⚔️18 หมู่ + ☠️+10 + 🔥+10 + 💢2T & 📉2T!", "⚔️18 ALL • ☠️+10 • 🔥+10 • 💢2T • 📉2T"),
        PotionItem("chronoOverdrive", "tempo", 2, "⏳", "เร่งมิติคลั่ง ★", "Chrono Drive ★", 50, "⚡+2 AP + จั่ว +3 + 💪+5 & Echo ×2!", "⚡+2 AP • 🃏+3 • 💪+5 ALL • ECHO ×2"),
        PotionItem("astralSurge", "tempo", 2, "🌌", "คลื่นดารา AP ★", "Astral Surge ★", 50, "⚡+3 AP + จั่ว +2 ใบ & 🌟+6 EP!", "⚡+3 AP • 🃏+2 • 🌟+6 EP"),
        PotionItem("overlordSerum", "tempo", 2, "🔱", "เซรั่มจอมราชัน ★", "Overlord Serum ★", 50, "ทั้งทีม 💪+6 + 🌟+6 EP & Echo ×2!", "💪+6 ALL • 🌟+6 EP • ECHO ×2"),
        PotionItem("blitzCharge", "atk", 2, "🌩️", "ระเบิดเร่งจู่โจม ★", "Blitz Charge ★", 50, "⚔️22 หมู่ + เบรก ◆-3 + ⚡+2 AP & จั่ว +2!", "⚔️22 ALL • ◆◆◆ • ⚡+2 AP • 🃏+2"),
        PotionItem("omniElixir", "tempo", 2, "🌈", "น้ำยาออมนิ ★", "Omni Catalyst ★", 46, "⚡+2 AP + 🛡️+16 ทีม + ⚔️22 หมู่ + 🌟+3!", "⚡+2 AP • 🛡️+16 ALL • ⚔️22 ALL • 🌟+3")
    ).associateBy { it.id }

    val ALCHEMY_RECIPES: List<AlchemyRecipe> = listOf(
        // 10 Same + Same Super (★+)
        AlchemyRecipe("superHeal", RecipeKind.SUPER, "healPot", "healPot"),
        AlchemyRecipe("superCleanse", RecipeKind.SUPER, "cleansePot", "cleansePot"),
        AlchemyRecipe("superShield", RecipeKind.SUPER, "shieldPot", "shieldPot"),
        AlchemyRecipe("superParry", RecipeKind.SUPER, "parryPot", "parryPot"),
        AlchemyRecipe("superBreak", RecipeKind.SUPER, "breakPot", "breakPot"),
        AlchemyRecipe("superVenom", RecipeKind.SUPER, "venomPot", "venomPot"),
        AlchemyRecipe("superInferno", RecipeKind.SUPER, "infernoPot", "infernoPot"),
        AlchemyRecipe("superHaste", RecipeKind.SUPER, "hastePot", "hastePot"),
        AlchemyRecipe("superAtk", RecipeKind.SUPER, "atkPot", "atkPot"),
        AlchemyRecipe("superEgo", RecipeKind.SUPER, "egoPot", "egoPot"),
        // 14 Cross-Type Hybrids (★)
        AlchemyRecipe("paladinBrew", RecipeKind.HYBRID, "healPot", "shieldPot"),
        AlchemyRecipe("phoenixTears", RecipeKind.HYBRID, "healPot", "cleansePot"),
        AlchemyRecipe("soulNectar", RecipeKind.HYBRID, "healPot", "egoPot"),
        AlchemyRecipe("mirrorAegis", RecipeKind.HYBRID, "shieldPot", "parryPot"),
        AlchemyRecipe("bastionBlast", RecipeKind.HYBRID, "shieldPot", "breakPot"),
        AlchemyRecipe("duelistDraught", RecipeKind.HYBRID, "parryPot", "atkPot"),
        AlchemyRecipe("plagueNova", RecipeKind.HYBRID, "breakPot", "venomPot"),
        AlchemyRecipe("meteorBomb", RecipeKind.HYBRID, "breakPot", "infernoPot"),
        AlchemyRecipe("toxicPyre", RecipeKind.HYBRID, "venomPot", "infernoPot"),
        AlchemyRecipe("chronoOverdrive", RecipeKind.HYBRID, "hastePot", "atkPot"),
        AlchemyRecipe("astralSurge", RecipeKind.HYBRID, "hastePot", "egoPot"),
        AlchemyRecipe("overlordSerum", RecipeKind.HYBRID, "atkPot", "egoPot"),
        AlchemyRecipe("blitzCharge", RecipeKind.HYBRID, "breakPot", "hastePot"),
        AlchemyRecipe("omniElixir", RecipeKind.WILD, null, null)
    )

    private val PAIR_MAP: Map<String, String> = buildMap {
        ALCHEMY_RECIPES.forEach { r ->
            if (r.a != null && r.b != null) {
                val key = listOf(r.a, r.b).sorted().joinToString("+")
                put(key, r.id)
            }
        }
    }

    fun getCraftResult(a: PotionItem?, b: PotionItem?): PotionItem? {
        if (a == null || b == null) return null
        if (a.tier >= 2 || b.tier >= 2) return null
        val key = listOf(a.id, b.id).sorted().joinToString("+")
        val resId = PAIR_MAP[key] ?: "omniElixir"
        return CRAFTED_ITEMS[resId]?.copy()
    }

    fun findRecipeIngredientIndices(source: List<PotionItem?>, recipe: AlchemyRecipe): Pair<Int, Int>? {
        if (recipe.kind == RecipeKind.WILD) {
            for (i in source.indices) {
                val a = source[i] ?: continue
                if (a.tier >= 2) continue
                for (j in i + 1 until source.size) {
                    val b = source[j] ?: continue
                    if (b.tier >= 2) continue
                    val res = getCraftResult(a, b)
                    if (res?.id == recipe.id) return i to j
                }
            }
            return null
        }
        val needA = recipe.a ?: return null
        val needB = recipe.b ?: return null
        if (needA == needB) {
            val hits = mutableListOf<Int>()
            for (i in source.indices) {
                val it = source[i] ?: continue
                if (it.tier < 2 && it.id == needA) {
                    hits.add(i)
                    if (hits.size == 2) return hits[0] to hits[1]
                }
            }
            return null
        }
        var idxA = -1
        var idxB = -1
        for (i in source.indices) {
            val it = source[i] ?: continue
            if (it.tier >= 2) continue
            if (idxA < 0 && it.id == needA) idxA = i
            else if (idxB < 0 && it.id == needB) idxB = i
        }
        return if (idxA >= 0 && idxB >= 0) idxA to idxB else null
    }

    fun defaultStarterVault(): List<PotionItem> = listOf(
        BASE_BY_ID["healPot"]!!.copy(),
        BASE_BY_ID["shieldPot"]!!.copy(),
        BASE_BY_ID["breakPot"]!!.copy(),
        BASE_BY_ID["hastePot"]!!.copy()
    )
}
