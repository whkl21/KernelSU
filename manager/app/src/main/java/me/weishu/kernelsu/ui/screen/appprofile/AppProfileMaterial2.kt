package me.weishu.kernelsu.ui.screen.appprofile

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Security
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import me.weishu.kernelsu.Natives
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.AppIconImage
import me.weishu.kernelsu.ui.component.material2.Md2BackButton
import me.weishu.kernelsu.ui.component.material2.Md2Card
import me.weishu.kernelsu.ui.component.material2.Md2CardGroup
import me.weishu.kernelsu.ui.component.material2.Md2Divider
import me.weishu.kernelsu.ui.component.material2.Md2ListItem
import me.weishu.kernelsu.ui.component.material2.Md2Scaffold
import me.weishu.kernelsu.ui.component.material2.Md2SwitchItem
import me.weishu.kernelsu.ui.component.material2.Md2TopAppBar
import me.weishu.kernelsu.ui.component.profile.AppProfileConfig
import me.weishu.kernelsu.ui.component.profile.RootProfileConfig
import me.weishu.kernelsu.ui.component.profile.TemplateConfig
import me.weishu.kernelsu.ui.component.statustag.StatusTag
import me.weishu.kernelsu.ui.theme.LocalMd2ExtendedColors
import me.weishu.kernelsu.ui.util.ownerNameForUid

