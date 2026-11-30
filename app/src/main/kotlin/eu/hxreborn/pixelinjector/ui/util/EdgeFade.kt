package eu.hxreborn.pixelinjector.ui.util

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

private val EdgeFadeHeight = 24.dp
private val edgeFadeColors = listOf(Color.Transparent, Color.Black)

fun Modifier.topEdgeFade(listState: LazyListState): Modifier =
    graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }.drawWithContent {
        drawContent()
        val height = EdgeFadeHeight.toPx()
        val scrolled = listState.firstVisibleItemScrollOffset.toFloat()
        val reach = if (listState.firstVisibleItemIndex > 0) height else scrolled.coerceAtMost(height)
        if (reach > 0f) drawRect(Brush.verticalGradient(edgeFadeColors, endY = reach), blendMode = BlendMode.DstIn)
    }
