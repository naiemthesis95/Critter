package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AnimalTheme
import com.example.model.GameResult
import com.example.model.Player
import com.example.ui.theme.CritterTheme

@Composable
fun GameBoard(
    board: List<Player?>,
    theme: AnimalTheme,
    currentTurn: Player,
    result: GameResult,
    hintCell: Int?,
    lastPlacedCell: Int?,
    interactionEnabled: Boolean,
    onCellTap: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = CritterTheme.palette
    val winningLine = (result as? GameResult.Win)?.winningLine.orEmpty()
    val boardShape = RoundedCornerShape(30.dp)

    // Animated strike-through sweep progress when someone wins
    val lineProgress = remember { Animatable(0f) }
    LaunchedEffect(result) {
        if (result is GameResult.Win) {
            lineProgress.snapTo(0f)
            lineProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
            )
        } else {
            lineProgress.snapTo(0f)
        }
    }

    // Outer tactile toy frame with chunky bottom lip
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .background(palette.boardFrameLip, boardShape)
            .padding(bottom = 8.dp)
            .background(palette.boardFrame, boardShape)
            .border(
                width = 3.dp,
                color = Color.White.copy(alpha = 0.45f),
                shape = boardShape
            )
            .padding(12.dp)
            .testTag("game_board")
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            for (row in 0 until 3) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (col in 0 until 3) {
                        val index = row * 3 + col
                        val occupant = board[index]
                        val isWinningCell = index in winningLine
                        val isHint = hintCell == index && occupant == null
                        val isLastPlaced = lastPlacedCell == index

                        BoardCell(
                            index = index,
                            row = row + 1,
                            col = col + 1,
                            occupant = occupant,
                            theme = theme,
                            currentTurn = currentTurn,
                            isWinningCell = isWinningCell,
                            isHint = isHint,
                            isLastPlaced = isLastPlaced,
                            dimmed = result is GameResult.Win && !isWinningCell && occupant != null,
                            enabled = interactionEnabled && occupant == null && result is GameResult.InProgress,
                            onClick = { onCellTap(index) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                        )
                    }
                }
            }
        }

        // Winning line sweep overlay
        if (result is GameResult.Win && winningLine.size == 3 && lineProgress.value > 0f) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val startIdx = winningLine.first()
                val endIdx = winningLine.last()
                val startCol = startIdx % 3
                val startRow = startIdx / 3
                val endCol = endIdx % 3
                val endRow = endIdx / 3

                val cellW = size.width / 3f
                val cellH = size.height / 3f
                val start = Offset(
                    x = (startCol + 0.5f) * cellW,
                    y = (startRow + 0.5f) * cellH
                )
                val target = Offset(
                    x = (endCol + 0.5f) * cellW,
                    y = (endRow + 0.5f) * cellH
                )
                val currentEnd = Offset(
                    x = start.x + (target.x - start.x) * lineProgress.value,
                    y = start.y + (target.y - start.y) * lineProgress.value
                )

                // Soft glowing halo
                drawLine(
                    color = Color.White.copy(alpha = 0.72f),
                    start = start,
                    end = currentEnd,
                    strokeWidth = 22.dp.toPx(),
                    cap = StrokeCap.Round
                )
                // Vibrant theme rainbow ribbon
                drawLine(
                    brush = Brush.linearGradient(
                        colors = palette.winLineColors,
                        start = start,
                        end = target
                    ),
                    start = start,
                    end = currentEnd,
                    strokeWidth = 12.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

@Composable
private fun BoardCell(
    index: Int,
    row: Int,
    col: Int,
    occupant: Player?,
    theme: AnimalTheme,
    currentTurn: Player,
    isWinningCell: Boolean,
    isHint: Boolean,
    isLastPlaced: Boolean,
    dimmed: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = CritterTheme.palette
    val cellShape = RoundedCornerShape(22.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.93f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "cellPressScale"
    )

    // Pop-in spring when animal is placed
    val tokenScale = remember { Animatable(if (occupant != null) 1f else 0f) }
    LaunchedEffect(occupant) {
        if (occupant != null) {
            tokenScale.snapTo(0.25f)
            tokenScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        } else {
            tokenScale.snapTo(0f)
        }
    }

    // Gentle bounce & wiggle for winning animal tokens
    val infinite = rememberInfiniteTransition(label = "cellIdle")
    val winBounce by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(420, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "winBounce"
    )
    val winTilt by infinite.animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(
            animation = tween(360, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "winTilt"
    )
    val hintPulse by infinite.animateFloat(
        initialValue = 0.86f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(550, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hintPulse"
    )

    val fillColor = when {
        isWinningCell && occupant == Player.ONE -> palette.p1Soft
        isWinningCell && occupant == Player.TWO -> palette.p2Soft
        isHint -> palette.cellHintFill
        occupant == Player.ONE -> palette.p1Soft.copy(alpha = 0.55f)
        occupant == Player.TWO -> palette.p2Soft.copy(alpha = 0.55f)
        else -> palette.cellFill
    }

    val lipColor = when {
        isWinningCell && occupant == Player.ONE -> palette.p1Color.copy(alpha = 0.45f)
        isWinningCell && occupant == Player.TWO -> palette.p2Color.copy(alpha = 0.45f)
        isHint -> palette.cellHintBorder.copy(alpha = 0.55f)
        else -> palette.cellLip
    }

    val borderColor = when {
        isWinningCell && occupant == Player.ONE -> palette.p1Color
        isWinningCell && occupant == Player.TWO -> palette.p2Color
        isHint -> palette.cellHintBorder
        isLastPlaced && occupant == Player.ONE -> palette.p1Color.copy(alpha = 0.45f)
        isLastPlaced && occupant == Player.TWO -> palette.p2Color.copy(alpha = 0.45f)
        else -> Color.Transparent
    }

    val cellDescription = if (occupant == null) {
        stringResource(R.string.cd_cell_empty, row, col, theme.shortNameFor(currentTurn))
    } else {
        stringResource(R.string.cd_cell_filled, row, col, theme.shortNameFor(occupant))
    }

    Box(
        modifier = modifier
            .scale(pressScale)
            .background(lipColor, cellShape)
            .padding(bottom = if (isPressed && enabled) 2.dp else 5.dp)
            .clip(cellShape)
            .background(fillColor, cellShape)
            .border(
                width = if (borderColor != Color.Transparent) 3.dp else 0.dp,
                color = borderColor,
                shape = cellShape
            )
            .semantics { contentDescription = cellDescription }
            .testTag("board_cell_$index")
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = palette.primary),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        if (occupant != null) {
            AnimalAvatar(
                kind = theme.animalFor(occupant),
                isCelebrating = isWinningCell,
                modifier = Modifier
                    .fillMaxSize(0.84f)
                    .graphicsLayer {
                        val s = tokenScale.value * (if (isWinningCell) winBounce else 1f)
                        scaleX = s
                        scaleY = s
                        rotationZ = if (isWinningCell) winTilt else 0f
                        alpha = if (dimmed) 0.58f else 1f
                    }
            )
        } else if (isHint) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = palette.cellHintBorder,
                modifier = Modifier
                    .size(34.dp)
                    .scale(hintPulse)
            )
        }
    }
}
