package com.vibexplorer.app.ui.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Slideshow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.isCtrlPressed
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.isShiftPressed
import androidx.compose.ui.input.pointer.pointerInput
import com.vibexplorer.app.data.FileKind
import com.vibexplorer.app.ui.theme.WinColors
import kotlinx.coroutines.withTimeoutOrNull

/** Maps a file kind to an Explorer-like icon + tint. */
fun iconFor(kind: FileKind): ImageVector = when (kind) {
    FileKind.FOLDER -> Icons.Filled.Folder
    FileKind.IMAGE -> Icons.Filled.Image
    FileKind.VIDEO -> Icons.Filled.Movie
    FileKind.AUDIO -> Icons.Filled.MusicNote
    FileKind.DOCUMENT -> Icons.Filled.Description
    FileKind.SPREADSHEET -> Icons.Filled.GridOn
    FileKind.PRESENTATION -> Icons.Filled.Slideshow
    FileKind.PDF -> Icons.Filled.PictureAsPdf
    FileKind.ARCHIVE -> Icons.Filled.FolderZip
    FileKind.CODE -> Icons.Filled.Code
    FileKind.TEXT -> Icons.Filled.Article
    FileKind.APK -> Icons.Filled.Android
    FileKind.GENERIC -> Icons.Filled.InsertDriveFile
}

fun tintFor(kind: FileKind, c: WinColors): Color = when (kind) {
    FileKind.FOLDER -> c.folderIcon
    FileKind.IMAGE -> Color(0xFF4CAF82)
    FileKind.VIDEO -> Color(0xFF8E7CC3)
    FileKind.AUDIO -> Color(0xFFE07A9B)
    FileKind.DOCUMENT -> Color(0xFF2B7CD3)
    FileKind.SPREADSHEET -> Color(0xFF1E8E54)
    FileKind.PRESENTATION -> Color(0xFFD24726)
    FileKind.PDF -> Color(0xFFD93025)
    FileKind.ARCHIVE -> Color(0xFFC9A227)
    FileKind.CODE -> Color(0xFF5C9FD6)
    FileKind.APK -> Color(0xFF3DDC84)
    else -> c.icon
}

/**
 * Desktop-grade click handling for a row/tile: distinguishes primary, double,
 * and secondary (right) clicks, and surfaces Ctrl/Shift state from the mouse
 * event — exactly what you need under DeX with a mouse + keyboard.
 */
fun Modifier.explorerItemGestures(
    onPrimaryClick: (ctrl: Boolean, shift: Boolean) -> Unit,
    onDoubleClick: () -> Unit,
    onSecondaryClick: (ctrl: Boolean, shift: Boolean) -> Unit,
): Modifier = pointerInput(onPrimaryClick, onDoubleClick, onSecondaryClick) {
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false)
        val event = currentEvent
        val ctrl = event.keyboardModifiers.isCtrlPressed
        val shift = event.keyboardModifiers.isShiftPressed
        val secondary = event.buttons.isSecondaryPressed
        val up = waitForUpOrCancellation()
        if (up == null) return@awaitEachGesture

        if (secondary) {
            onSecondaryClick(ctrl, shift)
            return@awaitEachGesture
        }
        // Detect a double-click within the system double-tap timeout.
        val second = withTimeoutOrNull(viewConfiguration.doubleTapTimeoutMillis) {
            awaitFirstDown(requireUnconsumed = false)
        }
        if (second != null) {
            waitForUpOrCancellation()
            onDoubleClick()
        } else {
            onPrimaryClick(ctrl, shift)
        }
    }
}
