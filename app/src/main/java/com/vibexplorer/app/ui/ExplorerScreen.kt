package com.vibexplorer.app.ui

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vibexplorer.app.data.FileItem
import com.vibexplorer.app.ui.components.AddressBar
import com.vibexplorer.app.ui.components.CommandBar
import com.vibexplorer.app.ui.components.ContextActions
import com.vibexplorer.app.ui.components.FileListPane
import com.vibexplorer.app.ui.components.NavigationPane
import com.vibexplorer.app.ui.components.PropertiesDialog
import com.vibexplorer.app.ui.components.StatusBar
import com.vibexplorer.app.ui.components.TextPromptDialog
import com.vibexplorer.app.ui.theme.Win

@Composable
fun ExplorerScreen(vm: ExplorerViewModel = viewModel()) {
    val state by vm.state.collectAsState()
    val context = LocalContext.current
    val c = Win.colors

    var renamingPath by remember { mutableStateOf<String?>(null) }
    var showNewFolder by remember { mutableStateOf(false) }
    var propertiesItem by remember { mutableStateOf<FileItem?>(null) }

    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) { vm.start() }

    LaunchedEffect(Unit) {
        try {
            focusRequester.requestFocus()
        } catch (_: Exception) {
        }
    }

    LaunchedEffect(Unit) {
        vm.events.collect { event ->
            when (event) {
                is ExplorerEvent.OpenFile -> openFile(context, event.file)
                is ExplorerEvent.Toast ->
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                is ExplorerEvent.BeginRename -> renamingPath = event.item.path
            }
        }
    }

    val actions = ContextActions(
        onOpen = { vm.onItemOpen(it) },
        onCut = { vm.cutSelection() },
        onCopy = { vm.copySelection() },
        onPaste = { vm.paste() },
        onRename = { vm.requestRename() },
        onDelete = { vm.deleteSelection() },
        onProperties = { propertiesItem = it },
        onNewFolder = { showNewFolder = true },
        onRefresh = { vm.refresh() },
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.window)
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { e ->
                if (e.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                // Don't steal typing while inline-renaming.
                if (renamingPath != null) return@onPreviewKeyEvent false
                when {
                    e.isCtrlPressed && e.key == Key.C -> { vm.copySelection(); true }
                    e.isCtrlPressed && e.key == Key.X -> { vm.cutSelection(); true }
                    e.isCtrlPressed && e.key == Key.V -> { vm.paste(); true }
                    e.isCtrlPressed && e.key == Key.A -> { vm.selectAll(); true }
                    e.key == Key.Delete -> { vm.deleteSelection(); true }
                    e.key == Key.F2 -> { vm.requestRename(); true }
                    e.key == Key.Enter -> {
                        state.selectedItems.singleOrNull()?.let { vm.onItemOpen(it) }; true
                    }
                    e.key == Key.Backspace && !e.isShiftPressed -> { vm.goUp(); true }
                    e.key == Key.Escape -> { vm.clearSelection(); true }
                    else -> false
                }
            },
    ) {
        AddressBar(
            path = state.currentPath,
            volumes = state.volumes,
            searchQuery = state.searchQuery,
            canGoBack = state.canGoBack,
            canGoForward = state.canGoForward,
            canGoUp = !state.isAtRoot,
            onBack = { vm.goBack() },
            onForward = { vm.goForward() },
            onUp = { vm.goUp() },
            onNavigate = { vm.navigateTo(it) },
            onRefresh = { vm.refresh() },
            onSearch = { vm.setSearch(it) },
        )

        CommandBar(
            hasSelection = state.selection.isNotEmpty(),
            canPaste = state.clipboard.paths.isNotEmpty(),
            singleSelection = state.selection.size == 1,
            sortColumn = state.sortColumn,
            sortAscending = state.sortAscending,
            viewMode = state.viewMode,
            onNewFolder = { showNewFolder = true },
            onCut = { vm.cutSelection() },
            onCopy = { vm.copySelection() },
            onPaste = { vm.paste() },
            onRename = { vm.requestRename() },
            onDelete = { vm.deleteSelection() },
            onSort = { vm.setSort(it) },
            onViewMode = { vm.setViewMode(it) },
        )

        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
            NavigationPane(
                quickAccess = state.quickAccess,
                volumes = state.volumes,
                currentPath = state.currentPath,
                onNavigate = { vm.navigateTo(it) },
                modifier = Modifier.width(240.dp),
            )
            Box(Modifier.width(1.dp).fillMaxHeight().background(c.divider))
            FileListPane(
                items = state.items,
                selection = state.selection,
                viewMode = state.viewMode,
                sortColumn = state.sortColumn,
                sortAscending = state.sortAscending,
                canPaste = state.clipboard.paths.isNotEmpty(),
                renamingPath = renamingPath,
                actions = actions,
                onPrimaryClick = { item, ctrl, shift -> vm.onItemPrimaryClick(item, ctrl, shift) },
                onOpen = { vm.onItemOpen(it) },
                onSecondaryClick = { vm.onSecondaryClick(it) },
                onBackgroundClick = { vm.clearSelection() },
                onSort = { vm.setSort(it) },
                onRenameCommit = { item, newName ->
                    renamingPath = null
                    vm.rename(item, newName)
                },
                onRenameCancel = { renamingPath = null },
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
        }

        StatusBar(itemCount = state.items.size, selected = state.selectedItems)
    }

    if (showNewFolder) {
        TextPromptDialog(
            title = "New folder",
            label = "Folder name",
            initial = "New folder",
            confirmLabel = "Create",
            onConfirm = { name ->
                showNewFolder = false
                vm.createFolder(name)
            },
            onDismiss = { showNewFolder = false },
        )
    }

    propertiesItem?.let { item ->
        PropertiesDialog(item = item, onDismiss = { propertiesItem = null })
    }
}

private fun openFile(context: android.content.Context, file: java.io.File) {
    try {
        val uri = FileProvider.getUriForFile(
            context, "${context.packageName}.fileprovider", file
        )
        val mime = context.contentResolver.getType(uri)
            ?: "application/octet-stream"
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mime)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(intent, "Open with").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        })
    } catch (e: Exception) {
        Toast.makeText(context, "Can't open this file: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}
