package eu.hxreborn.pixelinjector.ui.betterfox

import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateSetOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import eu.hxreborn.pixelinjector.R
import eu.hxreborn.pixelinjector.ui.component.Tile
import eu.hxreborn.pixelinjector.ui.component.tileShape
import eu.hxreborn.pixelinjector.ui.reload.ReloadStatus
import eu.hxreborn.pixelinjector.ui.reload.ResultBadge
import eu.hxreborn.pixelinjector.ui.reload.RunSheet
import eu.hxreborn.pixelinjector.ui.theme.AppText

private val StepStart = 12.dp
private val StepEnd = 12.dp

@Composable
fun BetterfoxRunSheet(
    run: BetterfoxRun,
    onCancel: () -> Unit,
    onClose: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val seen = remember { mutableStateSetOf<Int>() }
    LaunchedEffect(run.finished, run.done) {
        run.steps.forEachIndexed { index, step ->
            if (step.status != null && step.status != ReloadStatus.RELOADING && seen.add(index)) {
                haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
            }
        }
        if (run.done) haptic.performHapticFeedback(if (run.failed) HapticFeedbackType.Reject else HapticFeedbackType.Confirm)
    }
    val title = stringResource(if (run.kind == RunKind.BACKUP) R.string.betterfox_backing_up else R.string.betterfox_restoring)
    RunSheet(
        title = title,
        clipLabel = "PixelInjector $title",
        current = run.current,
        total = run.total,
        finished = run.finished,
        done = run.done,
        lines = run.lines,
        onCancel = onCancel,
        onClose = onClose,
    ) {
        run.steps.forEachIndexed { index, step -> StepTile(step, tileShape(run.steps.size, index)) }
    }
}

private fun StepIcon.vector(): ImageVector =
    when (this) {
        StepIcon.GROUP -> Icons.Outlined.Tune
        StepIcon.OVERRIDES -> Icons.Outlined.Edit
        StepIcon.FILE -> Icons.Outlined.Description
        StepIcon.RESTART -> Icons.Outlined.Sync
    }

@Composable
private fun StepTile(
    step: RunStep,
    shape: RoundedCornerShape,
) {
    val scheme = MaterialTheme.colorScheme
    val transition = updateTransition(targetState = step.status, label = "step")
    Tile(shape = shape, startPadding = StepStart, endPadding = StepEnd) {
        LeadIcon(step.icon.vector())
        Column(Modifier.weight(1f)) {
            Text(step.title, style = AppText.tileTitle, color = if (step.status == null) scheme.onSurfaceVariant else scheme.onSurface)
            Text(
                step.detail,
                style = AppText.meta,
                color = if (step.status == ReloadStatus.FAILED) scheme.error else scheme.onSurfaceVariant,
            )
        }
        ResultBadge(transition)
    }
}
