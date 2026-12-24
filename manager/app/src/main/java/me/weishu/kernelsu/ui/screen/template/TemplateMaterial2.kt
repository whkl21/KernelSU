package me.weishu.kernelsu.ui.screen.template

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.Button
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.FloatingActionButton
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.SnackbarHost
import androidx.compose.material.SnackbarHostState
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material.rememberScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import me.weishu.kernelsu.R
import me.weishu.kernelsu.data.model.TemplateInfo
import me.weishu.kernelsu.ui.component.material2.Md2BackButton
import me.weishu.kernelsu.ui.component.material2.Md2Divider
import me.weishu.kernelsu.ui.component.material2.Md2Scaffold
import me.weishu.kernelsu.ui.component.material2.Md2TopAppBar
import me.weishu.kernelsu.ui.component.statustag.StatusTag
import me.weishu.kernelsu.ui.theme.LocalMd2ExtendedColors

@Composable
fun AppProfileTemplateScreenMaterial2(
    state: TemplateUiState,
    actions: TemplateActions,
    snackBarHost: SnackbarHostState,
) {
    val haptic = LocalHapticFeedback.current
    val scaffoldState = rememberScaffoldState(snackbarHostState = snackBarHost)
    val pullRefreshState = rememberPullRefreshState(
        refreshing = state.isRefreshing,
        onRefresh = {
            haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
            actions.onRefresh(true)
        },
    )

    Md2Scaffold(
        scaffoldState = scaffoldState,
        topBar = {
            Md2TopAppBar(
                title = { Text(stringResource(R.string.settings_profile_template)) },
                navigationIcon = { Md2BackButton(onClick = actions.onBack) },
                actions = {
                    var showDropdown by remember { mutableStateOf(false) }
                    Box {
                        IconButton(onClick = { showDropdown = true }) {
                            Icon(
                                imageVector = Icons.Filled.ContentCopy,
                                contentDescription = stringResource(id = R.string.app_profile_import_export),
                            )
                        }
                        DropdownMenu(
                            expanded = showDropdown,
                            onDismissRequest = { showDropdown = false },
                        ) {
                            DropdownMenuItem(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                    actions.onImport()
                                    showDropdown = false
                                }
                            ) {
                                Text(stringResource(R.string.app_profile_import_from_clipboard))
                            }
                            DropdownMenuItem(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                    actions.onExport()
                                    showDropdown = false
                                }
                            ) {
                                Text(stringResource(R.string.app_profile_export_to_clipboard))
                            }
                        }
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackBarHost) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = actions.onCreateTemplate,
                backgroundColor = MaterialTheme.colors.primary,
                contentColor = MaterialTheme.colors.onPrimary,
                modifier = Modifier.padding(
                    bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() +
                        WindowInsets.captionBar.asPaddingValues().calculateBottomPadding(),
                ),
            ) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.app_profile_template_create))
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .pullRefresh(pullRefreshState),
        ) {
            val isLoading = state.templateList.isEmpty()
            if (isLoading && !state.isRefreshing) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    if (state.offline) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = stringResource(R.string.network_offline),
                                color = LocalMd2ExtendedColors.current.secondaryText,
                            )
                            Spacer(Modifier.height(12.dp))
                            Button(onClick = { actions.onRefresh(false) }) {
                                Text(stringResource(R.string.network_retry))
                            }
                        }
                    } else {
                        CircularProgressIndicator()
                    }
                }
            } else {
                val navBars = WindowInsets.navigationBars.asPaddingValues()
                val captionBar = WindowInsets.captionBar.asPaddingValues()
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        bottom = 80.dp + navBars.calculateBottomPadding() + captionBar.calculateBottomPadding()
                    ),
                ) {
                    itemsIndexed(state.templateList) { index, template ->
                        Md2TemplateItem(
                            template = template,
                            onClick = { actions.onOpenTemplate(template) },
                        )
                        if (index < state.templateList.lastIndex) {
                            Md2Divider()
                        }
                    }
                }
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Md2TemplateItem(
    template: TemplateInfo,
    onClick: () -> Unit,
) {
    val ext = LocalMd2ExtendedColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Text(text = template.name, style = MaterialTheme.typography.subtitle1)
        Text(
            text = "${template.id}${if (template.author.isEmpty()) "" else "@${template.author}"}",
            style = MaterialTheme.typography.body2,
        )
        if (template.description.isNotEmpty()) {
            Text(
                text = template.description,
                style = MaterialTheme.typography.body2,
                color = ext.secondaryText,
            )
        }
        FlowRow(
            modifier = Modifier.padding(top = 4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            StatusTag(
                label = "UID: ${template.uid}",
                backgroundColor = MaterialTheme.colors.primary,
                contentColor = MaterialTheme.colors.onPrimary,
            )
            StatusTag(
                label = "GID: ${template.gid}",
                backgroundColor = MaterialTheme.colors.primary,
                contentColor = MaterialTheme.colors.onPrimary,
            )
            StatusTag(
                label = template.context,
                backgroundColor = MaterialTheme.colors.primary,
                contentColor = MaterialTheme.colors.onPrimary,
            )
            StatusTag(
                label = if (template.local) "local" else "remote",
                backgroundColor = ext.subtleSurface,
                contentColor = MaterialTheme.colors.onSurface,
            )
        }
    }
}
