package me.weishu.kernelsu.ui.component.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.AlertDialog
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import me.weishu.kernelsu.Natives
import me.weishu.kernelsu.R
import me.weishu.kernelsu.profile.Capabilities
import me.weishu.kernelsu.profile.Groups
import me.weishu.kernelsu.toRawFlags
import me.weishu.kernelsu.toRootProfileFlags
import me.weishu.kernelsu.ui.component.material2.Md2Card
import me.weishu.kernelsu.ui.component.material2.Md2DialogTitle
import me.weishu.kernelsu.ui.component.material2.Md2Divider
import me.weishu.kernelsu.ui.component.material2.Md2ListItem
import me.weishu.kernelsu.ui.component.profile.dialogs.Md2MultiSelectDialog
import me.weishu.kernelsu.ui.component.profile.dialogs.Md2SingleSelectDialog

@Composable
fun RootProfileConfigMaterial2(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    profile: Natives.Profile,
    onProfileChange: (Natives.Profile) -> Unit,
) {
    Column(
        modifier = modifier.padding(bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Md2Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedTextField(
                    value = profile.uid.toString(),
                    onValueChange = { text ->
                        val parsed = text.filter { it.isDigit() }.toIntOrNull() ?: 0
                        onProfileChange(profile.copy(uid = parsed, rootUseDefault = false))
                    },
                    label = { Text("UID") },
                    enabled = enabled,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = profile.gid.toString(),
                    onValueChange = { text ->
                        val parsed = text.filter { it.isDigit() }.toIntOrNull() ?: 0
                        onProfileChange(profile.copy(gid = parsed, rootUseDefault = false))
                    },
                    label = { Text("GID") },
                    enabled = enabled,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Md2Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
        ) {
            Md2GroupsItem(
                enabled = enabled,
                selected = profile.groups.mapNotNull { gid -> Groups.entries.find { it.gid == gid } },
                onSelectionChange = { selection ->
                    onProfileChange(profile.copy(groups = selection.map { it.gid }, rootUseDefault = false))
                },
            )
            Md2Divider()
            Md2CapsItem(
                enabled = enabled,
                selected = profile.capabilities,
                onSelectionChange = { selection ->
                    onProfileChange(profile.copy(capabilities = selection.map { it.cap }, rootUseDefault = false))
                },
            )
            Md2Divider()
            Md2MountNameSpaceItem(
                enabled = enabled,
                namespace = profile.namespace,
                onNamespaceChange = { onProfileChange(profile.copy(namespace = it, rootUseDefault = false)) },
            )
            Md2Divider()
            Md2RootProfileFlagItem(
                enabled = enabled,
                selected = profile.flags.toRootProfileFlags(),
                onSelectionChange = { onProfileChange(profile.copy(flags = it.toRawFlags())) },
            )
            Md2Divider()
            Md2SELinuxItem(
                enabled = enabled,
                context = profile.context,
                rules = profile.rules,
                onSELinuxChange = { domain, rules ->
                    onProfileChange(profile.copy(context = domain, rules = rules, rootUseDefault = false))
                },
            )
        }
    }
}

@Composable
private fun Md2GroupsItem(
    enabled: Boolean,
    selected: List<Groups>,
    onSelectionChange: (Set<Groups>) -> Unit,
) {
    val showDialog = remember { mutableStateOf(false) }
    val groups = remember {
        Groups.entries.sortedWith(
            compareBy<Groups> {
                when (it) {
                    Groups.ROOT -> 0
                    Groups.SYSTEM -> 1
                    Groups.SHELL -> 2
                    else -> Int.MAX_VALUE
                }
            }.then(compareBy { it.name })
        )
    }

    if (showDialog.value) {
        Md2MultiSelectDialog(
            title = stringResource(R.string.profile_groups),
            subtitle = "${selected.size} / 32",
            items = groups,
            selectedItems = selected.toSet(),
            itemTitle = { it.display },
            itemSubtitle = { it.desc },
            maxSelection = 32,
            onSelectionChange = onSelectionChange,
            onDismiss = { showDialog.value = false },
        )
    }

    val tag = if (selected.isEmpty()) "None" else selected.joinToString(", ") { it.display }
    Md2ListItem(
        title = stringResource(R.string.profile_groups),
        summary = tag,
        enabled = enabled,
        onClick = if (enabled) { { showDialog.value = true } } else null,
    )
}

@Composable
private fun Md2CapsItem(
    enabled: Boolean,
    selected: List<Int>,
    onSelectionChange: (Set<Capabilities>) -> Unit,
) {
    val showDialog = remember { mutableStateOf(false) }
    val selectedCaps = remember(selected) {
        selected.mapNotNull { cap -> Capabilities.entries.find { it.cap == cap } }
    }
    val capabilities = remember { Capabilities.entries.sortedBy { it.display } }

    if (showDialog.value) {
        Md2MultiSelectDialog(
            title = stringResource(R.string.profile_capabilities),
            subtitle = "${selectedCaps.size} / ${Capabilities.entries.size}",
            items = capabilities,
            selectedItems = selectedCaps.toSet(),
            itemTitle = { it.display },
            itemSubtitle = { null },
            onSelectionChange = onSelectionChange,
            onDismiss = { showDialog.value = false },
        )
    }

    val tag = if (selectedCaps.isEmpty()) "None" else selectedCaps.joinToString(", ") { it.display }
    Md2ListItem(
        title = stringResource(R.string.profile_capabilities),
        summary = tag,
        enabled = enabled,
        onClick = if (enabled) { { showDialog.value = true } } else null,
    )
}

@Composable
private fun Md2MountNameSpaceItem(
    enabled: Boolean,
    namespace: Int,
    onNamespaceChange: (Int) -> Unit,
) {
    data class NamespaceOption(val value: Int, val label: String)

    val showDialog = remember { mutableStateOf(false) }
    val inheritedLabel = stringResource(R.string.profile_namespace_inherited)
    val globalLabel = stringResource(R.string.profile_namespace_global)
    val individualLabel = stringResource(R.string.profile_namespace_individual)
    val options = remember(inheritedLabel, globalLabel, individualLabel) {
        listOf(
            NamespaceOption(0, inheritedLabel),
            NamespaceOption(1, globalLabel),
            NamespaceOption(2, individualLabel),
        )
    }
    val selectedOption = options.find { it.value == namespace } ?: options[0]

    if (showDialog.value) {
        Md2SingleSelectDialog(
            title = stringResource(R.string.profile_namespace),
            items = options,
            selectedItem = selectedOption,
            itemTitle = { it.label },
            onConfirm = {
                onNamespaceChange(it.value)
                showDialog.value = false
            },
            onDismiss = { showDialog.value = false },
        )
    }

    Md2ListItem(
        title = stringResource(R.string.profile_namespace),
        summary = selectedOption.label,
        enabled = enabled,
        onClick = if (enabled) { { showDialog.value = true } } else null,
    )
}

@Composable
private fun Md2RootProfileFlagItem(
    enabled: Boolean,
    selected: List<Natives.Profile.RootProfileFlag>,
    onSelectionChange: (List<Natives.Profile.RootProfileFlag>) -> Unit,
) {
    val showDialog = remember { mutableStateOf(false) }
    val selectedFlags = remember(selected) {
        selected.mapNotNull { flag -> Natives.Profile.RootProfileFlag.entries.find { it.ordinal == flag.ordinal } }
    }
    val flags = remember { Natives.Profile.RootProfileFlag.entries.sortedBy { it.display } }

    if (showDialog.value) {
        Md2MultiSelectDialog(
            title = stringResource(R.string.profile_flags),
            subtitle = "${selectedFlags.size} / ${Natives.Profile.RootProfileFlag.entries.size}",
            items = flags,
            selectedItems = selectedFlags.toSet(),
            itemTitle = { it.display },
            itemSubtitle = { null },
            onSelectionChange = { onSelectionChange(it.toList()) },
            onDismiss = { showDialog.value = false },
        )
    }

    val tag = if (selectedFlags.isEmpty()) "None" else selectedFlags.joinToString(", ") { it.display }
    Md2ListItem(
        title = stringResource(R.string.profile_flags),
        summary = tag,
        enabled = enabled,
        onClick = if (enabled) { { showDialog.value = true } } else null,
    )
}

@Composable
private fun Md2SELinuxItem(
    enabled: Boolean,
    context: String,
    rules: String,
    onSELinuxChange: (domain: String, rules: String) -> Unit,
) {
    val showDialog = remember { mutableStateOf(false) }

    if (showDialog.value) {
        Md2SELinuxDialog(
            domain = context,
            rules = rules,
            onConfirm = { domain, newRules ->
                onSELinuxChange(domain, newRules)
                showDialog.value = false
            },
            onDismiss = { showDialog.value = false },
        )
    }

    Md2ListItem(
        title = stringResource(R.string.profile_selinux_context),
        summary = context.ifEmpty { "-" },
        enabled = enabled,
        onClick = if (enabled) { { showDialog.value = true } } else null,
    )
}

@Composable
private fun Md2SELinuxDialog(
    domain: String,
    rules: String,
    onConfirm: (String, String) -> Unit,
    onDismiss: () -> Unit,
) {
    var currentDomain by remember { mutableStateOf(domain) }
    var currentRules by remember { mutableStateOf(rules) }
    val isDomainValid = remember(currentDomain) { SELinuxDomainRegex.matches(currentDomain) }
    val rulesValidity = rememberSepolicyValidity(currentRules)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Md2DialogTitle(stringResource(R.string.profile_selinux_context)) },
        text = {
            Column {
                OutlinedTextField(
                    value = currentDomain,
                    onValueChange = { currentDomain = it },
                    label = { Text(stringResource(R.string.profile_selinux_domain)) },
                    isError = !isDomainValid,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Ascii,
                        imeAction = ImeAction.Next,
                    ),
                    singleLine = true,
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = currentRules,
                    onValueChange = { currentRules = it },
                    label = { Text(stringResource(R.string.profile_selinux_rules)) },
                    isError = rulesValidity == false,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                    maxLines = 10,
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(currentDomain, currentRules) },
                enabled = isDomainValid && rulesValidity == true,
            ) {
                Text(stringResource(R.string.confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(android.R.string.cancel))
            }
        },
    )
}
