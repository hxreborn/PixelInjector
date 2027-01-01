package eu.hxreborn.pixelinjector.ui.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import eu.hxreborn.pixelinjector.R
import eu.hxreborn.pixelinjector.prefs.BoolPref
import eu.hxreborn.pixelinjector.prefs.IntPref
import eu.hxreborn.pixelinjector.sound.SystemSounds
import eu.hxreborn.pixelinjector.ui.component.Tile
import eu.hxreborn.pixelinjector.ui.component.TileLeading
import eu.hxreborn.pixelinjector.ui.component.TileSwitch
import eu.hxreborn.pixelinjector.ui.navigation.Destination
import eu.hxreborn.pixelinjector.ui.theme.AppText
import eu.hxreborn.pixelinjector.ui.util.LocalReducedMotion
import eu.hxreborn.pixelinjector.ui.util.collapseOut
import eu.hxreborn.pixelinjector.ui.util.expandIn
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private val LinkChevronSlot = 40.dp
private val ChildStartPadding = 52.dp
private val ChildShape = RoundedCornerShape(0.dp)
private val ChildMinHeight = 48.dp
private val ChildVerticalPadding = 6.dp
private val ChildValueGap = 12.dp
private val ChildValueMaxWidth = 160.dp
private val SliderLabelEndPadding = 8.dp
private const val CHILD_DIVIDER_ALPHA = 0.5f
private val ErrorBlockMargin = 8.dp
private val ErrorBlockShape = RoundedCornerShape(12.dp)
private val ErrorBlockPadding = 12.dp
private val ErrorBlockGap = 4.dp
private val ErrorMessageGap = 10.dp
private val ErrorIconSize = 20.dp
private val ErrorActionGap = 8.dp
private const val DIMMED_ALPHA = 0.38f
private const val SYMBOL_POP_START_SCALE = 0.85f

@Composable
internal fun TweakTile(
    row: TweakRow,
    error: TileError?,
    shape: RoundedCornerShape,
    actions: DashboardActions,
    match: SearchHit? = null,
    dimmed: Boolean = false,
) {
    val toggle = row.toggle
    TileShell(shape) {
        ToggleTile(
            toggle,
            tweakSymbol(toggle.tweak.key),
            actions.onToggle,
            actions.onOpen,
            match,
            Modifier.dimmed(dimmed),
        )
        TweakErrorReveal(toggle, error, actions)
        AnimatedVisibility(
            visible = toggle.checked && row.children.isNotEmpty(),
            modifier = Modifier.dimmed(dimmed),
            enter = expandIn(),
            exit = collapseOut(),
        ) {
            Column(Modifier.padding(start = ChildStartPadding)) {
                row.children.forEach { child ->
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = CHILD_DIVIDER_ALPHA))
                    when (child) {
                        is DashTile.Link -> LinkTile(child, actions.onOpen)
                        is DashTile.Slide -> SlideTile(child, actions.onSlide)
                        is DashTile.Sound -> SoundTile(child, actions.onOpen)
                        is DashTile.Toggle -> Unit
                    }
                }
            }
        }
    }
}

internal fun Modifier.dimmed(dimmed: Boolean): Modifier = if (dimmed) alpha(DIMMED_ALPHA) else this

@Composable
internal fun TileShell(
    shape: RoundedCornerShape,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        Modifier
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainer),
        content = content,
    )
}

@Composable
internal fun ColumnScope.TweakErrorReveal(
    toggle: DashTile.Toggle,
    error: TileError?,
    actions: DashboardActions,
) {
    AnimatedVisibility(
        visible = toggle.checked && error != null,
        enter = expandIn(),
        exit = collapseOut(),
    ) {
        if (error != null) TweakErrorBlock(error, toggle.tweak.key, actions.onOpen, actions.onReport)
    }
}

@Composable
internal fun TweakErrorBlock(
    error: TileError,
    tweakKey: String,
    onOpen: (Destination) -> Unit,
    onReport: (String?) -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(start = ErrorBlockMargin, end = ErrorBlockMargin, bottom = ErrorBlockMargin)
            .clip(ErrorBlockShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            .padding(ErrorBlockPadding),
        verticalArrangement = Arrangement.spacedBy(ErrorBlockGap),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(ErrorMessageGap)) {
            Icon(
                Icons.Outlined.ErrorOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(ErrorIconSize),
            )
            Text(error.text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(ErrorActionGap, Alignment.End)) {
            OutlinedButton(onClick = { onOpen(Destination.ModuleLog) }, shapes = ButtonDefaults.shapes()) {
                Text(stringResource(R.string.module_log), style = AppText.button)
            }
            if (error.reportable) {
                FilledTonalButton(onClick = { onReport(tweakKey) }, shapes = ButtonDefaults.shapes()) {
                    Text(stringResource(R.string.report), style = AppText.button)
                }
            }
        }
    }
}

