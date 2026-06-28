package com.vibexplorer.app.data

import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** A single row in the file list. */
data class FileItem(
    val file: File,
    val name: String,
    val path: String,
    val isDirectory: Boolean,
    val size: Long,
    val lastModified: Long,
) {
    val extension: String =
        if (isDirectory) "" else name.substringAfterLast('.', "").lowercase()

    val typeLabel: String
        get() = when {
            isDirectory -> "File folder"
            extension.isEmpty() -> "File"
            else -> "${extension.uppercase()} File"
        }

    val kind: FileKind get() = FileKind.of(this)

    val displayDate: String get() =
        SimpleDateFormat("M/d/yyyy  h:mm a", Locale.getDefault()).format(Date(lastModified))

    val displaySize: String get() = if (isDirectory) "" else formatSize(size)

    companion object {
        fun from(file: File) = FileItem(
            file = file,
            name = file.name,
            path = file.absolutePath,
            isDirectory = file.isDirectory,
            size = file.length(),
            lastModified = file.lastModified(),
        )

        fun formatSize(bytes: Long): String {
            if (bytes < 0) return ""
            if (bytes < 1024) return "$bytes B"
            val units = arrayOf("KB", "MB", "GB", "TB")
            var value = bytes.toDouble() / 1024.0
            var i = 0
            while (value >= 1024 && i < units.lastIndex) {
                value /= 1024.0
                i++
            }
            return String.format(Locale.getDefault(), "%.1f %s", value, units[i])
        }
    }
}

/** Buckets used to choose an icon + accent tint, like Explorer's file-type icons. */
enum class FileKind {
    FOLDER, IMAGE, VIDEO, AUDIO, DOCUMENT, SPREADSHEET, PRESENTATION,
    PDF, ARCHIVE, CODE, TEXT, APK, GENERIC;

    companion object {
        fun of(item: FileItem): FileKind {
            if (item.isDirectory) return FOLDER
            return when (item.extension) {
                "jpg", "jpeg", "png", "gif", "bmp", "webp", "heic", "svg", "ico" -> IMAGE
                "mp4", "mkv", "avi", "mov", "webm", "wmv", "flv", "m4v", "3gp" -> VIDEO
                "mp3", "wav", "flac", "aac", "ogg", "m4a", "opus", "wma" -> AUDIO
                "doc", "docx", "odt", "rtf" -> DOCUMENT
                "xls", "xlsx", "csv", "ods" -> SPREADSHEET
                "ppt", "pptx", "odp" -> PRESENTATION
                "pdf" -> PDF
                "zip", "rar", "7z", "tar", "gz", "bz2", "xz" -> ARCHIVE
                "kt", "java", "py", "js", "ts", "c", "cpp", "cs", "go", "rs",
                "html", "css", "json", "xml", "sh", "rb", "php" -> CODE
                "txt", "md", "log", "ini", "cfg" -> TEXT
                "apk" -> APK
                else -> GENERIC
            }
        }
    }
}
