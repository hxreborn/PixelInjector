package eu.hxreborn.pixelinjector.ui.dashboard

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.HourglassTop
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.FloatingToolbarExitDirection
import androidx.compose.material3.FloatingToolbarScrollBehavior
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SplitButtonDefaults
import androidx.compose.material3.SplitButtonLayout
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TwoRowsTopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import eu.hxreborn.pixelinjector.R
import eu.hxreborn.pixelinjector.ui.component.BackButton
import eu.hxreborn.pixelinjector.ui.component.compactHeight
import eu.hxreborn.pixelinjector.ui.component.readableGutter
import eu.hxreborn.pixelinjector.ui.navigation.Destination
import eu.hxreborn.pixelinjector.ui.support.SupportState
import eu.hxreborn.pixelinjector.ui.theme.AppText
import eu.hxreborn.pixelinjector.ui.util.LocalReducedMotion
import eu.hxreborn.pixelinjector.ui.util.verticalScrollbar

private val TopBarExpandedHeight = 152.dp
private val TopBarTitleOnlyHeight = 120.dp
private val TitleBottomPadding = 28.dp
private val ToolbarOverlap = (-20).dp
private val ToolbarClearance = 96.dp
private val ToolbarButtonSize = 48.dp
private val ToolbarGap = 4.dp
private val ChevronSize = 22.dp
private val ToolbarEdge = 1.dp
private val ToolbarPadding = 8.dp
private val LeadingButtonPadding = PaddingValues(start = 16.dp, end = 14.dp)
private const val CHEVRON_OPEN_ROTATION = 180f
private const val RELOAD_COUNT_ALPHA = 0.85f
private val ReloadIndicatorSize = 24.dp
private val TitleStartPadding = 8.dp

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun DashboardScaffold(
    state: DashboardState,
    support: SupportState,
    targetsOpen: Boolean,
    reloading: Boolean,
    actions: DashboardActions,
    listState: LazyListState,
    title: @Composable (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: (@Composable () -> Unit)? = null,
    onBack: (() -> Unit)? = null,
    snackbar: SnackbarHostState? = null,
    content: LazyListScope.() -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val toolbarScrollBehavior = FloatingToolbarDefaults.exitAlwaysScrollBehavior(exitDirection = FloatingToolbarExitDirection.Bottom)
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection).nestedScroll(toolbarScrollBehavior),
        contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
        snackbarHost = {
            if (snackbar != null) {
                SnackbarHost(
                    snackbar,
                    Modifier
                        .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                        .padding(bottom = ToolbarClearance),
                )
            }
        },
        topBar = {
            TwoRowsTopAppBar(
                title = { expanded ->
                    SharedTitleVisibility({ scrollBehavior.state.collapsedFraction == 0f }) {
                        Box(Modifier.padding(start = TitleStartPadding)) { title(expanded) }
                    }
                },
                subtitle =
                    subtitle?.let { content ->
                        { expanded ->
                            if (expanded) Box(Modifier.padding(start = TitleStartPadding, bottom = TitleBottomPadding)) { content() }
                        }
                    },
                navigationIcon = {
                    if (onBack != null) {
                        BackButton(onBack)
                    }
                },
                actions = { OverflowMenu(actions) },
                expandedHeight =
                    when {
                        compactHeight() -> TopAppBarDefaults.TopAppBarExpandedHeight
                        subtitle == null -> TopBarTitleOnlyHeight
                        else -> TopBarExpandedHeight
                    },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        val gutter = readableGutter()
        Box(Modifier.fillMaxSize().padding(innerPadding).consumeWindowInsets(innerPadding)) {
            Toolbar(
                bound = state.bound,
                reloadCount = state.reloadCount,
                reloading = reloading,
                targetsOpen = targetsOpen,
                onOpenSettings = actions.onOpenSettings,
                badge =
                    when {
                        support.needsReply -> stringResource(R.string.settings_reply_badge)
                        support.available != null -> stringResource(R.string.settings_update_badge)
                        else -> null
                    },
                onHotReload = actions.onHotReload,
                onToggleTargets = actions.onToggleTargets,
                scrollBehavior = toolbarScrollBehavior,
                modifier =
                    Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .offset(y = ToolbarOverlap)
                        .zIndex(1f),
            )
            LazyColumn(
                state = listState,
                modifier =
                    Modifier
                        .fillMaxSize()
                        .imePadding()
                        .verticalScrollbar(listState),
                contentPadding = PaddingValues(start = gutter, end = gutter, bottom = ToolbarClearance + navBottom),
                content = content,
            )
        }
    }
}

@Composable
private fun OverflowMenu(actions: DashboardActions) {
    var open by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { open = true }, shapes = IconButtonDefaults.shapes()) {
            Icon(Icons.Filled.MoreVert, contentDescription = stringResource(R.string.more_options))
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            OverflowItem(Icons.Outlined.Description, R.string.module_log) {
                open = false
                actions.onOpen(Destination.ModuleLog)
            }
            OverflowItem(Icons.Outlined.History, R.string.changelog) {
                open = false
                actions.onOpen(Destination.Changelog)
            }
            OverflowItem(Icons.Outlined.Settings, R.string.settings) {
                open = false
                actions.onOpenSettings()
            }
            OverflowItem(Icons.Outlined.BugReport, R.string.send_report) {
                open = false
                actions.onReport(null)
            }
            OverflowItem(Icons.Outlined.Info, R.string.settings_about) {
                open = false
                actions.onOpen(Destination.About)
            }
        }
    }
}

