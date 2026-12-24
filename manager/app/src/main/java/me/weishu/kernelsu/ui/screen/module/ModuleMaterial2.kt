package me.weishu.kernelsu.ui.screen.module

import android.annotation.SuppressLint
import android.app.Activity.RESULT_OK
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.FloatingActionButton
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.OutlinedButton
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.SnackbarDuration
import androidx.compose.material.SnackbarHost
import androidx.compose.material.SnackbarHostState
import androidx.compose.material.SnackbarResult
import androidx.compose.material.Surface
import androidx.compose.material.Switch
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material.rememberScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.FixedScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import me.weishu.kernelsu.R
import me.weishu.kernelsu.data.model.Module
import me.weishu.kernelsu.data.model.ModuleUpdateInfo
import me.weishu.kernelsu.data.repository.isSoftRebootPreferred
import me.weishu.kernelsu.ui.component.ObserveAsEvents
import me.weishu.kernelsu.ui.component.ScrollToTopOnChange
import me.weishu.kernelsu.ui.component.dialog.rememberConfirmDialog
import me.weishu.kernelsu.ui.component.dialog.rememberLoadingDialog
import me.weishu.kernelsu.ui.component.material2.Md2Card
import me.weishu.kernelsu.ui.component.material2.Md2DialogTitle
import me.weishu.kernelsu.ui.component.material2.Md2Divider
import me.weishu.kernelsu.ui.component.material2.Md2Scaffold
import me.weishu.kernelsu.ui.component.material2.Md2SearchTopAppBar
import me.weishu.kernelsu.ui.component.statustag.StatusTag
import me.weishu.kernelsu.ui.theme.LocalMd2ExtendedColors
import me.weishu.kernelsu.ui.theme.LocalModuleDescriptionMaxLines
import me.weishu.kernelsu.ui.util.reboot

