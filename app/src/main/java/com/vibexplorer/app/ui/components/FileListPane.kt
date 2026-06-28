package com.vibexplorer.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vibexplorer.app.data.FileItem
import com.vibexplorer.app.data.SortColumn
import com.vibexplorer.app.ui.ViewMode

private val DATE_W = 168.dp
private val TYPE_W = 130.dp
private val SIZE_W = 96.dp

@Composable
fun FileListPane(
    items: List<FileItem>,
    selection: Set<String>,
    viewMode: ViewMode,
    sortColumn: SortColumn,
    sortAscending: Boolean,
    canPaste: Boolean,
    renamingPath: String?,
    actions: ContextActions,
    onPrimaryClick: (FileItem, Boolean, Boolean) -> Unit,
    onOpen: (FileItem) -> Unit,
    onSecondaryClick: (FileItem) -> Unit,
    onBackgroundClick: () -> Unit,
    onSort: (SortColumn) -> Unit,
    onRenameCommit: (FileItem, String) -> Unit,
    onRenameCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = com.vibexplorer.app.ui.theme.Win.colors
    var emptyMenu by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(c.content)
            .explorerItemGestures(
                onPrimaryClick = { _, _ -> onBackgroundClick() },
                onDoubleClick = {},
                onSecondaryClick = { _, _ -> emptyMenu = true },
            )
    ) {
        EmptyAreaContextMenu(emptyMenu, canPaste, DpOffset(40.dp, 40.dp), actions) { emptyMenu = false }

        when (viewMode) {
            ViewMode.DETAILS -> DetailsView(
                items, selection, sortColumn, sortAscending, canPaste, renamingPath,
                actions, onPrimaryClick, onOpen, onSecondaryClick, onSort, onRenameCommit, onRenameCancel
            )
            ViewMode.LIST -> ListView(
                items, selection, canPaste, renamingPath, actions,
                onPrimaryClick, onOpen, onSecondaryClick, onRenameCommit, onRenameCancel
            )
            ViewMode.LARGE_ICONS, ViewMode.TILES -> IconsView(
                items, selection, viewMode, canPaste, renamingPath, actions,
                onPrimaryClick, onOpen, onSecondaryClick, onRenameCommit, onRenameCancel
            )
        }

        if (items.isEmpty()) {
            Text(
                "This folder is empty.",
                color = c.textSecondary,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.align(Alignment.Center),
            )
        }
    }
}

// ---- Details view --------------------------------------------------------

