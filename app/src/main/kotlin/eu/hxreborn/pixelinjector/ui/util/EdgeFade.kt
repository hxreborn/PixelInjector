package eu.hxreborn.pixelinjector.ui.util

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

private val EdgeFadeHeight = 24.dp
private val edgeFadeColors = listOf(Color.Transparent, Color.Black)

fun Modifier.topEdgeFade(listState: LazyListState): Modifier =
    graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }.drawWithCache {
        val height = EdgeFadeHeight.toPx()
        val fullBrush = Brush.verticalGradient(edgeFadeColors, endY = height)
        onDrawWithContent {
            drawContent()
            val scrolled = listState.firstVisibleItemScrollOffset.toFloat()
            val reach = if (listState.firstVisibleItemIndex > 0) height else scrolled.coerceAtMost(height)
            if (reach == height) {
                drawRect(fullBrush, blendMode = BlendMode.DstIn)
            } else if (reach > 0f) {
                drawRect(Brush.verticalGradient(edgeFadeColors, endY = reach), blendMode = BlendMode.DstIn)
            }
        }
    }

fun Modifier.pinnedHeaderFade(
    listState: LazyListState,
    pinnedHeaderKey: Any,
    background: Color,
): Modifier =
    drawWithCache {
        val height = EdgeFadeHeight.toPx()
        val brush = Brush.verticalGradient(listOf(background, background.copy(alpha = 0f)), endY = height)
        onDrawWithContent {
            drawContent()
            if (listState.isPinned(pinnedHeaderKey)) {
                translate(top = size.height) { drawRect(brush, size = Size(size.width, height)) }
            }
        }
    }

private fun LazyListState.isPinned(key: Any): Boolean {
    if (!canScrollBackward) return false
    val layout = layoutInfo
    val header = layout.visibleItemsInfo.firstOrNull { it.key == key } ?: return false
    return header.offset <= layout.viewportStartOffset
}
