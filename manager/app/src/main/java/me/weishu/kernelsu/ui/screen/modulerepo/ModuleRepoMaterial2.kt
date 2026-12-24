package me.weishu.kernelsu.ui.screen.modulerepo

import android.annotation.SuppressLint
import android.content.Context
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.Button
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.OutlinedButton
import androidx.compose.material.Tab
import androidx.compose.material.TabRow
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.automirrored.outlined.ChromeReaderMode
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.InstallMobile
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import me.weishu.kernelsu.R
import me.weishu.kernelsu.data.model.RepoModule
import me.weishu.kernelsu.data.model.RepoRelease
import me.weishu.kernelsu.ui.component.ScrollToTopOnChange
import me.weishu.kernelsu.ui.component.dialog.ConfirmDialogHandle
import me.weishu.kernelsu.ui.component.dialog.rememberConfirmDialog
import me.weishu.kernelsu.ui.component.markdown.LazyDocumentColumn
import me.weishu.kernelsu.ui.component.markdown.NativeDocumentContent
import me.weishu.kernelsu.ui.component.markdown.rememberNativeDocument
import me.weishu.kernelsu.ui.component.material2.Md2BackButton
import me.weishu.kernelsu.ui.component.material2.Md2Card
import me.weishu.kernelsu.ui.component.material2.Md2CardGroup
import me.weishu.kernelsu.ui.component.material2.Md2Divider
import me.weishu.kernelsu.ui.component.material2.Md2ListItem
import me.weishu.kernelsu.ui.component.material2.Md2Scaffold
import me.weishu.kernelsu.ui.component.material2.Md2SearchTopAppBar
import me.weishu.kernelsu.ui.component.material2.Md2TopAppBar
import me.weishu.kernelsu.ui.component.statustag.StatusTag
import me.weishu.kernelsu.ui.screen.scriptrun.lastRunText
import me.weishu.kernelsu.ui.theme.LocalMd2ExtendedColors
import me.weishu.kernelsu.ui.theme.LocalModuleDescriptionMaxLines
import me.weishu.kernelsu.ui.util.PagerNavigationSpringSpec
import me.weishu.kernelsu.ui.util.isDownloadAvailable
import me.weishu.kernelsu.ui.util.rememberContentReady
import java.text.NumberFormat

