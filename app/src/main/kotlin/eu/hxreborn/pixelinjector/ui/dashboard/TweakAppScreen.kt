package eu.hxreborn.pixelinjector.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import eu.hxreborn.pixelinjector.R
import eu.hxreborn.pixelinjector.ui.component.SectionGap
import eu.hxreborn.pixelinjector.ui.component.SectionHeader
import eu.hxreborn.pixelinjector.ui.component.breakAtDots
import eu.hxreborn.pixelinjector.ui.component.tileGroup
import eu.hxreborn.pixelinjector.ui.navigation.Destination
import eu.hxreborn.pixelinjector.ui.support.SupportState
import eu.hxreborn.pixelinjector.ui.theme.AppText

private val TitleIconGap = 8.dp
private const val NOT_IN_SCOPE_KEY = "not-in-scope"
private const val STATUS_KEY = "status"
private const val CATEGORY_HEADER = "category-header"
private const val FRAMEWORK_PACKAGE = "android"

internal val Section.pageSubtitle: String
    get() = if (group == TweakGroup.SYSTEM) FRAMEWORK_PACKAGE else packages.joinToString().breakAtDots()

@Composable
internal fun TweakAppScreen(
    section: Section,
    errors: Map<String, TileError>,
    failing: Int,
    state: DashboardState,
    support: SupportState,
    targetsOpen: Boolean,
    reloading: Boolean,
    actions: DashboardActions,
    onBack: () -> Unit,
    active: Boolean,
) {
    val listState = rememberLazyListState()
    var query by rememberSaveable { mutableStateOf("") }
    val hits = rememberTweakHits(query, remember(section) { listOf(section) })
    val clearSearch = rememberClearSearch(query, { query = it }, active)
    ScrollToTopOnSearch(query, listState)
    val status = state.moduleStatus(support.framework, failing)
    DashboardScaffold(
        state,
        support,
        targetsOpen,
        reloading,
        actions,
        listState,
        title = { expanded ->
            Row(horizontalArrangement = Arrangement.spacedBy(TitleIconGap), verticalAlignment = Alignment.CenterVertically) {
                if (expanded) AppRowIcon(section, dashboardSharedBounds("app-icon:${section.key}"))
                Text(
                    section.title,
                    modifier = if (expanded) dashboardSharedBounds("app-title:${section.key}") else Modifier,
                    style = if (expanded) AppText.appBarTitle else MaterialTheme.typography.titleLarge,
                    maxLines = if (expanded) 2 else 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        },
        subtitle = {
            Text(section.pageSubtitle, style = AppText.appBarVersion, color = MaterialTheme.colorScheme.onSurfaceVariant)
        },
        onBack = { if (query.isNotBlank()) clearSearch() else onBack() },
    ) {
        if (!status.healthy) {
            item(key = STATUS_KEY, contentType = STATUS_KEY) {
                Spacer(Modifier.height(StatusTopGap))
                StatusCard(
                    status,
                    actions.onRestart,
                    actions.onRefresh,
                    onModuleLog = { actions.onOpen(Destination.ModuleLog) },
                )
                Spacer(Modifier.height(SectionGap))
            }
        }
        if (!section.scoped && status.healthy) {
            item(key = NOT_IN_SCOPE_KEY, contentType = NOT_IN_SCOPE_KEY) {
                Spacer(Modifier.height(StatusTopGap))
                AppNotInScopeCard(section.title)
                Spacer(Modifier.height(SectionGap))
            }
        }
        stickyHeader(key = SEARCH_HEADER_KEY, contentType = SEARCH_HEADER_KEY) {
            DashboardSearchField(query, { query = it }, R.string.dashboard_search_in_app, clearSearch, listState, section.title)
        }
        val matches = hits.takeIf { query.isNotBlank() }
        if (matches?.isEmpty() == true) {
            item(key = "no-matches", contentType = "no-matches") { NoTweakMatches(clearSearch) }
        } else {
            tweakRows(section, errors, actions, matches)
        }
    }
}

@Composable
internal fun TweakAppPending(
    state: DashboardState,
    support: SupportState,
    targetsOpen: Boolean,
    reloading: Boolean,
    actions: DashboardActions,
    onBack: () -> Unit,
) {
    DashboardScaffold(
        state,
        support,
        targetsOpen,
        reloading,
        actions,
        rememberLazyListState(),
        title = {},
        onBack = onBack,
    ) {}
}

internal fun LazyListScope.tweakRows(
    section: Section,
    errors: Map<String, TileError>,
    actions: DashboardActions,
    matches: List<SearchHit>? = null,
) {
    val matchesByKey = matches?.associateBy { it.entry.tweakKey }
    val tiles = { rows: List<TweakRow> ->
        tileGroup(rows, key = { "${section.key}:${it.toggle.tweak.key}" }, contentType = { "tweak" }) { row, shape ->
            val key = row.toggle.tweak.key
            TweakTile(row, errors[row.toggle.errorKey], shape, actions, match = matchesByKey?.get(key), dimmed = !section.scoped)
        }
    }
    if (matchesByKey != null) {
        val catalog = section.rows.associateBy { it.toggle.tweak.key }
        tiles(matchesByKey.keys.mapNotNull(catalog::get))
        return
    }
    val rowsByCategory = section.rows.groupBy { it.toggle.tweak.category }
    tiles(rowsByCategory[null].orEmpty())
    TweakCategory.entries.forEach { category ->
        val rows = rowsByCategory[category] ?: return@forEach
        item(key = "category:${category.name}", contentType = CATEGORY_HEADER) {
            Column(Modifier.padding(top = SectionGap)) { SectionHeader(stringResource(category.title)) }
        }
        tiles(rows)
    }
}
