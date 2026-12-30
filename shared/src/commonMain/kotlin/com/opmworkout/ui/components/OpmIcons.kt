package com.opmworkout.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.opmworkout.domain.PillarType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private fun DrawScope.iconStroke(widthFactor: Float = 0.095f): Stroke = Stroke(
    width = size.minDimension * widthFactor,
    cap = StrokeCap.Round,
    join = StrokeJoin.Round,
)

@Composable
fun HomeDojoIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    filled: Boolean = false,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = iconStroke(0.095f)

        // Swept dojo eaves roof
        val roof = Path().apply {
            moveTo(w * 0.10f, h * 0.44f)
            quadraticTo(w * 0.30f, h * 0.36f, w * 0.50f, h * 0.16f)
            quadraticTo(w * 0.70f, h * 0.36f, w * 0.90f, h * 0.44f)
        }
        if (filled) {
            val fillBody = Path().apply {
                moveTo(w * 0.14f, h * 0.44f)
                lineTo(w * 0.50f, h * 0.18f)
                lineTo(w * 0.86f, h * 0.44f)
                lineTo(w * 0.80f, h * 0.44f)
                lineTo(w * 0.80f, h * 0.84f)
                lineTo(w * 0.60f, h * 0.84f)
                lineTo(w * 0.60f, h * 0.60f)
                lineTo(w * 0.40f, h * 0.60f)
                lineTo(w * 0.40f, h * 0.84f)
                lineTo(w * 0.20f, h * 0.84f)
                lineTo(w * 0.20f, h * 0.44f)
                close()
            }
            drawPath(fillBody, color = tint)
            drawPath(roof, color = tint, style = stroke)
        } else {
            drawPath(roof, color = tint, style = stroke)
            // Pillars & base
            drawLine(tint, Offset(w * 0.24f, h * 0.43f), Offset(w * 0.24f, h * 0.84f), strokeWidth = stroke.width, cap = StrokeCap.Round)
            drawLine(tint, Offset(w * 0.76f, h * 0.43f), Offset(w * 0.76f, h * 0.84f), strokeWidth = stroke.width, cap = StrokeCap.Round)
            drawLine(tint, Offset(w * 0.16f, h * 0.84f), Offset(w * 0.84f, h * 0.84f), strokeWidth = stroke.width, cap = StrokeCap.Round)
            // Sliding shoji doorway
            drawRoundRect(
                color = tint,
                topLeft = Offset(w * 0.41f, h * 0.56f),
                size = Size(w * 0.18f, h * 0.28f),
                cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
                style = Stroke(width = stroke.width * 0.85f, cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
        }
    }
}

@Composable
fun ZCityMapIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    filled: Boolean = false,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = iconStroke(0.092f)

        val mapPath = Path().apply {
            moveTo(w * 0.13f, h * 0.26f)
            lineTo(w * 0.37f, h * 0.18f)
            lineTo(w * 0.63f, h * 0.28f)
            lineTo(w * 0.87f, h * 0.18f)
            lineTo(w * 0.87f, h * 0.74f)
            lineTo(w * 0.63f, h * 0.84f)
            lineTo(w * 0.37f, h * 0.74f)
            lineTo(w * 0.13f, h * 0.84f)
            close()
        }
        if (filled) {
            drawPath(mapPath, color = tint.copy(alpha = 0.22f))
        }
        drawPath(mapPath, color = tint, style = stroke)
        drawLine(tint, Offset(w * 0.37f, h * 0.18f), Offset(w * 0.37f, h * 0.74f), strokeWidth = stroke.width * 0.85f, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.63f, h * 0.28f), Offset(w * 0.63f, h * 0.84f), strokeWidth = stroke.width * 0.85f, cap = StrokeCap.Round)
        // Destination beacon dot
        drawCircle(color = tint, radius = w * 0.065f, center = Offset(w * 0.50f, h * 0.50f))
    }
}

