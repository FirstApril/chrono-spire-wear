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
    fun databaseIntegrity_68Cards_3Starters_7Unlockables_AllHeroesDealDamage() {
        assertEquals(10, HeroDatabase.ALL.size)
        assertEquals(68, CardDatabase.ALL.size)
        assertEquals(18, CardDatabase.ALL_NEUTRAL_IDS.size)
        assertEquals(16, EnemyDatabase.ALL.size)

        val defaultMeta = MetaProgress()
        val starters = HeroDatabase.ALL.filter { HeroDatabase.isUnlocked(it, defaultMeta) }
        assertEquals("Should start with exactly 3 unlocked heroes", 3, starters.size)

        HeroDatabase.ALL.forEach { hero ->
            assertEquals("Hero ${hero.id} should have 5 signature cards", 5, hero.signatureCards.size)
            assertEquals("Hero ${hero.id} starter deck should have 6 cards", 6, hero.starterDeck.size)
            val atkCount = hero.starterDeck.count { cid -> CardDatabase.BY_ID[cid]?.type == CardType.ATTACK }
            assertTrue("Hero ${hero.id} starter deck must have >= 3 attack cards (got $atkCount)", atkCount >= 3)
        }
    }

    @Test
    fun heroUnlock_canBuyLockedHeroWithDiamonds() {
        val engine = GameEngine(initialMeta = MetaProgress(shards = 50), rng = Random(1))
        val cleric = HeroDatabase.BY_ID["cleric"]!!
        assertFalse(HeroDatabase.isUnlocked(cleric, engine.state.meta))

        // Tapping locked hero opens HERO_UNLOCK overlay
        engine.toggleHeroSelection("cleric")
        assertEquals(Overlay.HERO_UNLOCK, engine.state.overlay)
        assertEquals("cleric", engine.state.inspectLockedHeroId)

        // Buying unlocks Cleric and deducts 35 diamonds
        assertTrue(engine.buyLockedHero("cleric"))
        assertTrue(HeroDatabase.isUnlocked(cleric, engine.state.meta))
        assertEquals(15, engine.state.meta.shards)
    }

    @Test
    fun individualHeroHp_and2PhaseEnemyTelegraphAndImpact() {
        val engine = GameEngine(rng = Random(7))
        engine.launchRun()

        assertTrue(engine.state.party.all { it.hp > 0 && it.isAlive })
        val totalHpBefore = engine.state.party.sumOf { it.hp }

        var enemyTelegraphed = false
        for (step in 0 until 8) {
            if (engine.state.isPlayerTurn) {
                if (engine.endHeroTurn()) {
                    enemyTelegraphed = true
                    break
                }
            } else {
                enemyTelegraphed = true
                break
            }
        }
        assertTrue("Enemy should enter telegraph phase", enemyTelegraphed)
        assertNotNull("Telegraph message must identify attacking enemy", engine.state.enemyTelegraphText)
        assertTrue(engine.state.actingEnemyIdx >= 0)

        engine.executeEnemyImpact()
        assertTrue("Hit hero indices must be recorded for red/shield flash", engine.state.lastHitHeroIndices.isNotEmpty())
        assertNotNull("Hit hero badge must be populated", engine.state.lastHitHeroBadge)

        val totalHpAfter = engine.state.party.sumOf { it.hp }
        assertTrue(
            "Enemy hit must either damage individual hero HP or be blocked by Shield",
            totalHpAfter < totalHpBefore || engine.state.lastHitWasBlocked
        )
        engine.finishEnemyTurnAndAdvance()
    }

    @Test
    fun gearEquipSwapAndSell_andNeutralCardAssignment() {
        val engine = GameEngine(rng = Random(123))
        engine.launchRun()

        val initialGold = engine.state.gold
        val spdBefore = engine.heroStats(engine.state.party[0]).spd
        engine.openLootGearOverlay(GearDatabase.create("bHermes", 999))
        engine.equipPendingLootToHero(0)
        assertTrue(engine.heroStats(engine.state.party[0]).spd > spdBefore)

        val sellPrice = engine.state.bag[0].sellPrice
        engine.sellBagGear(0)
        assertEquals(initialGold + sellPrice, engine.state.gold)

        val pyroDeckBefore = engine.state.party[2].deck.size
        engine.openAssignNeutralCard(engine.createCardInstance("quickStep"))
        engine.assignPendingNeutralCardToHero(2)
        assertEquals(pyroDeckBefore + 1, engine.state.party[2].deck.size)
    }
}
