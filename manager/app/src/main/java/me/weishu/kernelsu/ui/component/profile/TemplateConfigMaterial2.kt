package me.weishu.kernelsu.ui.component.profile

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReadMore
import androidx.compose.material.icons.filled.Create
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import me.weishu.kernelsu.Natives
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.material2.Md2Card
import me.weishu.kernelsu.ui.component.material2.Md2Divider
import me.weishu.kernelsu.ui.component.material2.Md2ListItem
import me.weishu.kernelsu.ui.component.profile.dialogs.Md2SingleSelectDialog
import me.weishu.kernelsu.ui.util.listAppProfileTemplates
import me.weishu.kernelsu.ui.util.setSepolicy
import me.weishu.kernelsu.ui.viewmodel.getTemplateInfoById

private data class Md2TemplateOption(
    val id: String,
    val name: String,
)

@Composable
fun TemplateConfigMaterial2(
    modifier: Modifier = Modifier,
    profile: Natives.Profile,
    onViewTemplate: (id: String) -> Unit = {},
    onManageTemplate: () -> Unit = {},
    onProfileChange: (Natives.Profile) -> Unit,
) {
    val showDialog = remember { mutableStateOf(false) }
    val template = profile.rootTemplate ?: ""
    val profileTemplates = listAppProfileTemplates()
    val noTemplates = profileTemplates.isEmpty()

    val templateOptions = remember(profileTemplates) {
        profileTemplates.map { tid -> Md2TemplateOption(tid, tid) }
    }
    val selectedTemplate = remember(template, templateOptions) {
        templateOptions.find { it.id == template } ?: templateOptions.firstOrNull()
    }

    if (showDialog.value && !noTemplates) {
        Md2SingleSelectDialog(
            title = stringResource(R.string.profile_template),
            items = templateOptions,
            selectedItem = selectedTemplate ?: templateOptions.first(),
            itemTitle = { it.name },
            onConfirm = { selected ->
                val tid = selected.id
                val templateInfo = getTemplateInfoById(tid)
                if (templateInfo != null && setSepolicy(tid, templateInfo.rules.joinToString("\n"))) {
                    onProfileChange(
                        profile.copy(
                            rootTemplate = tid,
                            rootUseDefault = false,
                            uid = templateInfo.uid,
                            gid = templateInfo.gid,
                            groups = templateInfo.groups,
                            capabilities = templateInfo.capabilities,
                            context = templateInfo.context,
                            namespace = templateInfo.namespace,
                        )
                    )
                }
                showDialog.value = false
            },
            onDismiss = { showDialog.value = false },
        )
    }

    val selectedTemplateName = template.ifEmpty { "None" }

    Md2Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
    ) {
        Md2ListItem(
            title = stringResource(R.string.profile_template),
            summary = selectedTemplateName,
            trailingContent = if (noTemplates) {
                {
                    IconButton(onClick = onManageTemplate) {
                        Icon(Icons.Filled.Create, contentDescription = null)
                    }
                }
            } else null,
            onClick = {
                if (!noTemplates) {
                    showDialog.value = true
                }
            },
        )
        if (template.isNotEmpty()) {
            Md2Divider()
            Md2ListItem(
                title = stringResource(R.string.app_profile_template_view),
                trailingContent = {
                    Icon(Icons.AutoMirrored.Filled.ReadMore, contentDescription = null)
                },
                onClick = { onViewTemplate(template) },
            )
        }
    }
}