@Composable
fun SettingsGearIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    filled: Boolean = false,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w * 0.5f
        val cy = h * 0.5f
        val stroke = iconStroke(0.095f)
        val innerR = w * 0.14f
        val outerR = w * 0.30f
        val toothOuter = w * 0.41f

        if (filled) {
            drawCircle(color = tint.copy(alpha = 0.22f), radius = outerR, center = Offset(cx, cy))
        }
        drawCircle(color = tint, radius = outerR, center = Offset(cx, cy), style = stroke)
        drawCircle(color = tint, radius = innerR, center = Offset(cx, cy), style = stroke)

        for (i in 0 until 6) {
            val angle = (i * 60.0 - 90.0) * PI / 180.0
            val start = Offset(
                cx + (outerR * 0.92f * cos(angle)).toFloat(),
                cy + (outerR * 0.92f * sin(angle)).toFloat(),
            )
            val end = Offset(
                cx + (toothOuter * cos(angle)).toFloat(),
                cy + (toothOuter * sin(angle)).toFloat(),
            )
            drawLine(tint, start, end, strokeWidth = stroke.width * 1.15f, cap = StrokeCap.Round)
        }
    }
}

@Composable
fun PadlockIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
    filled: Boolean = false,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = iconStroke(0.105f)

        // Shackle arc
        drawArc(
            color = tint,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.29f, h * 0.12f),
            size = Size(w * 0.42f, h * 0.42f),
            style = stroke,
        )
        drawLine(tint, Offset(w * 0.29f, h * 0.33f), Offset(w * 0.29f, h * 0.45f), strokeWidth = stroke.width, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.71f, h * 0.33f), Offset(w * 0.71f, h * 0.45f), strokeWidth = stroke.width, cap = StrokeCap.Round)

        // Lock body
        if (filled) {
            drawRoundRect(
                color = tint,
                topLeft = Offset(w * 0.18f, h * 0.44f),
                size = Size(w * 0.64f, h * 0.44f),
                cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
            )
        } else {
            drawRoundRect(
                color = tint,
                topLeft = Offset(w * 0.18f, h * 0.44f),
                size = Size(w * 0.64f, h * 0.44f),
                cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
                style = stroke,
            )
            drawCircle(color = tint, radius = w * 0.065f, center = Offset(w * 0.50f, h * 0.64f))
        }
    }
}

@Composable
fun FlameIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    innerTint: Color? = null,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        val outerFlame = Path().apply {
            moveTo(w * 0.50f, h * 0.09f)
            cubicTo(w * 0.74f, h * 0.30f, w * 0.86f, h * 0.52f, w * 0.78f, h * 0.73f)
            cubicTo(w * 0.72f, h * 0.86f, w * 0.62f, h * 0.91f, w * 0.50f, h * 0.91f)
            cubicTo(w * 0.34f, h * 0.91f, w * 0.21f, h * 0.79f, w * 0.21f, h * 0.62f)
            cubicTo(w * 0.21f, h * 0.48f, w * 0.29f, h * 0.37f, w * 0.34f, h * 0.31f)
            cubicTo(w * 0.34f, h * 0.41f, w * 0.39f, h * 0.44f, w * 0.41f, h * 0.44f)
            cubicTo(w * 0.40f, h * 0.31f, w * 0.44f, h * 0.18f, w * 0.50f, h * 0.09f)
            close()
        }
        drawPath(outerFlame, color = tint)

        if (innerTint != null) {
            val core = Path().apply {
                moveTo(w * 0.51f, h * 0.47f)
                cubicTo(w * 0.62f, h * 0.58f, w * 0.64f, h * 0.72f, w * 0.58f, h * 0.80f)
                cubicTo(w * 0.54f, h * 0.84f, w * 0.46f, h * 0.84f, w * 0.42f, h * 0.79f)
                cubicTo(w * 0.37f, h * 0.72f, w * 0.41f, h * 0.57f, w * 0.51f, h * 0.47f)
                close()
            }
            drawPath(core, color = innerTint)
        }
    }
}

@Composable
fun CheckmarkIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.19f, h * 0.53f)
            lineTo(w * 0.41f, h * 0.75f)
            lineTo(w * 0.82f, h * 0.27f)
        }
        drawPath(path, color = tint, style = iconStroke(0.135f))
    }
}

@Composable
fun SwapArrowsIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = iconStroke(0.105f)

        // Top right arrow
        drawLine(tint, Offset(w * 0.18f, h * 0.34f), Offset(w * 0.80f, h * 0.34f), strokeWidth = stroke.width, cap = StrokeCap.Round)
        val topHead = Path().apply {
            moveTo(w * 0.64f, h * 0.18f)
            lineTo(w * 0.82f, h * 0.34f)
            lineTo(w * 0.64f, h * 0.50f)
        }
        drawPath(topHead, color = tint, style = stroke)

        // Bottom left arrow
        drawLine(tint, Offset(w * 0.82f, h * 0.66f), Offset(w * 0.20f, h * 0.66f), strokeWidth = stroke.width, cap = StrokeCap.Round)
        val bottomHead = Path().apply {
            moveTo(w * 0.36f, h * 0.50f)
            lineTo(w * 0.18f, h * 0.66f)
            lineTo(w * 0.36f, h * 0.82f)
        }
        drawPath(bottomHead, color = tint, style = stroke)
    }
}