@SuppressLint("LocalContextGetResourceValueCall")
@Composable
fun ModuleRepoScreenMaterial2(
    state: ModuleRepoUiState,
    actions: ModuleRepoActions,
) {
    val haptic = LocalHapticFeedback.current
    val listState = rememberLazyListState()
    val searchListState = rememberLazyListState()
    val refreshTick = remember { mutableIntStateOf(0) }
    val iconLoader = rememberRepoIconLoader()
    var searchActive by remember { mutableStateOf(false) }

    val pullRefreshState = rememberPullRefreshState(
        refreshing = state.isRefreshing,
        onRefresh = {
            haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
            actions.onRefresh()
            refreshTick.intValue++
        },
    )

    Md2Scaffold(
        topBar = {
            Md2SearchTopAppBar(
                title = stringResource(R.string.module_repos),
                searchText = state.searchStatus.searchText,
                onSearchTextChange = actions.onSearchTextChange,
                searchActive = searchActive,
                onSearchActiveChange = { active ->
                    searchActive = active
                    if (!active) actions.onClearSearch()
                },
                placeholderText = stringResource(android.R.string.search_go),
                navigationIcon = { Md2BackButton(onClick = actions.onBack) },
                actions = {
                    var showSortMenu by remember { mutableStateOf(false) }
                    Box {
                        IconButton(onClick = { showSortMenu = true }) {
                            Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = stringResource(R.string.menu_sort))
                        }
                        DropdownMenu(
                            expanded = showSortMenu,
                            onDismissRequest = { showSortMenu = false },
                        ) {
                            val sortOptions = listOf(
                                RepoSort.UPDATED to R.string.module_repos_sort_updated,
                                RepoSort.NAME to R.string.module_repos_sort_name,
                                RepoSort.STARS to R.string.module_repos_sort_stars,
                            )
                            sortOptions.forEach { (order, resId) ->
                                DropdownMenuItem(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                        actions.onSetSortOrder(order)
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
                                            color = if (state.sortOrder == order) MaterialTheme.colors.primary else MaterialTheme.colors.onSurface,
                                        )
                                        if (state.sortOrder == order) {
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
        val isLoading = state.modules.isEmpty()
        val hadDataOnEntry = remember { state.modules.isNotEmpty() }
        val contentReady = hadDataOnEntry || rememberContentReady()

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .pullRefresh(pullRefreshState),
        ) {
            if (!contentReady || isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    val emptyMessage = state.emptyStateMessage
                    if (emptyMessage != null) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = stringResource(emptyMessage),
                                color = LocalMd2ExtendedColors.current.secondaryText,
                            )
                            Spacer(Modifier.height(12.dp))
                            Button(onClick = actions.onRefresh) {
                                Text(stringResource(R.string.network_retry))
                            }
                        }
                    } else {
                        CircularProgressIndicator()
                    }
                }
            } else if (searchActive) {
                val latestSearchResults = rememberUpdatedState(state.searchResults)
                ScrollToTopOnChange(searchListState, state.searchStatus.searchText) { latestSearchResults.value }
                Md2RepoModuleList(
                    iconLoader = iconLoader,
                    modules = state.searchResults,
                    installedVersions = state.installedVersions,
                    listState = searchListState,
                    onModuleClick = {
                        searchActive = false
                        actions.onClearSearch()
                        actions.onOpenRepoDetail(it)
                    },
                )
            } else {
                val latestModules = rememberUpdatedState(state.modules)
                val latestRefreshing = rememberUpdatedState(state.isRefreshing)
                ScrollToTopOnChange(
                    listState,
                    state.sortOrder,
                    refreshTick.intValue,
                    isBusy = { latestRefreshing.value },
                ) { latestModules.value }
                Md2RepoModuleList(
                    iconLoader = iconLoader,
                    modules = state.modules,
                    installedVersions = state.installedVersions,
                    stale = state.stale,
                    listState = listState,
                    onModuleClick = actions.onOpenRepoDetail,
                )
            }

            PullRefreshIndicator(
                refreshing = state.isRefreshing,
                state = pullRefreshState,
                modifier = Modifier.align(Alignment.TopCenter),
                contentColor = MaterialTheme.colors.primary,
            )
        }
    }
}

@Composable
private fun Md2RepoBadges(
    metamodule: Boolean,
    isScript: Boolean,
    installState: RepoInstallState,
) {
    val ext = LocalMd2ExtendedColors.current
    val hasAny = metamodule || isScript || installState != RepoInstallState.NONE
    if (!hasAny) return

    Row(
        modifier = Modifier.padding(top = 6.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (metamodule) {
            StatusTag(
                label = "META",
                backgroundColor = MaterialTheme.colors.primary,
                contentColor = MaterialTheme.colors.onPrimary,
            )
        }
        if (isScript) {
            StatusTag(
                label = stringResource(R.string.module_repo_script_badge),
                backgroundColor = ext.warningContainer,
                contentColor = ext.onWarningContainer,
            )
        }
        when (installState) {
            RepoInstallState.UPDATABLE -> StatusTag(
                label = stringResource(R.string.module_repo_update_available),
                backgroundColor = MaterialTheme.colors.primary,
                contentColor = MaterialTheme.colors.onPrimary,
            )

            RepoInstallState.INSTALLED -> StatusTag(
                label = stringResource(R.string.module_repo_installed),
                backgroundColor = ext.subtleSurface,
                contentColor = MaterialTheme.colors.onSurface,
            )

            RepoInstallState.NONE -> Unit
        }
    }
}

@Composable
private fun Md2RepoModuleList(
    iconLoader: RepoIconLoader,
    modules: List<RepoModule>,
    installedVersions: Map<String, Int>,
    listState: LazyListState,
    stale: Boolean = false,
    bottomPadding: Dp = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
    onModuleClick: (RepoModule) -> Unit,
) {
    val ext = LocalMd2ExtendedColors.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = listState,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(
            start = 12.dp,
            end = 12.dp,
            top = 12.dp,
            bottom = 16.dp + bottomPadding,
        ),
    ) {
        if (stale) {
            item(key = "__notice_stale", contentType = "notice") {
                Text(
                    text = stringResource(R.string.module_repo_using_cache),
                    style = MaterialTheme.typography.caption,
                    color = ext.secondaryText,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }
        }
        items(modules, key = { it.moduleId }, contentType = { "module" }) { module ->
            val moduleAuthor = stringResource(id = R.string.module_author)
            val installState = repoInstallStateOf(module, installedVersions)
            val maxLinesLimit = LocalModuleDescriptionMaxLines.current
            var summaryExpanded by rememberSaveable(module.moduleId) { mutableStateOf(false) }

            Md2Card(
                modifier = Modifier.fillMaxWidth(),
                onClick = { onModuleClick(module) },
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp, 14.dp, 16.dp, 10.dp)
                ) {
                    if (module.moduleName.isNotEmpty()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RepoModuleIcon(iconLoader, module.iconUrl, Modifier.padding(end = 8.dp))
                            Text(
                                text = module.moduleName,
                                style = MaterialTheme.typography.subtitle1.copy(fontWeight = FontWeight.Medium),
                            )
                        }
                    }
                    Text(
                        text = "ID: ${module.moduleId}",
                        style = MaterialTheme.typography.caption,
                        color = ext.secondaryText,
                    )
                    if (module.authors.isNotEmpty()) {
                        Text(
                            text = "$moduleAuthor: ${module.authors}",
                            style = MaterialTheme.typography.caption,
                            color = ext.secondaryText,
                        )
                    }
                    if (module.summary.isNotEmpty()) {
                        Text(
                            text = module.summary,
                            style = MaterialTheme.typography.body2,
                            color = ext.secondaryText,
                            maxLines = if (summaryExpanded) Int.MAX_VALUE else maxLinesLimit,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp)
                                .clickable { summaryExpanded = !summaryExpanded },
                        )
                    }

                    Md2RepoBadges(module.metamodule, module.isScript, installState)

                    Spacer(Modifier.height(6.dp))
                    Md2Divider()
                    Spacer(Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = module.latestVersion,
                            style = MaterialTheme.typography.caption,
                            color = ext.secondaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        module.stars?.takeIf { it > 0 }?.let { stars ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(start = 12.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = stringResource(R.string.module_repos_sort_stars),
                                    tint = ext.secondaryText,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = formatStarCount(stars),
                                    style = MaterialTheme.typography.caption,
                                    color = ext.secondaryText,
                                    modifier = Modifier.padding(start = 4.dp),
                                )
                            }
                        }
                        Spacer(Modifier.weight(1f))
                        if (module.latestReleaseTime.isNotEmpty()) {
                            Text(
                                text = module.latestReleaseTime,
                                style = MaterialTheme.typography.caption,
                                color = ext.secondaryText,
                            )
                        }
                    }
                }
            }
        }
    }
}

