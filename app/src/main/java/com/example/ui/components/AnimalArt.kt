package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.model.AnimalKind
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val InkDark = Color(0xFF3A2622)
private val BlushPink = Color(0xFFFF8BA7)

/**
 * Renders adorable, crisp, infinitely scalable storybook animal characters in Jetpack Compose Canvas.
 */
@Composable
fun AnimalAvatar(
    kind: AnimalKind,
    modifier: Modifier = Modifier,
    isCelebrating: Boolean = false
) {
    Canvas(modifier = modifier) {
        val u = size.minDimension
        val cx = size.width / 2f
        val cy = size.height / 2f
        when (kind) {
            AnimalKind.LION -> drawLion(cx, cy, u, isCelebrating)
            AnimalKind.ELEPHANT -> drawElephant(cx, cy, u, isCelebrating)
            AnimalKind.OCTOPUS -> drawOctopus(cx, cy, u, isCelebrating)
            AnimalKind.TURTLE -> drawTurtle(cx, cy, u, isCelebrating)
            AnimalKind.PIG -> drawPig(cx, cy, u, isCelebrating)
            AnimalKind.CHICK -> drawChick(cx, cy, u, isCelebrating)
            AnimalKind.FOX -> drawFox(cx, cy, u, isCelebrating)
            AnimalKind.FROG -> drawFrog(cx, cy, u, isCelebrating)
        }
    }
}

private fun DrawScope.drawHappyEye(x: Float, y: Float, r: Float, isCelebrating: Boolean) {
    if (isCelebrating) {
        val arcPath = Path().apply {
            moveTo(x - r * 1.15f, y + r * 0.2f)
            quadraticTo(x, y - r * 1.35f, x + r * 1.15f, y + r * 0.2f)
        }
        drawPath(
            path = arcPath,
            color = InkDark,
            style = Stroke(width = r * 0.55f, cap = StrokeCap.Round)
        )
    } else {
        drawCircle(color = InkDark, radius = r, center = Offset(x, y))
        drawCircle(color = Color.White, radius = r * 0.36f, center = Offset(x - r * 0.28f, y - r * 0.28f))
    }
}

private fun DrawScope.drawBlush(cx: Float, cy: Float, spreadX: Float, r: Float) {
    drawOval(
        color = BlushPink.copy(alpha = 0.65f),
        topLeft = Offset(cx - spreadX - r * 1.2f, cy - r * 0.7f),
        size = Size(r * 2.4f, r * 1.4f)
    )
    drawOval(
        color = BlushPink.copy(alpha = 0.65f),
        topLeft = Offset(cx + spreadX - r * 1.2f, cy - r * 0.7f),
        size = Size(r * 2.4f, r * 1.4f)
    )
}

