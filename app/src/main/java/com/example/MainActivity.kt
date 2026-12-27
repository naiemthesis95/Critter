package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.GameViewModel
import com.example.ui.screens.GameScreen
import com.example.ui.theme.CritterGridTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: GameViewModel = viewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            CritterGridTheme(animalTheme = state.theme) {
                GameScreen(
                    state = state,
                    onCellTap = viewModel::onCellTap,
                    onUndo = viewModel::onUndo,
                    onHint = viewModel::onHint,
                    onNewGame = { viewModel.onNewGame() },
                    onSelectMode = viewModel::onSelectMode,
                    onSelectDifficulty = viewModel::onSelectDifficulty,
                    onSelectTheme = viewModel::onSelectTheme,
                    onNextThemeAndPlay = viewModel::onNextThemeAndPlay,
                    onToggleSound = viewModel::onToggleSound,
                    onToggleHaptics = viewModel::onToggleHaptics,
                    onSelectStarter = viewModel::onSelectStarter,
                    onResetScores = viewModel::onResetScores,
                    onOpenThemeSheet = viewModel::onOpenThemeSheet,
                    onDismissThemeSheet = viewModel::onDismissThemeSheet,
                    onOpenSettingsSheet = viewModel::onOpenSettingsSheet,
                    onDismissSettingsSheet = viewModel::onDismissSettingsSheet
                )
            }
        }
    }
}
