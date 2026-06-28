package com.vibexplorer.app.data

import android.content.Context
import android.os.Environment
import java.io.File

/** A drive/volume shown under "This PC", or a Quick-access shortcut. */
data class StorageVolumeInfo(
    val label: String,
    val path: String,
    val kind: Kind,
) {
    enum class Kind { INTERNAL, SDCARD, USB, QUICK }
}

enum class SortColumn { NAME, DATE, TYPE, SIZE }

class FileRepository(private val appContext: Context) {

    private val primaryRoot: File get() = Environment.getExternalStorageDirectory()

    /** Drives shown in "This PC": internal storage + any SD card / USB volumes (great in DeX). */
    fun listVolumes(): List<StorageVolumeInfo> {
        val volumes = mutableListOf<StorageVolumeInfo>()
        volumes += StorageVolumeInfo("Internal storage", primaryRoot.absolutePath, StorageVolumeInfo.Kind.INTERNAL)

        val storageDir = File("/storage")
        val self = primaryRoot.absolutePath
        storageDir.listFiles()?.forEach { f ->
            val p = f.absolutePath
            if (!f.isDirectory) return@forEach
            if (p == self || f.name == "emulated" || f.name == "self") return@forEach
            if (!f.canRead()) return@forEach
            val kind = if (f.name.matches(Regex("[0-9A-Fa-f]{4}-[0-9A-Fa-f]{4}")))
                StorageVolumeInfo.Kind.SDCARD else StorageVolumeInfo.Kind.USB
            val label = when (kind) {
                StorageVolumeInfo.Kind.SDCARD -> "SD card (${f.name})"
                else -> "Removable drive (${f.name})"
            }
            volumes += StorageVolumeInfo(label, p, kind)
        }
        return volumes
    }

    /** Quick access shortcuts mirroring Explorer's Home pins. */
    fun quickAccess(): List<StorageVolumeInfo> {
        fun dir(type: String, label: String): StorageVolumeInfo? {
            val f = Environment.getExternalStoragePublicDirectory(type)
            return if (f != null && f.exists()) StorageVolumeInfo(label, f.absolutePath, StorageVolumeInfo.Kind.QUICK) else null
        }
        return listOfNotNull(
            StorageVolumeInfo("Home", primaryRoot.absolutePath, StorageVolumeInfo.Kind.QUICK),
            dir(Environment.DIRECTORY_DOWNLOADS, "Downloads"),
            dir(Environment.DIRECTORY_DOCUMENTS, "Documents"),
            dir(Environment.DIRECTORY_PICTURES, "Pictures"),
            dir(Environment.DIRECTORY_DCIM, "Camera"),
            dir(Environment.DIRECTORY_MOVIES, "Movies"),
            dir(Environment.DIRECTORY_MUSIC, "Music"),
        )
    }

    fun homePath(): String = primaryRoot.absolutePath

    fun listChildren(
        path: String,
        sort: SortColumn,
        ascending: Boolean,
        showHidden: Boolean,
        filter: String = "",
    ): List<FileItem> {
        val dir = File(path)
        val children = dir.listFiles()?.toList() ?: emptyList()
        var items = children
            .filter { showHidden || !it.name.startsWith(".") }
            .map { FileItem.from(it) }
        if (filter.isNotBlank()) {
            items = items.filter { it.name.contains(filter, ignoreCase = true) }
        }
        return sortItems(items, sort, ascending)
    }

    fun sortItems(items: List<FileItem>, sort: SortColumn, ascending: Boolean): List<FileItem> {
        val comparator: Comparator<FileItem> = when (sort) {
            SortColumn.NAME -> compareBy(String.CASE_INSENSITIVE_ORDER) { it.name }
            SortColumn.DATE -> compareBy { it.lastModified }
            SortColumn.TYPE -> compareBy<FileItem> { it.extension }.thenBy(String.CASE_INSENSITIVE_ORDER) { it.name }
            SortColumn.SIZE -> compareBy { it.size }
        }
        // Folders always first (Explorer behavior), then the chosen column.
        val withDirsFirst = compareByDescending<FileItem> { it.isDirectory }.then(comparator)
        val sorted = items.sortedWith(withDirsFirst)
        return if (ascending) sorted else folderStableReverse(sorted)
    }

    // Reverse only within the "files" and "folders" groups so dirs stay on top.
    private fun folderStableReverse(sorted: List<FileItem>): List<FileItem> {
        val dirs = sorted.filter { it.isDirectory }.reversed()
        val files = sorted.filter { !it.isDirectory }.reversed()
        return dirs + files
    }

    // ---- File operations -------------------------------------------------

    fun createFolder(parent: String, name: String): Result<File> = runCatching {
        val target = uniqueTarget(File(parent), name)
        if (!target.mkdirs() && !target.exists()) error("Could not create folder")
        target
    }

    fun rename(item: FileItem, newName: String): Result<File> = runCatching {
        val target = File(item.file.parentFile, newName)
        if (target.exists()) error("An item named \"$newName\" already exists")
        if (!item.file.renameTo(target)) error("Rename failed")
        target
    }

    fun delete(items: List<FileItem>): Result<Unit> = runCatching {
        items.forEach { deleteRecursively(it.file) }
    }

    /** Copy or move a set of files into [destDir]. Returns count moved/copied. */
    fun transfer(sources: List<File>, destDir: File, move: Boolean): Result<Int> = runCatching {
        var count = 0
        sources.forEach { src ->
            val dest = uniqueTarget(destDir, src.name)
            if (move && src.parentFile?.absolutePath == destDir.absolutePath) return@forEach
            copyRecursively(src, dest)
            if (move) deleteRecursively(src)
            count++
        }
        count
    }

    private fun copyRecursively(src: File, dest: File) {
        if (src.isDirectory) {
            dest.mkdirs()
            src.listFiles()?.forEach { copyRecursively(it, File(dest, it.name)) }
        } else {
            src.inputStream().use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            }
        }
    }

    private fun deleteRecursively(file: File) {
        if (file.isDirectory) file.listFiles()?.forEach { deleteRecursively(it) }
        file.delete()
    }

    /** Avoid clobbering: "foo" -> "foo (2)" like Explorer's copy behavior. */
    private fun uniqueTarget(dir: File, name: String): File {
        var candidate = File(dir, name)
        if (!candidate.exists()) return candidate
        val dot = name.lastIndexOf('.')
        val base = if (dot > 0) name.substring(0, dot) else name
        val ext = if (dot > 0) name.substring(dot) else ""
        var i = 2
        while (candidate.exists()) {
            candidate = File(dir, "$base ($i)$ext")
            i++
        }
        return candidate
    }
}
