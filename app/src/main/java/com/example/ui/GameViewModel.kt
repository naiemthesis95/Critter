package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEngine
import com.example.data.GamePreferencesRepository
import com.example.game.TicTacToeEngine
import com.example.model.AnimalTheme
import com.example.model.Difficulty
import com.example.model.GameMode
import com.example.model.GameResult
import com.example.model.GameUiState
import com.example.model.Player
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = GamePreferencesRepository(application.applicationContext)
    private val soundEngine = SoundEngine()

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var botMoveJob: Job? = null
    private var prefsLoaded = false

    init {
        viewModelScope.launch {
            val saved = prefsRepo.prefsFlow.first()
            prefsLoaded = true
            _uiState.update { state ->
                state.copy(
                    theme = saved.theme,
                    mode = saved.mode,
                    difficulty = saved.difficulty,
                    starter = saved.starter,
                    currentTurn = saved.starter,
                    soundEnabled = saved.soundEnabled,
                    hapticsEnabled = saved.hapticsEnabled,
                    scorePlayerOne = saved.scorePlayerOne,
                    scorePlayerTwo = saved.scorePlayerTwo,
                    scoreTies = saved.scoreTies
                )
            }
            maybeScheduleBotTurn()
        }
    }

    fun onCellTap(index: Int) {
        val state = _uiState.value
        if (index !in 0..8) return
        if (state.isBotThinking) return
        if (state.result !is GameResult.InProgress) return
        if (state.board[index] != null) return
        if (state.mode == GameMode.ONE_PLAYER && state.currentTurn == Player.TWO) return

        applyMove(index = index, player = state.currentTurn)
    }

    private fun applyMove(index: Int, player: Player) {
        val state = _uiState.value
        if (state.board[index] != null || state.result !is GameResult.InProgress) return

        val updatedBoard = state.board.toMutableList().apply { this[index] = player }
        val result = TicTacToeEngine.evaluate(updatedBoard)
        val updatedHistory = state.moveHistory + index

        var s1 = state.scorePlayerOne
        var s2 = state.scorePlayerTwo
        var ties = state.scoreTies
        var nextCelebration = state.celebrationId

        when (result) {
            is GameResult.Win -> {
                if (result.winner == Player.ONE) s1 += 1 else s2 += 1
                nextCelebration += 1
            }

            is GameResult.Draw -> {
                ties += 1
            }

            is GameResult.InProgress -> Unit
        }

        _uiState.update {
            it.copy(
                board = updatedBoard,
                currentTurn = if (result is GameResult.InProgress) player.opponent() else player,
                result = result,
                scorePlayerOne = s1,
                scorePlayerTwo = s2,
                scoreTies = ties,
                moveHistory = updatedHistory,
                hintCell = null,
                isBotThinking = false,
                celebrationId = nextCelebration,
                lastPlacedCell = index
            )
        }

        if (state.soundEnabled) {
            soundEngine.playPlace(state.theme, player)
            when (result) {
                is GameResult.Win -> viewModelScope.launch {
                    delay(170)
                    soundEngine.playWin()
                }

                is GameResult.Draw -> viewModelScope.launch {
                    delay(150)
                    soundEngine.playDraw()
                }

                is GameResult.InProgress -> Unit
            }
        }

        if (result !is GameResult.InProgress && prefsLoaded) {
            viewModelScope.launch {
                prefsRepo.saveScores(s1, s2, ties)
            }
        } else {
            maybeScheduleBotTurn()
        }
    }

    private fun maybeScheduleBotTurn() {
        val state = _uiState.value
        if (state.mode != GameMode.ONE_PLAYER) return
        if (state.result !is GameResult.InProgress) return
        if (state.currentTurn != Player.TWO) return

        botMoveJob?.cancel()
        _uiState.update { it.copy(isBotThinking = true) }

        botMoveJob = viewModelScope.launch {
            delay(520L)
            val latest = _uiState.value
            if (latest.mode != GameMode.ONE_PLAYER ||
                latest.currentTurn != Player.TWO ||
                latest.result !is GameResult.InProgress
            ) {
                _uiState.update { it.copy(isBotThinking = false) }
                return@launch
            }
            val move = TicTacToeEngine.pickBotMove(
                board = latest.board,
                botPlayer = Player.TWO,
                difficulty = latest.difficulty
            )
            if (move != null) {
                applyMove(index = move, player = Player.TWO)
            } else {
                _uiState.update { it.copy(isBotThinking = false) }
            }
        }
    }

    fun onUndo() {
        val state = _uiState.value
        if (!state.canUndo) return
        botMoveJob?.cancel()

        val board = state.board.toMutableList()
        val history = state.moveHistory.toMutableList()

        // If the round had already finished, revert the scoreboard point cleanly
        var s1 = state.scorePlayerOne
        var s2 = state.scorePlayerTwo
        var ties = state.scoreTies
        when (val res = state.result) {
            is GameResult.Win -> if (res.winner == Player.ONE) s1 = (s1 - 1).coerceAtLeast(0) else s2 = (s2 - 1).coerceAtLeast(0)
            is GameResult.Draw -> ties = (ties - 1).coerceAtLeast(0)
            is GameResult.InProgress -> Unit
        }

        if (state.mode == GameMode.ONE_PLAYER) {
            val lastIndex = history.removeAt(history.lastIndex)
            val lastPlayer = board[lastIndex]
            board[lastIndex] = null
            // If bot moved last and human moved right before, take back both so it's the child's turn
            if (lastPlayer == Player.TWO && history.isNotEmpty()) {
                val prevIndex = history.removeAt(history.lastIndex)
                board[prevIndex] = null
            }
        } else {
            val lastIndex = history.removeAt(history.lastIndex)
            board[lastIndex] = null
        }

        val nextTurn = if (history.isEmpty()) {
            state.starter
        } else {
            val lastPlacedPlayer = board[history.last()]
            lastPlacedPlayer?.opponent() ?: state.starter
        }

        if (state.soundEnabled) soundEngine.playUndo()

        _uiState.update {
            it.copy(
                board = board,
                currentTurn = nextTurn,
                result = GameResult.InProgress,
                moveHistory = history,
                hintCell = null,
                isBotThinking = false,
                scorePlayerOne = s1,
                scorePlayerTwo = s2,
                scoreTies = ties,
                lastPlacedCell = history.lastOrNull()
            )
        }

        if (state.result !is GameResult.InProgress && prefsLoaded) {
            viewModelScope.launch { prefsRepo.saveScores(s1, s2, ties) }
        }
        maybeScheduleBotTurn()
    }

    fun onHint() {
        val state = _uiState.value
        if (!state.canHint) return
        val suggested = TicTacToeEngine.suggestHint(state.board, state.currentTurn) ?: return
        if (state.soundEnabled) soundEngine.playHint()
        _uiState.update { it.copy(hintCell = suggested) }
    }

    fun onNewGame(playSound: Boolean = true) {
        botMoveJob?.cancel()
        val state = _uiState.value
        if (playSound && state.soundEnabled) soundEngine.playReset()
        _uiState.update {
            it.copy(
                board = List(9) { null },
                currentTurn = it.starter,
                result = GameResult.InProgress,
                moveHistory = emptyList(),
                hintCell = null,
                isBotThinking = false,
                lastPlacedCell = null
            )
        }
        maybeScheduleBotTurn()
    }

    fun onSelectMode(mode: GameMode) {
        if (_uiState.value.mode == mode) return
        if (_uiState.value.soundEnabled) soundEngine.playButton()
        botMoveJob?.cancel()
        _uiState.update {
            it.copy(
                mode = mode,
                board = List(9) { null },
                currentTurn = it.starter,
                result = GameResult.InProgress,
                moveHistory = emptyList(),
                hintCell = null,
                isBotThinking = false,
                lastPlacedCell = null
            )
        }
        viewModelScope.launch { prefsRepo.saveMode(mode) }
        maybeScheduleBotTurn()
    }

    fun onSelectDifficulty(difficulty: Difficulty) {
        if (_uiState.value.difficulty == difficulty) return
        if (_uiState.value.soundEnabled) soundEngine.playButton()
        _uiState.update { it.copy(difficulty = difficulty) }
        viewModelScope.launch { prefsRepo.saveDifficulty(difficulty) }
    }

    fun onSelectTheme(theme: AnimalTheme) {
        val changed = _uiState.value.theme != theme
        if (_uiState.value.soundEnabled && changed) {
            soundEngine.playThemeSwitch()
        } else if (_uiState.value.soundEnabled) {
            soundEngine.playButton()
        }
        _uiState.update { it.copy(theme = theme, showThemeSheet = false) }
        viewModelScope.launch { prefsRepo.saveTheme(theme) }
    }

    fun onNextThemeAndPlay() {
        val next = _uiState.value.theme.next()
        onSelectTheme(next)
        onNewGame(playSound = false)
    }

    fun onToggleSound() {
        val next = !_uiState.value.soundEnabled
        _uiState.update { it.copy(soundEnabled = next) }
        if (next) soundEngine.playButton()
        viewModelScope.launch { prefsRepo.saveSoundEnabled(next) }
    }

    fun onToggleHaptics() {
        val next = !_uiState.value.hapticsEnabled
        if (_uiState.value.soundEnabled) soundEngine.playButton()
        _uiState.update { it.copy(hapticsEnabled = next) }
        viewModelScope.launch { prefsRepo.saveHapticsEnabled(next) }
    }

    fun onSelectStarter(starter: Player) {
        if (_uiState.value.starter == starter) return
        if (_uiState.value.soundEnabled) soundEngine.playButton()
        botMoveJob?.cancel()
        _uiState.update {
            it.copy(
                starter = starter,
                board = List(9) { null },
                currentTurn = starter,
                result = GameResult.InProgress,
                moveHistory = emptyList(),
                hintCell = null,
                isBotThinking = false,
                lastPlacedCell = null
            )
        }
        viewModelScope.launch { prefsRepo.saveStarter(starter) }
        maybeScheduleBotTurn()
    }

    fun onResetScores() {
        if (_uiState.value.soundEnabled) soundEngine.playReset()
        _uiState.update {
            it.copy(scorePlayerOne = 0, scorePlayerTwo = 0, scoreTies = 0)
        }
        viewModelScope.launch { prefsRepo.saveScores(0, 0, 0) }
    }

    fun onOpenThemeSheet() {
        if (_uiState.value.soundEnabled) soundEngine.playButton()
        _uiState.update { it.copy(showThemeSheet = true) }
    }

    fun onDismissThemeSheet() {
        _uiState.update { it.copy(showThemeSheet = false) }
    }

    fun onOpenSettingsSheet() {
        if (_uiState.value.soundEnabled) soundEngine.playButton()
        _uiState.update { it.copy(showSettingsSheet = true) }
    }

    fun onDismissSettingsSheet() {
        _uiState.update { it.copy(showSettingsSheet = false) }
    }

    override fun onCleared() {
        super.onCleared()
        botMoveJob?.cancel()
        soundEngine.release()
    }
}