private fun DrawScope.drawLion(cx: Float, cy: Float, u: Float, celebrating: Boolean) {
    val maneOuter = Color(0xFFD97706)
    val maneInner = Color(0xFFF59E0B)
    val faceGold = Color(0xFFFCD34D)
    val muzzleCream = Color(0xFFFFF7DB)
    val earInner = Color(0xFFF59E0B)

    // Fluffy mane petals
    val petalCount = 12
    for (i in 0 until petalCount) {
        val angle = (i * 2.0 * PI / petalCount)
        val px = cx + (cos(angle) * u * 0.31f).toFloat()
        val py = cy + (sin(angle) * u * 0.31f).toFloat()
        drawCircle(color = maneOuter, radius = u * 0.165f, center = Offset(px, py))
    }
    drawCircle(color = maneInner, radius = u * 0.37f, center = Offset(cx, cy))

    // Cute ears
    val earY = cy - u * 0.23f
    drawCircle(color = maneOuter, radius = u * 0.115f, center = Offset(cx - u * 0.21f, earY))
    drawCircle(color = faceGold, radius = u * 0.095f, center = Offset(cx - u * 0.21f, earY))
    drawCircle(color = earInner, radius = u * 0.055f, center = Offset(cx - u * 0.21f, earY))

    drawCircle(color = maneOuter, radius = u * 0.115f, center = Offset(cx + u * 0.21f, earY))
    drawCircle(color = faceGold, radius = u * 0.095f, center = Offset(cx + u * 0.21f, earY))
    drawCircle(color = earInner, radius = u * 0.055f, center = Offset(cx + u * 0.21f, earY))

    // Face
    drawCircle(color = faceGold, radius = u * 0.27f, center = Offset(cx, cy + u * 0.02f))
    // Muzzle
    drawOval(
        color = muzzleCream,
        topLeft = Offset(cx - u * 0.155f, cy + u * 0.04f),
        size = Size(u * 0.31f, u * 0.20f)
    )
    // Blush
    drawBlush(cx, cy + u * 0.08f, u * 0.165f, u * 0.038f)
    // Eyes
    drawHappyEye(cx - u * 0.11f, cy - u * 0.02f, u * 0.042f, celebrating)
    drawHappyEye(cx + u * 0.11f, cy - u * 0.02f, u * 0.042f, celebrating)
    // Nose
    val nose = Path().apply {
        moveTo(cx - u * 0.045f, cy + u * 0.075f)
        quadraticTo(cx, cy + u * 0.055f, cx + u * 0.045f, cy + u * 0.075f)
        quadraticTo(cx, cy + u * 0.135f, cx - u * 0.045f, cy + u * 0.075f)
    }
    drawPath(nose, color = InkDark)
    // Smile
    val smile = Path().apply {
        moveTo(cx - u * 0.07f, cy + u * 0.14f)
        quadraticTo(cx - u * 0.035f, cy + u * 0.185f, cx, cy + u * 0.135f)
        quadraticTo(cx + u * 0.035f, cy + u * 0.185f, cx + u * 0.07f, cy + u * 0.14f)
    }
    drawPath(smile, color = InkDark, style = Stroke(width = u * 0.026f, cap = StrokeCap.Round))
    drawLine(
        color = InkDark,
        start = Offset(cx, cy + u * 0.115f),
        end = Offset(cx, cy + u * 0.14f),
        strokeWidth = u * 0.022f,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawElephant(cx: Float, cy: Float, u: Float, celebrating: Boolean) {
    val bodyBlue = Color(0xFF60C3F5)
    val bodyDark = Color(0xFF0284C7)
    val earPink = Color(0xFFFBCFE8)

    // Big floppy ears
    rotate(degrees = -14f, pivot = Offset(cx - u * 0.25f, cy - u * 0.02f)) {
        drawOval(
            color = bodyDark,
            topLeft = Offset(cx - u * 0.44f, cy - u * 0.21f),
            size = Size(u * 0.30f, u * 0.37f)
        )
        drawOval(
            color = bodyBlue,
            topLeft = Offset(cx - u * 0.42f, cy - u * 0.19f),
            size = Size(u * 0.28f, u * 0.33f)
        )
        drawOval(
            color = earPink,
            topLeft = Offset(cx - u * 0.37f, cy - u * 0.13f),
            size = Size(u * 0.18f, u * 0.23f)
        )
    }
    rotate(degrees = 14f, pivot = Offset(cx + u * 0.25f, cy - u * 0.02f)) {
        drawOval(
            color = bodyDark,
            topLeft = Offset(cx + u * 0.14f, cy - u * 0.21f),
            size = Size(u * 0.30f, u * 0.37f)
        )
        drawOval(
            color = bodyBlue,
            topLeft = Offset(cx + u * 0.14f, cy - u * 0.19f),
            size = Size(u * 0.28f, u * 0.33f)
        )
        drawOval(
            color = earPink,
            topLeft = Offset(cx + u * 0.19f, cy - u * 0.13f),
            size = Size(u * 0.18f, u * 0.23f)
        )
    }

    // Round head
    drawCircle(color = bodyDark, radius = u * 0.295f, center = Offset(cx, cy))
    drawCircle(color = bodyBlue, radius = u * 0.27f, center = Offset(cx, cy))

    // Cute hair tuft
    val tuft = Path().apply {
        moveTo(cx - u * 0.04f, cy - u * 0.25f)
        quadraticTo(cx, cy - u * 0.36f, cx + u * 0.06f, cy - u * 0.26f)
    }
    drawPath(tuft, color = bodyDark, style = Stroke(width = u * 0.03f, cap = StrokeCap.Round))

    // Blush & eyes
    drawBlush(cx, cy + u * 0.08f, u * 0.165f, u * 0.038f)
    drawHappyEye(cx - u * 0.115f, cy - u * 0.04f, u * 0.042f, celebrating)
    drawHappyEye(cx + u * 0.115f, cy - u * 0.04f, u * 0.042f, celebrating)

    // Curled joyful trunk
    val trunkOutline = Path().apply {
        moveTo(cx - u * 0.055f, cy + u * 0.04f)
        cubicTo(
            cx - u * 0.07f, cy + u * 0.28f,
            cx + u * 0.14f, cy + u * 0.34f,
            cx + u * 0.17f, cy + u * 0.21f
        )
        cubicTo(
            cx + u * 0.18f, cy + u * 0.14f,
            cx + u * 0.09f, cy + u * 0.12f,
            cx + u * 0.08f, cy + u * 0.19f
        )
    }
    drawPath(trunkOutline, color = bodyDark, style = Stroke(width = u * 0.14f, cap = StrokeCap.Round))
    drawPath(trunkOutline, color = bodyBlue, style = Stroke(width = u * 0.105f, cap = StrokeCap.Round))
    // Trunk wrinkles
    drawLine(
        color = bodyDark.copy(alpha = 0.55f),
        start = Offset(cx - u * 0.035f, cy + u * 0.12f),
        end = Offset(cx + u * 0.025f, cy + u * 0.11f),
        strokeWidth = u * 0.02f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = bodyDark.copy(alpha = 0.55f),
        start = Offset(cx - u * 0.02f, cy + u * 0.19f),
        end = Offset(cx + u * 0.045f, cy + u * 0.175f),
        strokeWidth = u * 0.02f,
        cap = StrokeCap.Round
    )
    // Specular highlight
    drawOval(
        color = Color.White.copy(alpha = 0.45f),
        topLeft = Offset(cx - u * 0.13f, cy - u * 0.21f),
        size = Size(u * 0.12f, u * 0.06f)
    )
}

private fun DrawScope.drawOctopus(cx: Float, cy: Float, u: Float, celebrating: Boolean) {
    val bodyPink = Color(0xFFFF6B8A)
    val bodyDark = Color(0xFFE11D48)
    val spot = Color(0xFFFFB3C6)

    // Wavy tentacles
    val tentacleOffsets = listOf(-0.27f, -0.14f, 0f, 0.14f, 0.27f)
    for ((idx, ox) in tentacleOffsets.withIndex()) {
        val swing = if (idx % 2 == 0) -0.04f else 0.04f
        val path = Path().apply {
            moveTo(cx + ox * u, cy + u * 0.08f)
            quadraticTo(
                cx + (ox + swing) * u, cy + u * 0.25f,
                cx + (ox * 1.15f - swing) * u, cy + u * 0.34f
            )
        }
        drawPath(path, color = bodyDark, style = Stroke(width = u * 0.12f, cap = StrokeCap.Round))
        drawPath(path, color = bodyPink, style = Stroke(width = u * 0.085f, cap = StrokeCap.Round))
    }

    // Round dome head
    drawOval(
        color = bodyDark,
        topLeft = Offset(cx - u * 0.31f, cy - u * 0.34f),
        size = Size(u * 0.62f, u * 0.56f)
    )
    drawOval(
        color = bodyPink,
        topLeft = Offset(cx - u * 0.285f, cy - u * 0.315f),
        size = Size(u * 0.57f, u * 0.51f)
    )

    // Shiny spots on dome
    drawCircle(color = spot, radius = u * 0.055f, center = Offset(cx - u * 0.14f, cy - u * 0.21f))
    drawCircle(color = spot, radius = u * 0.032f, center = Offset(cx - u * 0.04f, cy - u * 0.25f))

    // Blush & eyes
    drawBlush(cx, cy + u * 0.03f, u * 0.165f, u * 0.038f)
    drawHappyEye(cx - u * 0.11f, cy - u * 0.05f, u * 0.045f, celebrating)
    drawHappyEye(cx + u * 0.11f, cy - u * 0.05f, u * 0.045f, celebrating)

    // Happy O-smile
    val smile = Path().apply {
        moveTo(cx - u * 0.055f, cy + u * 0.05f)
        quadraticTo(cx, cy + u * 0.125f, cx + u * 0.055f, cy + u * 0.05f)
    }
    drawPath(smile, color = InkDark, style = Stroke(width = u * 0.028f, cap = StrokeCap.Round))
}

private fun DrawScope.drawTurtle(cx: Float, cy: Float, u: Float, celebrating: Boolean) {
    val shellDark = Color(0xFF0F766E)
    val shellMain = Color(0xFF14B8A6)
    val shellBright = Color(0xFF5EEAD4)
    val skin = Color(0xFF84CC16)
    val skinDark = Color(0xFF4D7C0F)

    // Flippers
    drawOval(
        color = skinDark,
        topLeft = Offset(cx - u * 0.38f, cy + u * 0.10f),
        size = Size(u * 0.20f, u * 0.14f)
    )
    drawOval(
        color = skin,
        topLeft = Offset(cx - u * 0.365f, cy + u * 0.11f),
        size = Size(u * 0.17f, u * 0.12f)
    )
    drawOval(
        color = skinDark,
        topLeft = Offset(cx + u * 0.18f, cy + u * 0.10f),
        size = Size(u * 0.20f, u * 0.14f)
    )
    drawOval(
        color = skin,
        topLeft = Offset(cx + u * 0.195f, cy + u * 0.11f),
        size = Size(u * 0.17f, u * 0.12f)
    )

    // Big cute shell dome peeking behind head
    drawOval(
        color = shellDark,
        topLeft = Offset(cx - u * 0.33f, cy - u * 0.28f),
        size = Size(u * 0.66f, u * 0.56f)
    )
    drawOval(
        color = shellMain,
        topLeft = Offset(cx - u * 0.295f, cy - u * 0.245f),
        size = Size(u * 0.59f, u * 0.49f)
    )
    // Shell hexagons decoration
    drawCircle(color = shellBright, radius = u * 0.10f, center = Offset(cx, cy - u * 0.17f))
    drawCircle(color = shellBright.copy(alpha = 0.7f), radius = u * 0.08f, center = Offset(cx - u * 0.19f, cy - u * 0.08f))
    drawCircle(color = shellBright.copy(alpha = 0.7f), radius = u * 0.08f, center = Offset(cx + u * 0.19f, cy - u * 0.08f))

    // Friendly round head in front
    drawCircle(color = skinDark, radius = u * 0.235f, center = Offset(cx, cy + u * 0.11f))
    drawCircle(color = skin, radius = u * 0.21f, center = Offset(cx, cy + u * 0.11f))
    drawBlush(cx, cy + u * 0.16f, u * 0.125f, u * 0.032f)
    drawHappyEye(cx - u * 0.09f, cy + u * 0.06f, u * 0.038f, celebrating)
    drawHappyEye(cx + u * 0.09f, cy + u * 0.06f, u * 0.038f, celebrating)

    val smile = Path().apply {
        moveTo(cx - u * 0.06f, cy + u * 0.165f)
        quadraticTo(cx, cy + u * 0.23f, cx + u * 0.06f, cy + u * 0.165f)
    }
    drawPath(smile, color = InkDark, style = Stroke(width = u * 0.025f, cap = StrokeCap.Round))
}

private fun DrawScope.drawPig(cx: Float, cy: Float, u: Float, celebrating: Boolean) {
    val pinkDark = Color(0xFFDB2777)
    val pinkMain = Color(0xFFF9A8D4)
    val pinkFace = Color(0xFFFBCFE8)
    val snout = Color(0xFFF472B6)

    // Triangular floppy ears
    val leftEar = Path().apply {
        moveTo(cx - u * 0.29f, cy - u * 0.08f)
        quadraticTo(cx - u * 0.37f, cy - u * 0.34f, cx - u * 0.10f, cy - u * 0.27f)
        close()
    }
    val rightEar = Path().apply {
        moveTo(cx + u * 0.29f, cy - u * 0.08f)
        quadraticTo(cx + u * 0.37f, cy - u * 0.34f, cx + u * 0.10f, cy - u * 0.27f)
        close()
    }
    drawPath(leftEar, color = pinkDark)
    drawPath(rightEar, color = pinkDark)
    drawPath(leftEar, color = pinkMain, style = Stroke(width = u * 0.04f, join = StrokeJoin.Round))
    drawPath(rightEar, color = pinkMain, style = Stroke(width = u * 0.04f, join = StrokeJoin.Round))

    // Round piggy head
    drawCircle(color = pinkDark, radius = u * 0.32f, center = Offset(cx, cy + u * 0.03f))
    drawCircle(color = pinkFace, radius = u * 0.295f, center = Offset(cx, cy + u * 0.03f))

    // Blush & eyes
    drawBlush(cx, cy + u * 0.08f, u * 0.19f, u * 0.042f)
    drawHappyEye(cx - u * 0.125f, cy - u * 0.055f, u * 0.042f, celebrating)
    drawHappyEye(cx + u * 0.125f, cy - u * 0.055f, u * 0.042f, celebrating)

    // Cute big oval snout
    drawOval(
        color = pinkDark,
        topLeft = Offset(cx - u * 0.145f, cy + u * 0.03f),
        size = Size(u * 0.29f, u * 0.195f)
    )
    drawOval(
        color = snout,
        topLeft = Offset(cx - u * 0.13f, cy + u * 0.045f),
        size = Size(u * 0.26f, u * 0.165f)
    )
    drawOval(
        color = InkDark,
        topLeft = Offset(cx - u * 0.068f, cy + u * 0.095f),
        size = Size(u * 0.042f, u * 0.06f)
    )
    drawOval(
        color = InkDark,
        topLeft = Offset(cx + u * 0.026f, cy + u * 0.095f),
        size = Size(u * 0.042f, u * 0.06f)
    )
    // Smile under snout
    val smile = Path().apply {
        moveTo(cx - u * 0.055f, cy + u * 0.24f)
        quadraticTo(cx, cy + u * 0.28f, cx + u * 0.055f, cy + u * 0.24f)
    }
    drawPath(smile, color = InkDark, style = Stroke(width = u * 0.024f, cap = StrokeCap.Round))
}

private fun DrawScope.drawChick(cx: Float, cy: Float, u: Float, celebrating: Boolean) {
    val bodyDark = Color(0xFFD97706)
    val bodyYellow = Color(0xFFFDE047)
    val wingGold = Color(0xFFFACC15)
    val beakOrange = Color(0xFFF97316)

    // Little wings
    drawOval(
        color = bodyDark,
        topLeft = Offset(cx - u * 0.37f, cy + u * 0.02f),
        size = Size(u * 0.16f, u * 0.22f)
    )
    drawOval(
        color = wingGold,
        topLeft = Offset(cx - u * 0.35f, cy + u * 0.035f),
        size = Size(u * 0.13f, u * 0.19f)
    )
    drawOval(
        color = bodyDark,
        topLeft = Offset(cx + u * 0.21f, cy + u * 0.02f),
        size = Size(u * 0.16f, u * 0.22f)
    )
    drawOval(
        color = wingGold,
        topLeft = Offset(cx + u * 0.22f, cy + u * 0.035f),
        size = Size(u * 0.13f, u * 0.19f)
    )

    // Top feather tuft
    val tuft = Path().apply {
        moveTo(cx - u * 0.06f, cy - u * 0.27f)
        quadraticTo(cx - u * 0.09f, cy - u * 0.41f, cx, cy - u * 0.33f)
        quadraticTo(cx + u * 0.08f, cy - u * 0.42f, cx + u * 0.07f, cy - u * 0.27f)
    }
    drawPath(tuft, color = bodyDark, style = Stroke(width = u * 0.04f, cap = StrokeCap.Round))
    drawPath(tuft, color = bodyYellow)

    // Egg-round body
    drawOval(
        color = bodyDark,
        topLeft = Offset(cx - u * 0.31f, cy - u * 0.27f),
        size = Size(u * 0.62f, u * 0.59f)
    )
    drawOval(
        color = bodyYellow,
        topLeft = Offset(cx - u * 0.285f, cy - u * 0.245f),
        size = Size(u * 0.57f, u * 0.54f)
    )
    // Highlight
    drawOval(
        color = Color.White.copy(alpha = 0.55f),
        topLeft = Offset(cx - u * 0.15f, cy - u * 0.18f),
        size = Size(u * 0.14f, u * 0.07f)
    )

    // Blush & eyes
    drawBlush(cx, cy + u * 0.04f, u * 0.165f, u * 0.04f)
    drawHappyEye(cx - u * 0.115f, cy - u * 0.04f, u * 0.042f, celebrating)
    drawHappyEye(cx + u * 0.115f, cy - u * 0.04f, u * 0.042f, celebrating)

    // Cute diamond beak
    val beak = Path().apply {
        moveTo(cx, cy + u * 0.01f)
        lineTo(cx + u * 0.085f, cy + u * 0.075f)
        lineTo(cx, cy + u * 0.145f)
        lineTo(cx - u * 0.085f, cy + u * 0.075f)
        close()
    }
    drawPath(beak, color = Color(0xFFC2410C))
    drawPath(beak, color = beakOrange, style = Stroke(width = u * 0.025f, join = StrokeJoin.Round))
    drawPath(
        Path().apply {
            moveTo(cx, cy + u * 0.025f)
            lineTo(cx + u * 0.07f, cy + u * 0.075f)
            lineTo(cx, cy + u * 0.13f)
            lineTo(cx - u * 0.07f, cy + u * 0.075f)
            close()
        },
        color = beakOrange
    )
    drawLine(
        color = Color(0xFF9A3412),
        start = Offset(cx - u * 0.065f, cy + u * 0.075f),
        end = Offset(cx + u * 0.065f, cy + u * 0.075f),
        strokeWidth = u * 0.02f,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawFox(cx: Float, cy: Float, u: Float, celebrating: Boolean) {
    val orangeDark = Color(0xFFC2410C)
    val orangeMain = Color(0xFFFB923C)
    val cream = Color(0xFFFFF7ED)

    // Pointy ears
    val leftEar = Path().apply {
        moveTo(cx - u * 0.30f, cy - u * 0.04f)
        lineTo(cx - u * 0.32f, cy - u * 0.37f)
        lineTo(cx - u * 0.07f, cy - u * 0.22f)
        close()
    }
    val rightEar = Path().apply {
        moveTo(cx + u * 0.30f, cy - u * 0.04f)
        lineTo(cx + u * 0.32f, cy - u * 0.37f)
        lineTo(cx + u * 0.07f, cy - u * 0.22f)
        close()
    }
    drawPath(leftEar, color = orangeDark)
    drawPath(rightEar, color = orangeDark)
    drawPath(
        Path().apply {
            moveTo(cx - u * 0.26f, cy - u * 0.09f)
            lineTo(cx - u * 0.275f, cy - u * 0.30f)
            lineTo(cx - u * 0.12f, cy - u * 0.20f)
            close()
        },
        color = cream
    )
    drawPath(
        Path().apply {
            moveTo(cx + u * 0.26f, cy - u * 0.09f)
            lineTo(cx + u * 0.275f, cy - u * 0.30f)
            lineTo(cx + u * 0.12f, cy - u * 0.20f)
            close()
        },
        color = cream
    )

    // Fluffy wide head
    drawOval(
        color = orangeDark,
        topLeft = Offset(cx - u * 0.36f, cy - u * 0.23f),
        size = Size(u * 0.72f, u * 0.54f)
    )
    drawOval(
        color = orangeMain,
        topLeft = Offset(cx - u * 0.335f, cy - u * 0.205f),
        size = Size(u * 0.67f, u * 0.49f)
    )

    // White cheek fluff
    val cheekLeft = Path().apply {
        moveTo(cx - u * 0.335f, cy + u * 0.02f)
        quadraticTo(cx - u * 0.12f, cy + u * 0.02f, cx, cy + u * 0.22f)
        quadraticTo(cx - u * 0.20f, cy + u * 0.28f, cx - u * 0.335f, cy + u * 0.02f)
        close()
    }
    val cheekRight = Path().apply {
        moveTo(cx + u * 0.335f, cy + u * 0.02f)
        quadraticTo(cx + u * 0.12f, cy + u * 0.02f, cx, cy + u * 0.22f)
        quadraticTo(cx + u * 0.20f, cy + u * 0.28f, cx + u * 0.335f, cy + u * 0.02f)
        close()
    }
    drawPath(cheekLeft, color = cream)
    drawPath(cheekRight, color = cream)
    drawOval(
        color = cream,
        topLeft = Offset(cx - u * 0.16f, cy + u * 0.08f),
        size = Size(u * 0.32f, u * 0.21f)
    )

    // Eyes & blush
    drawBlush(cx, cy + u * 0.08f, u * 0.175f, u * 0.036f)
    drawHappyEye(cx - u * 0.125f, cy - u * 0.02f, u * 0.042f, celebrating)
    drawHappyEye(cx + u * 0.125f, cy - u * 0.02f, u * 0.042f, celebrating)

    // Cute nose & smile
    drawCircle(color = InkDark, radius = u * 0.042f, center = Offset(cx, cy + u * 0.145f))
    val smile = Path().apply {
        moveTo(cx - u * 0.06f, cy + u * 0.19f)
        quadraticTo(cx, cy + u * 0.24f, cx + u * 0.06f, cy + u * 0.19f)
    }
    drawPath(smile, color = InkDark, style = Stroke(width = u * 0.023f, cap = StrokeCap.Round))
}

private fun DrawScope.drawFrog(cx: Float, cy: Float, u: Float, celebrating: Boolean) {
    val greenDark = Color(0xFF15803D)
    val greenMain = Color(0xFF4ADE80)
    val belly = Color(0xFFDCFCE7)

    // Raised eye bumps
    drawCircle(color = greenDark, radius = u * 0.145f, center = Offset(cx - u * 0.175f, cy - u * 0.19f))
    drawCircle(color = greenMain, radius = u * 0.12f, center = Offset(cx - u * 0.175f, cy - u * 0.19f))

    drawCircle(color = greenDark, radius = u * 0.145f, center = Offset(cx + u * 0.175f, cy - u * 0.19f))
    drawCircle(color = greenMain, radius = u * 0.12f, center = Offset(cx + u * 0.175f, cy - u * 0.19f))

    // Wide cheerful head
    drawRoundRect(
        color = greenDark,
        topLeft = Offset(cx - u * 0.355f, cy - u * 0.18f),
        size = Size(u * 0.71f, u * 0.49f),
        cornerRadius = CornerRadius(u * 0.25f, u * 0.25f)
    )
    drawRoundRect(
        color = greenMain,
        topLeft = Offset(cx - u * 0.33f, cy - u * 0.155f),
        size = Size(u * 0.66f, u * 0.44f),
        cornerRadius = CornerRadius(u * 0.23f, u * 0.23f)
    )

    // Belly smile patch
    drawOval(
        color = belly,
        topLeft = Offset(cx - u * 0.21f, cy + u * 0.06f),
        size = Size(u * 0.42f, u * 0.20f)
    )

    // White eyeballs
    drawCircle(color = Color.White, radius = u * 0.075f, center = Offset(cx - u * 0.175f, cy - u * 0.19f))
    drawCircle(color = Color.White, radius = u * 0.075f, center = Offset(cx + u * 0.175f, cy - u * 0.19f))
    drawHappyEye(cx - u * 0.175f, cy - u * 0.19f, u * 0.042f, celebrating)
    drawHappyEye(cx + u * 0.175f, cy - u * 0.19f, u * 0.042f, celebrating)

    // Rosy cheeks
    drawBlush(cx, cy + u * 0.02f, u * 0.205f, u * 0.042f)

    // Cute nostrils & giant frog smile
    drawCircle(color = greenDark, radius = u * 0.016f, center = Offset(cx - u * 0.04f, cy - u * 0.03f))
    drawCircle(color = greenDark, radius = u * 0.016f, center = Offset(cx + u * 0.04f, cy - u * 0.03f))

    val smile = Path().apply {
        moveTo(cx - u * 0.17f, cy + u * 0.055f)
        quadraticTo(cx, cy + u * 0.21f, cx + u * 0.17f, cy + u * 0.055f)
    }
    drawPath(smile, color = InkDark, style = Stroke(width = u * 0.028f, cap = StrokeCap.Round))
}