@Composable
private fun DetailsView(
    items: List<FileItem>,
    selection: Set<String>,
    sortColumn: SortColumn,
    sortAscending: Boolean,
    canPaste: Boolean,
    renamingPath: String?,
    actions: ContextActions,
    onPrimaryClick: (FileItem, Boolean, Boolean) -> Unit,
    onOpen: (FileItem) -> Unit,
    onSecondaryClick: (FileItem) -> Unit,
    onSort: (SortColumn) -> Unit,
    onRenameCommit: (FileItem, String) -> Unit,
    onRenameCancel: () -> Unit,
) {
    val c = com.vibexplorer.app.ui.theme.Win.colors
    Column(Modifier.fillMaxSize()) {
        // Column header
        Row(
            Modifier
                .fillMaxWidth()
                .height(30.dp)
                .padding(start = 12.dp, end = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HeaderCell("Name", SortColumn.NAME, sortColumn, sortAscending, Modifier.weight(1f), onSort)
            HeaderCell("Date modified", SortColumn.DATE, sortColumn, sortAscending, Modifier.width(DATE_W), onSort)
            HeaderCell("Type", SortColumn.TYPE, sortColumn, sortAscending, Modifier.width(TYPE_W), onSort)
            HeaderCell("Size", SortColumn.SIZE, sortColumn, sortAscending, Modifier.width(SIZE_W), onSort)
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(c.divider))

        LazyColumn(Modifier.fillMaxSize()) {
            items(items, key = { it.path }) { item ->
                DetailsRow(
                    item, item.path in selection, canPaste, renamingPath == item.path, actions,
                    onPrimaryClick, onOpen, onSecondaryClick, onRenameCommit, onRenameCancel
                )
            }
        }
    }
}

@Composable
private fun HeaderCell(
    label: String,
    column: SortColumn,
    current: SortColumn,
    ascending: Boolean,
    modifier: Modifier,
    onSort: (SortColumn) -> Unit,
) {
    val c = com.vibexplorer.app.ui.theme.Win.colors
    Row(
        modifier = modifier.clickable { onSort(column) }.padding(end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            label,
            color = c.textSecondary,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 1,
        )
        if (column == current) {
            Text(if (ascending) " ▲" else " ▼", color = c.accent, fontSize = 9.sp)
        }
    }
}

@Composable
private fun DetailsRow(
    item: FileItem,
    selected: Boolean,
    canPaste: Boolean,
    renaming: Boolean,
    actions: ContextActions,
    onPrimaryClick: (FileItem, Boolean, Boolean) -> Unit,
    onOpen: (FileItem) -> Unit,
    onSecondaryClick: (FileItem) -> Unit,
    onRenameCommit: (FileItem, String) -> Unit,
    onRenameCancel: () -> Unit,
) {
    val c = com.vibexplorer.app.ui.theme.Win.colors
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    var menu by remember { mutableStateOf(false) }
    val bg = when {
        selected -> c.accentSubtle
        hovered -> c.hover
        else -> Color.Transparent
    }
    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .padding(horizontal = 6.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(bg)
                .then(if (selected) Modifier.border(1.dp, c.accentBorder, RoundedCornerShape(4.dp)) else Modifier)
                .hoverable(interaction)
                .explorerItemGestures(
                    onPrimaryClick = { ctrl, shift -> onPrimaryClick(item, ctrl, shift) },
                    onDoubleClick = { onOpen(item) },
                    onSecondaryClick = { _, _ -> onSecondaryClick(item); menu = true },
                )
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(iconFor(item.kind), null, tint = tintFor(item.kind, c), modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Box(Modifier.weight(1f)) {
                NameCell(item, renaming, onRenameCommit, onRenameCancel)
            }
            CellText(item.displayDate, Modifier.width(DATE_W))
            CellText(item.typeLabel, Modifier.width(TYPE_W))
            CellText(item.displaySize, Modifier.width(SIZE_W), align = TextAlign.End)
        }
        ItemContextMenu(menu, item, canPaste, DpOffset(20.dp, 0.dp), actions) { menu = false }
    }
}

@Composable
private fun CellText(text: String, modifier: Modifier, align: TextAlign = TextAlign.Start) {
    Text(
        text,
        color = com.vibexplorer.app.ui.theme.Win.colors.textSecondary,
        style = MaterialTheme.typography.bodyMedium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = align,
        modifier = modifier.padding(end = 8.dp),
    )
}

// ---- List view -----------------------------------------------------------

@Composable
private fun ListView(
    items: List<FileItem>,
    selection: Set<String>,
    canPaste: Boolean,
    renamingPath: String?,
    actions: ContextActions,
    onPrimaryClick: (FileItem, Boolean, Boolean) -> Unit,
    onOpen: (FileItem) -> Unit,
    onSecondaryClick: (FileItem) -> Unit,
    onRenameCommit: (FileItem, String) -> Unit,
    onRenameCancel: () -> Unit,
) {
    val c = com.vibexplorer.app.ui.theme.Win.colors
    LazyVerticalGrid(
        columns = GridCells.Adaptive(260.dp),
        modifier = Modifier.fillMaxSize().padding(6.dp),
    ) {
        items(items, key = { it.path }) { item ->
            val interaction = remember { MutableInteractionSource() }
            val hovered by interaction.collectIsHoveredAsState()
            var menu by remember { mutableStateOf(false) }
            val selected = item.path in selection
            Box {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(26.dp)
                        .padding(horizontal = 2.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (selected) c.accentSubtle else if (hovered) c.hover else Color.Transparent)
                        .hoverable(interaction)
                        .explorerItemGestures(
                            onPrimaryClick = { ctrl, shift -> onPrimaryClick(item, ctrl, shift) },
                            onDoubleClick = { onOpen(item) },
                            onSecondaryClick = { _, _ -> onSecondaryClick(item); menu = true },
                        )
                        .padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(iconFor(item.kind), null, tint = tintFor(item.kind, c), modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Box(Modifier.weight(1f)) { NameCell(item, renamingPath == item.path, onRenameCommit, onRenameCancel) }
                }
                ItemContextMenu(menu, item, canPaste, DpOffset(20.dp, 0.dp), actions) { menu = false }
            }
        }
    }
}

// ---- Icons / Tiles view --------------------------------------------------

@Composable
private fun IconsView(
    items: List<FileItem>,
    selection: Set<String>,
    viewMode: ViewMode,
    canPaste: Boolean,
    renamingPath: String?,
    actions: ContextActions,
    onPrimaryClick: (FileItem, Boolean, Boolean) -> Unit,
    onOpen: (FileItem) -> Unit,
    onSecondaryClick: (FileItem) -> Unit,
    onRenameCommit: (FileItem, String) -> Unit,
    onRenameCancel: () -> Unit,
) {
    val tiles = viewMode == ViewMode.TILES
    LazyVerticalGrid(
        columns = if (tiles) GridCells.Adaptive(200.dp) else GridCells.Adaptive(104.dp),
        modifier = Modifier.fillMaxSize().padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(items, key = { it.path }) { item ->
            if (tiles) {
                TileCell(item, item.path in selection, canPaste, renamingPath == item.path, actions,
                    onPrimaryClick, onOpen, onSecondaryClick, onRenameCommit, onRenameCancel)
            } else {
                LargeIconCell(item, item.path in selection, canPaste, renamingPath == item.path, actions,
                    onPrimaryClick, onOpen, onSecondaryClick, onRenameCommit, onRenameCancel)
            }
        }
    }
}

@Composable
private fun LargeIconCell(
    item: FileItem, selected: Boolean, canPaste: Boolean, renaming: Boolean,
    actions: ContextActions,
    onPrimaryClick: (FileItem, Boolean, Boolean) -> Unit,
    onOpen: (FileItem) -> Unit,
    onSecondaryClick: (FileItem) -> Unit,
    onRenameCommit: (FileItem, String) -> Unit,
    onRenameCancel: () -> Unit,
) {
    val c = com.vibexplorer.app.ui.theme.Win.colors
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    var menu by remember { mutableStateOf(false) }
    Box {
        Column(
            modifier = Modifier
                .width(96.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(if (selected) c.accentSubtle else if (hovered) c.hover else Color.Transparent)
                .then(if (selected) Modifier.border(1.dp, c.accentBorder, RoundedCornerShape(6.dp)) else Modifier)
                .hoverable(interaction)
                .explorerItemGestures(
                    onPrimaryClick = { ctrl, shift -> onPrimaryClick(item, ctrl, shift) },
                    onDoubleClick = { onOpen(item) },
                    onSecondaryClick = { _, _ -> onSecondaryClick(item); menu = true },
                )
                .padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(iconFor(item.kind), null, tint = tintFor(item.kind, c), modifier = Modifier.size(48.dp))
            Spacer(Modifier.height(6.dp))
            if (renaming) NameCell(item, true, onRenameCommit, onRenameCancel)
            else Text(
                item.name, color = c.textPrimary, style = MaterialTheme.typography.bodySmall,
                maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center,
            )
        }
        ItemContextMenu(menu, item, canPaste, DpOffset(20.dp, 0.dp), actions) { menu = false }
    }
}

@Composable
private fun TileCell(
    item: FileItem, selected: Boolean, canPaste: Boolean, renaming: Boolean,
    actions: ContextActions,
    onPrimaryClick: (FileItem, Boolean, Boolean) -> Unit,
    onOpen: (FileItem) -> Unit,
    onSecondaryClick: (FileItem) -> Unit,
    onRenameCommit: (FileItem, String) -> Unit,
    onRenameCancel: () -> Unit,
) {
    val c = com.vibexplorer.app.ui.theme.Win.colors
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    var menu by remember { mutableStateOf(false) }
    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .background(if (selected) c.accentSubtle else if (hovered) c.hover else Color.Transparent)
                .then(if (selected) Modifier.border(1.dp, c.accentBorder, RoundedCornerShape(6.dp)) else Modifier)
                .hoverable(interaction)
                .explorerItemGestures(
                    onPrimaryClick = { ctrl, shift -> onPrimaryClick(item, ctrl, shift) },
                    onDoubleClick = { onOpen(item) },
                    onSecondaryClick = { _, _ -> onSecondaryClick(item); menu = true },
                )
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(iconFor(item.kind), null, tint = tintFor(item.kind, c), modifier = Modifier.size(40.dp))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                if (renaming) NameCell(item, true, onRenameCommit, onRenameCancel)
                else Text(item.name, color = c.textPrimary, style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                val sub = if (item.isDirectory) item.typeLabel else "${item.typeLabel} • ${item.displaySize}"
                Text(sub, color = c.textSecondary, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        ItemContextMenu(menu, item, canPaste, DpOffset(20.dp, 0.dp), actions) { menu = false }
    }
}

// ---- Inline rename name cell --------------------------------------------

@Composable
private fun NameCell(
    item: FileItem,
    renaming: Boolean,
    onRenameCommit: (FileItem, String) -> Unit,
    onRenameCancel: () -> Unit,
) {
    val c = com.vibexplorer.app.ui.theme.Win.colors
    if (!renaming) {
        Text(
            item.name,
            color = c.textPrimary,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        return
    }
    var text by remember { mutableStateOf(item.name) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    BasicTextField(
        value = text,
        onValueChange = { text = it },
        singleLine = true,
        textStyle = LocalTextStyle.current.copy(color = c.textPrimary, fontSize = 13.sp),
        cursorBrush = SolidColor(c.accent),
        keyboardActions = KeyboardActions(onDone = { onRenameCommit(item, text) }),
        modifier = Modifier
            .fillMaxWidth()
            .focusRequester(focus)
            .onFocusChanged { if (!it.isFocused) onRenameCommit(item, text) }
            .onPreviewKeyEvent { ev ->
                if (ev.type == KeyEventType.KeyUp && ev.key == Key.Escape) { onRenameCancel(); true }
                else if (ev.type == KeyEventType.KeyUp && ev.key == Key.Enter) { onRenameCommit(item, text); true }
                else false
            }
            .background(c.surface, RoundedCornerShape(3.dp))
            .border(1.dp, c.accent, RoundedCornerShape(3.dp))
            .padding(horizontal = 4.dp, vertical = 1.dp),
    )
}