@SuppressLint("StringFormatInvalid", "DefaultLocale")
@Composable
fun ModuleRepoDetailScreenMaterial2(
    state: ModuleRepoDetailUiState,
    actions: ModuleRepoDetailActions,
) {
    val module = state.module
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val ext = LocalMd2ExtendedColors.current
    val confirmTitle = stringResource(if (state.isScript) R.string.script_run_title else R.string.module_install)
    var pendingDownload by remember { mutableStateOf<(() -> Unit)?>(null) }
    val confirmDialog = rememberConfirmDialog(onConfirm = { pendingDownload?.invoke() })

    val tabs = listOf(
        stringResource(R.string.tab_readme),
        stringResource(R.string.tab_releases),
        stringResource(R.string.tab_info),
    )
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { tabs.size })

    Md2Scaffold(
        topBar = {
            Column {
                Md2TopAppBar(
                    title = {
                        Text(
                            text = state.detail?.module?.moduleName ?: module.moduleName,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    navigationIcon = { Md2BackButton(onClick = actions.onBack) },
                    actions = {
                        if (state.webUrl.isNotEmpty()) {
                            IconButton(onClick = actions.onOpenWebUrl) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.ChromeReaderMode,
                                    contentDescription = null,
                                )
                            }
                        }
                    },
                    elevation = 0.dp,
                )
                TabRow(
                    selectedTabIndex = pagerState.currentPage,
                    backgroundColor = ext.appBarColor,
                    contentColor = ext.onAppBarColor,
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = pagerState.currentPage == index,
                            onClick = {
                                scope.launch {
                                    pagerState.animateScrollToPage(
                                        page = index,
                                        animationSpec = PagerNavigationSpringSpec,
                                    )
                                }
                            },
                            text = { Text(text = title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val uriHandler = remember(actions) {
            object : UriHandler {
                override fun openUri(uri: String) = actions.onOpenUrl(uri)
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            overscrollEffect = null,
        ) { page ->
            when (page) {
                0 -> Md2ReadmePage(state = state, onRetry = actions.onRetry, bottomPadding = navBottom + 16.dp)
                1 -> Md2ReleasesPage(
                    state = state,
                    onRetry = actions.onRetry,
                    bottomPadding = navBottom + 16.dp,
                    confirmTitle = confirmTitle,
                    confirmDialog = confirmDialog,
                    scope = scope,
                    onInstallModule = actions.onInstallModule,
                    context = context,
                    setPendingDownload = { pendingDownload = it },
                    uriHandler = uriHandler,
                )
                2 -> Md2InfoPage(state = state, bottomPadding = navBottom + 16.dp, uriHandler = uriHandler)
            }
        }
    }
}

@Composable
private fun LazyItemScope.md2DetailStatus(state: ModuleRepoDetailUiState, onRetry: () -> Unit): Boolean {
    val ext = LocalMd2ExtendedColors.current
    when {
        state.notInIndex -> {
            Box(
                modifier = Modifier
                    .fillParentMaxSize()
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(text = stringResource(R.string.module_repo_not_in_index), color = ext.secondaryText)
            }
        }

        state.detail == null && state.loaded && state.loadFailed -> {
            Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = stringResource(R.string.module_repo_load_failed), color = ext.secondaryText)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = onRetry) { Text(stringResource(R.string.network_retry)) }
                }
            }
        }

        state.detail == null -> {
            Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        else -> return true
    }
    return false
}

@Composable
private fun Md2ReadmePage(
    state: ModuleRepoDetailUiState,
    onRetry: () -> Unit,
    bottomPadding: Dp,
) {
    val detail = state.detail
    val ext = LocalMd2ExtendedColors.current

    LazyDocumentColumn(
        content = if (state.notInIndex) null else detail?.readmeHtml,
        baseUrl = detail?.readmeBaseUrl,
        state = rememberLazyListState(),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 12.dp, bottom = bottomPadding),
        notice = if (detail?.fromCache == true) {
            {
                Text(
                    text = stringResource(R.string.module_repo_using_cache),
                    style = MaterialTheme.typography.caption,
                    color = ext.secondaryText,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        } else null,
    ) {
        if (!md2DetailStatus(state, onRetry) || detail == null) return@LazyDocumentColumn
        Box(Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
            when {
                detail.readmeHtml != null -> CircularProgressIndicator()
                detail.readmeFailed -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = stringResource(R.string.module_repo_readme_failed), color = ext.secondaryText)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = onRetry) { Text(stringResource(R.string.network_retry)) }
                }

                else -> Text(text = stringResource(R.string.module_repo_no_readme), color = ext.secondaryText)
            }
        }
    }
}

