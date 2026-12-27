package me.weishu.kernelsu.ui.screen.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.UiMode
import me.weishu.kernelsu.ui.component.KsuIsValid
import me.weishu.kernelsu.ui.component.material.ExpressiveScaffold
import me.weishu.kernelsu.ui.component.material.SegmentedDropdownItem
import me.weishu.kernelsu.ui.component.material.SegmentedListItem
import me.weishu.kernelsu.ui.component.material.SegmentedSwitchItem
import me.weishu.kernelsu.ui.component.material.SendLogBottomSheet
import me.weishu.kernelsu.ui.component.material.SnackBarHost
import me.weishu.kernelsu.ui.component.material.expressiveTopAppBarColors
import me.weishu.kernelsu.ui.component.uninstalldialog.UninstallDialog

/**
 * @author weishu
 * @date 2023/1/1.
 */
@Composable
fun SettingPagerMaterial(
    uiState: SettingsUiState,
    actions: SettingsScreenActions,
    bottomInnerPadding: Dp,
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
    val snackBarHost = remember { SnackbarHostState() }
    val showUninstallDialog = rememberSaveable { mutableStateOf(false) }
    var showBottomSheet by remember { mutableStateOf(false) }

    UninstallDialog(
        show = showUninstallDialog.value,
        onDismissRequest = { showUninstallDialog.value = false }
    )

    ExpressiveScaffold(
        topBar = {
            TopBar(scrollBehavior = scrollBehavior)
        },
        snackbarHost = { SnackBarHost(hostState = snackBarHost, modifier = Modifier.padding(bottom = bottomInnerPadding)) },
        contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .nestedScroll(scrollBehavior.nestedScrollConnection)
                .verticalScroll(rememberScrollState())
        ) {
            KsuIsValid {
                SegmentedSwitchItem(
                    title = stringResource(id = R.string.settings_check_update),
                    summary = stringResource(id = R.string.settings_check_update_summary),
                    checked = uiState.checkUpdate,
                    onCheckedChange = actions.onSetCheckUpdate
                )
                SegmentedSwitchItem(
                    title = stringResource(id = R.string.settings_module_check_update),
                    summary = stringResource(id = R.string.settings_check_update_summary),
                    checked = uiState.checkModuleUpdate,
                    onCheckedChange = actions.onSetCheckModuleUpdate
                )
                HorizontalDivider()
            }

            SegmentedDropdownItem(
                title = stringResource(id = R.string.settings_ui_mode),
                summary = stringResource(id = R.string.settings_ui_mode_summary),
                items = UiMode.entries.map { it.displayName },
                selectedIndex = if (uiState.uiMode == UiMode.Material.value) 1 else 0,
                onItemSelected = actions.onSetUiModeIndex
            )
            SegmentedListItem(
                onClick = actions.onOpenTheme,
                headlineContent = { Text(stringResource(id = R.string.settings_theme)) },
                supportingContent = { Text(stringResource(id = R.string.settings_theme_summary)) },
                trailingContent = {
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        null
                    )
                }
            )
            HorizontalDivider()

            val profileTemplate = stringResource(id = R.string.settings_profile_template)
            KsuIsValid {
                SegmentedListItem(
                    onClick = actions.onOpenProfileTemplate,
                    headlineContent = { Text(profileTemplate) },
                    supportingContent = { Text(stringResource(id = R.string.settings_profile_template_summary)) },
                    trailingContent = {
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            null
                        )
                    }
                )
                HorizontalDivider()
            }

            KsuIsValid {
                val suCompatModeItems = listOf(
                    stringResource(id = R.string.settings_mode_enable_by_default),
                    stringResource(id = R.string.settings_mode_disable_until_reboot),
                    stringResource(id = R.string.settings_mode_disable_always),
                )

                val suSummary = when (uiState.suCompatStatus) {
                    "unsupported" -> stringResource(id = R.string.feature_status_unsupported_summary)
                    "managed" -> stringResource(id = R.string.feature_status_managed_summary)
                    "forced" -> stringResource(id = R.string.feature_status_forced_summary)
                    else -> stringResource(id = R.string.settings_sucompat_summary)
                }
                SegmentedDropdownItem(
                    title = stringResource(id = R.string.settings_sucompat),
                    summary = suSummary,
                    items = suCompatModeItems,
                    enabled = uiState.suCompatStatus == "supported",
                    selectedIndex = uiState.suCompatMode,
                    onItemSelected = actions.onSetSuCompatMode
                )

                val umountSummary = when (uiState.kernelUmountStatus) {
                    "unsupported" -> stringResource(id = R.string.feature_status_unsupported_summary)
                    "managed" -> stringResource(id = R.string.feature_status_managed_summary)
                    "forced" -> stringResource(id = R.string.feature_status_forced_summary)
                    else -> stringResource(id = R.string.settings_kernel_umount_summary)
                }
                SegmentedSwitchItem(
                    title = stringResource(id = R.string.settings_kernel_umount),
                    summary = umountSummary,
                    enabled = uiState.kernelUmountStatus == "supported",
                    checked = uiState.isKernelUmountEnabled,
                    onCheckedChange = actions.onSetKernelUmountEnabled
                )

                val selinuxHideSummary = when (uiState.selinuxHideStatus) {
                    "unsupported" -> stringResource(id = R.string.feature_status_unsupported_summary)
                    "managed" -> stringResource(id = R.string.feature_status_managed_summary)
                    "forced" -> stringResource(id = R.string.feature_status_forced_summary)
                    else -> stringResource(id = R.string.settings_selinux_hide_summary)
                }
                SegmentedSwitchItem(
                    title = stringResource(id = R.string.settings_selinux_hide),
                    summary = selinuxHideSummary,
                    enabled = uiState.selinuxHideStatus == "supported",
                    checked = uiState.isSelinuxHideEnabled,
                    onCheckedChange = actions.onSetSelinuxHideEnabled
                )

                val sulogSummary = when (uiState.sulogStatus) {
                    "unsupported" -> stringResource(id = R.string.feature_status_unsupported_summary)
                    "managed" -> stringResource(id = R.string.feature_status_managed_summary)
                    "forced" -> stringResource(id = R.string.feature_status_forced_summary)
                    else -> stringResource(id = R.string.settings_sulog_summary)
                }
                SegmentedSwitchItem(
                    title = stringResource(id = R.string.settings_sulog),
                    summary = sulogSummary,
                    enabled = uiState.sulogStatus == "supported",
                    checked = uiState.isSulogEnabled,
                    onCheckedChange = actions.onSetSulogEnabled
                )

                val adbRootSummary = when (uiState.adbRootStatus) {
                    "unsupported" -> stringResource(id = R.string.feature_status_unsupported_summary)
                    "managed" -> stringResource(id = R.string.feature_status_managed_summary)
                    "forced" -> stringResource(id = R.string.feature_status_forced_summary)
                    else -> stringResource(id = R.string.settings_adb_root_summary)
                }
                SegmentedSwitchItem(
                    title = stringResource(id = R.string.settings_adb_root),
                    summary = adbRootSummary,
                    enabled = uiState.adbRootStatus == "supported",
                    checked = uiState.isAdbRootEnabled,
                    onCheckedChange = actions.onSetAdbRootEnabled
                )

                val shellSuAdbOnlySummary = when (uiState.shellSuAdbOnlyStatus) {
                    "unsupported" -> stringResource(id = R.string.feature_status_unsupported_summary)
                    "managed" -> stringResource(id = R.string.feature_status_managed_summary)
                    "forced" -> stringResource(id = R.string.feature_status_forced_summary)
                    else -> stringResource(id = R.string.settings_shell_su_adb_only_summary)
                }
                SegmentedSwitchItem(
                    title = stringResource(id = R.string.settings_shell_su_adb_only),
                    summary = shellSuAdbOnlySummary,
                    enabled = uiState.shellSuAdbOnlyStatus == "supported",
                    checked = uiState.isShellSuAdbOnlyEnabled,
                    onCheckedChange = actions.onSetShellSuAdbOnlyEnabled
                )

                SegmentedSwitchItem(
                    title = stringResource(id = R.string.settings_soft_reboot),
                    summary = stringResource(id = R.string.settings_soft_reboot_summary),
                    enabled = !uiState.isLateLoadMode,
                    checked = uiState.isLateLoadMode || uiState.useSoftReboot,
                    onCheckedChange = actions.onSetUseSoftReboot
                )
                HorizontalDivider()

                SegmentedSwitchItem(
                    title = stringResource(id = R.string.settings_umount_modules_default),
                    summary = stringResource(id = R.string.settings_umount_modules_default_summary),
                    checked = uiState.isDefaultUmountModules,
                    onCheckedChange = actions.onSetDefaultUmountModules
                )
                SegmentedSwitchItem(
                    title = stringResource(id = R.string.enable_web_debugging),
                    summary = stringResource(id = R.string.enable_web_debugging_summary),
                    checked = uiState.enableWebDebugging,
                    onCheckedChange = actions.onSetEnableWebDebugging
                )
                SegmentedSwitchItem(
                    title = stringResource(id = R.string.settings_auto_jailbreak),
                    summary = stringResource(id = R.string.settings_auto_jailbreak_summary),
                    enabled = uiState.isLateLoadMode,
                    checked = uiState.autoJailbreak,
                    onCheckedChange = actions.onSetAutoJailbreak
                )
                HorizontalDivider()
            }

            if (uiState.isLkmMode) {
                SegmentedListItem(
                    onClick = { showUninstallDialog.value = true },
                    enabled = !uiState.isLateLoadMode,
                    headlineContent = { Text(stringResource(id = R.string.settings_uninstall)) },
                )
                HorizontalDivider()
            }

            SegmentedListItem(
                onClick = { showBottomSheet = true },
                headlineContent = { Text(stringResource(id = R.string.send_log)) },
            )
            SegmentedListItem(
                onClick = actions.onOpenAbout,
                headlineContent = { Text(stringResource(id = R.string.about)) },
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (showBottomSheet) {
                SendLogBottomSheet(
                    onDismiss = { showBottomSheet = false },
                    snackbarHostState = snackBarHost,
                )
            }
            Spacer(modifier = Modifier.height(bottomInnerPadding))
        }
    }
}

@Composable
private fun TopBar(
    scrollBehavior: TopAppBarScrollBehavior? = null
) {
    TopAppBar(
        title = { Text(stringResource(R.string.settings)) },
        colors = expressiveTopAppBarColors(),
        windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
        scrollBehavior = scrollBehavior
    )
}
