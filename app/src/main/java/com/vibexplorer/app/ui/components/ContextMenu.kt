package com.vibexplorer.app.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DriveFileRenameOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.vibexplorer.app.data.FileItem

/** All actions a context menu can trigger. Bundled to keep call sites tidy. */
data class ContextActions(
    val onOpen: (FileItem) -> Unit,
    val onCut: () -> Unit,
    val onCopy: () -> Unit,
    val onPaste: () -> Unit,
    val onRename: () -> Unit,
    val onDelete: () -> Unit,
    val onProperties: (FileItem) -> Unit,
    val onNewFolder: () -> Unit,
    val onRefresh: () -> Unit,
)

@Composable
fun ItemContextMenu(
    expanded: Boolean,
    item: FileItem,
    canPaste: Boolean,
    offset: DpOffset,
    actions: ContextActions,
    onDismiss: () -> Unit,
) {
    DropdownMenu(expanded = expanded, onDismissRequest = onDismiss, offset = offset) {
        MenuRow("Open", Icons.Filled.OpenInNew) { onDismiss(); actions.onOpen(item) }
        HorizontalDivider()
        MenuRow("Cut", Icons.Filled.ContentCut) { onDismiss(); actions.onCut() }
        MenuRow("Copy", Icons.Filled.ContentCopy) { onDismiss(); actions.onCopy() }
        if (canPaste) MenuRow("Paste", Icons.Filled.ContentPaste) { onDismiss(); actions.onPaste() }
        MenuRow("Rename", Icons.Filled.DriveFileRenameOutline) { onDismiss(); actions.onRename() }
        MenuRow("Delete", Icons.Filled.Delete) { onDismiss(); actions.onDelete() }
        HorizontalDivider()
        MenuRow("Properties", Icons.Filled.Info) { onDismiss(); actions.onProperties(item) }
    }
}

@Composable
fun EmptyAreaContextMenu(
    expanded: Boolean,
    canPaste: Boolean,
    offset: DpOffset,
    actions: ContextActions,
    onDismiss: () -> Unit,
) {
    DropdownMenu(expanded = expanded, onDismissRequest = onDismiss, offset = offset) {
        if (canPaste) MenuRow("Paste", Icons.Filled.ContentPaste) { onDismiss(); actions.onPaste() }
        MenuRow("New folder", Icons.Filled.CreateNewFolder) { onDismiss(); actions.onNewFolder() }
        MenuRow("Refresh", Icons.Filled.Refresh) { onDismiss(); actions.onRefresh() }
    }
}

@Composable
private fun MenuRow(label: String, icon: ImageVector, onClick: () -> Unit) {
    DropdownMenuItem(
        text = { Text(label) },
        leadingIcon = { Icon(icon, null, Modifier.size(18.dp)) },
        onClick = onClick,
    )
}