@Composable
private fun Md2ReleasesPage(
    state: ModuleRepoDetailUiState,
    onRetry: () -> Unit,
    bottomPadding: Dp,
    confirmTitle: String,
    confirmDialog: ConfirmDialogHandle,
    scope: CoroutineScope,
    onInstallModule: (Uri) -> Unit,
    context: Context,
    setPendingDownload: ((() -> Unit)) -> Unit,
    uriHandler: UriHandler,
) {
    val detail = state.detail
    val ext = LocalMd2ExtendedColors.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 12.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (detail == null) {
            item { md2DetailStatus(state, onRetry) }
            return@LazyColumn
        }
        if (detail.fromCache) {
            item(key = "__notice_cached", contentType = "notice") {
                Text(
                    text = stringResource(R.string.module_repo_using_cache),
                    style = MaterialTheme.typography.caption,
                    color = ext.secondaryText,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }
        items(items = detail.releases, key = { "release_${it.tag}" }, contentType = { "release" }) { rel ->
            val changelog = rememberNativeDocument(rel.changelogHtml)
            Md2CardGroup(
                content = buildList {
                    add {
                        Md2ListItem(
                            title = rel.name,
                            summary = if (rel.name == rel.tag) rel.version else "${rel.tag} · ${rel.version}",
                            trailingContent = rel.publishedAt.takeIf { it.isNotBlank() }?.let { date ->
                                { Text(text = date, style = MaterialTheme.typography.caption) }
                            },
                        )
                    }
                    if (changelog != null) {
                        add {
                            NativeDocumentContent(
                                document = changelog,
                                baseUrl = detail.readmeBaseUrl,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            )
                        }
                    }
                    add {
                        Md2ReleaseZipItem(
                            release = rel,
                            canInstall = state.canInstall,
                            isScript = state.isScript,
                            confirmTitle = confirmTitle,
                            confirmDialog = confirmDialog,
                            scope = scope,
                            context = context,
                            onInstallModule = onInstallModule,
                            setPendingDownload = setPendingDownload,
                        )
                    }
                    add {
                        Md2InfoLinkItem(
                            headline = stringResource(R.string.module_repo_release_page),
                            supporting = rel.tagCommit.take(12),
                            url = rel.releaseUrl,
                            uriHandler = uriHandler,
                        )
                    }
                    rel.attestationUrl?.let { url ->
                        add {
                            Md2InfoLinkItem(
                                headline = stringResource(R.string.module_repo_attestation),
                                supporting = null,
                                url = url,
                                uriHandler = uriHandler,
                            )
                        }
                    }
                }
            )
        }
    }
}

@Composable
private fun Md2ReleaseZipItem(
    release: RepoRelease,
    canInstall: Boolean,
    isScript: Boolean,
    confirmTitle: String,
    confirmDialog: ConfirmDialogHandle,
    scope: CoroutineScope,
    context: Context,
    onInstallModule: (Uri) -> Unit,
    setPendingDownload: ((() -> Unit)) -> Unit,
) {
    val handle = rememberReleaseDownload(release)
    val ext = LocalMd2ExtendedColors.current
    val onClickDownload = {
        val startText = context.getString(R.string.module_start_downloading, release.zipName)
        setPendingDownload { scope.startReleaseDownload(context, release, handle) }
        confirmDialog.showConfirm(title = confirmTitle, content = startText)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(text = release.zipName, style = MaterialTheme.typography.subtitle1)
            Text(text = formatFileSize(release.zipSize), style = MaterialTheme.typography.caption, color = ext.secondaryText)
            Text(
                text = "SHA-256: ${shortHash(release.sha256)}",
                fontFamily = FontFamily.Monospace,
                style = MaterialTheme.typography.caption,
                color = ext.secondaryText,
            )
            if (release.immutable) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Verified, null, tint = ext.secondaryText, modifier = Modifier.size(14.dp))
                    Text(
                        text = stringResource(R.string.module_repo_immutable_release),
                        style = MaterialTheme.typography.caption,
                        color = ext.secondaryText,
                        modifier = Modifier.padding(start = 4.dp),
                    )
                }
            }
        }
        if (canInstall) {
            Spacer(Modifier.width(8.dp))
            val downloadedUri = handle.downloadedUri
            if (downloadedUri != null) {
                Button(
                    onClick = {
                        scope.launch {
                            if (isDownloadAvailable(downloadedUri)) {
                                onInstallModule(downloadedUri)
                            } else {
                                handle.setDownloaded(null)
                            }
                        }
                    },
                ) {
                    val label = stringResource(if (isScript) R.string.script_run else R.string.install)
                    Icon(
                        imageVector = if (isScript) Icons.Outlined.PlayArrow else Icons.Outlined.InstallMobile,
                        contentDescription = label,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(label)
                }
            } else {
                OutlinedButton(
                    onClick = onClickDownload,
                    enabled = !handle.isDownloading,
                ) {
                    if (handle.isDownloading) {
                        CircularProgressIndicator(
                            progress = handle.progress / 100f,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp),
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.Download,
                            contentDescription = stringResource(R.string.download),
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.download))
                    }
                }
            }
        }
    }
}

