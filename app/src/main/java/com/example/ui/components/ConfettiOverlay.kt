package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiPiece(
    val xFraction: Float,
    val startYFraction: Float,
    val speed: Float,
    val swayAmp: Float,
    val swayFreq: Float,
    val sizeDp: Float,
    val rotationSpeed: Float,
    val initialRotation: Float,
    val colorIndex: Int,
    val shapeType: Int // 0 = circle, 1 = pill ribbon, 2 = star
)

@Composable
fun ConfettiOverlay(
    triggerId: Int,
    colors: List<Color>,
    modifier: Modifier = Modifier
) {
    if (triggerId <= 0 || colors.isEmpty()) return

    val progress = remember(triggerId) { Animatable(0f) }
    val pieces = remember(triggerId) {
        val rng = Random(triggerId * 7919)
        List(44) {
            ConfettiPiece(
                xFraction = rng.nextFloat(),
                startYFraction = -0.05f - rng.nextFloat() * 0.35f,
                speed = 0.85f + rng.nextFloat() * 0.75f,
                swayAmp = 16f + rng.nextFloat() * 34f,
                swayFreq = 2f + rng.nextFloat() * 3f,
                sizeDp = 9f + rng.nextFloat() * 9f,
                rotationSpeed = (if (rng.nextBoolean()) 1 else -1) * (180f + rng.nextFloat() * 240f),
                initialRotation = rng.nextFloat() * 360f,
                colorIndex = rng.nextInt(colors.size),
                shapeType = rng.nextInt(3)
            )
        }
    }

    LaunchedEffect(triggerId) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 2200, easing = LinearEasing)
        )
    }

    if (progress.value >= 1f) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val t = progress.value
        val fadeAlpha = if (t > 0.72f) ((1f - t) / 0.28f).coerceIn(0f, 1f) else 1f
        val density = this.density

        for (piece in pieces) {
            val baseX = piece.xFraction * size.width
            val sway = sin(t * piece.swayFreq * PI.toFloat()) * piece.swayAmp * density
            val x = baseX + sway
            val y = (piece.startYFraction + t * 1.38f * piece.speed) * size.height
            if (y < -40f || y > size.height + 40f) continue

            val s = piece.sizeDp * density
            val angle = piece.initialRotation + piece.rotationSpeed * t
            val color = colors[piece.colorIndex % colors.size].copy(alpha = fadeAlpha)

            rotate(degrees = angle, pivot = Offset(x, y)) {
                when (piece.shapeType) {
                    0 -> drawCircle(color = color, radius = s * 0.45f, center = Offset(x, y))
                    1 -> drawRoundRect(
                        color = color,
                        topLeft = Offset(x - s * 0.65f, y - s * 0.28f),
                        size = Size(s * 1.3f, s * 0.56f),
                        cornerRadius = CornerRadius(s * 0.25f, s * 0.25f)
                    )
                    else -> {
                        val path = starPath(x, y, s * 0.62f, s * 0.28f)
                        drawPath(path = path, color = color)
                    }
                }
            }
        }
    }
}

private fun starPath(cx: Float, cy: Float, outerR: Float, innerR: Float): Path {
    val path = Path()
    val points = 5
    for (i in 0 until points * 2) {
        val r = if (i % 2 == 0) outerR else innerR
        val angle = (i * PI / points) - PI / 2.0
        val px = cx + (cos(angle) * r).toFloat()
        val py = cy + (sin(angle) * r).toFloat()
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    path.close()
    return path
}