@SuppressLint("StringFormatInvalid")
@Composable
fun ModulePagerMaterial2(
    uiState: ModuleUiState,
    confirmDialogState: ModuleConfirmDialogState?,
    moduleEvent: Flow<ModuleEffect>,
    actions: ModuleActions,
    bottomInnerPadding: Dp,
) {
    val snackBarHost = remember { SnackbarHostState() }
    val scaffoldState = rememberScaffoldState(snackbarHostState = snackBarHost)
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    val resource = LocalResources.current

    val listState = rememberLazyListState()
    val searchListState = rememberLazyListState()
    val refreshTick = remember { mutableIntStateOf(0) }
    var searchActive by remember { mutableStateOf(false) }

    val shortcutState = rememberModuleShortcutState(context)
    val showShortcutDialog = remember { mutableStateOf(false) }
    val confirmDialog = rememberConfirmDialog(
        onConfirm = {
            when (val request = confirmDialogState?.request) {
                is ModuleConfirmRequest.Uninstall -> actions.onUninstallModule(request.module)
                is ModuleConfirmRequest.Update -> actions.onConfirmUpdate(request)
                null -> Unit
            }
        },
        onDismiss = actions.onDismissConfirmRequest,
    )

    val pickShortcutIconLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        shortcutState.updateIconUri(uri?.toString())
    }

    fun onModuleAddShortcut(module: Module, type: ShortcutType) {
        shortcutState.bindModule(module)
        shortcutState.selectType(type)
        showShortcutDialog.value = true
    }

    LaunchedEffect(confirmDialogState) {
        confirmDialogState?.let {
            confirmDialog.showConfirm(
                title = it.title,
                content = it.content,
                markdown = it.markdown,
                html = it.html,
                confirm = it.confirm,
                dismiss = it.dismiss,
                restricted = it.restricted,
            )
        }
    }

    val scope = rememberCoroutineScope()
    val snackbarJob = remember { mutableStateOf<Job?>(null) }
    ObserveAsEvents(moduleEvent) { event ->
        when (event) {
            is ModuleEffect.Toast -> {
                Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
            }

            is ModuleEffect.SnackBar -> {
                snackbarJob.value?.cancel()
                snackBarHost.currentSnackbarData?.dismiss()
                val softReboot = isSoftRebootPreferred()
                snackbarJob.value = scope.launch {
                    val result = snackBarHost.showSnackbar(
                        message = event.message,
                        actionLabel = resource.getString(if (softReboot) R.string.reboot_soft else R.string.reboot),
                        duration = SnackbarDuration.Long,
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        reboot(if (softReboot) "soft_reboot" else "")
                    }
                }
            }
        }
    }

    val selectZipLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { activityResult ->
        if (activityResult.resultCode != RESULT_OK) return@rememberLauncherForActivityResult
        val data = activityResult.data ?: return@rememberLauncherForActivityResult
        val clipData = data.clipData
        val uris = mutableListOf<Uri>()
        if (clipData != null) {
            for (i in 0 until clipData.itemCount) {
                clipData.getItemAt(i)?.uri?.let { uris.add(it) }
            }
        } else {
            data.data?.let { uris.add(it) }
        }
        actions.onOpenFlash(uris)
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
        scaffoldState = scaffoldState,
        topBar = {
            Md2SearchTopAppBar(
                title = stringResource(R.string.module),
                searchText = uiState.searchStatus.searchText,
                onSearchTextChange = actions.onSearchTextChange,
                searchActive = searchActive,
                onSearchActiveChange = { active ->
                    searchActive = active
                    if (!active) actions.onClearSearch()
                },
                placeholderText = stringResource(android.R.string.search_go),
                navigationIcon = {
                    IconButton(onClick = { actions.onOpenRepo() }) {
                        Icon(
                            imageVector = Icons.Outlined.Cloud,
                            contentDescription = stringResource(id = R.string.module_repos),
                        )
                    }
                },
                actions = {
                    var showDropdown by remember { mutableStateOf(false) }
                    Box {
                        IconButton(onClick = { showDropdown = true }) {
                            Icon(
                                imageVector = Icons.Filled.MoreVert,
                                contentDescription = stringResource(id = R.string.settings),
                            )
                        }
                        DropdownMenu(
                            expanded = showDropdown,
                            onDismissRequest = { showDropdown = false },
                        ) {
                            DropdownMenuItem(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                    actions.onToggleSortActionFirst()
                                    showDropdown = false
                                }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = stringResource(R.string.module_sort_action_first),
                                        modifier = Modifier.weight(1f),
                                    )
                                    if (uiState.sortActionFirst) {
                                        Spacer(Modifier.width(8.dp))
                                        Icon(Icons.Filled.Check, null, tint = MaterialTheme.colors.primary, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            DropdownMenuItem(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                    actions.onToggleSortEnabledFirst()
                                    showDropdown = false
                                }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = stringResource(R.string.module_sort_enabled_first),
                                        modifier = Modifier.weight(1f),
                                    )
                                    if (uiState.sortEnabledFirst) {
                                        Spacer(Modifier.width(8.dp))
                                        Icon(Icons.Filled.Check, null, tint = MaterialTheme.colors.primary, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                },
            )
        },
        floatingActionButton = {
            if (uiState.installButtonVisible) {
                FloatingActionButton(
                    modifier = Modifier.padding(bottom = bottomInnerPadding),
                    onClick = {
                        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                            type = "application/zip"
                            putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
                        }
                        selectZipLauncher.launch(intent)
                    },
                    backgroundColor = MaterialTheme.colors.primary,
                    contentColor = MaterialTheme.colors.onPrimary,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = stringResource(id = R.string.module_install),
                    )
                }
            }
        },
        snackbarHost = {
            SnackbarHost(
                hostState = snackBarHost,
                modifier = Modifier.padding(bottom = if (!uiState.installButtonVisible) bottomInnerPadding else 0.dp),
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .pullRefresh(pullRefreshState),
        ) {
            if (uiState.magiskInstalled) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.module_magisk_conflict),
                        textAlign = TextAlign.Center,
                    )
                }
            } else if (searchActive) {
                val latestSearchResults = rememberUpdatedState(uiState.searchResults)
                ScrollToTopOnChange(searchListState, uiState.searchStatus.searchText) { latestSearchResults.value }
                Md2ModuleList(
                    bottomInnerPadding = bottomInnerPadding,
                    listState = searchListState,
                    displayModules = uiState.searchResults,
                    updateInfoMap = uiState.updateInfo,
                    actions = actions,
                    onModuleAddShortcut = ::onModuleAddShortcut,
                    closeSearch = {
                        searchActive = false
                        actions.onClearSearch()
                    },
                )
            } else {
                val latestModuleList = rememberUpdatedState(uiState.moduleList)
                val latestRefreshing = rememberUpdatedState(uiState.isRefreshing)
                ScrollToTopOnChange(
                    listState,
                    uiState.sortEnabledFirst,
                    uiState.sortActionFirst,
                    refreshTick.intValue,
                    isBusy = { latestRefreshing.value },
                ) { latestModuleList.value }
                Md2ModuleList(
                    bottomInnerPadding = bottomInnerPadding,
                    listState = listState,
                    displayModules = uiState.moduleList,
                    updateInfoMap = uiState.updateInfo,
                    actions = actions,
                    onModuleAddShortcut = ::onModuleAddShortcut,
                )
            }

            PullRefreshIndicator(
                refreshing = uiState.isRefreshing,
                state = pullRefreshState,
                modifier = Modifier.align(Alignment.TopCenter),
                contentColor = MaterialTheme.colors.primary,
            )
        }
    }

    Md2ModuleShortcutDialog(
        show = showShortcutDialog.value,
        shortcutState = shortcutState,
        onDismiss = { showShortcutDialog.value = false },
        onPickShortcutIcon = { pickShortcutIconLauncher.launch("image/*") },
        onDeleteShortcut = {
            shortcutState.deleteShortcut(context)
            showShortcutDialog.value = false
        },
        onConfirmShortcut = {
            shortcutState.createShortcut(context)
            showShortcutDialog.value = false
        },
    )
}