@Composable
fun TimerClockIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = iconStroke(0.10f)
        // Top crown
        drawLine(tint, Offset(w * 0.38f, h * 0.12f), Offset(w * 0.62f, h * 0.12f), strokeWidth = stroke.width, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.50f, h * 0.12f), Offset(w * 0.50f, h * 0.23f), strokeWidth = stroke.width, cap = StrokeCap.Round)
        // Dial
        drawCircle(color = tint, radius = w * 0.33f, center = Offset(w * 0.50f, h * 0.57f), style = stroke)
        // Hands
        drawLine(tint, Offset(w * 0.50f, h * 0.57f), Offset(w * 0.50f, h * 0.38f), strokeWidth = stroke.width, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.50f, h * 0.57f), Offset(w * 0.65f, h * 0.63f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    }
}

@Composable
fun BackArrowIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = iconStroke(0.11f)
        drawLine(tint, Offset(w * 0.80f, h * 0.50f), Offset(w * 0.22f, h * 0.50f), strokeWidth = stroke.width, cap = StrokeCap.Round)
        val head = Path().apply {
            moveTo(w * 0.45f, h * 0.24f)
            lineTo(w * 0.20f, h * 0.50f)
            lineTo(w * 0.45f, h * 0.76f)
        }
        drawPath(head, color = tint, style = stroke)
    }
}

@Composable
fun ChevronRightIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.34f, h * 0.20f)
            lineTo(w * 0.68f, h * 0.50f)
            lineTo(w * 0.34f, h * 0.80f)
        }
        drawPath(path, color = tint, style = iconStroke(0.12f))
    }
}

@Composable
fun DumbbellPushIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = iconStroke(0.105f)
        // Center bar
        drawLine(tint, Offset(w * 0.28f, h * 0.50f), Offset(w * 0.72f, h * 0.50f), strokeWidth = stroke.width * 1.15f, cap = StrokeCap.Round)
        // Inner plates
        drawLine(tint, Offset(w * 0.28f, h * 0.27f), Offset(w * 0.28f, h * 0.73f), strokeWidth = stroke.width * 1.35f, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.72f, h * 0.27f), Offset(w * 0.72f, h * 0.73f), strokeWidth = stroke.width * 1.35f, cap = StrokeCap.Round)
        // Outer plates
        drawLine(tint, Offset(w * 0.14f, h * 0.36f), Offset(w * 0.14f, h * 0.64f), strokeWidth = stroke.width * 1.25f, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.86f, h * 0.36f), Offset(w * 0.86f, h * 0.64f), strokeWidth = stroke.width * 1.25f, cap = StrokeCap.Round)
    }
}

@Composable
fun PullBarIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = iconStroke(0.105f)
        // Overhead pull-up bar
        drawLine(tint, Offset(w * 0.12f, h * 0.24f), Offset(w * 0.88f, h * 0.24f), strokeWidth = stroke.width * 1.25f, cap = StrokeCap.Round)
        // Two grip struts
        drawLine(tint, Offset(w * 0.30f, h * 0.24f), Offset(w * 0.30f, h * 0.44f), strokeWidth = stroke.width, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.70f, h * 0.24f), Offset(w * 0.70f, h * 0.44f), strokeWidth = stroke.width, cap = StrokeCap.Round)
        // Upward pull arrow
        drawLine(tint, Offset(w * 0.50f, h * 0.84f), Offset(w * 0.50f, h * 0.45f), strokeWidth = stroke.width, cap = StrokeCap.Round)
        val arrow = Path().apply {
            moveTo(w * 0.33f, h * 0.60f)
            lineTo(w * 0.50f, h * 0.43f)
            lineTo(w * 0.67f, h * 0.60f)
        }
        drawPath(arrow, color = tint, style = stroke)
    }
}

