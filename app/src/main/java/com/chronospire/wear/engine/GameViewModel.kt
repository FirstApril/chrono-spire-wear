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
        savedRun = saveRepo.loadRun()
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

    fun toggleLanguage() { engine.toggleLanguage(); sync() }
    fun toggleBatterySaver() { engine.toggleBatterySaver(); sync() }
    fun upgradeCardFromDeck(heroIdx: Int, cardUid: Int) { engine.upgradeCardFromDeck(heroIdx, cardUid); sync() }
    fun openTitle() { enemyJob?.cancel(); engine.openTitle(); sync() }
    fun openHome() { enemyJob?.cancel(); engine.openHome(); sync() }
    fun openTalents() { engine.openTalents(); sync() }
    fun openFarmTower() { engine.openFarmTower(); sync() }
    fun openPermanentArmory() { engine.openPermanentArmory(); sync() }
    fun toggleHeroSelection(heroId: String) { engine.toggleHeroSelection(heroId); sync() }
    fun buyLockedHero(heroId: String) { engine.buyLockedHero(heroId); sync() }
    fun changeAscension(delta: Int) { engine.changeAscension(delta); sync() }
    fun buyTalent(talentId: String) { engine.buyTalent(talentId); sync() }

    // Pre-run Item Stash & 24-Recipe Book
    fun openItemStash(tab: String = "pack") { engine.openItemStash(tab); sync() }
    fun setStashTab(tab: String) { engine.setStashTab(tab); sync() }
    fun quickPickStashRecipe(i1: Int, i2: Int) { engine.quickPickStashRecipe(i1, i2); sync() }
    fun toggleStashPack(idx: Int) { engine.toggleStashPack(idx); sync() }
    fun autoPackStash() { engine.autoPackStash(); sync() }
    fun clearStashPack() { engine.clearStashPack(); sync() }
    fun toggleStashCraftSlot(idx: Int) { engine.toggleStashCraftSlot(idx); sync() }
    fun executeStashCraft() { engine.executeStashCraft(); sync() }
    fun salvageStashItem(idx: Int) { engine.salvageStashItem(idx); sync() }
    fun extractEarlyAndReturnHome() { enemyJob?.cancel(); engine.extractEarlyAndReturnHome(); sync() }

    fun launchRun() {
        enemyJob?.cancel()
        engine.launchRun()
        sync()
        if (!engine.state.isPlayerTurn && engine.state.screen == Screen.BATTLE) {
            runEnemySequenceIfNeeded(true)
        }
    }

    fun launchFarmRun(tier: Int) {
        enemyJob?.cancel()
        engine.launchFarmRun(tier)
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

    fun selectTargetEnemy(idx: Int) { engine.selectTargetEnemy(idx); sync(); scheduleClearHitFlash() }
    fun playCard(handIndex: Int) {
        if (engine.playCard(handIndex)) {
            sync()
            scheduleClearHitFlash()
        }
    }
    fun confirmInlineAllyPick(allyIdx: Int) {
        if (engine.confirmInlineAllyPick(allyIdx)) {
            sync()
            scheduleClearHitFlash()
        }
    }
    fun cancelInlineAllyPick() { engine.cancelInlineAllyPick(); sync() }

    fun endHeroTurn() {
        val enemyStarts = engine.endHeroTurn()
        sync()
        runEnemySequenceIfNeeded(enemyStarts)
    }

    // In-Run Item Bag, Crafting & Recipes
    fun openPotionModal(tab: String = "use") { engine.openPotionModal(tab); sync() }
    fun setPotionModalTab(tab: String) { engine.setPotionModalTab(tab); sync() }
    fun quickPickBagRecipe(s1: Int, s2: Int) { engine.quickPickBagRecipe(s1, s2); sync() }
    fun toggleCraftSlot(slotIdx: Int) { engine.toggleCraftSlot(slotIdx); sync() }
    fun executeCraftSelected() { engine.executeCraftSelected(); sync() }
    fun discardPotion(slotIdx: Int) { engine.discardPotion(slotIdx); sync() }
    fun usePotion(slotIndex: Int) { engine.usePotion(slotIndex); sync(); scheduleClearHitFlash() }

    // Inspection Readers & Overlays
    fun openCardDetail(card: CardInstance) { engine.openCardDetail(card); sync() }
    fun openUnitDetail(isHero: Boolean, idx: Int) { engine.openUnitDetail(isHero, idx); sync() }
    fun openOverlay(overlay: Overlay) { engine.openOverlay(overlay); sync() }
    fun closeOverlay() { engine.closeOverlay(); sync() }
    fun chooseEpiphany(optionId: String) { engine.chooseEpiphany(optionId); sync() }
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
    fun buyShopPotion(slotIdx: Int = 0) { engine.buyShopPotion(slotIdx); sync() }
    fun leaveShop() { engine.nextFloorChoice(); sync() }
    fun chooseEventOption(choiceIndex: Int) { engine.chooseEventOption(choiceIndex); sync() }
    fun enterEndlessMode() { engine.enterEndlessMode(); sync() }
}
