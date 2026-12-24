package me.weishu.kernelsu.ui.screen.executemoduleaction

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.ExtendedFloatingActionButton
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Save
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.KeyEventBlocker
import me.weishu.kernelsu.ui.component.material2.Md2BackButton
import me.weishu.kernelsu.ui.component.material2.Md2Card
import me.weishu.kernelsu.ui.component.material2.Md2Scaffold
import me.weishu.kernelsu.ui.component.material2.Md2TopAppBar
import me.weishu.kernelsu.ui.theme.LocalMd2ExtendedColors

@Composable
fun ExecuteModuleActionScreenMaterial2(
    state: ExecuteModuleActionUiState,
    actions: ExecuteModuleActionScreenActions,
) {
    val scrollState = rememberScrollState()
    BackHandler(enabled = !state.isComplete) { }

    Md2Scaffold(
        topBar = {
            Md2TopAppBar(
                title = { Text(state.title ?: stringResource(R.string.action)) },
                navigationIcon = { Md2BackButton(onClick = actions.onBack) },
                actions = {
                    IconButton(onClick = actions.onSaveLog) {
                        Icon(
                            imageVector = Icons.Filled.Save,
                            contentDescription = stringResource(R.string.save_log),
                        )
                    }
                },
            )
        },
        floatingActionButton = {
            if (state.isComplete) {
                ExtendedFloatingActionButton(
                    onClick = actions.onClose,
                    icon = { Icon(Icons.Filled.Close, null) },
                    text = { Text(stringResource(R.string.close)) },
                    backgroundColor = MaterialTheme.colors.primary,
                    contentColor = MaterialTheme.colors.onPrimary,
                    modifier = Modifier.padding(
                        bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() +
                            WindowInsets.captionBar.asPaddingValues().calculateBottomPadding(),
                    ),
                )
            }
        },
    ) { innerPadding ->
        val navBars = WindowInsets.navigationBars.asPaddingValues()
        val captionBar = WindowInsets.captionBar.asPaddingValues()
        KeyEventBlocker { it.key == Key.VolumeDown || it.key == Key.VolumeUp }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState),
        ) {
            LaunchedEffect(state.text) {
                scrollState.animateScrollTo(scrollState.maxValue)
            }
            Text(
                modifier = Modifier.padding(12.dp),
                text = state.text,
                style = MaterialTheme.typography.caption,
                fontFamily = FontFamily.Monospace,
            )
            state.resultNotice?.let { Md2ResultNotice(it) }
            Spacer(
                Modifier.height(
                    72.dp + navBars.calculateBottomPadding() + captionBar.calculateBottomPadding()
                )
            )
        }
    }
}

@Composable
private fun Md2ResultNotice(notice: ActionResultNotice) {
    val ext = LocalMd2ExtendedColors.current
    val (bg, fg) = when (notice.kind) {
        ActionResultKind.SUCCESS -> ext.statusActiveContainer to ext.onStatusActiveContainer
        ActionResultKind.NOT_APPLICABLE -> ext.warningContainer to ext.onWarningContainer
        ActionResultKind.FAILURE -> ext.errorContainer to ext.onErrorContainer
    }
    Md2Card(
        backgroundColor = bg,
        contentColor = fg,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Text(
            text = notice.text,
            style = MaterialTheme.typography.body2,
            color = fg,
            modifier = Modifier.padding(16.dp),
        )
    }
}
