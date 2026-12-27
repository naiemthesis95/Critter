package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AnimalTheme
import com.example.model.Difficulty
import com.example.model.GameMode
import com.example.model.Player
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.gamePrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "critter_grid_prefs"
)

data class SavedGamePrefs(
    val theme: AnimalTheme = AnimalTheme.SAFARI,
    val mode: GameMode = GameMode.ONE_PLAYER,
    val difficulty: Difficulty = Difficulty.EASY,
    val starter: Player = Player.ONE,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val scorePlayerOne: Int = 0,
    val scorePlayerTwo: Int = 0,
    val scoreTies: Int = 0
)

class GamePreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME = stringPreferencesKey("theme_id")
        val MODE = stringPreferencesKey("game_mode")
        val DIFFICULTY = stringPreferencesKey("difficulty")
        val STARTER = stringPreferencesKey("starter_player")
        val SOUND = booleanPreferencesKey("sound_enabled")
        val HAPTICS = booleanPreferencesKey("haptics_enabled")
        val SCORE_ONE = intPreferencesKey("score_player_one")
        val SCORE_TWO = intPreferencesKey("score_player_two")
        val SCORE_TIES = intPreferencesKey("score_ties")
    }

    val prefsFlow: Flow<SavedGamePrefs> = context.gamePrefsDataStore.data.map { prefs ->
        SavedGamePrefs(
            theme = AnimalTheme.fromId(prefs[Keys.THEME]),
            mode = prefs[Keys.MODE]?.let { runCatching { GameMode.valueOf(it) }.getOrNull() }
                ?: GameMode.ONE_PLAYER,
            difficulty = prefs[Keys.DIFFICULTY]?.let { runCatching { Difficulty.valueOf(it) }.getOrNull() }
                ?: Difficulty.EASY,
            starter = prefs[Keys.STARTER]?.let { runCatching { Player.valueOf(it) }.getOrNull() }
                ?: Player.ONE,
            soundEnabled = prefs[Keys.SOUND] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS] ?: true,
            scorePlayerOne = prefs[Keys.SCORE_ONE] ?: 0,
            scorePlayerTwo = prefs[Keys.SCORE_TWO] ?: 0,
            scoreTies = prefs[Keys.SCORE_TIES] ?: 0
        )
    }

    suspend fun saveTheme(theme: AnimalTheme) {
        context.gamePrefsDataStore.edit { it[Keys.THEME] = theme.id }
    }

    suspend fun saveMode(mode: GameMode) {
        context.gamePrefsDataStore.edit { it[Keys.MODE] = mode.name }
    }

    suspend fun saveDifficulty(difficulty: Difficulty) {
        context.gamePrefsDataStore.edit { it[Keys.DIFFICULTY] = difficulty.name }
    }

    suspend fun saveStarter(starter: Player) {
        context.gamePrefsDataStore.edit { it[Keys.STARTER] = starter.name }
    }

    suspend fun saveSoundEnabled(enabled: Boolean) {
        context.gamePrefsDataStore.edit { it[Keys.SOUND] = enabled }
    }

    suspend fun saveHapticsEnabled(enabled: Boolean) {
        context.gamePrefsDataStore.edit { it[Keys.HAPTICS] = enabled }
    }

    suspend fun saveScores(playerOne: Int, playerTwo: Int, ties: Int) {
        context.gamePrefsDataStore.edit {
            it[Keys.SCORE_ONE] = playerOne
            it[Keys.SCORE_TWO] = playerTwo
            it[Keys.SCORE_TIES] = ties
        }
    }
}
