package one.adverse.progress

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun PerimeterProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 8.dp,
    cornerRadius: Dp = 50.dp,
    color: Color = Color(0xFF10A37F),
    trackColor: Color = Color.Transparent,
    inset: Dp = 0.dp,
    perimeterStart: Float = 0.66f,
    direction: Path.Direction = Path.Direction.Clockwise,
    animate: Boolean = true
) {
    Box(
        modifier = modifier.perimeterProgress(
            progress = progress,
            strokeWidth = strokeWidth,
            cornerRadius = cornerRadius,
            color = color,
            trackColor = trackColor,
            inset = inset,
            perimeterStart = perimeterStart,
            direction = direction,
            animate = animate
        )
    )
}

@Composable
fun Modifier.perimeterProgress(
    progress: Float,
    strokeWidth: Dp = 8.dp,
    cornerRadius: Dp = 50.dp,
    color: Color = Color(0xFF10A37F),
    trackColor: Color = Color.Transparent,
    inset: Dp = 0.dp,
    perimeterStart: Float = 0.66f,
    direction: Path.Direction = Path.Direction.Clockwise,
    animate: Boolean = true
): Modifier {
    val clampedProgress = progress.coerceIn(0f, 1f)
    val clampedStart = perimeterStart.coerceIn(0f, 1f)

    val animatedProgress by if (animate) {
        animateFloatAsState(
            targetValue = clampedProgress,
            animationSpec = spring(),
            label = "perimeterProgress"
        )
    } else {
        rememberUpdatedState(clampedProgress)
    }

    val cache = remember { PerimeterPathCache() }

    val density = LocalDensity.current
    val strokePx = remember(strokeWidth, density) { with(density) { strokeWidth.toPx() } }
    val insetPx = remember(inset, density) { with(density) { inset.toPx() } }
    val strokeStyle = remember(strokePx) { Stroke(width = strokePx, cap = StrokeCap.Round) }

    return drawWithContent {
        drawContent()

        val radiusPx = cornerRadius.toPx()
        val pathInset = strokePx / 2f + insetPx
        val pathCornerRadius = (radiusPx - pathInset).coerceAtLeast(0f)
        if (size.width <= pathInset * 2f || size.height <= pathInset * 2f) return@drawWithContent

        if (
            size != cache.size ||
            pathInset != cache.pathInset ||
            pathCornerRadius != cache.cornerRadius ||
            direction != cache.direction
        ) {
            cache.size = size
            cache.pathInset = pathInset
            cache.cornerRadius = pathCornerRadius
            cache.direction = direction
            cache.path.reset()
            cache.path.addRoundRect(
                RoundRect(
                    left = pathInset,
                    top = pathInset,
                    right = size.width - pathInset,
                    bottom = size.height - pathInset,
                    cornerRadius = CornerRadius(pathCornerRadius)
                ),
                direction
            )
            cache.pathMeasure.setPath(cache.path, false)
            cache.length = cache.pathMeasure.length
        }

        val totalLength = cache.length
        val progressLength = totalLength * animatedProgress
        if (totalLength <= 0f) return@drawWithContent

        if (trackColor != Color.Transparent) {
            drawPath(path = cache.path, color = trackColor, style = strokeStyle)
        }

        if (progressLength <= 0f) return@drawWithContent

        val startOffset = totalLength * clampedStart
        val endOffset = startOffset + progressLength

        cache.partialPath.reset()
        if (endOffset <= totalLength) {
            cache.pathMeasure.getSegment(startOffset, endOffset, cache.partialPath, true)
        } else {
            cache.pathMeasure.getSegment(startOffset, totalLength, cache.partialPath, true)
            cache.wrapPath.reset()
            cache.pathMeasure.getSegment(0f, endOffset - totalLength, cache.wrapPath, true)
            cache.partialPath.addPath(cache.wrapPath)
        }

        drawPath(
            path = cache.partialPath,
            color = color,
            style = strokeStyle
        )
    }
}

@Composable
fun Modifier.progressBorder(
    progress: Float,
    strokeWidth: Dp = 8.dp,
    cornerRadius: Dp = 50.dp,
    color: Color = Color(0xFF10A37F),
    trackColor: Color = Color.Transparent,
    inset: Dp = 0.dp,
    perimeterStart: Float = 0.66f,
    direction: Path.Direction = Path.Direction.Clockwise,
    animate: Boolean = true
): Modifier = perimeterProgress(
    progress = progress,
    strokeWidth = strokeWidth,
    cornerRadius = cornerRadius,
    color = color,
    trackColor = trackColor,
    inset = inset,
    perimeterStart = perimeterStart,
    direction = direction,
    animate = animate
)

private class PerimeterPathCache {
    val path = Path()
    val partialPath = Path()
    val wrapPath = Path()
    val pathMeasure = PathMeasure()
    var size = Size.Zero
    var pathInset = Float.NaN
    var cornerRadius = Float.NaN
    var direction: Path.Direction? = null
    var length = 0f
}
