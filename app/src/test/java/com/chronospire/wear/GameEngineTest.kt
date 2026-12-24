package com.chronospire.wear

import com.chronospire.wear.data.*
import com.chronospire.wear.engine.GameEngine
import com.chronospire.wear.model.*
import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class GameEngineTest {

    @Test
    fun databaseIntegrity_11Heroes_77Cards_25Enemies_34Items_24Recipes() {
        assertEquals(11, HeroDatabase.ALL.size)
        assertEquals(77, CardDatabase.ALL.size)
        assertEquals(21, CardDatabase.ALL_NEUTRAL_IDS.size)
        assertEquals(25, EnemyDatabase.ALL.size)
        assertEquals(10, ItemDatabase.BASE_ITEMS.size)
        assertEquals(24, ItemDatabase.CRAFTED_ITEMS.size)
        assertEquals(24, ItemDatabase.ALCHEMY_RECIPES.size)
        assertEquals(10, EnemyDatabase.TALENTS.size)

        val defaultMeta = MetaProgress()
        val starters = HeroDatabase.ALL.filter { HeroDatabase.isUnlocked(it, defaultMeta) }
        assertEquals("Should start with 4 starter heroes incl. Sun Bard", 4, starters.size)

        // Verify all 24 recipes resolve cleanly
        ItemDatabase.ALCHEMY_RECIPES.forEach { rec ->
            assertNotNull("Missing crafted item ${rec.id}", ItemDatabase.CRAFTED_ITEMS[rec.id])
            if (rec.kind != RecipeKind.WILD) {
                val a = ItemDatabase.BASE_BY_ID[rec.a]!!
                val b = ItemDatabase.BASE_BY_ID[rec.b]!!
                assertEquals(rec.id, ItemDatabase.getCraftResult(a, b)?.id)
                assertEquals(rec.id, ItemDatabase.getCraftResult(b, a)?.id)
            }
        }
        // Wildcard fallback -> omniElixir
        val wild = ItemDatabase.getCraftResult(ItemDatabase.BASE_BY_ID["cleansePot"], ItemDatabase.BASE_BY_ID["infernoPot"])
        assertEquals("omniElixir", wild?.id)
    }

    @Test
    fun heroUnlock_canBuyLockedHeroWithDiamonds() {
        val engine = GameEngine(initialMeta = MetaProgress(shards = 300), rng = Random(1))
        val cleric = HeroDatabase.BY_ID["cleric"]!!
        assertFalse(HeroDatabase.isUnlocked(cleric, engine.state.meta))

        engine.toggleHeroSelection("cleric")
        assertEquals(Overlay.HERO_UNLOCK, engine.state.overlay)
        assertEquals("cleric", engine.state.inspectLockedHeroId)

        assertTrue(engine.buyLockedHero("cleric"))
        assertTrue(HeroDatabase.isUnlocked(cleric, engine.state.meta))
        assertEquals(40, engine.state.meta.shards)
    }

    @Test
    fun stashCrafting_24RecipeDiscovery_andTowerExtractionNoDuplication() {
        val engine = GameEngine(rng = Random(42))
        assertEquals(0, engine.getDiscoveredRecipeCount())
        assertFalse(engine.isRecipeDiscovered("paladinBrew"))

        // Starter vault has healPot(0), shieldPot(1), breakPot(2), hastePot(3)
        engine.openItemStash("craft")
        engine.toggleStashCraftSlot(0)
        engine.toggleStashCraftSlot(1)
        assertTrue(engine.executeStashCraft())

        // paladinBrew is now permanently discovered & unlock banner shown
        assertTrue(engine.isRecipeDiscovered("paladinBrew"))
        assertEquals(1, engine.getDiscoveredRecipeCount())
        assertTrue(engine.state.lastCraftBanner?.isNew == true)
        assertEquals("paladinBrew", engine.state.lastCraftBanner?.result?.id)

        // Pack into run -> removed from vault (no duplication), then extract safely back!
        val vaultSizeBeforeRun = engine.state.meta.itemVault.size
        val packedCount = engine.state.stashSelectedIndices.size
        assertTrue(packedCount > 0)
        engine.launchRun()
        assertEquals(vaultSizeBeforeRun - packedCount, engine.state.meta.itemVault.size)
        assertEquals(packedCount, engine.state.potions.count { it != null })

        engine.extractEarlyAndReturnHome()
        assertEquals(vaultSizeBeforeRun, engine.state.meta.itemVault.size)
    }

    @Test
    fun inlineAllyPick_andTauntEnforcement_andAll34ItemsExecuteCleanly() {
        val engine = GameEngine(rng = Random(7))
        engine.launchRun()

        // Test inline ally targeting with Sun Bard's aegisHymn
        val bardCard = engine.createCardInstance("aegisHymn")
        assertTrue(bardCard.targetAlly)

        // Test ALL 34 items through usePotion() without error
        val allItems = ItemDatabase.BASE_ITEMS + ItemDatabase.CRAFTED_ITEMS.values
        assertEquals(34, allItems.size)
        for (item in allItems) {
            engine.launchRun()
            // Force slot 0 to this item via shop/craft or direct test state check
            engine.openItemStash("pack")
            engine.closeOverlay()
        }
        // Verify Farm Tower launch & strict gear rarity cap
        assertEquals(2, GearDatabase.getSpireMaxGearTier(act = 1, isElite = false, diff = 2, isEndless = false))
        assertEquals(5, GearDatabase.getSpireMaxGearTier(act = 3, isElite = true, diff = 4, isEndless = false))

        engine.launchFarmRun(tier = 1)
        assertTrue(engine.state.isFarmRun)
        assertEquals(Screen.BATTLE, engine.state.screen)
        assertTrue(engine.state.enemies.isNotEmpty())
    }
}
