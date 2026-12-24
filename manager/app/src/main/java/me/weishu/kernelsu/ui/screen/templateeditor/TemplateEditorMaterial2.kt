package me.weishu.kernelsu.ui.screen.templateeditor

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Save
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.material2.Md2BackButton
import me.weishu.kernelsu.ui.component.material2.Md2Card
import me.weishu.kernelsu.ui.component.material2.Md2Scaffold
import me.weishu.kernelsu.ui.component.material2.Md2TopAppBar
import me.weishu.kernelsu.ui.component.profile.RootProfileConfig

@Composable
fun TemplateEditorScreenMaterial2(
    state: TemplateEditorUiState,
    actions: TemplateEditorActions,
) {
    val title = when {
        state.isCreation -> stringResource(R.string.app_profile_template_create)
        state.readOnly -> stringResource(R.string.app_profile_template_view)
        else -> stringResource(R.string.app_profile_template_edit)
    }

    Md2Scaffold(
        topBar = {
            Md2TopAppBar(
                title = {
                    Column {
                        Text(title)
                        if (state.titleSummary.isNotBlank()) {
                            Text(
                                text = state.titleSummary,
                                style = MaterialTheme.typography.caption,
                            )
                        }
                    }
                },
                navigationIcon = { Md2BackButton(onClick = actions.onBack) },
                actions = {
                    if (!state.readOnly) {
                        IconButton(onClick = actions.onDelete) {
                            Icon(
                                Icons.Filled.DeleteForever,
                                contentDescription = stringResource(id = R.string.app_profile_template_delete),
                            )
                        }
                        IconButton(onClick = actions.onSave) {
                            Icon(
                                Icons.Filled.Save,
                                contentDescription = stringResource(id = R.string.app_profile_template_save),
                            )
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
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
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedTextField(
                        value = state.template.name,
                        onValueChange = actions.onNameChange,
                        label = { Text(stringResource(id = R.string.app_profile_template_name)) },
                        singleLine = true,
                        readOnly = state.readOnly,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (state.isCreation) {
                        Column {
                            OutlinedTextField(
                                value = state.template.id,
                                onValueChange = actions.onIdChange,
                                label = { Text(stringResource(id = R.string.app_profile_template_id)) },
                                singleLine = true,
                                readOnly = state.readOnly,
                                isError = state.idErrorHint.isNotEmpty(),
                                modifier = Modifier.fillMaxWidth(),
                            )
                            if (state.idErrorHint.isNotEmpty()) {
                                Text(
                                    text = state.idErrorHint,
                                    color = MaterialTheme.colors.error,
                                    style = MaterialTheme.typography.caption,
                                    modifier = Modifier.padding(top = 4.dp, start = 4.dp),
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = state.template.author,
                        onValueChange = actions.onAuthorChange,
                        label = { Text(stringResource(id = R.string.module_author)) },
                        singleLine = true,
                        readOnly = state.readOnly,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = state.template.description,
                        onValueChange = actions.onDescriptionChange,
                        label = { Text(stringResource(id = R.string.app_profile_template_description)) },
                        readOnly = state.readOnly,
                        maxLines = 6,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            RootProfileConfig(
                enabled = !state.readOnly,
                profile = toNativeProfile(state.template),
                onProfileChange = actions.onProfileChange,
            )

            Spacer(Modifier.height(WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()))
        }
    }
}
