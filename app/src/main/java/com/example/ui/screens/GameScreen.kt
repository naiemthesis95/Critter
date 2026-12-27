package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import coil.compose.AsyncImage
import com.example.R
import com.example.model.Difficulty
import com.example.model.GameMode
import com.example.model.GameResult
import com.example.model.GameUiState
import com.example.model.Player
import com.example.ui.components.AnimalAvatar
import com.example.ui.components.ConfettiOverlay
import com.example.ui.components.GameBoard
import com.example.ui.components.SettingsSheet
import com.example.ui.components.ThemePickerSheet
import com.example.ui.theme.CritterTheme

@Composable
fun GameScreen(
    state: GameUiState,
    onCellTap: (Int) -> Unit,
    onUndo: () -> Unit,
    onHint: () -> Unit,
    onNewGame: () -> Unit,
    onSelectMode: (GameMode) -> Unit,
    onSelectDifficulty: (Difficulty) -> Unit,
    onSelectTheme: (com.example.model.AnimalTheme) -> Unit,
    onNextThemeAndPlay: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    onSelectStarter: (Player) -> Unit,
    onResetScores: () -> Unit,
    onOpenThemeSheet: () -> Unit,
    onDismissThemeSheet: () -> Unit,
    onOpenSettingsSheet: () -> Unit,
    onDismissSettingsSheet: () -> Unit
) {
    val palette = CritterTheme.palette
    val haptics = LocalHapticFeedback.current
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(state.theme.bannerRes)
    } else {
        null
    }

    val handleCellTap: (Int) -> Unit = { idx ->
        if (state.hapticsEnabled && state.board[idx] == null && state.result is GameResult.InProgress) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        onCellTap(idx)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(palette.bgTop, palette.bgBottom)
                )
            )
    ) {
        // Soft scenic generated storybook world artwork behind the stage
        AsyncImage(
            model = state.theme.bannerRes,
            contentDescription = null,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.32f)
        )

        // Subtle readability vignette
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            palette.bgTop.copy(alpha = 0.55f),
                            palette.bgTop.copy(alpha = 0.18f),
                            palette.bgBottom.copy(alpha = 0.65f)
                        )
                    )
                )
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            val availableWidth = maxWidth
            val availableHeight = maxHeight
            val isWide = availableWidth >= 680.dp

            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically)
                    ) {
                        TopHeaderBar(
                            state = state,
                            onOpenThemeSheet = onOpenThemeSheet,
                            onToggleSound = onToggleSound,
                            onOpenSettingsSheet = onOpenSettingsSheet
                        )
                        ModeAndDifficultyControls(
                            state = state,
                            onSelectMode = onSelectMode,
                            onSelectDifficulty = onSelectDifficulty
                        )
                        ScoreboardRow(state = state)
                        TurnOrResultBanner(
                            state = state,
                            onPlayAgain = onNewGame,
                            onNextWorld = onNextThemeAndPlay
                        )
                        ActionButtonsRow(
                            state = state,
                            onUndo = onUndo,
                            onHint = onHint,
                            onNewGame = onNewGame
                        )
                    }

                    val boardSize = min(availableHeight - 24.dp, availableWidth * 0.48f).coerceAtLeast(240.dp)
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        GameBoard(
                            board = state.board,
                            theme = state.theme,
                            currentTurn = state.currentTurn,
                            result = state.result,
                            hintCell = state.hintCell,
                            lastPlacedCell = state.lastPlacedCell,
                            interactionEnabled = !state.isBotThinking,
                            onCellTap = handleCellTap,
                            modifier = Modifier.size(boardSize)
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 560.dp)
                        .align(Alignment.Center)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TopHeaderBar(
                        state = state,
                        onOpenThemeSheet = onOpenThemeSheet,
                        onToggleSound = onToggleSound,
                        onOpenSettingsSheet = onOpenSettingsSheet
                    )

                    ModeAndDifficultyControls(
                        state = state,
                        onSelectMode = onSelectMode,
                        onSelectDifficulty = onSelectDifficulty
                    )

                    ScoreboardRow(state = state)

                    // Hero 3x3 board scaled comfortably inside available width & height
                    val boardSide = min(availableWidth - 8.dp, 380.dp)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        GameBoard(
                            board = state.board,
                            theme = state.theme,
                            currentTurn = state.currentTurn,
                            result = state.result,
                            hintCell = state.hintCell,
                            lastPlacedCell = state.lastPlacedCell,
                            interactionEnabled = !state.isBotThinking,
                            onCellTap = handleCellTap,
                            modifier = Modifier.size(boardSide)
                        )
                    }

                    TurnOrResultBanner(
                        state = state,
                        onPlayAgain = onNewGame,
                        onNextWorld = onNextThemeAndPlay
                    )

                    ActionButtonsRow(
                        state = state,
                        onUndo = onUndo,
                        onHint = onHint,
                        onNewGame = onNewGame
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }

        // Celebratory confetti overlay across the entire screen on victory
        ConfettiOverlay(
            triggerId = state.celebrationId,
            colors = palette.confettiColors,
            modifier = Modifier.fillMaxSize()
        )
    }

    if (state.showThemeSheet) {
        ThemePickerSheet(
            selectedTheme = state.theme,
            onSelectTheme = onSelectTheme,
            onDismiss = onDismissThemeSheet
        )
    }

    if (state.showSettingsSheet) {
        SettingsSheet(
            theme = state.theme,
            soundEnabled = state.soundEnabled,
            hapticsEnabled = state.hapticsEnabled,
            starter = state.starter,
            onToggleSound = onToggleSound,
            onToggleHaptics = onToggleHaptics,
            onSelectStarter = onSelectStarter,
            onResetScores = onResetScores,
            onDismiss = onDismissSettingsSheet
        )
    }
}

