package me.weishu.kernelsu.ui.screen.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.DeveloperBoard
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import me.weishu.kernelsu.Natives
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.WarningLevel
import me.weishu.kernelsu.ui.component.dialog.rememberConfirmDialog
import me.weishu.kernelsu.ui.component.material2.Md2Card
import me.weishu.kernelsu.ui.component.material2.Md2Divider
import me.weishu.kernelsu.ui.component.material2.Md2ListItem
import me.weishu.kernelsu.ui.component.material2.Md2Scaffold
import me.weishu.kernelsu.ui.component.material2.Md2TopAppBar
import me.weishu.kernelsu.ui.component.rebootlistpopup.RebootListPopup
import me.weishu.kernelsu.ui.component.statustag.StatusTag
import me.weishu.kernelsu.ui.theme.LocalMd2ExtendedColors

@Composable
fun HomePagerMaterial2(
    state: HomeUiState,
    actions: HomeActions,
    bottomInnerPadding: Dp,
) {
    Md2Scaffold(
        topBar = {
            Md2TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    RebootListPopup()
                    androidx.compose.material.IconButton(onClick = actions.onSettingsClick) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Filled.Settings,
                            contentDescription = stringResource(R.string.settings),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (state.checkUpdateEnabled) {
                Md2UpdateCard(state = state, actions = actions)
            }
            if (state.showManagerPrBuildWarning) {
                Md2WarningCard(stringResource(R.string.home_pr_build_warning), level = WarningLevel.Notice)
            } else if (state.showKernelPrBuildWarning) {
                Md2WarningCard(stringResource(R.string.home_pr_kernel_warning), level = WarningLevel.Notice)
            }
            if (state.showGkiWarning) {
                Md2WarningCard(stringResource(R.string.home_gki_warning), level = WarningLevel.Notice)
            }
            if (state.requiresNewKernel) {
                Md2WarningCard(
                    message = stringResource(
                        if (state.canInstallKernelUpdate) R.string.require_kernel_version else R.string.require_kernel_version_gki
                    ),
                    onClick = if (state.canInstallKernelUpdate) actions.onInstallClick else null,
                )
            }
            if (state.requiresNewManager) {
                Md2WarningCard(stringResource(R.string.require_manager_version))
            }
            if (state.showLkmUpdate) {
                Md2WarningCard(
                    message = stringResource(R.string.home_lkm_update_available),
                    level = WarningLevel.Notice,
                    onClick = actions.onInstallClick,
                )
            }
            if (state.showRootWarning) {
                Md2WarningCard(stringResource(R.string.grant_root_failed))
            }

            Md2StatusCard(state = state, actions = actions)
            Md2InfoCard(systemInfo = state.systemInfo)
            Md2SupportLinks(onOpenUrl = actions.onOpenUrl)

            Spacer(
                Modifier.height(
                    bottomInnerPadding + if (!Natives.isFullFeatured()) {
                        WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                    } else 0.dp
                )
            )
        }
    }
}

@Composable
private fun Md2UpdateCard(
    state: HomeUiState,
    actions: HomeActions,
) {
    val newVersion = state.latestVersionInfo
    val title = stringResource(id = R.string.module_changelog)
    val updateText = stringResource(id = R.string.module_update)

    AnimatedVisibility(
        visible = state.hasUpdate,
        enter = fadeIn() + expandVertically(),
        exit = shrinkVertically() + fadeOut(),
    ) {
        val updateDialog = rememberConfirmDialog(onConfirm = { actions.onOpenUrl(newVersion.downloadUrl) })
        Md2WarningCard(
            message = stringResource(id = R.string.new_version_available, newVersion.versionCode),
            level = WarningLevel.Notice,
            onClick = {
                if (newVersion.changelog.isEmpty()) {
                    actions.onOpenUrl(newVersion.downloadUrl)
                } else {
                    updateDialog.showConfirm(
                        title = title,
                        content = newVersion.changelog,
                        markdown = true,
                        confirm = updateText,
                    )
                }
            },
        )
    }
}

