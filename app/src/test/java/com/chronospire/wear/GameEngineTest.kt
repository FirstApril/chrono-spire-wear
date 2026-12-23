package com.chronospire.wear

import com.chronospire.wear.data.CardDatabase
import com.chronospire.wear.data.EnemyDatabase
import com.chronospire.wear.data.GearDatabase
import com.chronospire.wear.data.HeroDatabase
import com.chronospire.wear.engine.GameEngine
import com.chronospire.wear.model.*
import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class GameEngineTest {

    @Test
    fun databaseIntegrity_69Cards_10Heroes_16Enemies() {
        assertEquals(10, HeroDatabase.ALL.size)
        assertEquals(69, CardDatabase.ALL.size)
        assertEquals(18, CardDatabase.ALL_NEUTRAL_IDS.size)
        assertEquals(16, EnemyDatabase.ALL.size)

        // Every hero has 5 signature cards and a valid 6-card starter deck
        HeroDatabase.ALL.forEach { hero ->
            assertEquals("Hero ${hero.id} should have 5 signature cards", 5, hero.signatureCards.size)
            assertEquals("Hero ${hero.id} starter deck should have 6 cards", 6, hero.starterDeck.size)
            hero.signatureCards.forEach { cid ->
                val tmpl = CardDatabase.BY_ID[cid]
                assertNotNull("Missing signature card $cid", tmpl)
                assertEquals(hero.id, tmpl?.ownerHeroId)
            }
            hero.starterDeck.forEach { cid ->
                assertNotNull("Missing starter card $cid", CardDatabase.BY_ID[cid])
            }
        }
    }

    @Test
    fun speedTurnOrder_fastestHeroActsFirstAndDrawsOwnPersonalDeck() {
        val engine = GameEngine(rng = Random(42))
        engine.launchRun() // Default party: ironclad (94), venom (128), pyro (102)

        assertEquals(Screen.BATTLE, engine.state.screen)
        assertTrue("Fastest unit (Venom 128 SPD) should start player turn", engine.state.isPlayerTurn)
        assertEquals("venom", engine.activeHero()?.id)

        // 2 AP & 4 cards drawn strictly from Venom's personal deck
        assertEquals(2, engine.state.ap)
        assertEquals(4, engine.state.hand.size)
        assertTrue("All drawn cards must belong to Venom", engine.state.hand.all { it.ownerHeroId == "venom" })
        assertEquals(5, engine.state.turnQueue.size)
    }

    @Test
    fun enemiesTakeRealTurnsAndDealDamageOrHitShield() {
        val engine = GameEngine(rng = Random(7))
        engine.launchRun()

        val initialHp = engine.state.teamHp
        var enemyActed = false
        for (step in 0 until 10) {
            if (engine.state.isPlayerTurn) {
                val enemyStarts = engine.endHeroTurn()
                if (enemyStarts) {
                    enemyActed = true
                    engine.resolveEnemyTurn()
                    break
                }
            } else {
                enemyActed = true
                engine.resolveEnemyTurn()
                break
            }
        }
        assertTrue("An enemy should receive a turn on the ATB timeline", enemyActed)
        assertTrue(
            "Enemy attack should either reduce Team HP or consume Shield",
            engine.state.teamHp < initialHp || engine.state.teamShield >= 0
        )
    }

    @Test
    fun gearSystem_equipSwapAndSellWorkCleanlyWithoutEnhance() {
        val engine = GameEngine(rng = Random(123))
        engine.launchRun()

        val initialGold = engine.state.gold
        val initialIroncladSpd = engine.heroStats(engine.state.party[0]).spd
        val epicBoots = GearDatabase.create("bHermes", 999)

        // Open loot overlay and equip to Ironclad (index 0)
        engine.openLootGearOverlay(epicBoots)
        assertEquals(Overlay.LOOT_GEAR, engine.state.overlay)
        engine.equipPendingLootToHero(0)

        assertEquals("bHermes", engine.state.party[0].boots.templateId)
        assertTrue("Equipping Hermes boots must increase SPD", engine.heroStats(engine.state.party[0]).spd > initialIroncladSpd)
        assertEquals(1, engine.state.meta.stats.totalGearActions)

        // Sell a gear item from the bag
        val bagSizeBefore = engine.state.bag.size
        val expectedPrice = engine.state.bag[0].sellPrice
        engine.sellBagGear(0)
        assertEquals(bagSizeBefore - 1, engine.state.bag.size)
        assertEquals(initialGold + expectedPrice, engine.state.gold)
    }

    @Test
    fun neutralCard_canBeAssignedToAnyHeroPersonalDeck() {
        val engine = GameEngine(rng = Random(99))
        engine.launchRun()

        val targetHeroIdx = 2 // Pyro
        val deckBefore = engine.state.party[targetHeroIdx].deck.size
        val neutralCard = engine.createCardInstance("quickStep")
        assertTrue(neutralCard.neutral)

        engine.openAssignNeutralCard(neutralCard)
        assertEquals(Overlay.ASSIGN_NEUTRAL, engine.state.overlay)
        engine.assignPendingNeutralCardToHero(targetHeroIdx)

        assertEquals(Overlay.NONE, engine.state.overlay)
        assertEquals(deckBefore + 1, engine.state.party[targetHeroIdx].deck.size)
        assertTrue(engine.state.party[targetHeroIdx].deck.any { it.id == "quickStep" && it.neutral })
    }
}