@Composable
fun AppProfileScreenMaterial2(
    state: AppProfileUiState,
    actions: AppProfileActions,
) {
    val haptic = LocalHapticFeedback.current
    val ext = LocalMd2ExtendedColors.current

    Md2Scaffold(
        topBar = {
            Md2TopAppBar(
                title = { Text(stringResource(R.string.profile)) },
                navigationIcon = { Md2BackButton(onClick = actions.onBack) },
                actions = {
                    if (!state.isUidGroup && !state.appGroup.primary.isWebViewZygote) {
                        var showDropdown by remember { mutableStateOf(false) }
                        Box {
                            IconButton(onClick = { showDropdown = true }) {
                                Icon(Icons.Filled.MoreVert, contentDescription = stringResource(R.string.settings))
                            }
                            DropdownMenu(
                                expanded = showDropdown,
                                onDismissRequest = { showDropdown = false },
                            ) {
                                val userId = state.uid / 100000
                                val menuItems = listOf(
                                    R.string.launch_app to actions.onLaunchApp,
                                    R.string.force_stop_app to actions.onForceStopApp,
                                    R.string.restart_app to actions.onRestartApp,
                                )
                                menuItems.forEach { (resId, action) ->
                                    DropdownMenuItem(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                            showDropdown = false
                                            action(state.packageName, userId)
                                        }
                                    ) {
                                        Text(stringResource(resId))
                                    }
                                }
                            }
                        }
                    }
                },
            )
        },
    ) { paddingValues ->
        val profile = state.profile
        val isSpecialApp = state.appGroup.primary.special
        val isRootGranted = !isSpecialApp && profile.allowSu
        val userId = state.uid / 100000
        val appId = state.uid % 100000

        val initialRootMode = when {
            profile.rootUseDefault -> Mode.Default
            profile.rootTemplate != null -> Mode.Template
            else -> Mode.Custom
        }
        var rootMode by rememberSaveable(profile) { mutableStateOf(initialRootMode) }
        val nonRootMode = if (profile.nonRootUseDefault) Mode.Default else Mode.Custom
        val mode = if (isRootGranted) rootMode else nonRootMode

        val appLabel = if (state.isUidGroup) ownerNameForUid(state.appGroup.primary.uid) else state.appGroup.primary.label
        val pkgName = if (state.isUidGroup) "" else state.appGroup.primary.displayIdentifier
        val appVersionName = if (state.isUidGroup) "" else (state.appGroup.primary.packageInfo.versionName ?: "")
        val appVersionCode = if (state.isUidGroup) 0L else state.appGroup.primary.packageInfo.longVersionCode
        val subtitle = buildString {
            if (isSpecialApp) {
                append(pkgName)
            } else if (!state.isUidGroup) {
                append("$appVersionName ($appVersionCode)\n$pkgName")
            } else {
                if (state.sharedUserId.isNotEmpty()) append("${state.sharedUserId}\n")
                append(stringResource(R.string.group_contains_apps, state.appGroup.apps.size))
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Md2Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
            ) {
                Md2ListItem(
                    title = appLabel,
                    summary = subtitle,
                    leadingContent = {
                        AppIconImage(
                            packageInfo = state.appGroup.primary.packageInfo,
                            label = state.appGroup.primary.label,
                            modifier = Modifier.size(44.dp),
                        )
                    },
                    trailingContent = {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp), horizontalAlignment = Alignment.End) {
                            if (userId != 0) {
                                StatusTag("USER $userId", backgroundColor = ext.subtleSurface, contentColor = MaterialTheme.colors.onSurface)
                                StatusTag("UID $appId", backgroundColor = ext.subtleSurface, contentColor = MaterialTheme.colors.onSurface)
                            } else {
                                StatusTag("UID ${state.uid}", backgroundColor = ext.subtleSurface, contentColor = MaterialTheme.colors.onSurface)
                            }
                        }
                    },
                )
                if (!isSpecialApp) {
                    Md2Divider()
                    Md2SwitchItem(
                        icon = Icons.Filled.Security,
                        title = stringResource(id = R.string.superuser),
                        checked = isRootGranted,
                        onCheckedChange = { actions.onProfileChange(profile.copy(allowSu = it)) },
                    )
                }
                Md2Divider()
                Md2ListItem(
                    icon = Icons.Filled.AccountCircle,
                    title = stringResource(R.string.profile),
                    summary = mode.text,
                )
            }

            Crossfade(targetState = isRootGranted, label = "md2_root_mode") { current ->
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (current) {
                        Md2ProfileModeSelector(mode = mode, hasTemplate = true) { selectedMode ->
                            if (selectedMode == Mode.Default || selectedMode == Mode.Custom) {
                                actions.onProfileChange(
                                    profile.copy(
                                        rootUseDefault = selectedMode == Mode.Default,
                                        rootTemplate = null,
                                    )
                                )
                            }
                            rootMode = selectedMode
                        }
                        AnimatedVisibility(
                            visible = mode == Mode.Template,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut(),
                        ) {
                            TemplateConfig(
                                profile = profile,
                                onViewTemplate = actions.onViewTemplate,
                                onManageTemplate = actions.onManageTemplate,
                                onProfileChange = actions.onProfileChange,
                            )
                        }
                        AnimatedVisibility(
                            visible = mode == Mode.Custom,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut(),
                        ) {
                            RootProfileConfig(
                                enabled = mode == Mode.Custom,
                                profile = profile,
                                onProfileChange = actions.onProfileChange,
                            )
                        }
                    } else {
                        Md2ProfileModeSelector(mode = mode, hasTemplate = false) { selectedMode ->
                            actions.onProfileChange(profile.copy(nonRootUseDefault = selectedMode == Mode.Default))
                        }
                        AppProfileConfig(
                            fixedName = true,
                            profile = profile,
                            enabled = mode == Mode.Custom,
                            onProfileChange = actions.onProfileChange,
                        )
                    }

                    if (state.isUidGroup) {
                        Md2CardGroup(
                            title = stringResource(R.string.app_profile_affects_following_apps),
                            content = state.appGroup.apps.map { app ->
                                {
                                    Md2ListItem(
                                        title = app.label,
                                        summary = app.displayIdentifier,
                                        leadingContent = {
                                            AppIconImage(
                                                packageInfo = app.packageInfo,
                                                label = app.label,
                                                modifier = Modifier.size(36.dp),
                                            )
                                        },
                                    )
                                }
                            },
                        )
                    }
                }
            }

            Spacer(Modifier.height(WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()))
        }
    }
}

@Composable
private fun Md2ProfileModeSelector(
    mode: Mode,
    hasTemplate: Boolean,
    onModeChange: (Mode) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val ext = LocalMd2ExtendedColors.current
    val options = listOf(
        Mode.Default to stringResource(R.string.profile_default),
        Mode.Template to stringResource(R.string.profile_template),
        Mode.Custom to stringResource(R.string.profile_custom),
    )

    Md2Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            options.forEach { (m, label) ->
                val enabled = m != Mode.Template || hasTemplate
                val selected = mode == m
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .alpha(if (enabled) 1f else 0.38f)
                        .clip(RoundedCornerShape(4.dp))
                        .clickable(enabled = enabled) {
                            haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                            onModeChange(m)
                        },
                    shape = RoundedCornerShape(4.dp),
                    color = if (selected) MaterialTheme.colors.primary else ext.subtleSurface,
                    contentColor = if (selected) MaterialTheme.colors.onPrimary else MaterialTheme.colors.onSurface,
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.button,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
