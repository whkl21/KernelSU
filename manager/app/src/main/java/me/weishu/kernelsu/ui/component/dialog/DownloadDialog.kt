package me.weishu.kernelsu.ui.component.dialog

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.core.net.toUri
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.LocalUiMode
import me.weishu.kernelsu.ui.UiMode
import me.weishu.kernelsu.ui.component.material.ExpressiveDialog
import androidx.compose.material.AlertDialog as Md2AlertDialog
import androidx.compose.material.OutlinedTextField as Md2OutlinedTextField
import androidx.compose.material.Text as Md2Text
import androidx.compose.material.TextButton as Md2TextButton

@Composable
fun DownloadDialog(
    show: Boolean,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    when (LocalUiMode.current) {
        UiMode.Material2 -> DownloadDialogMaterial2(show, onConfirm, onDismiss)
        UiMode.Material -> DownloadDialogMaterial(show, onConfirm, onDismiss)
    }
}

@Composable
private fun DownloadDialogMaterial(
    show: Boolean,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    if (!show) return

    var url by remember { mutableStateOf("") }
    ExpressiveDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.download_dialog_title)) },
        text = {
            OutlinedTextField(
                value = url,
                onValueChange = { url = it },
                placeholder = { Text(stringResource(R.string.download_dialog_msg)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(
                enabled = isValidUrl(url.trim()),
                onClick = { onConfirm(url.trim()) }
            ) {
                Text(stringResource(android.R.string.ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(android.R.string.cancel))
            }
        }
    )
}

@Composable
private fun DownloadDialogMaterial2(
    show: Boolean,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    if (!show) return

    var url by remember { mutableStateOf("") }
    Md2AlertDialog(
        onDismissRequest = onDismiss,
        title = { Md2Text(stringResource(R.string.download_dialog_title)) },
        text = {
            Md2OutlinedTextField(
                value = url,
                onValueChange = { url = it },
                placeholder = { Md2Text(stringResource(R.string.download_dialog_msg)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Md2TextButton(
                enabled = isValidUrl(url.trim()),
                onClick = { onConfirm(url.trim()) }
            ) {
                Md2Text(stringResource(android.R.string.ok))
            }
        },
        dismissButton = {
            Md2TextButton(onClick = onDismiss) {
                Md2Text(stringResource(android.R.string.cancel))
            }
        }
    )
}

private fun isValidUrl(url: String): Boolean {
    if (url.isEmpty()) return false
    val uri = url.toUri()
    return uri.scheme.equals("https", ignoreCase = true) &&
        !uri.host.isNullOrEmpty() &&
        !uri.path.isNullOrEmpty()
}
