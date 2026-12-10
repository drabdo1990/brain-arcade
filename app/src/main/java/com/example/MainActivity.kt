package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.AppScreen
import com.example.core.BrainArcadeViewModel
import com.example.ui.components.ArcadeModalOverlay
import com.example.ui.components.BrainArcadeBackground
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PlayScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.ZoneScreen
import com.example.ui.theme.BrainArcadeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: BrainArcadeViewModel = viewModel()
            val state by vm.uiState.collectAsStateWithLifecycle()

            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val obs = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_STOP) {
                        vm.onAppBackgrounded()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(obs)
                onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
            }

            BrainArcadeTheme(
                themeMode = state.save.theme,
                lang = state.save.lang,
            ) {
                BrainArcadeBackground {
                    Box(modifier = Modifier.fillMaxSize()) {
                        when (val screen = state.screen) {
                            AppScreen.Home -> HomeScreen(
                                save = state.save,
                                resetState = state.resetState,
                                onToggleSound = vm::toggleSound,
                                onSelectTheme = vm::setTheme,
                                onSelectLang = vm::setLang,
                                onOpenZone = vm::openZone,
                                onOpenProgress = vm::openProgress,
                                onResetClick = vm::onResetClick,
                            )

                            is AppScreen.Zone -> ZoneScreen(
                                zoneId = screen.zoneId,
                                save = state.save,
                                onBack = vm::leaveZone,
                                onLaunchGame = vm::launchGame,
                                onOpenLevelPicker = vm::openLevelPicker,
                            )

                            is AppScreen.Play -> {
                                val run = state.run
                                if (run != null) {
                                    PlayScreen(
                                        run = run,
                                        lang = state.save.lang,
                                        onQuit = vm::quitRun,
                                        onOptionTap = vm::onOptionTapped,
                                        onMemoryTileTap = vm::onMemoryTileTapped,
                                        onLightTileTap = vm::onLightTileTapped,
                                        onCatchItemTap = vm::onCatchItemTapped,
                                        onReactTap = vm::onReactTapped,
                                        onTipNext = vm::onTipNextTapped,
                                    )
                                }
                            }

                            AppScreen.Progress -> ProgressScreen(
                                save = state.save,
                                copiedFeedback = state.copiedFeedback,
                                onBack = vm::leaveProgress,
                                onSummaryCopied = vm::onSummaryCopied,
                            )
                        }

                        state.modal?.let { modal ->
                            ArcadeModalOverlay(
                                modal = modal,
                                save = state.save,
                                onDismiss = vm::dismissModal,
                                onSelectStartLevel = vm::setStartLevel,
                                onConfirmHowToPlay = vm::confirmHowToPlayAndStart,
                                onPlayAgain = vm::startRun,
                                onBackToMenu = vm::backToMenu,
                            )
                        }
                    }
                }
            }
        }
    }
}