@Composable
private fun OverflowItem(
    icon: ImageVector,
    label: Int,
    onClick: () -> Unit,
) {
    DropdownMenuItem(
        text = { Text(stringResource(label)) },
        leadingIcon = { Icon(icon, contentDescription = null) },
        onClick = onClick,
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun Toolbar(
    bound: Boolean,
    reloadCount: Int,
    reloading: Boolean,
    targetsOpen: Boolean,
    onOpenSettings: () -> Unit,
    badge: String?,
    onHotReload: () -> Unit,
    onToggleTargets: () -> Unit,
    scrollBehavior: FloatingToolbarScrollBehavior,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    HorizontalFloatingToolbar(
        expanded = true,
        modifier =
            modifier
                .then(dashboardSharedElement("dashboard-toolbar"))
                .then(
                    with(scrollBehavior) {
                        Modifier.floatingScrollBehavior()
                    },
                ).border(ToolbarEdge, colors.outlineVariant, CircleShape),
        colors =
            FloatingToolbarDefaults.standardFloatingToolbarColors(
                toolbarContainerColor = colors.surfaceContainerHighest,
                toolbarContentColor = colors.onSurface,
            ),
        contentPadding = PaddingValues(horizontal = ToolbarPadding),
    ) {
        SplitButtonLayout(
            leadingButton = {
                val busy = stringResource(R.string.reload_busy)
                SplitButtonDefaults.LeadingButton(
                    onClick = onHotReload,
                    enabled = bound && !reloading,
                    modifier =
                        Modifier.height(ToolbarButtonSize).semantics {
                            if (reloading) stateDescription = busy
                        },
                    contentPadding = LeadingButtonPadding,
                ) {
                    ReloadIcon(reloading)
                    Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                    Text(stringResource(R.string.reload), style = AppText.button)
                    if (reloadCount > 0) {
                        Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                        Text(
                            reloadCount.toString(),
                            style = AppText.button,
                            color = LocalContentColor.current.copy(alpha = RELOAD_COUNT_ALPHA),
                        )
                    }
                }
            },
            trailingButton = {
                SplitButtonDefaults.TrailingButton(
                    checked = targetsOpen,
                    onCheckedChange = { onToggleTargets() },
                    modifier = Modifier.size(ToolbarButtonSize),
                    contentPadding = PaddingValues(0.dp),
                ) {
                    val rotation by animateFloatAsState(
                        if (targetsOpen) CHEVRON_OPEN_ROTATION else 0f,
                        animationSpec = if (LocalReducedMotion.current) snap() else MaterialTheme.motionScheme.fastSpatialSpec(),
                        label = "chevron",
                    )
                    Icon(
                        Icons.Filled.KeyboardArrowUp,
                        contentDescription = stringResource(R.string.targets_sheet_open),
                        modifier = Modifier.size(ChevronSize).graphicsLayer { rotationZ = rotation },
                    )
                }
            },
        )
        Spacer(Modifier.width(ToolbarGap))
        IconButton(
            onClick = onOpenSettings,
            shapes = IconButtonDefaults.shapes(),
            modifier =
                Modifier.size(ToolbarButtonSize).semantics {
                    if (badge != null) stateDescription = badge
                },
        ) {
            BadgedBox(badge = { if (badge != null) Badge() }) {
                Icon(Icons.Outlined.Settings, contentDescription = stringResource(R.string.settings))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ReloadIcon(reloading: Boolean) {
    if (reloading && !LocalReducedMotion.current) {
        LoadingIndicator(modifier = Modifier.size(ReloadIndicatorSize), color = LocalContentColor.current)
    } else if (reloading) {
        Icon(Icons.Outlined.HourglassTop, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
    } else {
        Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
    }
}
