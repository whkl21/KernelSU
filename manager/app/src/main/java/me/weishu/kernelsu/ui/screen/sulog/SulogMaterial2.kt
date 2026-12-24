package me.weishu.kernelsu.ui.screen.sulog

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.AlertDialog
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.ScrollToTopOnChange
import me.weishu.kernelsu.ui.component.material2.Md2BackButton
import me.weishu.kernelsu.ui.component.material2.Md2Card
import me.weishu.kernelsu.ui.component.material2.Md2DialogTitle
import me.weishu.kernelsu.ui.component.material2.Md2Divider
import me.weishu.kernelsu.ui.component.material2.Md2DropdownItem
import me.weishu.kernelsu.ui.component.material2.Md2Scaffold
import me.weishu.kernelsu.ui.component.material2.Md2SearchTopAppBar
import me.weishu.kernelsu.ui.component.statustag.StatusTag
import me.weishu.kernelsu.ui.theme.LocalMd2ExtendedColors
import me.weishu.kernelsu.ui.util.SulogEntry
import me.weishu.kernelsu.ui.util.SulogEventFilter

@Composable
fun SulogScreenMaterial2(
    state: SulogScreenState,
    actions: SulogActions,
) {
    val listState = rememberLazyListState()
    val searchListState = rememberLazyListState()
    val haptic = LocalHapticFeedback.current
    val fileSelector = buildSulogFileSelector(state.files, state.selectedFilePath)
    var selectedEntry by remember { mutableStateOf<SulogEntry?>(null) }
    var showFilterMenu by remember { mutableStateOf(false) }
    var searchActive by remember { mutableStateOf(false) }
    var localSearchText by remember { mutableStateOf(state.searchText) }

    LaunchedEffect(state.searchText) {
        localSearchText = state.searchText
    }

    selectedEntry?.let { entry ->
        AlertDialog(
            onDismissRequest = { selectedEntry = null },
            title = { Md2DialogTitle(sulogEntryTitle(entry)) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    SelectionContainer {
                        Text(
                            text = sulogEntryDetailText(entry),
                            style = MaterialTheme.typography.caption,
                            fontFamily = FontFamily.Monospace,
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedEntry = null }) {
                    Text(stringResource(android.R.string.ok))
                }
            },
        )
    }

    val pullRefreshState = rememberPullRefreshState(
        refreshing = state.isLoading || state.isRefreshing,
        onRefresh = {
            haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
            actions.onRefresh()
        },
    )

    Md2Scaffold(
        topBar = {
            Md2SearchTopAppBar(
                title = stringResource(R.string.settings_sulog),
                searchText = localSearchText,
                onSearchTextChange = {
                    localSearchText = it
                    actions.onSearchTextChange(it)
                },
                searchActive = searchActive,
                onSearchActiveChange = { active ->
                    searchActive = active
                    if (!active) {
                        localSearchText = ""
                        actions.onSearchTextChange("")
                    }
                },
                placeholderText = stringResource(android.R.string.search_go),
                navigationIcon = { Md2BackButton(onClick = actions.onBack) },
                actions = {
                    IconButton(onClick = actions.onCleanFile) {
                        Icon(
                            imageVector = Icons.Filled.DeleteSweep,
                            contentDescription = stringResource(R.string.sulog_clean_title),
                        )
                    }
                    Box {
                        IconButton(onClick = { showFilterMenu = true }) {
                            Icon(
                                imageVector = Icons.Filled.FilterList,
                                contentDescription = stringResource(R.string.sulog_filter_title),
                            )
                        }
                        DropdownMenu(
                            expanded = showFilterMenu,
                            onDismissRequest = { showFilterMenu = false },
                        ) {
                            SulogEventFilter.entries.forEach { filter ->
                                DropdownMenuItem(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                        actions.onToggleFilter(filter)
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = sulogFilterLabel(filter),
                                            modifier = Modifier.weight(1f),
                                        )
                                        if (filter in state.selectedFilters) {
                                            Spacer(Modifier.width(8.dp))
                                            Icon(Icons.Filled.Check, null, tint = MaterialTheme.colors.primary, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .pullRefresh(pullRefreshState),
        ) {
            val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() +
                WindowInsets.captionBar.asPaddingValues().calculateBottomPadding()

            if (searchActive) {
                val latestVisibleEntries = rememberUpdatedState(state.visibleEntries)
                ScrollToTopOnChange(searchListState, state.searchText) { latestVisibleEntries.value }
                LazyColumn(
                    state = searchListState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 16.dp + navBottom),
                ) {
                    md2SulogEntriesSection(
                        entries = state.visibleEntries,
                        errorMessage = state.errorMessage,
                        onEntryClick = { selectedEntry = it },
                    )
                }
            } else {
                val latestBrowseEntries = rememberUpdatedState(state.browseEntries)
                ScrollToTopOnChange(listState, state.selectedFilters, state.selectedFilePath) { latestBrowseEntries.value }
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 12.dp, bottom = 16.dp + navBottom),
                ) {
                    item {
                        Md2SulogStatusSection(state, actions)
                    }
                    item {
                        Md2Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Md2DropdownItem(
                                title = stringResource(R.string.sulog_log_files),
                                items = fileSelector.items,
                                enabled = fileSelector.items.isNotEmpty(),
                                selectedIndex = fileSelector.selectedIndex,
                                onItemSelected = { index ->
                                    state.files.getOrNull(index)?.let { file ->
                                        actions.onSelectFile(file.path)
                                    }
                                },
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                    md2SulogEntriesSection(
                        entries = state.browseEntries,
                        errorMessage = state.errorMessage,
                        onEntryClick = { selectedEntry = it },
                    )
                }
            }

            PullRefreshIndicator(
                refreshing = state.isLoading || state.isRefreshing,
                state = pullRefreshState,
                modifier = Modifier.align(Alignment.TopCenter),
                contentColor = MaterialTheme.colors.primary,
            )
        }
    }
}

private fun LazyListScope.md2SulogEntriesSection(
    entries: List<SulogEntry>,
    errorMessage: String?,
    onEntryClick: (SulogEntry) -> Unit,
) {
    if (errorMessage != null) {
        item {
            val ext = LocalMd2ExtendedColors.current
            Box(
                modifier = Modifier
                    .fillParentMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(stringResource(R.string.sulog_failed_to_load), color = ext.secondaryText)
                    Text(
                        text = errorMessage,
                        color = ext.secondaryText,
                        style = MaterialTheme.typography.caption,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    } else {
        itemsIndexed(entries, key = { index, entry -> "$index-${entry.key}" }) { index, entry ->
            val ext = LocalMd2ExtendedColors.current
            val colors = MaterialTheme.colors
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onEntryClick(entry) }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = sulogEntryTitle(entry),
                        style = MaterialTheme.typography.subtitle1,
                    )
                    sulogEntryDescription(entry)?.let { desc ->
                        Text(
                            text = desc,
                            style = MaterialTheme.typography.body2,
                            color = ext.secondaryText,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    entry.timestampText?.let { ts ->
                        Text(
                            text = ts,
                            style = MaterialTheme.typography.caption,
                            color = ext.secondaryText,
                        )
                    }
                    val tags = sulogEntrySummaryTags(entry)
                    if (tags.isNotEmpty()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            val palette = listOf(
                                colors.primary to colors.onPrimary,
                                colors.primaryVariant to colors.onPrimary,
                                ext.subtleSurface to colors.onSurface,
                            )
                            tags.forEachIndexed { tagIdx, tag ->
                                val (bg, fg) = palette.getOrElse(tagIdx) { palette.last() }
                                StatusTag(label = tag, backgroundColor = bg, contentColor = fg)
                            }
                        }
                    }
                }
                sulogEntryStatus(entry)?.let { status ->
                    Spacer(Modifier.width(8.dp))
                    Text(text = status, style = MaterialTheme.typography.caption, color = ext.secondaryText)
                }
            }
            if (index < entries.lastIndex) {
                Md2Divider(startIndent = 16.dp)
            }
        }
    }
}

@Composable
private fun Md2SulogStatusSection(
    state: SulogScreenState,
    actions: SulogActions,
) {
    val ext = LocalMd2ExtendedColors.current

    @Composable
    fun Banner(text: String, action: (@Composable () -> Unit)? = null) {
        Md2Card(
            backgroundColor = ext.errorContainer,
            contentColor = ext.onErrorContainer,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.body2,
                    color = ext.onErrorContainer,
                    modifier = Modifier.weight(1f),
                )
                action?.invoke()
            }
        }
    }

    when (state.sulogStatus) {
        "unsupported" -> Banner(stringResource(R.string.sulog_unsupported_title))
        "managed" -> Banner(stringResource(R.string.feature_status_managed_summary))
        "forced" -> Banner(stringResource(R.string.feature_status_forced_summary))
        "supported" if !state.isSulogEnabled -> Banner(
            text = stringResource(R.string.sulog_disabled_title),
            action = {
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = actions.onEnableSulog,
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = MaterialTheme.colors.error,
                        contentColor = MaterialTheme.colors.onError,
                    ),
                ) {
                    Text(stringResource(R.string.sulog_enable_action))
                }
            },
        )
        else -> Unit
    }
}
