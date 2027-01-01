package eu.hxreborn.pixelinjector.ui.screentime

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.WavyProgressIndicatorDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toComposeRect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.toOffset
import androidx.compose.ui.util.lerp
import eu.hxreborn.pixelinjector.R
import eu.hxreborn.pixelinjector.util.ScreenTimeSummary
import eu.hxreborn.pixelinjector.util.durationText
import eu.hxreborn.pixelinjector.util.evenPaceMillis
import eu.hxreborn.pixelinjector.util.pacePercent
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import kotlin.time.Duration.Companion.milliseconds

private val CardWidth = 320.dp
private val CardCorner = 32.dp
private val CardPadding = 24.dp
private val CardGap = 20.dp
private val ScreenEdge = 16.dp
private val ChipGap = 10.dp
private val RingSize = 224.dp
private val RingStroke = 12.dp
private val RingGap = 6.dp
private val RingWavelength = 48.dp
private val RingWaveSpeed = 12.dp
private val PaceMarkerWidth = 6.dp
private val PaceMarkerGap = 6.dp
private val PaceMarkerLength = 24.dp
private val PillIconSize = 24.dp
private val StatIconSize = 24.dp
private val MinLabelSize = 8.sp
private val StatGap = 4.dp
private val StatOuterCorner = 24.dp
private val StatInnerCorner = 8.dp
private val TotalTextSize = 32.dp
private val StatTextSize = 28.dp
private val RowRise = 20.dp
private const val WAVE_AMPLITUDE = 0.6f
private const val SCRIM_ALPHA = 0.6f
private const val RIPPLE_ALPHA = 0.5f
private const val CONTENT_FADE_START = 0.3f
private const val REVEAL_MILLIS = 1_300
private const val REVEAL_DELAY_MILLIS = 80
private const val RING_REVEAL_SPAN = 0.85f
private const val ROW_REVEAL_SPAN = 0.4f
private const val PACE_REVEAL_START = 0.1f
private const val STATS_REVEAL_START = 0.22f
private const val FULL_CIRCLE = 360f
private const val TABULAR_FIGURES = "tnum"
private const val LINE_HEIGHT_RATIO = 1.2f
private val EaseOutCubic = CubicBezierEasing(0.33f, 1f, 0.68f, 1f)

private fun revealed(
    progress: Float,
    start: Float,
    span: Float,
): Float = EaseOutCubic.transform(((progress - start) / span).coerceIn(0f, 1f))

private suspend fun awaitFirstDrawnFrame() {
    repeat(2) { withFrameNanos {} }
}

