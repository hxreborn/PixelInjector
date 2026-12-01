package eu.hxreborn.pixelinjector.ui.dashboard

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import eu.hxreborn.pixelinjector.R
import eu.hxreborn.pixelinjector.ui.util.pinnedHeaderFade

internal const val SEARCH_HEADER_KEY = "search"
private val SearchSpacing = 8.dp
private val EmptyResultPadding = 24.dp

@Composable
internal fun rememberTweakHits(
    query: String,
    sections: List<Section>,
): List<SearchHit> {
    val resources = LocalResources.current
    val configuration = LocalConfiguration.current
    val entries =
        remember(sections, configuration, resources) {
            lazy {
                sections.flatMap { section ->
                    section.rows.map { row ->
                        SearchEntry(
                            section.key,
                            section.title,
                            section.packages,
                            row.toggle.tweak.key,
                            resources.getString(row.toggle.title),
                            resources.getString(row.toggle.tweak.description),
                            row.children.map { resources.getString(it.title) },
                        )
                    }
                }
            }
        }
    return remember(query, entries) {
        if (query.isBlank()) emptyList() else searchTweaks(query, entries.value)
    }
}

@Composable
internal fun rememberClearSearch(
    query: String,
    onQueryChange: (String) -> Unit,
    active: Boolean,
): () -> Unit {
    val focus = LocalFocusManager.current
    val currentOnQueryChange by rememberUpdatedState(onQueryChange)
    val clear: () -> Unit =
        remember(focus) {
            {
                currentOnQueryChange("")
                focus.clearFocus()
            }
        }
    BackHandler(enabled = active && query.isNotBlank(), onBack = clear)
    return clear
}

@Composable
internal fun ScrollToTopOnSearch(
    query: String,
    listState: LazyListState,
) {
    val searching = query.isNotBlank()
    var wasSearching by rememberSaveable { mutableStateOf(searching) }
    LaunchedEffect(searching) {
        if (searching && !wasSearching) listState.scrollToItem(0)
        wasSearching = searching
    }
}

@Composable
internal fun DashboardSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    @StringRes placeholder: Int,
    onClear: () -> Unit,
    listState: LazyListState,
    appLabel: String? = null,
) {
    val focus = LocalFocusManager.current
    val background = MaterialTheme.colorScheme.background
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier =
            Modifier
                .fillMaxWidth()
                .pinnedHeaderFade(listState, SEARCH_HEADER_KEY, background)
                .background(background)
                .padding(bottom = SearchSpacing),
        shape = MaterialTheme.shapes.large,
        singleLine = true,
        placeholder = { Text(if (appLabel == null) stringResource(placeholder) else stringResource(placeholder, appLabel)) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon =
            if (query.isNotEmpty()) {
                {
                    IconButton(onClick = onClear) {
                        Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.clear_search))
                    }
                }
            } else {
                null
            },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focus.clearFocus() }),
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun NoTweakMatches(onClear: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(vertical = EmptyResultPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(SearchSpacing),
    ) {
        Text(
            stringResource(R.string.dashboard_search_no_match),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        TextButton(onClick = onClear, shapes = ButtonDefaults.shapes()) {
            Text(stringResource(R.string.clear_search))
        }
    }
}

@Composable
internal fun highlighted(
    text: String,
    ranges: List<IntRange>,
): AnnotatedString {
    val background = MaterialTheme.colorScheme.primaryContainer
    return remember(text, ranges, background) {
        buildAnnotatedString {
            append(text)
            ranges.forEach { addStyle(SpanStyle(background = background), it.first, it.last + 1) }
        }
    }
}
