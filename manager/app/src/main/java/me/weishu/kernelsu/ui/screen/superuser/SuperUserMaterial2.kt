package me.weishu.kernelsu.ui.screen.superuser

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import me.weishu.kernelsu.R
import me.weishu.kernelsu.data.model.AppInfo
import me.weishu.kernelsu.ui.component.AppIconImage
import me.weishu.kernelsu.ui.component.ScrollToTopOnChange
import me.weishu.kernelsu.ui.component.material2.Md2Divider
import me.weishu.kernelsu.ui.component.material2.Md2Scaffold
import me.weishu.kernelsu.ui.component.material2.Md2SearchTopAppBar
import me.weishu.kernelsu.ui.component.material2.Md2SectionHeader
import me.weishu.kernelsu.ui.component.statustag.StatusTag
import me.weishu.kernelsu.ui.theme.LocalMd2ExtendedColors
import me.weishu.kernelsu.ui.util.ownerNameForUid
import me.weishu.kernelsu.ui.viewmodel.AppSortType

@Composable
fun SuperUserPagerMaterial2(
    uiState: SuperUserUiState,
    actions: SuperUserActions,
    bottomInnerPadding: Dp,
) {
    val listState = rememberLazyListState()
    val searchListState = rememberLazyListState()
    val refreshTick = remember { mutableIntStateOf(0) }
    val haptic = LocalHapticFeedback.current

    var searchActive by remember { mutableStateOf(false) }
    var localSearchText by remember { mutableStateOf(uiState.searchStatus.searchText) }
    LaunchedEffect(uiState.searchStatus.searchText) {
        localSearchText = uiState.searchStatus.searchText
    }

    val pullRefreshState = rememberPullRefreshState(
        refreshing = uiState.isRefreshing,
        onRefresh = {
            haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
            actions.onRefresh()
            refreshTick.intValue++
        },
    )

    Md2Scaffold(
        topBar = {
            Md2SearchTopAppBar(
                title = stringResource(R.string.superuser),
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
                        actions.onClearSearch()
                    }
                },
                placeholderText = stringResource(android.R.string.search_go),
                navigationIcon = {
                    IconButton(onClick = actions.onOpenSulog) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Article,
                            contentDescription = stringResource(R.string.settings_sulog),
                        )
                    }
                },
                actions = {
                    var showSortMenu by remember { mutableStateOf(false) }
                    Box {
                        IconButton(onClick = { showSortMenu = true }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Sort,
                                contentDescription = stringResource(R.string.menu_sort),
                            )
                        }
                        DropdownMenu(
                            expanded = showSortMenu,
                            onDismissRequest = { showSortMenu = false },
                        ) {
                            val sortEntries = listOf(
                                AppSortType.NAME to R.string.sort_by_name,
                                AppSortType.PACKAGE_NAME to R.string.sort_by_package_name,
                                AppSortType.INSTALL_TIME to R.string.sort_by_install_time,
                                AppSortType.UPDATE_TIME to R.string.sort_by_update_time,
                            )
                            val sortConfig = uiState.sortConfig
                            sortEntries.forEach { (type, resId) ->
                                DropdownMenuItem(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                        actions.onUpdateSortConfig(sortConfig.withType(type))
                                        showSortMenu = false
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = stringResource(resId),
                                            modifier = Modifier.weight(1f),
                                            color = if (sortConfig.sortType == type) MaterialTheme.colors.primary else MaterialTheme.colors.onSurface,
                                        )
                                        if (sortConfig.sortType == type) {
                                            Spacer(Modifier.width(8.dp))
                                            Icon(Icons.Filled.Check, null, tint = MaterialTheme.colors.primary, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                            Md2Divider()
                            DropdownMenuItem(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                    actions.onUpdateSortConfig(sortConfig.toggleReversed())
                                    showSortMenu = false
                                }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = stringResource(R.string.sort_reverse),
                                        modifier = Modifier.weight(1f),
                                    )
                                    if (sortConfig.reversed) {
                                        Spacer(Modifier.width(8.dp))
                                        Icon(Icons.Filled.Check, null, tint = MaterialTheme.colors.primary, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }

                    var showFilterMenu by remember { mutableStateOf(false) }
                    Box {
                        IconButton(onClick = { showFilterMenu = true }) {
                            Icon(
                                imageVector = Icons.Filled.MoreVert,
                                contentDescription = stringResource(R.string.settings),
                            )
                        }
                        DropdownMenu(
                            expanded = showFilterMenu,
                            onDismissRequest = { showFilterMenu = false },
                        ) {
                            DropdownMenuItem(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                    actions.onToggleShowSystemApps()
                                    showFilterMenu = false
                                }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = stringResource(R.string.show_system_apps),
                                        modifier = Modifier.weight(1f),
                                    )
                                    if (uiState.showSystemApps) {
                                        Spacer(Modifier.width(8.dp))
                                        Icon(Icons.Filled.Check, null, tint = MaterialTheme.colors.primary, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            if (uiState.userIds.size > 1) {
                                DropdownMenuItem(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                        actions.onToggleShowOnlyPrimaryUserApps()
                                        showFilterMenu = false
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = stringResource(R.string.show_only_primary_user_apps),
                                            modifier = Modifier.weight(1f),
                                        )
                                        if (uiState.showOnlyPrimaryUserApps) {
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
            if (searchActive) {
                LaunchedEffect(localSearchText) {
                    searchListState.scrollToItem(0)
                }
                val displayList = if (localSearchText.isNotEmpty()) {
                    uiState.searchResults
                } else {
                    uiState.recentlyInstalledResults
                }
                LazyColumn(
                    state = searchListState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 16.dp + bottomInnerPadding),
                ) {
                    if (localSearchText.isEmpty() && displayList.isNotEmpty()) {
                        item {
                            Md2SectionHeader(stringResource(R.string.recently_installed))
                        }
                    }
                    itemsIndexed(displayList, key = { _, item -> item.uid }) { index, group ->
                        Md2SearchGroupItem(
                            group = group,
                            onOpenProfile = {
                                searchActive = false
                                localSearchText = ""
                                actions.onClearSearch()
                                actions.onOpenProfile(group)
                            },
                        )
                        if (index < displayList.lastIndex) {
                            Md2Divider(startIndent = 72.dp)
                        }
                    }
                }
            } else {
                val expandedUids = remember { mutableStateOf(setOf<Int>()) }
                val latestGroupedApps = rememberUpdatedState(uiState.groupedApps)
                val latestRefreshing = rememberUpdatedState(uiState.isRefreshing)
                ScrollToTopOnChange(
                    listState,
                    uiState.sortConfig,
                    uiState.showSystemApps,
                    uiState.showOnlyPrimaryUserApps,
                    refreshTick.intValue,
                    isBusy = { latestRefreshing.value },
                ) { latestGroupedApps.value }

                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 16.dp + bottomInnerPadding),
                ) {
                    itemsIndexed(uiState.groupedApps, key = { _, item -> item.uid }) { index, group ->
                        val expanded = expandedUids.value.contains(group.uid)
                        val onToggleExpand = {
                            if (group.apps.size > 1) {
                                expandedUids.value = if (expanded) {
                                    expandedUids.value - group.uid
                                } else {
                                    expandedUids.value + group.uid
                                }
                            }
                        }
                        Column {
                            Md2GroupItem(
                                group = group,
                                selected = expanded,
                                onToggleExpand = onToggleExpand,
                                onClickPrimary = { actions.onOpenProfile(group) },
                            )
                            AnimatedVisibility(
                                visible = expanded && group.apps.size > 1,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut(),
                            ) {
                                Column {
                                    group.apps.forEach { app ->
                                        Md2SimpleAppItem(app = app) {
                                            actions.onOpenProfile(group)
                                        }
                                    }
                                }
                            }
                        }
                        if (index < uiState.groupedApps.lastIndex) {
                            Md2Divider(startIndent = 72.dp)
                        }
                    }
                }
            }

            PullRefreshIndicator(
                refreshing = uiState.isRefreshing,
                state = pullRefreshState,
                modifier = Modifier.align(Alignment.TopCenter),
                contentColor = MaterialTheme.colors.primary,
            )
        }
    }
}

@Composable
private fun Md2SearchGroupItem(
    group: GroupedApps,
    onOpenProfile: () -> Unit,
) {
    Column {
        Md2GroupItem(
            group = group,
            selected = false,
            onToggleExpand = {},
            onClickPrimary = onOpenProfile,
        )
        AnimatedVisibility(
            visible = group.apps.size > 1,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            Column {
                group.apps.forEach { app ->
                    Md2SimpleAppItem(
                        app = app,
                        matched = group.matchedIdentifiers.contains(app.displayIdentifier),
                        onNavigate = onOpenProfile,
                    )
                }
            }
        }
    }
}

@Composable
private fun Md2SimpleAppItem(
    app: AppInfo,
    matched: Boolean = false,
    onNavigate: () -> Unit,
) {
    val ext = LocalMd2ExtendedColors.current
    val bg = if (matched) ext.statusActiveContainer else ext.subtleSurface
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(bg)
            .clickable(onClick = onNavigate)
            .padding(horizontal = 24.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIconImage(
            packageInfo = app.packageInfo,
            label = app.label,
            modifier = Modifier.size(36.dp),
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = app.label,
                style = MaterialTheme.typography.body1,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = app.displayIdentifier,
                style = MaterialTheme.typography.caption,
                color = ext.secondaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            imageVector = Icons.Filled.Remove,
            contentDescription = null,
            tint = ext.secondaryText,
            modifier = Modifier.size(18.dp),
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Md2GroupItem(
    group: GroupedApps,
    selected: Boolean,
    onToggleExpand: () -> Unit,
    onClickPrimary: () -> Unit,
) {
    val colors = MaterialTheme.colors
    val ext = LocalMd2ExtendedColors.current

    val userId = group.uid / 100000
    val tags = remember(group.anyAllowSu, group.shouldUmount, group.anyCustom, userId, colors, ext) {
        buildList {
            if (group.anyAllowSu) add(StatusMeta("ROOT", colors.primary, colors.onPrimary))
            if (group.shouldUmount) add(StatusMeta("UMOUNT", ext.warningContainer, ext.onWarningContainer))
            if (group.anyCustom) add(StatusMeta("CUSTOM", ext.subtleSurface, colors.onSurface))
            if (userId != 0) add(StatusMeta("USER $userId", colors.primaryVariant, colors.onPrimary))
        }
    }
    val summaryText = if (group.apps.size > 1) {
        stringResource(R.string.group_contains_apps, group.apps.size)
    } else {
        group.primary.displayIdentifier
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (selected) ext.statusActiveContainer else Color.Transparent)
            .combinedClickable(
                onClick = onClickPrimary,
                onLongClick = if (group.apps.size > 1) onToggleExpand else null,
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIconImage(
            packageInfo = group.primary.packageInfo,
            label = group.primary.label,
            modifier = Modifier.size(44.dp),
        )
        Spacer(Modifier.width(12.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = if (group.apps.size > 1) ownerNameForUid(group.uid) else group.primary.label,
                style = MaterialTheme.typography.subtitle1,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = summaryText,
                style = MaterialTheme.typography.body2,
                color = ext.secondaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (tags.isNotEmpty()) {
            Spacer(Modifier.width(8.dp))
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                tags.forEach { tag ->
                    StatusTag(
                        label = tag.label,
                        backgroundColor = tag.bg,
                        contentColor = tag.fg,
                    )
                }
            }
        }
    }
}
