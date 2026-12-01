package eu.hxreborn.pixelinjector.ui.dashboard

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.PriorityHigh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import eu.hxreborn.pixelinjector.R
import eu.hxreborn.pixelinjector.ui.component.COOKIE_SPIN_MS
import eu.hxreborn.pixelinjector.ui.component.FULL_TURN
import eu.hxreborn.pixelinjector.ui.component.PolygonRing
import eu.hxreborn.pixelinjector.ui.util.LocalReducedMotion
import eu.hxreborn.pixelinjector.ui.util.fadeResize
import kotlinx.coroutines.launch
import kotlin.math.floor

private val CardPadding = 16.dp
internal val StatusTopGap = 12.dp
private val BadgeSize = 44.dp
private val BadgeIconSize = 24.dp
private const val BADGE_SHAPE_MS = 3_200
private const val BADGE_MORPH_SHARE = 0.55f
private const val BADGE_TAP_PULSE = 0.45f
private val BadgeMorphEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

internal sealed interface ModuleStatus {
    data class Active(
        val framework: String?,
    ) : ModuleStatus

    data class Degraded(
        val framework: String?,
        val failed: Int,
    ) : ModuleStatus

    data object FirstRun : ModuleStatus

    data object NotBound : ModuleStatus

    data object RootDenied : ModuleStatus
}

internal fun DashboardState.moduleStatus(
    framework: String?,
    failed: Int = failedTweaks,
): ModuleStatus =
    when {
        !bound && !everBound -> ModuleStatus.FirstRun
        !bound -> ModuleStatus.NotBound
        rootDenied -> ModuleStatus.RootDenied
        failed > 0 -> ModuleStatus.Degraded(framework, failed)
        else -> ModuleStatus.Active(framework)
    }

internal val DashboardState.failedTweaks: Int
    get() = failedTweakCount(errors.keys + errorLines.keys)

internal fun failedTweakCount(errorKeys: Collection<String>): Int = errorKeys.mapTo(HashSet()) { it.substringBefore('@') }.size

internal val ModuleStatus.healthy: Boolean get() = this is ModuleStatus.Active || this is ModuleStatus.Degraded

private enum class StatusAction { Restart, Refresh, ModuleLog }

private enum class StatusTone { Healthy, Warning, Critical }

private data class StatusContent(
    val key: String,
    val title: String,
    val body: String?,
    val tone: StatusTone,
    val actionLabel: String? = null,
    val action: StatusAction? = null,
)

@Composable
internal fun StatusCard(
    status: ModuleStatus,
    onRestart: () -> Unit,
    onRefresh: () -> Unit,
    onModuleLog: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val content =
        when (status) {
            is ModuleStatus.Active -> {
                StatusContent(
                    key = "active",
                    title = stringResource(R.string.dashboard_module_active),
                    body = status.framework?.let(::frameworkLine),
                    tone = StatusTone.Healthy,
                )
            }

            is ModuleStatus.Degraded -> {
                StatusContent(
                    key = "degraded",
                    title = stringResource(R.string.dashboard_module_active),
                    body = pluralStringResource(R.plurals.status_tweaks_failed, status.failed, status.failed),
                    tone = StatusTone.Warning,
                    actionLabel = stringResource(R.string.module_log),
                    action = StatusAction.ModuleLog,
                )
            }

            ModuleStatus.FirstRun -> {
                StatusContent(
                    key = "first_run",
                    title = stringResource(R.string.status_first_run_title),
                    body = stringResource(R.string.first_run),
                    tone = StatusTone.Critical,
                )
            }

            ModuleStatus.NotBound -> {
                StatusContent(
                    key = "not_bound",
                    title = stringResource(R.string.status_not_bound_title),
                    body = stringResource(R.string.status_not_bound_body),
                    tone = StatusTone.Critical,
                    actionLabel = stringResource(R.string.status_restart_action),
                    action = StatusAction.Restart,
                )
            }

            ModuleStatus.RootDenied -> {
                StatusContent(
                    key = "root_denied",
                    title = stringResource(R.string.status_root_denied_title),
                    body = stringResource(R.string.status_root_denied_body),
                    tone = StatusTone.Critical,
                    actionLabel = stringResource(R.string.refresh),
                    action = StatusAction.Refresh,
                )
            }
        }
    StatusSurface(content, modifier) { action ->
        when (action) {
            StatusAction.Restart -> onRestart()
            StatusAction.Refresh -> onRefresh()
            StatusAction.ModuleLog -> onModuleLog()
        }
    }
}

@Composable
internal fun AppNotInScopeCard(
    appLabel: String,
    modifier: Modifier = Modifier,
) {
    val content =
        StatusContent(
            key = "not_in_scope",
            title = stringResource(R.string.app_not_in_scope_title, appLabel),
            body = stringResource(R.string.app_not_in_scope_body, appLabel),
            tone = StatusTone.Warning,
        )
    StatusSurface(content, modifier) {}
}

