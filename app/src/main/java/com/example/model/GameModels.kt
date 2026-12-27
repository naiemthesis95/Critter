package com.example.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.example.R

enum class Player {
    ONE,
    TWO;

    fun opponent(): Player = if (this == ONE) TWO else ONE
}

enum class GameMode {
    ONE_PLAYER,
    TWO_PLAYERS
}

enum class Difficulty(
    @StringRes val shortLabelRes: Int,
    @StringRes val nickLabelRes: Int
) {
    EASY(R.string.difficulty_easy, R.string.difficulty_label_easy),
    MEDIUM(R.string.difficulty_medium, R.string.difficulty_label_medium),
    HARD(R.string.difficulty_hard, R.string.difficulty_label_hard)
}

enum class AnimalKind {
    LION,
    ELEPHANT,
    OCTOPUS,
    TURTLE,
    PIG,
    CHICK,
    FOX,
    FROG
}

enum class AnimalTheme(
    val id: String,
    @StringRes val nameRes: Int,
    @DrawableRes val bannerRes: Int,
    val playerOneAnimal: AnimalKind,
    val playerOneName: String,
    val playerTwoAnimal: AnimalKind,
    val playerTwoName: String
) {
    SAFARI(
        id = "safari",
        nameRes = R.string.theme_safari_name,
        bannerRes = R.drawable.img_safari_theme_1798378603518,
        playerOneAnimal = AnimalKind.LION,
        playerOneName = "Leo Lion",
        playerTwoAnimal = AnimalKind.ELEPHANT,
        playerTwoName = "Ellie"
    ),
    OCEAN(
        id = "ocean",
        nameRes = R.string.theme_ocean_name,
        bannerRes = R.drawable.img_ocean_theme_1798378602552,
        playerOneAnimal = AnimalKind.OCTOPUS,
        playerOneName = "Ollie Octo",
        playerTwoAnimal = AnimalKind.TURTLE,
        playerTwoName = "Tilly"
    ),
    FARM(
        id = "farm",
        nameRes = R.string.theme_farm_name,
        bannerRes = R.drawable.img_farm_theme_1798378602609,
        playerOneAnimal = AnimalKind.PIG,
        playerOneName = "Pippa Pig",
        playerTwoAnimal = AnimalKind.CHICK,
        playerTwoName = "Sunny"
    ),
    FOREST(
        id = "forest",
        nameRes = R.string.theme_forest_name,
        bannerRes = R.drawable.img_forest_theme_1798378603693,
        playerOneAnimal = AnimalKind.FOX,
        playerOneName = "Foxy",
        playerTwoAnimal = AnimalKind.FROG,
        playerTwoName = "Finn Frog"
    );

    fun animalFor(player: Player): AnimalKind =
        if (player == Player.ONE) playerOneAnimal else playerTwoAnimal

    fun shortNameFor(player: Player): String =
        if (player == Player.ONE) playerOneName else playerTwoName

    fun next(): AnimalTheme {
        val all = entries
        return all[(ordinal + 1) % all.size]
    }

    companion object {
        fun fromId(id: String?): AnimalTheme =
            entries.firstOrNull { it.id == id } ?: SAFARI
    }
}

sealed interface GameResult {
    data object InProgress : GameResult
    data class Win(val winner: Player, val winningLine: List<Int>) : GameResult
    data object Draw : GameResult
}

@Immutable
data class GameUiState(
    val board: List<Player?> = List(9) { null },
    val currentTurn: Player = Player.ONE,
    val starter: Player = Player.ONE,
    val mode: GameMode = GameMode.ONE_PLAYER,
    val difficulty: Difficulty = Difficulty.EASY,
    val theme: AnimalTheme = AnimalTheme.SAFARI,
    val result: GameResult = GameResult.InProgress,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val scorePlayerOne: Int = 0,
    val scorePlayerTwo: Int = 0,
    val scoreTies: Int = 0,
    val moveHistory: List<Int> = emptyList(),
    val hintCell: Int? = null,
    val isBotThinking: Boolean = false,
    val showThemeSheet: Boolean = false,
    val showSettingsSheet: Boolean = false,
    val celebrationId: Int = 0,
    val lastPlacedCell: Int? = null
) {
    val canUndo: Boolean
        get() = moveHistory.isNotEmpty() && !isBotThinking

    val canHint: Boolean
        get() = result is GameResult.InProgress && !isBotThinking &&
            !(mode == GameMode.ONE_PLAYER && currentTurn == Player.TWO)
}