@Composable
fun ScreenTimePopup(
    summary: ScreenTimeSummary,
    dismissing: Boolean,
    onDismissRequest: () -> Unit,
    onDismissed: () -> Unit,
) {
    val expansion = remember { Animatable(0f) }
    val reveal = remember { Animatable(0f) }
    val currentOnDismissed by rememberUpdatedState(onDismissed)
    val currentOnDismissRequest by rememberUpdatedState(onDismissRequest)
    val openSpec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val closeSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    LaunchedEffect(dismissing) {
        if (dismissing) {
            expansion.animateTo(0f, closeSpec)
            currentOnDismissed()
        } else {
            awaitFirstDrawnFrame()
            expansion.animateTo(1f, openSpec)
        }
    }
    val revealProgress = remember { { reveal.value } }
    LaunchedEffect(Unit) {
        awaitFirstDrawnFrame()
        reveal.animateTo(1f, tween(REVEAL_MILLIS, REVEAL_DELAY_MILLIS, LinearEasing))
    }
    val percent = pacePercent(summary.reading, summary.plan)
    val rippleColor = MaterialTheme.colorScheme.primary
    val container = MaterialTheme.colorScheme.surfaceContainer
    val chipBounds = summary.chipBounds.toComposeRect()
    var cardOrigin by remember { mutableStateOf(IntOffset.Zero) }
    Box(
        Modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(Color.Black, alpha = SCRIM_ALPHA * expansion.value.coerceIn(0f, 1f))
                val spread = revealed(reveal.value, 0f, 1f)
                drawCircle(
                    rippleColor,
                    radius = spread * size.maxDimension,
                    center = chipBounds.center,
                    alpha = RIPPLE_ALPHA * (1f - spread) * expansion.value.coerceIn(0f, 1f),
                )
            }.pointerInput(Unit) { detectTapGestures { currentOnDismissRequest() } },
    ) {
        Column(
            Modifier
                .layout { measurable, constraints ->
                    val edge = ScreenEdge.roundToPx()
                    val top = chipBounds.bottom.roundToInt() + ChipGap.roundToPx()
                    val width = CardWidth.roundToPx().coerceAtMost(constraints.maxWidth - 2 * edge)
                    val card =
                        measurable.measure(
                            constraints.copy(
                                minWidth = width,
                                maxWidth = width,
                                minHeight = 0,
                                maxHeight = (constraints.maxHeight - top - edge).coerceAtLeast(0),
                            ),
                        )
                    val left =
                        (chipBounds.center.x.roundToInt() - width / 2)
                            .coerceIn(edge, constraints.maxWidth - edge - width)
                    layout(constraints.maxWidth, constraints.maxHeight) {
                        cardOrigin = IntOffset(left, top)
                        card.place(left, top)
                    }
                }.drawWithCache {
                    val outline = Path()
                    val fullBounds = Rect(Offset.Zero, size)
                    val fullCorner = CardCorner.toPx()
                    onDrawWithContent {
                        val progress = expansion.value.coerceAtLeast(0f)
                        val chip = chipBounds.translate(-cardOrigin.toOffset())
                        val corner = lerp(chip.height / 2, fullCorner, progress.coerceAtMost(1f))
                        outline.rewind()
                        outline.addRoundRect(RoundRect(lerp(chip, fullBounds, progress), CornerRadius(corner)))
                        drawPath(outline, container)
                        if (progress < 1f) {
                            clipPath(outline) { this@onDrawWithContent.drawContent() }
                        } else {
                            drawContent()
                        }
                    }
                }.pointerInput(Unit) { detectTapGestures {} }
                .graphicsLayer {
                    alpha = ((expansion.value - CONTENT_FADE_START) / (1f - CONTENT_FADE_START)).coerceIn(0f, 1f)
                }.verticalScroll(rememberScrollState())
                .padding(CardPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(CardGap),
        ) {
            UsageRing(summary, revealProgress)
            if (percent != null) {
                PaceMessage(summary, percent, Modifier.riseIn(PACE_REVEAL_START, revealProgress))
            }
            Row(
                Modifier.fillMaxWidth().height(IntrinsicSize.Max).riseIn(STATS_REVEAL_START, revealProgress),
                horizontalArrangement = Arrangement.spacedBy(StatGap),
            ) {
                Stat(
                    summary.reading.notifications,
                    stringResource(R.string.screen_time_notifications),
                    Icons.Outlined.Notifications,
                    RoundedCornerShape(StatOuterCorner, StatInnerCorner, StatInnerCorner, StatOuterCorner),
                    revealProgress,
                    Modifier.weight(1f).fillMaxHeight(),
                )
                Stat(
                    summary.reading.unlocks,
                    stringResource(R.string.screen_time_unlocked),
                    Icons.Outlined.LockOpen,
                    RoundedCornerShape(StatInnerCorner, StatOuterCorner, StatOuterCorner, StatInnerCorner),
                    revealProgress,
                    Modifier.weight(1f).fillMaxHeight(),
                )
            }
        }
    }
}