@Composable
private fun Md2StatusCard(
    state: HomeUiState,
    actions: HomeActions,
) {
    val ext = LocalMd2ExtendedColors.current
    val ksuActive = state.ksuVersion != null
    val notInstalled = !ksuActive && state.kernelVersion.isGKI()

    val containerColor = if (ksuActive) ext.statusActiveContainer else ext.errorContainer
    val contentColor = if (ksuActive) ext.onStatusActiveContainer else ext.onErrorContainer

    val statusIcon = when {
        ksuActive -> Icons.Rounded.CheckCircle
        notInstalled -> Icons.Rounded.Warning
        else -> Icons.Rounded.Block
    }
    val statusTitle = when {
        ksuActive -> stringResource(R.string.home_working)
        notInstalled -> stringResource(R.string.home_not_installed)
        else -> stringResource(R.string.home_unsupported)
    }
    val statusSummary = when {
        ksuActive -> stringResource(R.string.home_working_version, "${state.ksuVersion}-${state.kernelUAPIVersion}")
        notInstalled -> stringResource(R.string.home_click_to_install)
        else -> stringResource(R.string.home_unsupported_reason)
    }
    val workingMode = if (ksuActive) {
        when (state.lkmMode) {
            null -> ""
            true -> "LKM"
            else -> "GKI"
        }
    } else ""

    Md2Card(
        backgroundColor = containerColor,
        contentColor = contentColor,
        elevation = 2.dp,
        onClick = {
            if (!state.isLateLoadMode) {
                actions.onInstallClick()
            }
        },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = statusIcon,
                contentDescription = statusTitle,
                tint = contentColor,
                modifier = Modifier.size(28.dp),
            )
            Spacer(Modifier.width(16.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = statusTitle,
                        style = MaterialTheme.typography.subtitle1.copy(fontWeight = FontWeight.Medium),
                        color = contentColor,
                    )
                    if (ksuActive && state.isSafeMode) {
                        Spacer(Modifier.width(8.dp))
                        StatusTag(
                            label = stringResource(id = R.string.safe_mode),
                            backgroundColor = MaterialTheme.colors.error,
                            contentColor = MaterialTheme.colors.onError,
                        )
                    }
                    if (ksuActive && state.isLateLoadMode) {
                        Spacer(Modifier.width(8.dp))
                        StatusTag(
                            label = stringResource(id = R.string.jailbreak_mode),
                            backgroundColor = MaterialTheme.colors.error,
                            contentColor = MaterialTheme.colors.onError,
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = statusSummary,
                        style = MaterialTheme.typography.body2,
                        color = contentColor.copy(alpha = 0.8f),
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (state.showCustomLkmBadge) {
                        Spacer(Modifier.width(8.dp))
                        StatusTag(
                            label = stringResource(R.string.home_lkm_custom),
                            backgroundColor = ext.warningContainer,
                            contentColor = ext.onWarningContainer,
                        )
                    }
                }
            }
            if (ksuActive && workingMode.isNotEmpty()) {
                Spacer(Modifier.width(8.dp))
                StatusTag(
                    label = workingMode,
                    backgroundColor = MaterialTheme.colors.primary,
                    contentColor = MaterialTheme.colors.onPrimary,
                )
            } else if (notInstalled && state.isSELinuxPermissive) {
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = actions.onJailbreakClick,
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = MaterialTheme.colors.error,
                        contentColor = MaterialTheme.colors.onError,
                    ),
                ) {
                    Text(stringResource(R.string.home_jailbreak))
                }
            }
        }
    }
}

@Composable
private fun Md2WarningCard(
    message: String,
    level: WarningLevel = WarningLevel.Error,
    onClick: (() -> Unit)? = null,
) {
    val ext = LocalMd2ExtendedColors.current
    val bg = when (level) {
        WarningLevel.Error -> ext.errorContainer
        WarningLevel.Notice -> ext.warningContainer
    }
    val fg = when (level) {
        WarningLevel.Error -> ext.onErrorContainer
        WarningLevel.Notice -> ext.onWarningContainer
    }

    Md2Card(
        backgroundColor = bg,
        contentColor = fg,
        onClick = onClick,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.body2,
            color = fg,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
        )
    }
}

@Composable
private fun Md2InfoCard(systemInfo: SystemInfo) {
    val selinuxDisplay = when (systemInfo.selinuxStatus) {
        "Enforcing" -> stringResource(R.string.selinux_status_enforcing)
        "Permissive" -> stringResource(R.string.selinux_status_permissive)
        "Disabled" -> stringResource(R.string.selinux_status_disabled)
        else -> stringResource(R.string.selinux_status_unknown)
    }
    val seccompDisplay = when (systemInfo.seccompStatus) {
        -1 -> stringResource(R.string.seccomp_status_not_supported)
        0 -> stringResource(R.string.seccomp_status_disabled)
        1 -> stringResource(R.string.seccomp_status_strict)
        2 -> stringResource(R.string.seccomp_status_filter)
        else -> stringResource(R.string.seccomp_status_unknown)
    }

    val rows = listOf(
        stringResource(R.string.home_manager_version) to systemInfo.managerVersion,
        stringResource(R.string.home_kernel) to systemInfo.kernelVersion,
        stringResource(R.string.home_device_model) to systemInfo.deviceModel,
        stringResource(R.string.home_fingerprint) to systemInfo.fingerprint,
        stringResource(R.string.home_selinux_status) to selinuxDisplay,
        stringResource(R.string.home_seccomp_status) to seccompDisplay,
    )

    Md2Card(modifier = Modifier.fillMaxWidth()) {
        rows.forEachIndexed { index, (label, value) ->
            Md2ListItem(
                title = label,
                summary = value,
            )
            if (index < rows.lastIndex) {
                Md2Divider()
            }
        }
    }
}

@Composable
private fun Md2SupportLinks(onOpenUrl: (String) -> Unit) {
    val learnMoreUrl = stringResource(R.string.home_learn_kernelsu_url)
    Md2Card(modifier = Modifier.fillMaxWidth()) {
        Md2ListItem(
            title = stringResource(R.string.home_support_title),
            summary = stringResource(R.string.home_support_content),
            trailingContent = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null) },
            onClick = { onOpenUrl("https://patreon.com/weishu") },
        )
        Md2Divider()
        Md2ListItem(
            title = stringResource(R.string.home_learn_kernelsu),
            summary = stringResource(R.string.home_click_to_learn_kernelsu),
            trailingContent = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null) },
            onClick = { onOpenUrl(learnMoreUrl) },
        )
    }
}