@Composable
private fun TopHeaderBar(
    state: GameUiState,
    onOpenThemeSheet: () -> Unit,
    onToggleSound: () -> Unit,
    onOpenSettingsSheet: () -> Unit
) {
    val palette = CritterTheme.palette
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Theme world selector pill
        val chipShape = RoundedCornerShape(24.dp)
        Row(
            modifier = Modifier
                .background(palette.surfaceCardLip, chipShape)
                .padding(bottom = 3.dp)
                .clip(chipShape)
                .background(palette.surfaceCard)
                .border(2.dp, Color.White, chipShape)
                .clickable(
                    interactionSource = null,
                    indication = ripple(bounded = true, color = palette.primary),
                    onClick = onOpenThemeSheet
                )
                .padding(start = 8.dp, end = 14.dp, top = 6.dp, bottom = 6.dp)
                .testTag("theme_picker_button"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(palette.p1Soft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Palette,
                    contentDescription = stringResource(R.string.cd_theme_picker),
                    tint = palette.p1Color,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary,
                    maxLines = 1
                )
                Text(
                    text = stringResource(state.theme.nameRes),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary,
                    maxLines = 1
                )
            }
        }

        // Right-side Sound & Settings circular buttons (preserving 48dp+ touch targets)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .background(palette.surfaceCardLip, CircleShape)
                    .padding(bottom = 3.dp)
                    .clip(CircleShape)
                    .background(palette.surfaceCard)
                    .border(2.dp, Color.White, CircleShape)
            ) {
                IconButton(
                    onClick = onToggleSound,
                    modifier = Modifier.testTag("sound_toggle_button")
                ) {
                    Icon(
                        imageVector = if (state.soundEnabled) {
                            Icons.AutoMirrored.Rounded.VolumeUp
                        } else {
                            Icons.AutoMirrored.Rounded.VolumeOff
                        },
                        contentDescription = stringResource(
                            if (state.soundEnabled) R.string.cd_sound_on else R.string.cd_sound_off
                        ),
                        tint = if (state.soundEnabled) palette.primary else palette.textSecondary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .background(palette.surfaceCardLip, CircleShape)
                    .padding(bottom = 3.dp)
                    .clip(CircleShape)
                    .background(palette.surfaceCard)
                    .border(2.dp, Color.White, CircleShape)
            ) {
                IconButton(
                    onClick = onOpenSettingsSheet,
                    modifier = Modifier.testTag("settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = stringResource(R.string.cd_settings),
                        tint = palette.textPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ModeAndDifficultyControls(
    state: GameUiState,
    onSelectMode: (GameMode) -> Unit,
    onSelectDifficulty: (Difficulty) -> Unit
) {
    val palette = CritterTheme.palette
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Segmented chunky mode switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(palette.surfaceCard.copy(alpha = 0.85f))
                .border(1.5.dp, Color.White, RoundedCornerShape(22.dp))
                .padding(5.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SegmentedPill(
                label = stringResource(R.string.mode_one_player),
                icon = Icons.Rounded.Person,
                selected = state.mode == GameMode.ONE_PLAYER,
                selectedColor = palette.primary,
                onClick = { onSelectMode(GameMode.ONE_PLAYER) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("mode_one_player_button")
            )
            SegmentedPill(
                label = stringResource(R.string.mode_two_players),
                icon = Icons.Rounded.Group,
                selected = state.mode == GameMode.TWO_PLAYERS,
                selectedColor = palette.secondary,
                onClick = { onSelectMode(GameMode.TWO_PLAYERS) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("mode_two_players_button")
            )
        }

        // Difficulty row only for 1 Player mode
        AnimatedVisibility(
            visible = state.mode == GameMode.ONE_PLAYER,
            enter = fadeIn(tween(200)) + scaleIn(initialScale = 0.94f),
            exit = fadeOut(tween(150))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Difficulty.entries.forEach { diff ->
                    val selected = state.difficulty == diff
                    val chipShape = RoundedCornerShape(18.dp)
                    val bg by animateColorAsState(
                        targetValue = if (selected) palette.accentContainer else palette.surfaceCard.copy(alpha = 0.8f),
                        label = "diffBg"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(chipShape)
                            .background(bg)
                            .border(
                                width = if (selected) 2.5.dp else 1.5.dp,
                                color = if (selected) palette.accent else palette.surfaceCardLip,
                                shape = chipShape
                            )
                            .clickable(
                                interactionSource = null,
                                indication = ripple(bounded = true, color = palette.accent),
                                onClick = { onSelectDifficulty(diff) }
                            )
                            .testTag("difficulty_${diff.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(diff.shortLabelRes),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) palette.onAccentContainer else palette.textSecondary,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SegmentedPill(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    selectedColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = CritterTheme.palette
    val shape = RoundedCornerShape(18.dp)
    val bg by animateColorAsState(
        targetValue = if (selected) selectedColor else Color.Transparent,
        label = "segBg"
    )
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(shape)
            .background(bg)
            .clickable(
                interactionSource = null,
                indication = ripple(bounded = true),
                onClick = onClick
            )
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) Color.White else palette.textSecondary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) Color.White else palette.textPrimary,
            maxLines = 1
        )
    }
}

@Composable
private fun ScoreboardRow(state: GameUiState) {
    val palette = CritterTheme.palette
    val p1Active = state.result is GameResult.InProgress && state.currentTurn == Player.ONE
    val p2Active = state.result is GameResult.InProgress && state.currentTurn == Player.TWO

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PlayerScoreCard(
            name = state.theme.shortNameFor(Player.ONE),
            score = state.scorePlayerOne,
            animal = state.theme.playerOneAnimal,
            accentColor = palette.p1Color,
            softColor = palette.p1Soft,
            isActive = p1Active,
            isWinner = (state.result as? GameResult.Win)?.winner == Player.ONE,
            modifier = Modifier
                .weight(1.25f)
                .testTag("score_player_one")
        )

        // Ties star badge
        val tieShape = RoundedCornerShape(22.dp)
        Column(
            modifier = Modifier
                .weight(0.75f)
                .background(palette.surfaceCardLip, tieShape)
                .padding(bottom = 3.dp)
                .clip(tieShape)
                .background(palette.surfaceCard)
                .border(1.5.dp, Color.White, tieShape)
                .padding(vertical = 8.dp, horizontal = 4.dp)
                .testTag("score_ties"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = null,
                tint = Color(0xFFF59E0B),
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = state.scoreTies.toString(),
                style = MaterialTheme.typography.titleLarge,
                color = palette.textPrimary
            )
            Text(
                text = stringResource(R.string.score_ties),
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary,
                maxLines = 1
            )
        }

        PlayerScoreCard(
            name = if (state.mode == GameMode.ONE_PLAYER) {
                state.theme.shortNameFor(Player.TWO) + stringResource(R.string.player_bot_suffix)
            } else {
                state.theme.shortNameFor(Player.TWO)
            },
            score = state.scorePlayerTwo,
            animal = state.theme.playerTwoAnimal,
            accentColor = palette.p2Color,
            softColor = palette.p2Soft,
            isActive = p2Active,
            isWinner = (state.result as? GameResult.Win)?.winner == Player.TWO,
            modifier = Modifier
                .weight(1.25f)
                .testTag("score_player_two")
        )
    }
}

@Composable
private fun PlayerScoreCard(
    name: String,
    score: Int,
    animal: com.example.model.AnimalKind,
    accentColor: Color,
    softColor: Color,
    isActive: Boolean,
    isWinner: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = CritterTheme.palette
    val cardShape = RoundedCornerShape(22.dp)
    val infinite = rememberInfiniteTransition(label = "activeGlow")
    val pulse by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.045f,
        animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
        label = "scorePulse"
    )

    Row(
        modifier = modifier
            .scale(if (isActive || isWinner) pulse else 1f)
            .background(if (isActive || isWinner) accentColor.copy(alpha = 0.55f) else palette.surfaceCardLip, cardShape)
            .padding(bottom = 4.dp)
            .clip(cardShape)
            .background(if (isActive || isWinner) softColor else palette.surfaceCard)
            .border(
                width = if (isActive || isWinner) 2.5.dp else 1.5.dp,
                color = if (isActive || isWinner) accentColor else Color.White,
                shape = cardShape
            )
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Color.White)
                .padding(2.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimalAvatar(
                kind = animal,
                isCelebrating = isWinner,
                modifier = Modifier.fillMaxSize()
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = name,
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = score.toString(),
                style = MaterialTheme.typography.headlineMedium,
                color = accentColor,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun TurnOrResultBanner(
    state: GameUiState,
    onPlayAgain: () -> Unit,
    onNextWorld: () -> Unit
) {
    val palette = CritterTheme.palette

    when (val result = state.result) {
        is GameResult.InProgress -> {
            val activeAnimal = state.theme.animalFor(state.currentTurn)
            val activeName = state.theme.shortNameFor(state.currentTurn)
            val accent = if (state.currentTurn == Player.ONE) palette.p1Color else palette.p2Color
            val statusText = if (state.isBotThinking) {
                stringResource(R.string.status_bot_thinking, activeName)
            } else {
                stringResource(R.string.status_your_turn, activeName)
            }
            val shape = RoundedCornerShape(22.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.surfaceCardLip, shape)
                    .padding(bottom = 3.dp)
                    .clip(shape)
                    .background(palette.surfaceCard.copy(alpha = 0.96f))
                    .border(2.dp, accent.copy(alpha = 0.55f), shape)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .testTag("turn_status_banner"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                AnimalAvatar(
                    kind = activeAnimal,
                    modifier = Modifier.size(30.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary,
                    maxLines = 1
                )
            }
        }

        is GameResult.Win -> {
            val winnerName = state.theme.shortNameFor(result.winner)
            val title = if (state.mode == GameMode.ONE_PLAYER && result.winner == Player.ONE) {
                stringResource(R.string.status_you_win)
            } else {
                stringResource(R.string.status_player_wins, winnerName)
            }
            val accent = if (result.winner == Player.ONE) palette.p1Color else palette.p2Color
            val soft = if (result.winner == Player.ONE) palette.p1Soft else palette.p2Soft

            AnimatedVisibility(
                visible = true,
                enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + slideInVertically { it / 2 }
            ) {
                ResultCelebrationCard(
                    title = title,
                    subtitle = stringResource(R.string.status_win_subtitle),
                    accentColor = accent,
                    softColor = soft,
                    winnerAnimal = state.theme.animalFor(result.winner),
                    onPlayAgain = onPlayAgain,
                    onNextWorld = onNextWorld
                )
            }
        }

        is GameResult.Draw -> {
            ResultCelebrationCard(
                title = stringResource(R.string.status_draw),
                subtitle = stringResource(R.string.status_draw_subtitle),
                accentColor = palette.accent,
                softColor = palette.accentContainer,
                winnerAnimal = null,
                onPlayAgain = onPlayAgain,
                onNextWorld = onNextWorld
            )
        }
    }
}

@Composable
private fun ResultCelebrationCard(
    title: String,
    subtitle: String,
    accentColor: Color,
    softColor: Color,
    winnerAnimal: com.example.model.AnimalKind?,
    onPlayAgain: () -> Unit,
    onNextWorld: () -> Unit
) {
    val palette = CritterTheme.palette
    val shape = RoundedCornerShape(26.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(accentColor.copy(alpha = 0.65f), shape)
            .padding(bottom = 5.dp)
            .clip(shape)
            .background(softColor)
            .border(2.5.dp, accentColor, shape)
            .padding(14.dp)
            .testTag("result_banner"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (winnerAnimal != null) {
                AnimalAvatar(
                    kind = winnerAnimal,
                    isCelebrating = true,
                    modifier = Modifier.size(46.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(40.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.textPrimary,
                    textAlign = TextAlign.Start
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ChunkyButton(
                label = stringResource(R.string.action_play_again),
                icon = Icons.Rounded.Refresh,
                fillColor = palette.primary,
                lipColor = palette.primaryLip,
                contentColor = Color.White,
                onClick = onPlayAgain,
                modifier = Modifier
                    .weight(1.25f)
                    .testTag("play_again_button")
            )
            ChunkyButton(
                label = stringResource(R.string.action_try_world),
                icon = Icons.Rounded.Palette,
                fillColor = palette.surfaceCard,
                lipColor = palette.surfaceCardLip,
                contentColor = palette.textPrimary,
                onClick = onNextWorld,
                modifier = Modifier
                    .weight(1f)
                    .testTag("next_world_button")
            )
        }
    }
}

@Composable
private fun ActionButtonsRow(
    state: GameUiState,
    onUndo: () -> Unit,
    onHint: () -> Unit,
    onNewGame: () -> Unit
) {
    val palette = CritterTheme.palette
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ChunkyButton(
            label = stringResource(R.string.action_undo),
            icon = Icons.AutoMirrored.Rounded.Undo,
            fillColor = palette.surfaceCard,
            lipColor = palette.surfaceCardLip,
            contentColor = palette.textPrimary,
            enabled = state.canUndo,
            onClick = onUndo,
            modifier = Modifier
                .weight(1f)
                .testTag("undo_button")
        )
        ChunkyButton(
            label = stringResource(R.string.action_hint),
            icon = Icons.Rounded.AutoAwesome,
            fillColor = palette.cellHintFill,
            lipColor = palette.cellHintBorder.copy(alpha = 0.55f),
            contentColor = palette.textPrimary,
            enabled = state.canHint,
            onClick = onHint,
            modifier = Modifier
                .weight(1f)
                .testTag("hint_button")
        )
        ChunkyButton(
            label = stringResource(R.string.action_new_game),
            icon = Icons.Rounded.Refresh,
            fillColor = palette.secondary,
            lipColor = palette.secondaryLip,
            contentColor = Color.White,
            onClick = onNewGame,
            modifier = Modifier
                .weight(1.25f)
                .testTag("new_game_button")
        )
    }
}

@Composable
private fun ChunkyButton(
    label: String,
    icon: ImageVector,
    fillColor: Color,
    lipColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val shape = RoundedCornerShape(20.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    Box(
        modifier = modifier
            .height(52.dp)
            .alpha(if (enabled) 1f else 0.48f)
            .background(lipColor, shape)
            .padding(bottom = if (pressed && enabled) 1.dp else 4.dp)
            .clip(shape)
            .background(fillColor, shape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(bounded = true),
                onClick = onClick
            )
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