private fun Modifier.riseIn(
    start: Float,
    progress: () -> Float,
): Modifier =
    graphicsLayer {
        compositingStrategy = CompositingStrategy.ModulateAlpha
        val shown = revealed(progress(), start, ROW_REVEAL_SPAN)
        alpha = shown
        translationY = (1f - shown) * RowRise.toPx()
    }

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun UsageRing(
    summary: ScreenTimeSummary,
    progress: () -> Float,
) {
    val reading = summary.reading
    val locale = LocalConfiguration.current.locales[0]
    val hasLimit = summary.plan.limitMillis > 0
    val fullMillis = if (hasLimit) summary.plan.limitMillis else reading.dayMillis
    val usedFraction = (reading.usedMillis / fullMillis.toFloat()).coerceAtMost(1f)
    val density = LocalDensity.current
    val stroke = remember(density) { Stroke(with(density) { RingStroke.toPx() }, cap = StrokeCap.Round) }
    Box(Modifier.size(RingSize), contentAlignment = Alignment.Center) {
        CircularWavyProgressIndicator(
            progress = { usedFraction * revealed(progress(), 0f, RING_REVEAL_SPAN) },
            modifier =
                Modifier.matchParentSize().paceMarker(
                    color = MaterialTheme.colorScheme.onSurface.takeIf { hasLimit },
                    gapColor = MaterialTheme.colorScheme.surfaceContainer,
                    paceFraction = evenPaceMillis(reading, summary.plan) / fullMillis.toFloat(),
                    progress = progress,
                ),
            stroke = stroke,
            trackStroke = stroke,
            gapSize = RingGap,
            amplitude = { WavyProgressIndicatorDefaults.indicatorAmplitude(it) * WAVE_AMPLITUDE },
            wavelength = RingWavelength,
            waveSpeed = RingWaveSpeed,
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CountingText(
                reading.usedMillis.milliseconds.inWholeMinutes,
                progress,
                TotalTextSize,
                MaterialTheme.typography.displaySmallEmphasized,
                MaterialTheme.colorScheme.onSurface,
            ) { durationText(it, locale) }
            if (hasLimit) {
                Text(
                    stringResource(
                        R.string.screen_time_of_limit,
                        durationText(summary.plan.limitMillis.milliseconds.inWholeMinutes, locale),
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private fun Modifier.paceMarker(
    color: Color?,
    gapColor: Color,
    paceFraction: Float,
    progress: () -> Float,
): Modifier =
    if (color == null) {
        this
    } else {
        drawWithContent {
            drawContent()
            val shown = revealed(progress(), 0f, RING_REVEAL_SPAN)
            rotate(FULL_CIRCLE * paceFraction * shown) {
                val start = Offset(center.x, PaceMarkerWidth.toPx() / 2)
                val end = Offset(center.x, PaceMarkerLength.toPx())
                val width = PaceMarkerWidth.toPx()
                drawLine(gapColor, Offset(center.x, -width), end, width + 2 * PaceMarkerGap.toPx(), StrokeCap.Butt, alpha = shown)
                drawLine(color, start, end, width, StrokeCap.Round, alpha = shown)
            }
        }
    }

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PaceMessage(
    summary: ScreenTimeSummary,
    percent: Long,
    modifier: Modifier = Modifier,
) {
    val locale = LocalConfiguration.current.locales[0]
    val overMillis = summary.reading.usedMillis - evenPaceMillis(summary.reading, summary.plan)
    val difference = durationText(abs(overMillis).milliseconds.inWholeMinutes, locale)
    val magnitude = abs(percent).toInt()
    val colors = MaterialTheme.colorScheme
    Column(
        modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Surface(
            shape = CircleShape,
            color = if (percent > 0) colors.errorContainer else colors.primaryContainer,
            contentColor = if (percent > 0) colors.onErrorContainer else colors.onPrimaryContainer,
        ) {
            Row(
                Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (percent != 0L) {
                    Icon(
                        if (percent > 0) Icons.Outlined.ArrowUpward else Icons.Outlined.ArrowDownward,
                        contentDescription = null,
                        modifier = Modifier.size(PillIconSize),
                    )
                }
                Text(
                    when {
                        percent > 0 -> stringResource(R.string.screen_time_above_normal, magnitude)
                        percent < 0 -> stringResource(R.string.screen_time_below_normal, magnitude)
                        else -> stringResource(R.string.screen_time_at_normal)
                    },
                    style = MaterialTheme.typography.titleLargeEmphasized,
                )
            }
        }
        if (percent != 0L) {
            Text(
                stringResource(if (percent > 0) R.string.screen_time_used_more else R.string.screen_time_used_less, difference),
                style = MaterialTheme.typography.bodyMedium.copy(lineBreak = LineBreak.Heading),
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun Stat(
    count: Int,
    label: String,
    icon: ImageVector,
    shape: Shape,
    progress: () -> Float,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(modifier, shape = shape, color = colors.secondaryContainer, contentColor = colors.onSecondaryContainer) {
        Column(
            Modifier.padding(horizontal = 12.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(StatIconSize))
            CountingText(
                count.toLong(),
                progress,
                StatTextSize,
                MaterialTheme.typography.headlineMediumEmphasized,
                LocalContentColor.current,
                Long::toString,
            )
            Text(
                label,
                autoSize = TextAutoSize.StepBased(MinLabelSize, MaterialTheme.typography.labelMedium.fontSize),
                maxLines = 1,
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}

@Composable
private fun CountingText(
    total: Long,
    progress: () -> Float,
    size: Dp,
    style: TextStyle,
    color: Color,
    format: (Long) -> String,
) {
    val shown by remember(total, progress) {
        derivedStateOf { (total * revealed(progress(), 0f, RING_REVEAL_SPAN)).roundToLong() }
    }
    val totalText = format(total)
    Text(
        format(shown),
        modifier = Modifier.clearAndSetSemantics { contentDescription = totalText },
        style = style.fixedSize(size),
        color = color,
        maxLines = 1,
    )
}

@Composable
private fun TextStyle.fixedSize(size: Dp): TextStyle =
    with(LocalDensity.current) {
        copy(
            fontSize = size.toSp(),
            lineHeight = (size * LINE_HEIGHT_RATIO).toSp(),
            fontFeatureSettings = TABULAR_FIGURES,
        )
    }
