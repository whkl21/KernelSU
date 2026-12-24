package me.weishu.kernelsu.ui.component.uninstalldialog

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.AlertDialog
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.dialog.rememberConfirmDialog
import me.weishu.kernelsu.ui.component.material2.Md2DialogTitle
import me.weishu.kernelsu.ui.component.material2.Md2Divider
import me.weishu.kernelsu.ui.component.material2.Md2ListItem
import me.weishu.kernelsu.ui.navigation3.LocalNavigator
import me.weishu.kernelsu.ui.navigation3.Route
import me.weishu.kernelsu.ui.screen.flash.FlashIt
import me.weishu.kernelsu.ui.screen.flash.UninstallType
import me.weishu.kernelsu.ui.screen.flash.UninstallType.PERMANENT
import me.weishu.kernelsu.ui.screen.flash.UninstallType.RESTORE_STOCK_IMAGE

@Composable
fun UninstallDialogMaterial2(
    show: Boolean,
    onDismissRequest: () -> Unit,
) {
    val navigator = LocalNavigator.current
    val options = listOf(PERMANENT, RESTORE_STOCK_IMAGE)
    val showConfirmDialog = remember { mutableStateOf(false) }
    val runType = remember { mutableStateOf<UninstallType?>(null) }

    val run = { type: UninstallType ->
        when (type) {
            PERMANENT -> navigator.push(Route.Flash(FlashIt.FlashUninstall))
            RESTORE_STOCK_IMAGE -> navigator.push(Route.Flash(FlashIt.FlashRestore))
            else -> Unit
        }
    }

    if (show) {
        AlertDialog(
            onDismissRequest = onDismissRequest,
            title = { Md2DialogTitle(stringResource(R.string.settings_uninstall)) },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    options.forEachIndexed { index, type ->
                        Md2ListItem(
                            title = stringResource(type.title),
                            summary = stringResource(type.message),
                            icon = type.icon,
                            onClick = {
                                showConfirmDialog.value = true
                                runType.value = type
                            },
                        )
                        if (index < options.lastIndex) {
                            Md2Divider()
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = onDismissRequest) {
                    Text(stringResource(android.R.string.cancel))
                }
            },
        )
    }

    val confirmDialog = rememberConfirmDialog(
        onConfirm = {
            showConfirmDialog.value = false
            onDismissRequest()
            runType.value?.let { type -> run(type) }
        },
        onDismiss = {
            showConfirmDialog.value = false
        },
    )

    val dialogTitle = runType.value?.let { type ->
        options.find { it == type }?.let { stringResource(it.title) }
    } ?: ""
    val dialogContent = runType.value?.let { type ->
        options.find { it == type }?.let { stringResource(it.message) }
    }

    if (showConfirmDialog.value) {
        confirmDialog.showConfirm(title = dialogTitle, content = dialogContent)
    }
}