@Composable
private fun Md2ModuleList(
    bottomInnerPadding: Dp,
    listState: LazyListState,
    displayModules: List<Module>,
    updateInfoMap: Map<String, ModuleUpdateInfo>,
    actions: ModuleActions,
    onModuleAddShortcut: (Module, ShortcutType) -> Unit,
    closeSearch: () -> Unit = {},
) {
    val loadingDialog = rememberLoadingDialog()
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(
            start = 12.dp,
            end = 12.dp,
            top = 12.dp,
            bottom = 16.dp + bottomInnerPadding + 72.dp,
        ),
    ) {
        items(displayModules, key = { it.id }, contentType = { "module" }) { module ->
            val scope = rememberCoroutineScope()
            val moduleUpdateInfo = updateInfoMap[module.id] ?: ModuleUpdateInfo.Empty
            Md2ModuleItem(
                module = module,
                updateUrl = moduleUpdateInfo.downloadUrl,
                onUninstallClicked = {
                    if (module.remove) {
                        actions.onUndoUninstallModule(module)
                    } else {
                        actions.onRequestUninstallConfirmation(module)
                    }
                },
                onCheckChanged = { actions.onToggleModule(module) },
                onUpdate = {
                    scope.launch {
                        loadingDialog.withLoading {
                            actions.onRequestUpdateConfirmation(module, moduleUpdateInfo)
                        }
                    }
                },
                onAddShortcut = { type -> onModuleAddShortcut(module, type) },
                onOpenWebUi = {
                    if (module.hasWebUi) actions.onOpenWebUi(module)
                },
                onExecuteAction = { actions.onExecuteModuleAction(module) },
                closeSearch = closeSearch,
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Md2ModuleItem(
    module: Module,
    updateUrl: String,
    onUninstallClicked: () -> Unit,
    onCheckChanged: (Boolean) -> Unit,
    onUpdate: () -> Unit,
    onAddShortcut: (ShortcutType) -> Unit,
    onOpenWebUi: () -> Unit,
    onExecuteAction: () -> Unit,
    closeSearch: () -> Unit,
) {
    val ext = LocalMd2ExtendedColors.current
    val haptic = LocalHapticFeedback.current
    val hasDescription = module.description.isNotBlank()
    val maxLinesLimit = LocalModuleDescriptionMaxLines.current
    var expanded by rememberSaveable(module.id) { mutableStateOf(false) }
    var descriptionCanExpand by rememberSaveable(module.id) { mutableStateOf(true) }
    val canOpenWebUi = module.hasWebUi && !module.remove && module.enabled
    val textDecoration = if (!module.remove) null else TextDecoration.LineThrough
    val descriptionInteractionSource = remember { MutableInteractionSource() }

    Md2Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = {
            if (canOpenWebUi) {
                onOpenWebUi()
                closeSearch()
            } else if (hasDescription) {
                expanded = !expanded
            }
        },
    ) {
        Column(modifier = Modifier.padding(16.dp, 14.dp, 16.dp, 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
            ) {
                val moduleVersion = stringResource(id = R.string.module_version)
                val moduleAuthor = stringResource(id = R.string.module_author)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = module.name,
                        style = MaterialTheme.typography.subtitle1.copy(fontWeight = FontWeight.Medium),
                        textDecoration = textDecoration,
                    )
                    Text(
                        text = "$moduleVersion: ${module.version}",
                        style = MaterialTheme.typography.caption,
                        color = ext.secondaryText,
                        textDecoration = textDecoration,
                    )
                    Text(
                        text = "$moduleAuthor: ${module.author}",
                        style = MaterialTheme.typography.caption,
                        color = ext.secondaryText,
                        textDecoration = textDecoration,
                    )
                }
                Switch(
                    enabled = !module.update,
                    checked = module.enabled,
                    onCheckedChange = {
                        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                        onCheckChanged(it)
                    },
                )
            }

            if (hasDescription) {
                Spacer(Modifier.height(8.dp))
                ExpandableDescriptionText(
                    text = module.description,
                    expanded = expanded,
                    maxLinesLimit = maxLinesLimit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (canOpenWebUi && descriptionCanExpand && !expanded) {
                                Modifier.clickable(
                                    interactionSource = descriptionInteractionSource,
                                    indication = null,
                                ) {
                                    expanded = true
                                }
                            } else {
                                Modifier
                            }
                        ),
                    color = ext.secondaryText,
                    style = MaterialTheme.typography.body2,
                    textDecoration = textDecoration,
                    onCanExpandChange = { descriptionCanExpand = it },
                )
            }

            val preinitWarning = module.preinitWarning()
            if (module.metamodule || preinitWarning != null) {
                Row(modifier = Modifier.padding(top = 8.dp)) {
                    if (module.metamodule) {
                        StatusTag(
                            label = "META",
                            backgroundColor = MaterialTheme.colors.primary,
                            contentColor = MaterialTheme.colors.onPrimary,
                        )
                    }
                    preinitWarning?.let {
                        StatusTag(
                            label = stringResource(it),
                            backgroundColor = ext.errorContainer,
                            contentColor = ext.onErrorContainer,
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Md2Divider()
            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val hasUpdate = updateUrl.isNotEmpty()
                val actionButtonsEnabled = !module.remove && module.enabled

                AnimatedVisibility(
                    visible = actionButtonsEnabled,
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (module.hasActionScript) {
                            Md2ModuleActionChip(
                                icon = Icons.Outlined.PlayArrow,
                                label = stringResource(R.string.action),
                                showLabel = !module.hasWebUi && !hasUpdate,
                                onClick = {
                                    onExecuteAction()
                                    closeSearch()
                                },
                                onLongClick = { onAddShortcut(ShortcutType.Action) },
                            )
                        }
                        if (module.hasWebUi) {
                            Md2ModuleActionChip(
                                icon = Icons.Outlined.Code,
                                label = stringResource(R.string.open),
                                showLabel = !module.hasActionScript && !hasUpdate,
                                onClick = {
                                    onOpenWebUi()
                                    closeSearch()
                                },
                                onLongClick = { onAddShortcut(ShortcutType.WebUI) },
                            )
                        }
                    }
                }

                Spacer(Modifier.weight(1f))

                if (hasUpdate) {
                    val showUpdateLabel = !module.hasActionScript || !module.hasWebUi
                    OutlinedButton(
                        enabled = !module.remove,
                        onClick = onUpdate,
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colors.primary.copy(alpha = 0.45f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            backgroundColor = MaterialTheme.colors.primary.copy(alpha = 0.06f),
                            contentColor = MaterialTheme.colors.primary,
                        ),
                        contentPadding = if (showUpdateLabel) {
                            PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                        } else {
                            PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                        },
                        modifier = Modifier.defaultMinSize(minWidth = 44.dp, minHeight = 36.dp),
                    ) {
                        Icon(Icons.Outlined.Download, null, modifier = Modifier.size(18.dp))
                        if (showUpdateLabel) {
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.module_update),
                                style = MaterialTheme.typography.button,
                            )
                        }
                    }
                }

                val uninstallColor = if (module.remove) MaterialTheme.colors.primary else MaterialTheme.colors.error
                val showUninstallLabel = !module.hasActionScript || !module.hasWebUi
                OutlinedButton(
                    onClick = onUninstallClicked,
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(1.dp, uninstallColor.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        backgroundColor = uninstallColor.copy(alpha = 0.06f),
                        contentColor = uninstallColor,
                    ),
                    contentPadding = if (showUninstallLabel) {
                        PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                    } else {
                        PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                    },
                    modifier = Modifier.defaultMinSize(minWidth = 44.dp, minHeight = 36.dp),
                ) {
                    Icon(
                        imageVector = if (module.remove) Icons.Outlined.Restore else Icons.Outlined.Delete,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    if (showUninstallLabel) {
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(if (module.remove) R.string.undo else R.string.uninstall),
                            style = MaterialTheme.typography.button,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Md2ModuleActionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    showLabel: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val shape = RoundedCornerShape(4.dp)
    val accent = MaterialTheme.colors.primary
    Row(
        modifier = Modifier
            .defaultMinSize(minWidth = 44.dp, minHeight = 36.dp)
            .clip(shape)
            .background(accent.copy(alpha = 0.06f))
            .border(BorderStroke(1.dp, accent.copy(alpha = 0.45f)), shape)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(horizontal = if (showLabel) 12.dp else 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = accent,
            modifier = Modifier.size(18.dp),
        )
        if (showLabel) {
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.button,
                color = accent,
            )
        }
    }
}

@Composable
private fun Md2ModuleShortcutDialog(
    show: Boolean,
    shortcutState: ModuleShortcutState,
    onDismiss: () -> Unit,
    onPickShortcutIcon: () -> Unit,
    onDeleteShortcut: () -> Unit,
    onConfirmShortcut: () -> Unit,
) {
    if (!show) return
    val context = LocalContext.current
    val resources = LocalResources.current
    val ext = LocalMd2ExtendedColors.current

    fun copyShortcutUrl() {
        val url = shortcutState.buildShortcutUrl() ?: return
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("KernelSU deep link", url))
        Toast.makeText(context, resources.getString(R.string.module_shortcut_scheme_copied), Toast.LENGTH_SHORT).show()
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(4.dp),
            color = MaterialTheme.colors.surface,
            contentColor = MaterialTheme.colors.onSurface,
            elevation = 24.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Md2DialogTitle(stringResource(R.string.module_shortcut_title))

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(top = 4.dp)
                        .size(84.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(BorderStroke(1.dp, ext.divider), RoundedCornerShape(16.dp)),
                ) {
                    val preview = shortcutState.previewIcon
                    if (preview != null) {
                        Image(bitmap = preview, modifier = Modifier.size(84.dp), contentDescription = null)
                    } else {
                        Box(modifier = Modifier.size(84.dp).background(Color.White))
                        Image(
                            painter = painterResource(id = R.drawable.ic_launcher_foreground),
                            contentDescription = null,
                            contentScale = FixedScale(1.3f),
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(onClick = onPickShortcutIcon) {
                        Text(stringResource(R.string.module_shortcut_icon_pick))
                    }
                    if (shortcutState.iconUri != shortcutState.defaultShortcutIconUri) {
                        Spacer(Modifier.width(4.dp))
                        IconButton(onClick = shortcutState::resetIconToDefault) {
                            Icon(Icons.Outlined.Refresh, contentDescription = null)
                        }
                    }
                }

                OutlinedTextField(
                    value = shortcutState.nameField.text.toString(),
                    onValueChange = { shortcutState.nameField.edit { replace(0, length, it) } },
                    label = { Text(stringResource(R.string.module_shortcut_name_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = ::copyShortcutUrl) {
                        Text(stringResource(R.string.module_shortcut_copy_scheme))
                    }
                    if (shortcutState.hasExistingShortcut) {
                        TextButton(
                            onClick = onDeleteShortcut,
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colors.error),
                        ) {
                            Text(stringResource(R.string.module_shortcut_delete))
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(android.R.string.cancel))
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(onClick = onConfirmShortcut) {
                        Text(
                            stringResource(
                                if (shortcutState.hasExistingShortcut) R.string.module_update else android.R.string.ok
                            )
                        )
                    }
                }
            }
        }
    }
}