@Composable
private fun Md2InfoLinkItem(
    headline: String,
    supporting: String?,
    url: String?,
    uriHandler: UriHandler,
) {
    Md2ListItem(
        title = headline,
        summary = supporting,
        onClick = url?.takeIf { it.isNotEmpty() }?.let { link -> { uriHandler.openUri(link) } },
        trailingContent = url?.takeIf { it.isNotEmpty() }?.let {
            {
                Icon(
                    imageVector = Icons.Outlined.Link,
                    contentDescription = null,
                    tint = MaterialTheme.colors.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
        },
    )
}

@Composable
private fun Md2InfoPage(
    state: ModuleRepoDetailUiState,
    bottomPadding: Dp,
    uriHandler: UriHandler,
) {
    val detail = state.detail
    val ext = LocalMd2ExtendedColors.current
    val authors = detail?.module?.authorList?.map { AuthorArg(it.name, it.link) } ?: state.module.authorsList

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 12.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (state.notInIndex) {
                    Text(
                        text = stringResource(R.string.module_repo_not_in_index),
                        style = MaterialTheme.typography.body2,
                        color = MaterialTheme.colors.error,
                    )
                }
                if (state.isScript) {
                    Text(
                        text = lastRunText(LocalContext.current, state.lastRun),
                        style = MaterialTheme.typography.body2,
                        color = ext.secondaryText,
                    )
                }
                if (detail?.healthStale == true) {
                    Text(
                        text = stringResource(R.string.module_repo_health_stale),
                        style = MaterialTheme.typography.body2,
                        color = ext.secondaryText,
                    )
                }
                if (detail?.fromCache == true) {
                    Text(
                        text = stringResource(R.string.module_repo_using_cache),
                        style = MaterialTheme.typography.body2,
                        color = ext.secondaryText,
                    )
                }
            }
        }
        if (authors.isNotEmpty()) {
            item {
                Md2CardGroup(
                    title = stringResource(R.string.module_author),
                    content = authors.map { author ->
                        { Md2InfoLinkItem(author.name, null, author.link, uriHandler) }
                    },
                )
            }
        }
        if (detail != null) {
            item {
                Md2CardGroup(
                    title = stringResource(R.string.module_repos_source_code),
                    content = listOf {
                        Md2InfoLinkItem(
                            headline = detail.sourceFullName,
                            supporting = stringResource(R.string.module_repo_source_commit, detail.sourceCommit.take(12)),
                            url = detail.sourceUrl,
                            uriHandler = uriHandler,
                        )
                    },
                )
            }
            item {
                val versionText = "${detail.module.latestVersion} (${detail.module.latestVersionCode})"
                Md2CardGroup(
                    title = stringResource(R.string.tab_info),
                    content = buildList {
                        add { Md2InfoLinkItem(stringResource(R.string.module_version), versionText, null, uriHandler) }
                        detail.module.tags.takeIf { it.isNotEmpty() }?.let { tags ->
                            add { Md2InfoLinkItem(stringResource(R.string.module_repo_tags), tags.joinToString(", "), null, uriHandler) }
                        }
                        detail.module.stars?.let { stars ->
                            add {
                                Md2InfoLinkItem(
                                    stringResource(R.string.module_repo_stars),
                                    listOfNotNull(
                                        NumberFormat.getIntegerInstance().format(stars),
                                        detail.module.starsRepository,
                                    ).joinToString(" · "),
                                    starsUrl(detail.module.starsRepository),
                                    uriHandler,
                                )
                            }
                        }
                        detail.license?.let { license ->
                            add { Md2InfoLinkItem(stringResource(R.string.module_repo_license), license, null, uriHandler) }
                        }
                        detail.homepage?.let { url ->
                            add { Md2InfoLinkItem(stringResource(R.string.module_repo_homepage), url, url, uriHandler) }
                        }
                        detail.support?.let { url ->
                            add { Md2InfoLinkItem(stringResource(R.string.module_repo_support), url, url, uriHandler) }
                        }
                        add {
                            Md2InfoLinkItem(
                                stringResource(R.string.module_repo_integrity),
                                stringResource(R.string.module_repo_integrity_desc),
                                null,
                                uriHandler,
                            )
                        }
                    },
                )
            }
        }
    }
}
