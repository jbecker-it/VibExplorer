package com.vibexplorer.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.vibexplorer.app.data.FileItem
import com.vibexplorer.app.data.FileRepository
import com.vibexplorer.app.data.SortColumn
import com.vibexplorer.app.data.StorageVolumeInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

enum class ViewMode { DETAILS, LIST, LARGE_ICONS, TILES }

data class Clipboard(val paths: List<String> = emptyList(), val isCut: Boolean = false)

data class ExplorerUiState(
    val currentPath: String = "",
    val items: List<FileItem> = emptyList(),
    val volumes: List<StorageVolumeInfo> = emptyList(),
    val quickAccess: List<StorageVolumeInfo> = emptyList(),
    val selection: Set<String> = emptySet(),
    val sortColumn: SortColumn = SortColumn.NAME,
    val sortAscending: Boolean = true,
    val viewMode: ViewMode = ViewMode.DETAILS,
    val showHidden: Boolean = false,
    val searchQuery: String = "",
    val clipboard: Clipboard = Clipboard(),
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
    val isBusy: Boolean = false,
) {
    val selectedItems: List<FileItem> get() = items.filter { it.path in selection }
    val isAtRoot: Boolean get() = File(currentPath).parentFile == null
}

sealed interface ExplorerEvent {
    data class OpenFile(val file: File) : ExplorerEvent
    data class Toast(val message: String) : ExplorerEvent
    data class BeginRename(val item: FileItem) : ExplorerEvent
}

class ExplorerViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = FileRepository(app.applicationContext)

    private val _state = MutableStateFlow(ExplorerUiState())
    val state: StateFlow<ExplorerUiState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<ExplorerEvent>(extraBufferCapacity = 8)
    val events = _events.asSharedFlow()

    private val backStack = ArrayDeque<String>()
    private val forwardStack = ArrayDeque<String>()
    private var anchorPath: String? = null

    fun start() {
        if (_state.value.currentPath.isNotEmpty()) return
        _state.update {
            it.copy(volumes = repo.listVolumes(), quickAccess = repo.quickAccess())
        }
        navigateTo(repo.homePath(), record = false)
    }

    // ---- Navigation ------------------------------------------------------

    fun navigateTo(path: String, record: Boolean = true) {
        val target = File(path)
        if (!target.exists() || !target.isDirectory) {
            emit(ExplorerEvent.Toast("Can't open: $path"))
            return
        }
        if (record && _state.value.currentPath.isNotEmpty() && _state.value.currentPath != path) {
            backStack.addLast(_state.value.currentPath)
            forwardStack.clear()
        }
        load(path)
    }

    fun goBack() {
        val prev = backStack.removeLastOrNull() ?: return
        forwardStack.addLast(_state.value.currentPath)
        load(prev)
    }

    fun goForward() {
        val next = forwardStack.removeLastOrNull() ?: return
        backStack.addLast(_state.value.currentPath)
        load(next)
    }

    fun goUp() {
        val parent = File(_state.value.currentPath).parentFile ?: return
        navigateTo(parent.absolutePath)
    }

    fun refresh() = load(_state.value.currentPath)

    private fun load(path: String) {
        viewModelScope.launch {
            val s = _state.value
            val items = withContext(Dispatchers.IO) {
                repo.listChildren(path, s.sortColumn, s.sortAscending, s.showHidden, s.searchQuery)
            }
            anchorPath = null
            _state.update {
                it.copy(
                    currentPath = path,
                    items = items,
                    selection = emptySet(),
                    canGoBack = backStack.isNotEmpty(),
                    canGoForward = forwardStack.isNotEmpty(),
                )
            }
        }
    }

    // ---- Selection -------------------------------------------------------

    fun onItemPrimaryClick(item: FileItem, ctrl: Boolean, shift: Boolean) {
        val s = _state.value
        val newSelection = when {
            shift && anchorPath != null -> rangeSelect(anchorPath!!, item.path)
            ctrl -> if (item.path in s.selection) s.selection - item.path else s.selection + item.path
            else -> setOf(item.path)
        }
        if (!shift) anchorPath = item.path
        _state.update { it.copy(selection = newSelection) }
    }

    fun onItemOpen(item: FileItem) {
        if (item.isDirectory) navigateTo(item.path)
        else emit(ExplorerEvent.OpenFile(item.file))
    }

    fun onSecondaryClick(item: FileItem) {
        // Right-click selects the item if it isn't part of the current selection.
        if (item.path !in _state.value.selection) {
            anchorPath = item.path
            _state.update { it.copy(selection = setOf(item.path)) }
        }
    }

    fun selectAll() {
        _state.update { it.copy(selection = it.items.map { i -> i.path }.toSet()) }
    }

    fun clearSelection() {
        anchorPath = null
        _state.update { it.copy(selection = emptySet()) }
    }

    private fun rangeSelect(from: String, to: String): Set<String> {
        val items = _state.value.items
        val a = items.indexOfFirst { it.path == from }
        val b = items.indexOfFirst { it.path == to }
        if (a < 0 || b < 0) return setOf(to)
        val range = if (a <= b) a..b else b..a
        return range.map { items[it].path }.toSet()
    }

    // ---- View / sort -----------------------------------------------------

    fun setSort(column: SortColumn) {
        _state.update {
            val ascending = if (it.sortColumn == column) !it.sortAscending else true
            val sorted = repo.sortItems(it.items, column, ascending)
            it.copy(sortColumn = column, sortAscending = ascending, items = sorted)
        }
    }

    fun setViewMode(mode: ViewMode) = _state.update { it.copy(viewMode = mode) }

    fun toggleHidden() {
        _state.update { it.copy(showHidden = !it.showHidden) }
        refresh()
    }

    fun setSearch(query: String) {
        _state.update { it.copy(searchQuery = query) }
        refresh()
    }

    // ---- Clipboard + operations -----------------------------------------

    fun copySelection() = setClipboard(cut = false)
    fun cutSelection() = setClipboard(cut = true)

    private fun setClipboard(cut: Boolean) {
        val paths = _state.value.selection.toList()
        if (paths.isEmpty()) return
        _state.update { it.copy(clipboard = Clipboard(paths, cut)) }
        emit(ExplorerEvent.Toast(if (cut) "Cut ${paths.size} item(s)" else "Copied ${paths.size} item(s)"))
    }

    fun paste() {
        val clip = _state.value.clipboard
        if (clip.paths.isEmpty()) return
        val dest = File(_state.value.currentPath)
        busy(true)
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                repo.transfer(clip.paths.map { File(it) }, dest, move = clip.isCut)
            }
            busy(false)
            result.onSuccess { n ->
                if (clip.isCut) _state.update { it.copy(clipboard = Clipboard()) }
                emit(ExplorerEvent.Toast("Pasted $n item(s)"))
                refresh()
            }.onFailure { emit(ExplorerEvent.Toast("Paste failed: ${it.message}")) }
        }
    }

    fun createFolder(name: String) {
        val res = repo.createFolder(_state.value.currentPath, name.ifBlank { "New folder" })
        res.onSuccess { f ->
            refresh()
            emit(ExplorerEvent.Toast("Created \"${f.name}\""))
        }.onFailure { emit(ExplorerEvent.Toast("Couldn't create folder: ${it.message}")) }
    }

    fun requestRename() {
        val item = _state.value.selectedItems.singleOrNull() ?: return
        emit(ExplorerEvent.BeginRename(item))
    }

    fun rename(item: FileItem, newName: String) {
        if (newName.isBlank() || newName == item.name) return
        repo.rename(item, newName)
            .onSuccess { refresh() }
            .onFailure { emit(ExplorerEvent.Toast(it.message ?: "Rename failed")) }
    }

    fun deleteSelection() {
        val items = _state.value.selectedItems
        if (items.isEmpty()) return
        repo.delete(items)
            .onSuccess {
                emit(ExplorerEvent.Toast("Deleted ${items.size} item(s)"))
                refresh()
            }
            .onFailure { emit(ExplorerEvent.Toast("Delete failed: ${it.message}")) }
    }

    private fun busy(value: Boolean) = _state.update { it.copy(isBusy = value) }
    private fun emit(e: ExplorerEvent) { _events.tryEmit(e) }
}
