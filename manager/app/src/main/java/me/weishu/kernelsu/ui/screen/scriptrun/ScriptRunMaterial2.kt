package me.weishu.kernelsu.ui.screen.scriptrun

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Button
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.OutlinedButton
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import me.weishu.kernelsu.R
import me.weishu.kernelsu.data.script.PreparedScript
import me.weishu.kernelsu.data.script.ScriptParam
import me.weishu.kernelsu.ui.component.material2.Md2BackButton
import me.weishu.kernelsu.ui.component.material2.Md2Card
import me.weishu.kernelsu.ui.component.material2.Md2CardGroup
import me.weishu.kernelsu.ui.component.material2.Md2Divider
import me.weishu.kernelsu.ui.component.material2.Md2DropdownItem
import me.weishu.kernelsu.ui.component.material2.Md2ListItem
import me.weishu.kernelsu.ui.component.material2.Md2Scaffold
import me.weishu.kernelsu.ui.component.material2.Md2SwitchItem
import me.weishu.kernelsu.ui.component.material2.Md2TopAppBar
import me.weishu.kernelsu.ui.theme.LocalMd2ExtendedColors
import me.weishu.kernelsu.ui.util.ShellHighlightColors
import me.weishu.kernelsu.ui.util.rememberShellHighlight

@Composable
internal fun ScriptRunScreenMaterial2(
    state: ScriptRunUiState,
    actions: ScriptRunActions,
) {
    Md2Scaffold(
        topBar = {
            Md2TopAppBar(
                title = { Text(stringResource(R.string.script_run_title)) },
                navigationIcon = { Md2BackButton(onClick = actions.onBack) },
            )
        },
    ) { innerPadding ->
        val prepared = state.prepared
        when {
            state.phase == ScriptRunPhase.FAILED -> Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .padding(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Md2Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.script_error_title),
                            style = MaterialTheme.typography.subtitle1,
                            color = MaterialTheme.colors.error,
                        )
                        Text(text = state.error.orEmpty(), style = MaterialTheme.typography.body2)
                    }
                }
                if (state.offerInstall) Md2InstallAnywayCard(actions)
            }

            prepared == null -> Box(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Text(
                        text = stringResource(R.string.script_preparing),
                        style = MaterialTheme.typography.body2,
                        modifier = Modifier.padding(top = 12.dp),
                    )
                }
            }

            else -> Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Md2ScriptInfo(state, prepared, actions)
                Md2ParamsForm(state, prepared, actions)
                Md2SourceSection(prepared)
                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .height(44.dp),
                    enabled = state.canRun,
                    onClick = actions.onRun,
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Text(stringResource(R.string.script_run), modifier = Modifier.padding(start = 8.dp))
                }
                Spacer(Modifier.height(16.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()))
            }
        }
    }
}

@Composable
private fun Md2ScriptInfo(state: ScriptRunUiState, prepared: PreparedScript, actions: ScriptRunActions) {
    val context = LocalContext.current
    val manifest = prepared.manifest
    Md2CardGroup(
        content = buildList {
            add {
                val subtitle = buildString {
                    append(scriptSubtitle(manifest.id, manifest.version, manifest.versionCode))
                    if (manifest.author.isNotBlank()) {
                        append("\n${stringResource(R.string.module_author)}: ${manifest.author}")
                    }
                }
                Md2ListItem(title = manifest.name, summary = subtitle)
            }
            if (manifest.description.isNotBlank()) {
                add {
                    Md2ListItem(title = manifest.description)
                }
            }
            add {
                Md2ListItem(
                    title = stringResource(R.string.script_notice),
                    summary = lastRunText(context, state.lastRun),
                )
            }
        }
    )
    if (state.offerInstall) Md2InstallAnywayCard(actions)
}

@Composable
private fun Md2InstallAnywayCard(actions: ScriptRunActions) {
    Md2Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(stringResource(R.string.script_local_notice), style = MaterialTheme.typography.body2)
            OutlinedButton(
                onClick = actions.onInstallAsModule,
                modifier = Modifier.padding(top = 8.dp),
            ) {
                Text(stringResource(R.string.script_install_anyway))
            }
        }
    }
}

@Composable
private fun Md2ParamsForm(state: ScriptRunUiState, prepared: PreparedScript, actions: ScriptRunActions) {
    val params = prepared.params.params
    if (params.isEmpty()) return
    val ext = LocalMd2ExtendedColors.current

    Md2CardGroup(
        title = stringResource(R.string.script_params),
        content = params.map { param ->
            {
                val value = state.values[param.key] ?: param.defaultValue
                val error = state.errors[param.key]
                when (param) {
                    is ScriptParam.Bool -> Md2SwitchItem(
                        title = param.label,
                        summary = param.description,
                        checked = value == "true",
                        onCheckedChange = { actions.onValueChange(param.key, it.toString()) },
                    )

                    is ScriptParam.Choice -> Md2DropdownItem(
                        title = param.label,
                        summary = param.description,
                        items = param.options.map { it.label ?: it.value },
                        selectedIndex = param.options.indexOfFirst { it.value == value }.coerceAtLeast(0),
                        onItemSelected = { index -> actions.onValueChange(param.key, param.options[index].value) },
                    )

                    is ScriptParam.Text, is ScriptParam.Integer -> {
                        val errorText = error?.let { paramErrorText(param, it) }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            OutlinedTextField(
                                value = value,
                                onValueChange = { actions.onValueChange(param.key, it) },
                                label = { Text(param.label) },
                                singleLine = true,
                                isError = error != null,
                                keyboardOptions = if (param is ScriptParam.Integer) {
                                    KeyboardOptions(keyboardType = integerKeyboardType(param))
                                } else {
                                    KeyboardOptions.Default
                                },
                                modifier = Modifier.fillMaxWidth(),
                            )
                            val hint = errorText ?: param.description
                            if (!hint.isNullOrEmpty()) {
                                Text(
                                    text = hint,
                                    style = MaterialTheme.typography.caption,
                                    color = if (errorText != null) MaterialTheme.colors.error else ext.secondaryText,
                                    modifier = Modifier.padding(top = 4.dp, start = 4.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    )
}

@Composable
private fun Md2SourceSection(prepared: PreparedScript) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val rotation by animateFloatAsState(targetValue = if (expanded) 180f else 0f, label = "md2_source_expand")
    val ext = LocalMd2ExtendedColors.current

    Md2Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
    ) {
        Md2ListItem(
            title = stringResource(R.string.script_source),
            summary = if (prepared.actionSourceTruncated) stringResource(R.string.script_source_truncated) else null,
            trailingContent = {
                Icon(
                    imageVector = Icons.Filled.ExpandMore,
                    contentDescription = stringResource(R.string.expand),
                    modifier = Modifier.graphicsLayer { rotationZ = rotation },
                )
            },
            onClick = { expanded = !expanded },
        )
        AnimatedVisibility(visible = expanded) {
            Column {
                Md2Divider()
                val source = rememberShellHighlight(
                    prepared.actionSource,
                    ShellHighlightColors.forBackground(ext.cardColor),
                )
                SelectionContainer {
                    Text(
                        text = source,
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.caption,
                        softWrap = false,
                        modifier = Modifier
                            .horizontalScroll(rememberScrollState())
                            .padding(16.dp),
                    )
                }
            }
        }
    }
}
