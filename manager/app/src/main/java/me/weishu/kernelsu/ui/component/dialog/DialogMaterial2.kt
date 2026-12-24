package me.weishu.kernelsu.ui.component.dialog

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.AlertDialog
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import me.weishu.kernelsu.data.registry.RegistryUrls
import me.weishu.kernelsu.ui.component.markdown.MarkdownContent

@Composable
fun LoadingDialogMaterial2(
    showDialog: MutableState<Boolean>,
) {
    if (showDialog.value) {
        Dialog(
            onDismissRequest = { },
            properties = DialogProperties(
                dismissOnClickOutside = false,
                dismissOnBackPress = false,
            )
        ) {
            Surface(
                modifier = Modifier.size(96.dp),
                shape = RoundedCornerShape(4.dp),
                elevation = 8.dp,
                color = MaterialTheme.colors.surface,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        }
    }
}

@Composable
fun ConfirmDialogMaterial2(
    visuals: ConfirmDialogVisuals,
    confirm: () -> Unit,
    dismiss: () -> Unit,
    showDialog: MutableState<Boolean>,
) {
    if (showDialog.value) {
        AlertDialog(
            onDismissRequest = {
                dismiss()
                showDialog.value = false
            },
            title = {
                Text(
                    text = visuals.title,
                    style = MaterialTheme.typography.h6,
                )
            },
            text = visuals.content?.let { content ->
                {
                    when {
                        visuals.isRestricted || visuals.isHtml -> MarkdownContent(
                            content = content,
                            isMarkdown = !visuals.isHtml,
                            restrictedBaseUrl = RegistryUrls.DEFAULT_BASE_URL,
                        )

                        visuals.isMarkdown -> MarkdownContent(content = content, isMarkdown = true)
                        else -> Text(text = content, style = MaterialTheme.typography.body2)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirm()
                        showDialog.value = false
                    }
                ) {
                    Text(visuals.confirm ?: stringResource(id = android.R.string.ok))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        dismiss()
                        showDialog.value = false
                    }
                ) {
                    Text(visuals.dismiss ?: stringResource(id = android.R.string.cancel))
                }
            },
        )
    }
}