@Composable
internal fun ChildTile(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable RowScope.() -> Unit,
) {
    Tile(
        shape = ChildShape,
        modifier = modifier,
        color = Color.Transparent,
        startPadding = 0.dp,
        verticalPadding = ChildVerticalPadding,
        minHeight = ChildMinHeight,
        onClick = onClick,
        content = content,
    )
}

@Composable
private fun RowScope.ChildText(
    title: String,
    description: String?,
) {
    Column(Modifier.weight(1f)) {
        Text(title, style = AppText.tileSupporting, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (description != null) {
            Text(description, style = AppText.tileSupporting, color = MaterialTheme.colorScheme.outline)
        }
    }
}

@Composable
private fun ChildValue(text: String) {
    Text(
        text,
        style = AppText.tileSupporting,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.padding(start = ChildValueGap).widthIn(max = ChildValueMaxWidth),
    )
}

@Composable
private fun ChildChevron() {
    Box(Modifier.width(LinkChevronSlot), contentAlignment = Alignment.Center) {
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
internal fun SlideTile(
    tile: DashTile.Slide,
    onSlide: (IntPref, Int) -> Unit,
) {
    var value by remember(tile.value) { mutableIntStateOf(tile.value) }
    val range = tile.slider.range
    val start = range.first.toFloat()
    val end = range.last.toFloat()
    ChildTile {
        Column(Modifier.weight(1f)) {
            Row(Modifier.padding(end = SliderLabelEndPadding), verticalAlignment = Alignment.CenterVertically) {
                ChildText(stringResource(tile.title), null)
                ChildValue(value.toString())
            }
            Text(
                stringResource(tile.slider.description),
                style = AppText.tileSupporting,
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.padding(end = SliderLabelEndPadding),
            )
            Slider(
                value = value.toFloat(),
                onValueChange = { value = it.roundToInt() },
                onValueChangeFinished = { onSlide(tile.slider.pref, value) },
                valueRange = start..end,
                steps = (range.last - range.first) / tile.slider.step - 1,
            )
        }
    }
}

@Composable
internal fun ToggleTile(
    tile: DashTile.Toggle,
    icon: ImageVector?,
    onToggle: (BoolPref, Boolean) -> Unit,
    onOpen: (Destination) -> Unit,
    match: SearchHit?,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val screen = tile.screen
    val reducedMotion = LocalReducedMotion.current
    val popScope = rememberCoroutineScope()
    val symbolScale = remember { Animatable(1f) }
    val popSpec = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    Tile(
        shape = ChildShape,
        color = Color.Transparent,
        onClick = screen?.let { { onOpen(it) } },
        checked = tile.checked.takeIf { screen == null },
        onCheckedChange = {
            haptic.performHapticFeedback(if (it) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff)
            if (it && !reducedMotion) {
                popScope.launch {
                    symbolScale.snapTo(SYMBOL_POP_START_SCALE)
                    symbolScale.animateTo(1f, popSpec)
                }
            }
            onToggle(tile.pref, it)
        },
        modifier = if (screen == null) modifier.semantics { role = Role.Switch } else modifier,
    ) {
        val iconModifier =
            Modifier.graphicsLayer {
                scaleX = symbolScale.value
                scaleY = symbolScale.value
            }
        TileLeading(icon, iconModifier)
        Column(Modifier.weight(1f)) {
            Text(
                highlighted(stringResource(tile.title), match?.titleRanges.orEmpty()),
                style = AppText.tileTitle,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                highlighted(stringResource(tile.tweak.description), match?.descriptionRanges.orEmpty()),
                style = AppText.tileSupporting,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (screen != null) {
            ChildChevron()
            return@Tile
        }
        TileSwitch(tile.checked)
    }
}

@Composable
internal fun SoundTile(
    tile: DashTile.Sound,
    onOpen: (Destination) -> Unit,
) {
    ChildTile(onClick = { onOpen(tile.sound.destination) }) {
        val label = if (tile.path.isEmpty()) stringResource(R.string.sound_none) else SystemSounds.label(tile.path)
        ChildText(stringResource(tile.title), null)
        ChildValue(label)
        ChildChevron()
    }
}

@Composable
internal fun LinkTile(
    tile: DashTile.Link,
    onOpen: (Destination) -> Unit,
) {
    ChildTile(onClick = { onOpen(tile.editor.destination) }) {
        ChildText(stringResource(tile.title), tile.editor.description?.let { stringResource(it) })
        ChildValue(tile.summary)
        ChildChevron()
    }
}
