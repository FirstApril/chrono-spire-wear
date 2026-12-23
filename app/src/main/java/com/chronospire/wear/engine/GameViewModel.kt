package com.chronospire.wear.engine

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.chronospire.wear.model.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val saveRepo = SaveRepository(application)
    private val haptics = HapticManager(application)

    val engine = GameEngine(
        initialMeta = saveRepo.loadMeta(),
        initialSavedRun = saveRepo.loadRun()
    ).apply {
        onHaptic = { haptics.play(it) }
        onPersistMeta = { saveRepo.saveMeta(it) }
        onPersistRun = { saveRepo.saveRun(it) }
    }

    private val _uiState = MutableStateFlow(engine.state)
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var enemyJob: Job? = null
    private var flashJob: Job? = null

    private fun sync() {
        _uiState.value = engine.state
    }

    /**
     * Clear 2-phase enemy turn animation so the player ALWAYS sees:
     * 1) 650ms Telegraph: which enemy is glowing red & which hero it is targeting
     * 2) 700ms Impact: damage/block flash right on the targeted hero before advancing!
     */
    private fun runEnemySequenceIfNeeded(enemyStarts: Boolean) {
        if (!enemyStarts) return
        enemyJob?.cancel()
        enemyJob = viewModelScope.launch {
            var keepGoing = true
            while (keepGoing) {
                delay(650L)
                engine.executeEnemyImpact()
                sync()
                delay(700L)
                keepGoing = engine.finishEnemyTurnAndAdvance()
                sync()
            }
        }
    }

    private fun scheduleClearHitFlash() {
        flashJob?.cancel()
        flashJob = viewModelScope.launch {
            delay(550L)
            if (engine.state.isPlayerTurn) {
                engine.clearCombatFlashes()
                sync()
            }
        }
    }

    fun openHome() { enemyJob?.cancel(); engine.openHome(); sync() }
    fun toggleHeroSelection(heroId: String) { engine.toggleHeroSelection(heroId); sync() }
    fun buyLockedHero(heroId: String) { engine.buyLockedHero(heroId); sync() }
    fun changeAscension(delta: Int) { engine.changeAscension(delta); sync() }
    fun openTalents() { engine.openTalents(); sync() }
    fun buyTalent(talentId: String) { engine.buyTalent(talentId); sync() }

    fun launchRun() {
        enemyJob?.cancel()
        engine.launchRun()
        sync()
        if (!engine.state.isPlayerTurn && engine.state.screen == Screen.BATTLE) {
            runEnemySequenceIfNeeded(true)
        }
    }

    fun resumeSavedRun() {
        enemyJob?.cancel()
        engine.resumeSavedRun()
        sync()
        if (!engine.state.isPlayerTurn && engine.state.screen == Screen.BATTLE) {
            runEnemySequenceIfNeeded(true)
        }
    }

    fun selectTargetEnemy(idx: Int) { engine.selectTargetEnemy(idx); sync() }
    fun playCard(handIndex: Int) {
        if (engine.playCard(handIndex)) {
            sync()
            scheduleClearHitFlash()
        }
    }
    fun endHeroTurn() {
        val enemyStarts = engine.endHeroTurn()
        sync()
        runEnemySequenceIfNeeded(enemyStarts)
    }

    fun chooseEpiphany(optionId: String) { engine.chooseEpiphany(optionId); sync() }
    fun openOverlay(overlay: Overlay) { engine.openOverlay(overlay); sync() }
    fun closeOverlay() { engine.closeOverlay(); sync() }
    fun usePotion(slotIndex: Int) { engine.usePotion(slotIndex); sync(); scheduleClearHitFlash() }
    fun castEgoSkill(heroIdx: Int) { engine.castEgoSkill(heroIdx); sync(); scheduleClearHitFlash() }

    fun equipPendingLootToHero(heroIdx: Int) { engine.equipPendingLootToHero(heroIdx); sync() }
    fun stashPendingLoot() { engine.stashPendingLoot(); sync() }
    fun sellPendingLoot() { engine.sellPendingLoot(); sync() }
    fun swapBagGearToHero(heroIdx: Int, bagIdx: Int) { engine.swapBagGearToHero(heroIdx, bagIdx); sync() }
    fun sellBagGear(bagIdx: Int) { engine.sellBagGear(bagIdx); sync() }

    fun assignPendingNeutralCardToHero(heroIdx: Int) { engine.assignPendingNeutralCardToHero(heroIdx); sync() }

    fun pickRewardCard(idx: Int) { engine.pickRewardCard(idx); sync() }
    fun skipReward() { engine.skipReward(); sync() }
    fun pickBossRelic(relic: BossRelic) { engine.pickBossRelic(relic); sync() }
    fun choosePath(opt: PathOption) {
        engine.choosePath(opt)
        sync()
        if (!engine.state.isPlayerTurn && engine.state.screen == Screen.BATTLE) {
            runEnemySequenceIfNeeded(true)
        }
    }

    fun campfireRest() { engine.campfireRest(); sync() }
    fun openCardPicker(mode: String, returnToShop: Boolean = false) { engine.openCardPicker(mode, returnToShop); sync() }
    fun pickCardInPicker(heroIdx: Int, cardUid: Int) { engine.pickCardInPicker(heroIdx, cardUid); sync() }
    fun cancelCardPicker() { engine.cancelCardPicker(); sync() }
    fun buyShopNeutralCard(slotIdx: Int) { engine.buyShopNeutralCard(slotIdx); sync() }
    fun buyShopGear() { engine.buyShopGear(); sync() }
    fun buyShopPotion() { engine.buyShopPotion(); sync() }
    fun leaveShop() { engine.nextFloorChoice(); sync() }
    fun chooseEventOption(choiceIndex: Int) { engine.chooseEventOption(choiceIndex); sync() }
    fun enterEndlessMode() { engine.enterEndlessMode(); sync() }
}