private fun frameworkLine(framework: String): String {
    val line = framework.replace("\nAPI ", " (API ")
    return if (line == framework) line else "$line)"
}

@Composable
private fun StatusSurface(
    content: StatusContent,
    modifier: Modifier = Modifier,
    onAction: (StatusAction) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val reducedMotion = LocalReducedMotion.current
    val motion = MaterialTheme.motionScheme
    val containerColor by animateColorAsState(
        if (content.tone == StatusTone.Critical) colors.errorContainer else colors.surfaceContainerHigh,
        animationSpec = if (reducedMotion) snap() else motion.defaultEffectsSpec(),
        label = "statusContainer",
    )
    val transition = if (reducedMotion) EnterTransition.None togetherWith ExitTransition.None else fadeResize()
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.largeIncreased,
        color = containerColor,
    ) {
        AnimatedContent(
            targetState = content,
            contentKey = { it.key },
            transitionSpec = { transition },
            label = "statusContent",
        ) { shown ->
            val critical = shown.tone == StatusTone.Critical
            val action = shown.action?.takeIf { shown.actionLabel != null }
            Column(
                modifier = Modifier.padding(CardPadding),
                verticalArrangement = Arrangement.spacedBy(CardPadding),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(CardPadding),
                ) {
                    StatusBadge(shown.tone == StatusTone.Healthy)
                    Column(
                        modifier = Modifier.weight(1f).semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
                    ) {
                        Text(
                            shown.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (critical) colors.onErrorContainer else colors.onSurface,
                        )
                        shown.body?.let {
                            Text(
                                it,
                                style = MaterialTheme.typography.bodyMedium,
                                color =
                                    when (shown.tone) {
                                        StatusTone.Healthy -> colors.onSurfaceVariant
                                        StatusTone.Warning -> if (action != null) colors.error else colors.onSurfaceVariant
                                        StatusTone.Critical -> colors.onErrorContainer
                                    },
                            )
                        }
                    }
                    if (action != null && !critical) {
                        TextButton(onClick = { onAction(action) }, shapes = ButtonDefaults.shapes()) {
                            Text(shown.actionLabel.orEmpty())
                        }
                    }
                }
                if (action != null && critical) {
                    Button(
                        onClick = { onAction(action) },
                        shapes = ButtonDefaults.shapes(),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.error, contentColor = colors.onError),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(shown.actionLabel.orEmpty())
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun StatusBadge(healthy: Boolean) {
    val colors = MaterialTheme.colorScheme
    if (healthy && !LocalReducedMotion.current) {
        HealthyBadge()
        return
    }
    val fill = if (healthy) colors.primary else colors.error
    val tint = if (healthy) colors.onPrimary else colors.onError
    val shape = if (healthy) MaterialShapes.Cookie9Sided.toShape() else MaterialShapes.Sunny.toShape()
    val icon = if (healthy) Icons.Rounded.Check else Icons.Rounded.PriorityHigh
    Box(Modifier.size(BadgeSize).background(fill, shape), contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(BadgeIconSize), tint = tint)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private val BadgePolygons =
    listOf(
        MaterialShapes.Cookie9Sided,
        MaterialShapes.Sunny,
        MaterialShapes.Cookie12Sided,
        MaterialShapes.Clover8Leaf,
    )

@Composable
private fun HealthyBadge() {
    val colors = MaterialTheme.colorScheme
    val ring = remember { PolygonRing(BadgePolygons) }
    val infinite = rememberInfiniteTransition(label = "statusBadge")
    val rotation by infinite.animateFloat(
        initialValue = 0f,
        targetValue = FULL_TURN,
        animationSpec = infiniteRepeatable(tween(COOKIE_SPIN_MS, easing = LinearEasing)),
        label = "rotation",
    )
    val cycle =
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = BadgePolygons.size.toFloat(),
            animationSpec = infiniteRepeatable(tween(BADGE_SHAPE_MS * BadgePolygons.size, easing = LinearEasing)),
            label = "morph",
        )
    val pulse = remember { Animatable(0f) }
    val pulseOut = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    val pulseBack = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val fill = colors.primary
    Box(
        Modifier.size(BadgeSize).pointerInput(Unit) {
            detectTapGestures {
                haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                scope.launch {
                    pulse.animateTo(BADGE_TAP_PULSE, pulseOut)
                    pulse.animateTo(0f, pulseBack)
                }
            }
        },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .matchParentSize()
                .graphicsLayer { rotationZ = rotation }
                .drawBehind { ring.draw(this, shapeProgress(cycle.value + pulse.value), fill) },
        )
        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(BadgeIconSize), tint = colors.onPrimary)
    }
}

private fun shapeProgress(progress: Float): Float {
    val whole = floor(progress)
    val segment = ((progress - whole) / BADGE_MORPH_SHARE).coerceIn(0f, 1f)
    return whole + BadgeMorphEasing.transform(segment)
}
