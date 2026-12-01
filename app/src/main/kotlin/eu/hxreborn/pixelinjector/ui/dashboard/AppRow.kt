package eu.hxreborn.pixelinjector.ui.dashboard

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import eu.hxreborn.pixelinjector.R
import eu.hxreborn.pixelinjector.ui.component.AppGlyph
import eu.hxreborn.pixelinjector.ui.component.SectionGap
import eu.hxreborn.pixelinjector.ui.component.Tile
import eu.hxreborn.pixelinjector.ui.component.TileSwitch
import eu.hxreborn.pixelinjector.ui.component.sectionHeader
import eu.hxreborn.pixelinjector.ui.component.tileGroup
import eu.hxreborn.pixelinjector.ui.theme.AppText
import eu.hxreborn.pixelinjector.ui.util.LocalReducedMotion
import eu.hxreborn.pixelinjector.ui.util.fadeResize
import eu.hxreborn.pixelinjector.ui.util.rememberAppIcon

private val AppGlyphSize = 32.dp
private const val SETTINGS_PACKAGE = "com.android.settings"
private val CountIconSize = 16.dp
private val CountIconGap = 4.dp

internal val Section.isSystem: Boolean
    get() = group == TweakGroup.SYSTEM || group == TweakGroup.SYSTEM_UI

internal fun LazyListScope.appRows(
    model: DashboardModel,
    actions: DashboardActions,
    systemTitle: String,
    appsTitle: String,
) {
    val (system, apps) = model.sections.filter { it.rows.isNotEmpty() }.partition { it.isSystem }
    appGroup(system, systemTitle, "system", model, actions)
    if (system.isNotEmpty() && apps.isNotEmpty()) item(key = "gap:apps", contentType = "gap") { Spacer(Modifier.height(SectionGap)) }
    appGroup(apps, appsTitle, "apps", model, actions)
}

private fun LazyListScope.appGroup(
    sections: List<Section>,
    title: String,
    key: String,
    model: DashboardModel,
    actions: DashboardActions,
) {
    if (sections.isEmpty()) return
    val errors = model.errors
    val showPackages = model.showPackages
    sectionHeader(title, key = key)
    tileGroup(sections, key = { it.key }, contentType = { if (it.singleToggle != null) "app-toggle" else "app-row" }) { section, shape ->
        val single = section.singleToggle
        if (single != null) {
            AppToggleRowTile(section, single.toggle, errors[single.toggle.errorKey], shape, actions, showPackages)
        } else {
            val hasError = section.rows.any { it.toggle.checked && it.toggle.errorKey in errors }
            AppRowTile(section, shape, hasError, showPackages) { actions.onOpenApp(section.key) }
        }
    }
}

private val Section.singleToggle: TweakRow?
    get() = rows.singleOrNull()?.takeIf { it.toggle.screen == null && it.children.isEmpty() }

private data class CountLine(
    val text: String,
    val error: Boolean,
    val active: Boolean,
)

@Composable
internal fun AppRowTile(
    section: Section,
    shape: RoundedCornerShape,
    hasError: Boolean,
    showPackages: Boolean,
    onOpen: () -> Unit,
) {
    val enabled = section.enabledCount
    val total = section.tweakCount
    val line =
        if (section.scoped) {
            CountLine(stringResource(R.string.dashboard_tweak_count, enabled, total), hasError, enabled > 0)
        } else {
            CountLine(stringResource(R.string.dashboard_not_in_scope), error = false, active = false)
        }
    val state = if (line.error) stringResource(R.string.dashboard_tweak_count_failed, enabled, total) else line.text
    Tile(
        shape = shape,
        onClick = onOpen,
        modifier = Modifier.dimmed(!section.scoped).semantics { stateDescription = state },
    ) {
        AppRowIcon(section, dashboardSharedBounds("app-icon:${section.key}"))
        Column(Modifier.weight(1f)) {
            Text(
                section.title,
                modifier = dashboardSharedBounds("app-title:${section.key}"),
                style = AppText.tileTitle,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (showPackages) AppPackages(section)
            Box(Modifier.clearAndSetSemantics {}) { AppTweakCount(line) }
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
internal fun AppToggleRowTile(
    section: Section,
    toggle: DashTile.Toggle,
    error: TileError?,
    shape: RoundedCornerShape,
    actions: DashboardActions,
    showPackages: Boolean,
) {
    val haptic = LocalHapticFeedback.current
    TileShell(shape) {
        Tile(
            shape = shape,
            color = Color.Transparent,
            checked = toggle.checked,
            onCheckedChange = {
                haptic.performHapticFeedback(if (it) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff)
                actions.onToggle(toggle.pref, it)
            },
            modifier = Modifier.dimmed(!section.scoped).semantics(mergeDescendants = true) { role = Role.Switch },
        ) {
            AppRowIcon(section)
            Column(Modifier.weight(1f)) {
                Text(section.title, style = AppText.tileTitle, color = MaterialTheme.colorScheme.onSurface)
                if (showPackages) AppPackages(section)
                Text(
                    stringResource(toggle.title),
                    style = AppText.tileSupporting,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            TileSwitch(toggle.checked)
        }
        TweakErrorReveal(toggle, error, actions)
    }
}

@Composable
private fun AppPackages(section: Section) {
    Text(section.pageSubtitle, style = AppText.meta, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
internal fun AppRowIcon(
    section: Section,
    modifier: Modifier = Modifier,
) {
    val packageName = if (section.group == TweakGroup.SYSTEM) SETTINGS_PACKAGE else section.packages.firstOrNull()
    val sizePx = with(LocalDensity.current) { AppGlyphSize.roundToPx() }
    val icon = packageName?.let { key(it) { rememberAppIcon(it, sizePx) } }
    Box(modifier.size(AppGlyphSize), contentAlignment = Alignment.Center) {
        if (icon != null) {
            Image(icon, contentDescription = null, modifier = Modifier.matchParentSize())
        } else {
            AppGlyph(packageName, groupSymbols[section.group])
        }
    }
}

@Composable
private fun AppTweakCount(line: CountLine) {
    if (LocalReducedMotion.current) {
        TweakCountText(line)
    } else {
        val transform = fadeResize()
        AnimatedContent(targetState = line, transitionSpec = { transform }, label = "tweakCount") { shown ->
            TweakCountText(shown)
        }
    }
}

@Composable
private fun TweakCountText(line: CountLine) {
    val colors = MaterialTheme.colorScheme
    val color =
        when {
            line.error -> colors.error
            line.active -> colors.primary
            else -> colors.onSurfaceVariant
        }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(CountIconGap)) {
        if (line.error) Icon(Icons.Outlined.ErrorOutline, contentDescription = null, tint = color, modifier = Modifier.size(CountIconSize))
        Text(line.text, style = AppText.tileSupporting, color = color)
    }
}