@Composable
fun CoreShieldIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = iconStroke(0.10f)
        val shield = Path().apply {
            moveTo(w * 0.50f, h * 0.12f)
            lineTo(w * 0.82f, h * 0.24f)
            lineTo(w * 0.82f, h * 0.52f)
            cubicTo(w * 0.82f, h * 0.72f, w * 0.67f, h * 0.83f, w * 0.50f, h * 0.89f)
            cubicTo(w * 0.33f, h * 0.83f, w * 0.18f, h * 0.72f, w * 0.18f, h * 0.52f)
            lineTo(w * 0.18f, h * 0.24f)
            close()
        }
        drawPath(shield, color = tint, style = stroke)
        // Core stability cross/diamond
        val diamond = Path().apply {
            moveTo(w * 0.50f, h * 0.34f)
            lineTo(w * 0.63f, h * 0.50f)
            lineTo(w * 0.50f, h * 0.66f)
            lineTo(w * 0.37f, h * 0.50f)
            close()
        }
        drawPath(diamond, color = tint)
    }
}

@Composable
fun LegsSquatIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = iconStroke(0.11f)
        // Dynamic twin power-squat chevron pillars (kinetic bolt legs)
        val bolt = Path().apply {
            moveTo(w * 0.58f, h * 0.13f)
            lineTo(w * 0.26f, h * 0.52f)
            lineTo(w * 0.50f, h * 0.52f)
            lineTo(w * 0.42f, h * 0.87f)
            lineTo(w * 0.74f, h * 0.47f)
            lineTo(w * 0.50f, h * 0.47f)
            close()
        }
        drawPath(bolt, color = tint)
        drawLine(tint, Offset(w * 0.18f, h * 0.87f), Offset(w * 0.34f, h * 0.87f), strokeWidth = stroke.width * 0.85f, cap = StrokeCap.Round)
    }
}

@Composable
fun RunTrackIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = iconStroke(0.105f)
        // Crisp running shoe silhouette + speed lines
        val shoe = Path().apply {
            moveTo(w * 0.20f, h * 0.66f)
            lineTo(w * 0.30f, h * 0.34f)
            lineTo(w * 0.46f, h * 0.34f)
            quadraticTo(w * 0.55f, h * 0.50f, w * 0.76f, h * 0.54f)
            quadraticTo(w * 0.88f, h * 0.56f, w * 0.87f, h * 0.68f)
            lineTo(w * 0.20f, h * 0.68f)
            close()
        }
        drawPath(shoe, color = tint, style = stroke)
        // Track ground line
        drawLine(tint, Offset(w * 0.14f, h * 0.82f), Offset(w * 0.88f, h * 0.82f), strokeWidth = stroke.width, cap = StrokeCap.Round)
        // Speed streaks
        drawLine(tint, Offset(w * 0.12f, h * 0.42f), Offset(w * 0.22f, h * 0.42f), strokeWidth = stroke.width * 0.85f, cap = StrokeCap.Round)
    }
}

@Composable
fun SparkleStarIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val star = Path().apply {
            moveTo(w * 0.50f, h * 0.08f)
            quadraticTo(w * 0.54f, h * 0.44f, w * 0.92f, h * 0.50f)
            quadraticTo(w * 0.54f, h * 0.56f, w * 0.50f, h * 0.92f)
            quadraticTo(w * 0.46f, h * 0.56f, w * 0.08f, h * 0.50f)
            quadraticTo(w * 0.46f, h * 0.44f, w * 0.50f, h * 0.08f)
            close()
        }
        drawPath(star, color = tint)
    }
}

@Composable
fun BellIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = iconStroke(0.10f)
        val bell = Path().apply {
            moveTo(w * 0.22f, h * 0.70f)
            lineTo(w * 0.28f, h * 0.44f)
            cubicTo(w * 0.28f, h * 0.24f, w * 0.37f, h * 0.16f, w * 0.50f, h * 0.16f)
            cubicTo(w * 0.63f, h * 0.16f, w * 0.72f, h * 0.24f, w * 0.72f, h * 0.44f)
            lineTo(w * 0.78f, h * 0.70f)
            close()
        }
        drawPath(bell, color = tint, style = stroke)
        drawLine(tint, Offset(w * 0.41f, h * 0.84f), Offset(w * 0.59f, h * 0.84f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    }
}

