package eu.hxreborn.pixelinjector.ui.reload

import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import eu.hxreborn.pixelinjector.R
import eu.hxreborn.pixelinjector.ui.component.Console
import eu.hxreborn.pixelinjector.ui.component.SectionGap
import eu.hxreborn.pixelinjector.ui.component.SheetActions
import eu.hxreborn.pixelinjector.ui.component.TileGap
import eu.hxreborn.pixelinjector.ui.theme.AppText
import eu.hxreborn.pixelinjector.ui.util.verticalScrollbar

private val ConsoleHeight = 240.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RunSheet(
    title: String,
    clipLabel: String,
    current: Int,
    total: Int,
    finished: Int,
    done: Boolean,
    lines: List<LogLine>,
    onCancel: () -> Unit,
    onClose: () -> Unit,
    rows: @Composable ColumnScope.() -> Unit,
) {
    val latestDone by rememberUpdatedState(done)
    val sheetState =
        rememberModalBottomSheetState(
            skipPartiallyExpanded = true,
            confirmValueChange = { it != SheetValue.Hidden || latestDone },
        )
    val context = LocalContext.current
    ModalBottomSheet(
        onDismissRequest = { if (done) onClose() },
        sheetState = sheetState,
        properties = ModalBottomSheetProperties(shouldDismissOnBackPress = done),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.statusBarsPadding().fillMaxHeight(),
    ) {
        Column(
            Modifier
                .fillMaxHeight()
                .padding(start = 16.dp, end = 16.dp, bottom = 20.dp),
        ) {
            Column(
                Modifier.padding(start = 8.dp, end = 8.dp, top = 4.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Bottom) {
                    Text(title, style = AppText.progressTitle)
                    Text(
                        "[$current/$total]",
                        style = AppText.progressCounter,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                val progress by animateFloatAsState(
                    targetValue = if (total == 0) 0f else finished.toFloat() / total,
                    animationSpec = MaterialTheme.motionScheme.slowEffectsSpec(),
                    label = "run-progress",
                )
                LinearWavyProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            val scroll = rememberScrollState()
            LaunchedEffect(done) { if (done) scroll.animateScrollTo(scroll.maxValue) }
            Column(Modifier.weight(1f).verticalScrollbar(scroll).verticalScroll(scroll)) {
                Column(verticalArrangement = Arrangement.spacedBy(TileGap), content = rows)
                Console(lines, Modifier.height(ConsoleHeight).padding(top = SectionGap))
            }
            SheetActions {
                if (!done) {
                    TextButton(onClick = onCancel, shapes = ButtonDefaults.shapes()) {
                        ButtonLabel(Icons.Outlined.Stop, stringResource(R.string.cancel))
                    }
                }
                TextButton(onClick = onClose, shapes = ButtonDefaults.shapes(), enabled = done) {
                    ButtonLabel(Icons.Outlined.Close, stringResource(R.string.close))
                }
                FilledTonalButton(shapes = ButtonDefaults.shapes(), onClick = {
                    val clip = ClipData.newPlainText(clipLabel, formatReloadLog(lines))
                    context.getSystemService(ClipboardManager::class.java).setPrimaryClip(clip)
                }) { ButtonLabel(Icons.Outlined.ContentCopy, stringResource(R.string.copy)) }
            }
        }
    }
}
