package me.weishu.kernelsu.ui.component.profile.dialogs

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.AlertDialog
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.material2.Md2CheckboxItem
import me.weishu.kernelsu.ui.component.material2.Md2DialogTitle
import me.weishu.kernelsu.ui.component.material2.Md2Divider
import me.weishu.kernelsu.ui.component.material2.Md2RadioItem
import me.weishu.kernelsu.ui.theme.LocalMd2ExtendedColors

@Composable
fun <T> Md2SingleSelectDialog(
    title: String,
    items: List<T>,
    selectedItem: T,
    itemTitle: (T) -> String,
    itemSubtitle: ((T) -> String?)? = null,
    onConfirm: (T) -> Unit,
    onDismiss: () -> Unit,
) {
    var current by remember(selectedItem) { mutableStateOf(selectedItem) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Md2DialogTitle(title) },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp)
            ) {
                itemsIndexed(items) { index, item ->
                    Md2RadioItem(
                        title = itemTitle(item),
                        summary = itemSubtitle?.invoke(item),
                        selected = item == current,
                        onClick = { current = item },
                    )
                    if (index < items.lastIndex) {
                        Md2Divider()
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(current) }) {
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

@Composable
fun <T> Md2MultiSelectDialog(
    title: String,
    subtitle: String? = null,
    items: List<T>,
    selectedItems: Set<T>,
    itemTitle: (T) -> String,
    itemSubtitle: (T) -> String?,
    maxSelection: Int = Int.MAX_VALUE,
    onSelectionChange: (Set<T>) -> Unit,
    onDismiss: () -> Unit,
) {
    var currentSelection by remember(selectedItems) { mutableStateOf(selectedItems) }
    val ext = LocalMd2ExtendedColors.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Md2DialogTitle(title)
                if (!subtitle.isNullOrEmpty()) {
                    Text(
                        text = "${currentSelection.size} / ${if (maxSelection == Int.MAX_VALUE) items.size else maxSelection}",
                        style = MaterialTheme.typography.caption,
                        color = ext.secondaryText,
                    )
                }
            }
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 400.dp)
            ) {
                itemsIndexed(items) { index, item ->
                    val checked = item in currentSelection
                    val enabled = checked || currentSelection.size < maxSelection
                    Md2CheckboxItem(
                        title = itemTitle(item),
                        summary = itemSubtitle(item),
                        checked = checked,
                        enabled = enabled,
                        onCheckedChange = { isChecked ->
                            currentSelection = if (isChecked) {
                                if (currentSelection.size < maxSelection) currentSelection + item else currentSelection
                            } else {
                                currentSelection - item
                            }
                        },
                    )
                    if (index < items.lastIndex) {
                        Md2Divider()
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSelectionChange(currentSelection)
                    onDismiss()
                }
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