@Composable
fun UpdateArrowIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = iconStroke(0.105f)
        drawArc(
            color = tint,
            startAngle = -55f,
            sweepAngle = 290f,
            useCenter = false,
            topLeft = Offset(w * 0.16f, h * 0.16f),
            size = Size(w * 0.68f, h * 0.68f),
            style = stroke,
        )
        val head = Path().apply {
            moveTo(w * 0.72f, h * 0.16f)
            lineTo(w * 0.85f, h * 0.30f)
            lineTo(w * 0.68f, h * 0.36f)
        }
        drawPath(head, color = tint, style = stroke)
    }
}

@Composable
fun PlusIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = iconStroke(0.12f)
        drawLine(tint, Offset(w * 0.50f, h * 0.20f), Offset(w * 0.50f, h * 0.80f), strokeWidth = stroke.width, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.20f, h * 0.50f), Offset(w * 0.80f, h * 0.50f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    }
}

@Composable
fun MinusIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = iconStroke(0.12f)
        drawLine(tint, Offset(w * 0.20f, h * 0.50f), Offset(w * 0.80f, h * 0.50f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    }
}

@Composable
fun SkipIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = iconStroke(0.11f)
        val triangle = Path().apply {
            moveTo(w * 0.22f, h * 0.24f)
            lineTo(w * 0.62f, h * 0.50f)
            lineTo(w * 0.22f, h * 0.76f)
            close()
        }
        drawPath(triangle, color = tint)
        drawLine(tint, Offset(w * 0.74f, h * 0.24f), Offset(w * 0.74f, h * 0.76f), strokeWidth = stroke.width * 1.1f, cap = StrokeCap.Round)
    }
}

@Composable
fun TrophyIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = iconStroke(0.095f)
        // Cup body
        val cup = Path().apply {
            moveTo(w * 0.26f, h * 0.18f)
            lineTo(w * 0.74f, h * 0.18f)
            lineTo(w * 0.70f, h * 0.48f)
            cubicTo(w * 0.68f, h * 0.62f, w * 0.60f, h * 0.68f, w * 0.50f, h * 0.68f)
            cubicTo(w * 0.40f, h * 0.68f, w * 0.32f, h * 0.62f, w * 0.30f, h * 0.48f)
            close()
        }
        drawPath(cup, color = tint, style = stroke)
        // Handles
        drawArc(tint, 90f, 180f, false, Offset(w * 0.12f, h * 0.24f), Size(w * 0.20f, h * 0.26f), style = stroke)
        drawArc(tint, -90f, 180f, false, Offset(w * 0.68f, h * 0.24f), Size(w * 0.20f, h * 0.26f), style = stroke)
        // Stem & base
        drawLine(tint, Offset(w * 0.50f, h * 0.68f), Offset(w * 0.50f, h * 0.84f), strokeWidth = stroke.width, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.30f, h * 0.84f), Offset(w * 0.70f, h * 0.84f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    }
}

@Composable
fun TeaCupIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = iconStroke(0.10f)
        // Steam wisps
        drawLine(tint, Offset(w * 0.38f, h * 0.16f), Offset(w * 0.38f, h * 0.30f), strokeWidth = stroke.width * 0.85f, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.56f, h * 0.13f), Offset(w * 0.56f, h * 0.30f), strokeWidth = stroke.width * 0.85f, cap = StrokeCap.Round)
        // Cup
        val cup = Path().apply {
            moveTo(w * 0.18f, h * 0.42f)
            lineTo(w * 0.72f, h * 0.42f)
            lineTo(w * 0.67f, h * 0.76f)
            quadraticTo(w * 0.64f, h * 0.84f, w * 0.45f, h * 0.84f)
            quadraticTo(w * 0.26f, h * 0.84f, w * 0.23f, h * 0.76f)
            close()
        }
        drawPath(cup, color = tint, style = stroke)
        // Handle
        drawArc(tint, -80f, 160f, false, Offset(w * 0.64f, h * 0.47f), Size(w * 0.22f, h * 0.24f), style = stroke)
    }
}

@Composable
fun PillarVectorIcon(
    pillar: PillarType,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
) {
    when (pillar) {
        PillarType.PUSH -> DumbbellPushIcon(tint = tint, modifier = modifier, size = size)
        PillarType.PULL -> PullBarIcon(tint = tint, modifier = modifier, size = size)
        PillarType.CORE -> CoreShieldIcon(tint = tint, modifier = modifier, size = size)
        PillarType.LEGS -> LegsSquatIcon(tint = tint, modifier = modifier, size = size)
        PillarType.CARDIO -> RunTrackIcon(tint = tint, modifier = modifier, size = size)
    }
}
