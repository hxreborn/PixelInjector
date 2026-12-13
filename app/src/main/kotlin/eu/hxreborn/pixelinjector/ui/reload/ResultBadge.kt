package eu.hxreborn.pixelinjector.ui.reload

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColor
import androidx.compose.animation.core.Transition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import eu.hxreborn.pixelinjector.ui.component.PolygonRing
import eu.hxreborn.pixelinjector.ui.util.LocalReducedMotion
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private val BadgePolygons =
    listOf(
        MaterialShapes.Cookie9Sided,
        MaterialShapes.Pentagon,
        MaterialShapes.Pill,
        MaterialShapes.Sunny,
        MaterialShapes.Cookie4Sided,
        MaterialShapes.SoftBurst,
    )

private val BadgeRing by lazy { PolygonRing(BadgePolygons) }

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private val ReloadStatus?.restIndex: Int
    get() = if (this == ReloadStatus.SUCCEEDED) BadgePolygons.indexOf(MaterialShapes.Sunny) else 0

private const val MORPH_INTERVAL_MILLIS = 650L
private const val STEP_TURN_DEGREES = 60f
private const val ICON_ENTER_SCALE = 0.92f
private val BadgeSize = 38.dp
private val BadgeIconSize = 20.dp

private fun ColorScheme.badgeAccent(status: ReloadStatus?): Color =
    when {
        status == null -> surfaceContainerHighest
        toneOf(status) == Tone.OK -> tertiary
        toneOf(status) == Tone.WARN -> secondary
        toneOf(status) == Tone.BAD -> error
        else -> primary
    }

private fun ColorScheme.badgeOnAccent(status: ReloadStatus?): Color =
    when {
        status == null -> onSurfaceVariant
        toneOf(status) == Tone.OK -> onTertiary
        toneOf(status) == Tone.WARN -> onSecondary
        toneOf(status) == Tone.BAD -> onError
        else -> onPrimary
    }

private fun badgeIcon(status: ReloadStatus?): ImageVector? =
    when {
        status == ReloadStatus.RELOADING -> null
        status == null -> Icons.Filled.Remove
        toneOf(status) == Tone.OK -> Icons.Filled.Check
        toneOf(status) == Tone.WARN -> Icons.Filled.PriorityHigh
        toneOf(status) == Tone.BAD -> Icons.Filled.Close
        else -> Icons.Filled.Remove
    }

@Composable
fun ResultBadge(
    transition: Transition<ReloadStatus?>,
    modifier: Modifier = Modifier,
    size: Dp = BadgeSize,
    iconSize: Dp = BadgeIconSize,
    encoreDelayMillis: Long? = null,
) {
    val status = transition.targetState
    val scheme = MaterialTheme.colorScheme
    val colorSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Color>()
    val accent by transition.animateColor(transitionSpec = { colorSpec }, label = "accent") { scheme.badgeAccent(it) }
    val onAccent by transition.animateColor(transitionSpec = { colorSpec }, label = "onAccent") { scheme.badgeOnAccent(it) }

    val ring = remember { BadgeRing.shareMorphs() }
    val reloading = status == ReloadStatus.RELOADING
    val reducedMotion = LocalReducedMotion.current
    var step by remember { mutableIntStateOf(status.restIndex) }
    LaunchedEffect(status, reducedMotion) {
        if (reloading && !reducedMotion) {
            while (true) {
                delay(MORPH_INTERVAL_MILLIS)
                step += 1
            }
        } else {
            val rest = status.restIndex
            step = ((step - rest).toFloat() / ring.size).roundToInt() * ring.size + rest
        }
    }
    LaunchedEffect(encoreDelayMillis) {
        val wait = encoreDelayMillis ?: return@LaunchedEffect
        delay(wait)
        step += ring.size
    }
    val morphSpec = MaterialTheme.motionScheme.slowSpatialSpec<Float>()
    val settleSpec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val stepTransition = updateTransition(targetState = step, label = "badgeStep")
    val progress by stepTransition.animateFloat(
        transitionSpec = { if (reloading) morphSpec else settleSpec },
        label = "badgeMorph",
    ) { it.toFloat() }

    Box(
        modifier = modifier.size(size).drawBehind { ring.draw(this, progress, accent, STEP_TURN_DEGREES) },
        contentAlignment = Alignment.Center,
    ) {
        val fadeSpec = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
        val scaleSpec = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
        transition.AnimatedContent(
            transitionSpec = {
                (fadeIn(fadeSpec) + scaleIn(scaleSpec, initialScale = ICON_ENTER_SCALE))
                    .togetherWith(fadeOut(fadeSpec) + scaleOut(scaleSpec, targetScale = ICON_ENTER_SCALE))
            },
            contentKey = ::badgeIcon,
        ) { target ->
            badgeIcon(target)?.let { Icon(it, contentDescription = null, tint = onAccent, modifier = Modifier.size(iconSize)) }
        }
    }
}
