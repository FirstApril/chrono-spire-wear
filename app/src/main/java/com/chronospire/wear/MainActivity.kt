package com.chronospire.wear

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.wear.compose.material.Colors
import androidx.wear.compose.material.MaterialTheme
import com.chronospire.wear.engine.GameViewModel
import com.chronospire.wear.model.Overlay
import com.chronospire.wear.model.Screen
import com.chronospire.wear.ui.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Keep watch display awake during active play session (True OLED Black #000 saves battery!)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContent {
            ChronoSpireWearApp()
        }
    }
}

@Composable
fun ChronoSpireWearApp(vm: GameViewModel = viewModel()) {
    val state by vm.uiState.collectAsState()

    MaterialTheme(
        colors = Colors(
            primary = Color(0xFFF97316),
            primaryVariant = Color(0xFFEA580C),
            secondary = Color(0xFF22D3EE),
            secondaryVariant = Color(0xFF0EA5E9),
            background = Color.Black,
            surface = Color(0xFF141418),
            error = Color(0xFFEF4444),
            onPrimary = Color.Black,
            onSecondary = Color.Black,
            onBackground = Color.White,
            onSurface = Color.White,
            onError = Color.White
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            when (state.screen) {
                Screen.TITLE -> TitleScreen(state, vm)
                Screen.HOME -> HomePartyScreen(state, vm)
                Screen.FARM_TOWER -> FarmTowerScreen(state, vm)
                Screen.TALENTS -> TalentsScreen(state, vm)
                Screen.BATTLE -> BattleScreen(
                    state = state,
                    engine = vm.engine,
                    onSelectTarget = { vm.selectTargetEnemy(it) },
                    onPlayCard = { vm.playCard(it) },
                    onConfirmAllyPick = { vm.confirmInlineAllyPick(it) },
                    onCancelAllyPick = { vm.cancelInlineAllyPick() },
                    onEndTurn = { vm.endHeroTurn() },
                    onOpenPotions = { vm.openPotionModal("use") },
                    onOpenEgo = { vm.openOverlay(Overlay.EGO) },
                    onOpenGearDeck = { vm.openOverlay(Overlay.PARTY_GEAR_DECK) },
                    onOpenLog = { vm.openOverlay(Overlay.MINI_LOG) },
                    onOpenStatusGuide = { vm.openOverlay(Overlay.STATUS_GUIDE) },
                    onInspectCard = { vm.openCardDetail(it) },
                    onInspectUnit = { isHero, idx -> vm.openUnitDetail(isHero, idx) }
                )
                Screen.PATH -> PathChoiceScreen(state, vm)
                Screen.REWARD -> RewardScreen(state, vm.engine, vm)
                Screen.BOSS_RELIC -> BossRelicScreen(state, vm)
                Screen.EVENT -> EventScreen(state, vm)
                Screen.CAMPFIRE -> CampfireScreen(state, vm)
                Screen.SHOP -> ShopScreen(state, vm)
                Screen.CARD_PICKER -> CardPickerScreen(state, vm)
                Screen.END -> EndRunScreen(state, vm)
            }

            if (state.batterySaver) {
                if (state.overlay != Overlay.NONE) {
                    ActiveOverlayLayer(state = state, engine = vm.engine, vm = vm)
                }
            } else {
                AnimatedVisibility(
                    visible = state.overlay != Overlay.NONE,
                    enter = fadeIn(tween(150)) + scaleIn(initialScale = 0.94f, animationSpec = tween(160)),
                    exit = fadeOut(tween(110))
                ) {
                    ActiveOverlayLayer(state = state, engine = vm.engine, vm = vm)
                }
            }
        }
    }
}
