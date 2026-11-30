package eu.hxreborn.pixelinjector.ui.reload

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateSetOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import eu.hxreborn.pixelinjector.R
import eu.hxreborn.pixelinjector.ui.component.StateChip
import eu.hxreborn.pixelinjector.ui.component.Tile
import eu.hxreborn.pixelinjector.ui.component.installedVersionLabel
import eu.hxreborn.pixelinjector.ui.component.processNameForDisplay
import eu.hxreborn.pixelinjector.ui.component.tileShape
import eu.hxreborn.pixelinjector.ui.component.toneColor
import eu.hxreborn.pixelinjector.ui.theme.AppText
import eu.hxreborn.pixelinjector.ui.util.fadeResize
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private val Tick = 1.seconds
private val SlowAfter = 30.seconds
private const val ENCORE_STAGGER_MILLIS = 60L
private val ResultIconSize = 40.dp
private val ResultStartPadding = 8.dp
private val ResultEndPadding = 12.dp

@Composable
fun ProgressSheet(
    run: ReloadRun,
    onCancel: () -> Unit,
    onClose: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    LaunchedEffect(Unit) { haptic.performHapticFeedback(HapticFeedbackType.GestureEnd) }
    val seen = remember { mutableStateSetOf<Int>() }
    LaunchedEffect(run.finished, run.done) {
        run.rows.forEachIndexed { index, row ->
            if (row.finished && seen.add(index)) {
                haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                when (toneOf(row.status)) {
                    Tone.OK -> haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                    Tone.BAD -> haptic.performHapticFeedback(HapticFeedbackType.Reject)
                    else -> Unit
                }
            }
        }
        if (run.done) haptic.performHapticFeedback(HapticFeedbackType.Confirm)
    }
    RunSheet(
        title = stringResource(R.string.reload),
        clipLabel = "PixelInjector hot reload",
        current = run.current,
        total = run.total,
        finished = run.finished,
        done = run.done,
        lines = run.lines,
        onCancel = onCancel,
        onClose = onClose,
    ) {
        run.rows.forEachIndexed { index, row ->
            ResultTile(
                row = row,
                shape = tileShape(run.rows.size, index),
                encoreDelayMillis = if (run.succeeded) index * ENCORE_STAGGER_MILLIS else null,
            )
        }
    }
}

@Composable
internal fun ButtonLabel(
    icon: ImageVector,
    label: String,
) {
    Icon(icon, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
    Spacer(Modifier.width(ButtonDefaults.IconSpacing))
    Text(label)
}

@Composable
private fun ResultTile(
    row: ReloadRow,
    shape: RoundedCornerShape,
    encoreDelayMillis: Long?,
) {
    val scheme = MaterialTheme.colorScheme
    val tone = toneOf(row.status)
    val pid = row.target.pid
    val transition = updateTransition(targetState = row.status, label = "result")
    val waitedMillis by produceState(0L, row.status, row.startedAt) {
        while (row.status == ReloadStatus.RELOADING) {
            value = System.currentTimeMillis() - row.startedAt
            delay(Tick)
        }
    }
    val supporting =
        when (row.status) {
            null -> "pid=$pid not queued"
            ReloadStatus.RELOADING -> "pid=$pid waiting on HotReloadCallback" + waitSuffix(waitedMillis)
            ReloadStatus.SUCCEEDED -> "pid=$pid loaded $installedVersionLabel"
            ReloadStatus.PROCESS_DIED -> "pid=$pid gone before reload. Loads $installedVersionLabel on next start."
            ReloadStatus.UNSUPPORTED -> "pid=$pid not hot reloadable. Force stop it to load $installedVersionLabel."
            ReloadStatus.THROWN -> "hotReloadModule threw ${row.message}"
            else -> "pid=$pid ${row.message ?: "old module refused"}"
        }
    Tile(shape = shape, startPadding = ResultStartPadding, endPadding = ResultEndPadding) {
        Box(Modifier.size(ResultIconSize), contentAlignment = Alignment.Center) {
            ResultBadge(transition, encoreDelayMillis = encoreDelayMillis)
        }
        Column(Modifier.weight(1f)) {
            Text(processNameForDisplay(row.target.processName), style = AppText.tileTitle)
            Text(supporting, style = AppText.meta, color = toneColor(tone, scheme.onSurfaceVariant))
        }
        val chipResize = fadeResize()
        transition.AnimatedContent(
            transitionSpec = { chipResize },
            contentAlignment = Alignment.CenterEnd,
        ) { status ->
            if (status != null) {
                val (container, content) =
                    when (toneOf(status)) {
                        Tone.OK -> scheme.tertiaryContainer to scheme.onTertiaryContainer
                        Tone.WARN -> scheme.secondaryContainer to scheme.onSecondaryContainer
                        Tone.BAD -> scheme.errorContainer to scheme.onErrorContainer
                        Tone.NEUTRAL -> scheme.primaryContainer to scheme.onPrimaryContainer
                    }
                StateChip(status.name, container, content)
            }
        }
    }
}

private fun waitSuffix(elapsedMs: Long): String {
    val elapsed = elapsedMs.milliseconds
    return if (elapsed >= SlowAfter) " ${elapsed.inWholeSeconds}s" else ""
}
