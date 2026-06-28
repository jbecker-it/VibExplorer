package com.vibexplorer.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DriveFileRenameOutline
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material.icons.filled.ViewModule
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.vibexplorer.app.data.SortColumn
import com.vibexplorer.app.ui.ViewMode
import com.vibexplorer.app.ui.theme.Win

@Composable
fun CommandBar(
    hasSelection: Boolean,
    canPaste: Boolean,
    singleSelection: Boolean,
    sortColumn: SortColumn,
    sortAscending: Boolean,
    viewMode: ViewMode,
    onNewFolder: () -> Unit,
    onCut: () -> Unit,
    onCopy: () -> Unit,
    onPaste: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
    onSort: (SortColumn) -> Unit,
    onViewMode: (ViewMode) -> Unit,
) {
    val c = Win.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .background(c.titleBar)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NewMenuButton(onNewFolder)
        BarDivider()
        CmdButton(Icons.Filled.ContentCut, "Cut", enabled = hasSelection, onClick = onCut)
        CmdButton(Icons.Filled.ContentCopy, "Copy", enabled = hasSelection, onClick = onCopy)
        CmdButton(Icons.Filled.ContentPaste, "Paste", enabled = canPaste, onClick = onPaste)
        CmdButton(Icons.Filled.DriveFileRenameOutline, "Rename", enabled = singleSelection, onClick = onRename)
        CmdButton(Icons.Filled.Delete, "Delete", enabled = hasSelection, onClick = onDelete)

        Spacer(Modifier.weight(1f))

        SortMenuButton(sortColumn, sortAscending, onSort)
        ViewMenuButton(viewMode, onViewMode)
    }
}

@Composable
private fun BarDivider() {
    Box(
        Modifier
            .padding(horizontal = 6.dp)
            .width(1.dp)
            .height(22.dp)
            .background(Win.colors.divider)
    )
}

@Composable
private fun CmdButton(
    icon: ImageVector,
    label: String,
    enabled: Boolean = true,
    showLabel: Boolean = false,
    onClick: () -> Unit,
) {
    val c = Win.colors
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val bg = when {
        !enabled -> Color.Transparent
        hovered -> c.hover
        else -> Color.Transparent
    }
    Row(
        modifier = Modifier
            .height(32.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .hoverable(interaction, enabled = enabled)
            .then(if (enabled) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            icon, contentDescription = label,
            tint = if (enabled) c.textPrimary else c.textSecondary.copy(alpha = 0.5f),
            modifier = Modifier.size(18.dp)
        )
        if (showLabel) Text(label, color = if (enabled) c.textPrimary else c.textSecondary, style = androidx.compose.material3.MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun NewMenuButton(onNewFolder: () -> Unit) {
    var open by remember { mutableStateOf(false) }
    val c = Win.colors
    Box {
        Row(
            modifier = Modifier
                .height(32.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(c.accent)
                .clickable { open = true }
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(Icons.Filled.CreateNewFolder, "New", tint = Color.White, modifier = Modifier.size(18.dp))
            Text("New", color = Color.White, style = androidx.compose.material3.MaterialTheme.typography.bodySmall)
            Icon(Icons.Filled.ArrowDropDown, null, tint = Color.White, modifier = Modifier.size(18.dp))
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            DropdownMenuItem(
                text = { Text("Folder") },
                leadingIcon = { Icon(Icons.Filled.CreateNewFolder, null) },
                onClick = { open = false; onNewFolder() }
            )
        }
    }
}

@Composable
private fun SortMenuButton(current: SortColumn, ascending: Boolean, onSort: (SortColumn) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        CmdButton(Icons.AutoMirrored.Filled.Sort, "Sort", showLabel = true) { open = true }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            val labels = mapOf(
                SortColumn.NAME to "Name", SortColumn.DATE to "Date modified",
                SortColumn.TYPE to "Type", SortColumn.SIZE to "Size"
            )
            labels.forEach { (col, label) ->
                val marker = if (col == current) (if (ascending) "  ↑" else "  ↓") else ""
                DropdownMenuItem(text = { Text(label + marker) }, onClick = { open = false; onSort(col) })
            }
        }
    }
}

@Composable
private fun ViewMenuButton(current: ViewMode, onViewMode: (ViewMode) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        val icon = when (current) {
            ViewMode.LARGE_ICONS -> Icons.Filled.GridView
            ViewMode.TILES -> Icons.Filled.ViewModule
            else -> Icons.Filled.ViewList
        }
        CmdButton(icon, "View", showLabel = true) { open = true }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            val modes = listOf(
                ViewMode.LARGE_ICONS to "Large icons",
                ViewMode.TILES to "Tiles",
                ViewMode.LIST to "List",
                ViewMode.DETAILS to "Details",
            )
            modes.forEach { (mode, label) ->
                val marker = if (mode == current) "  •" else ""
                DropdownMenuItem(text = { Text(label + marker) }, onClick = { open = false; onViewMode(mode) })
            }
        }
    }
}
