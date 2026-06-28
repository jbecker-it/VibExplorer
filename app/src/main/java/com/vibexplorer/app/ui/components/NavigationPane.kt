package com.vibexplorer.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.SdStorage
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Usb
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vibexplorer.app.data.StorageVolumeInfo
import com.vibexplorer.app.ui.theme.Win

@Composable
fun NavigationPane(
    quickAccess: List<StorageVolumeInfo>,
    volumes: List<StorageVolumeInfo>,
    currentPath: String,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = Win.colors
    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(c.pane)
            .verticalScroll(rememberScrollState())
            .padding(vertical = 6.dp, horizontal = 6.dp),
    ) {
        SectionHeader("Quick access")
        quickAccess.forEach { v ->
            NavEntry(quickIcon(v.label), v.label, v.path == currentPath) { onNavigate(v.path) }
        }
        Spacer(Modifier.height(10.dp))
        SectionHeader("This PC")
        volumes.forEach { v ->
            NavEntry(volumeIcon(v.kind), v.label, v.path == currentPath) { onNavigate(v.path) }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        title,
        color = Win.colors.textSecondary,
        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
        modifier = Modifier.padding(start = 8.dp, top = 4.dp, bottom = 4.dp),
    )
}

@Composable
private fun NavEntry(icon: ImageVector, label: String, selected: Boolean, onClick: () -> Unit) {
    val c = Win.colors
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val bg = when {
        selected -> c.accentSubtle
        hovered -> c.hover
        else -> Color.Transparent
    }
    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(bg)
                .hoverable(interaction)
                .clickable(onClick = onClick)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(icon, null, tint = if (selected) c.accent else c.icon, modifier = Modifier.size(18.dp))
            Text(
                label,
                color = c.textPrimary,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
            )
        }
        if (selected) {
            // Accent indicator bar like Win11 nav selection.
            Box(
                Modifier
                    .padding(vertical = 6.dp)
                    .width(3.dp)
                    .height(20.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(c.accent)
            )
        }
    }
}

private fun quickIcon(label: String): ImageVector = when (label) {
    "Home" -> Icons.Filled.Home
    "Downloads" -> Icons.Filled.Download
    "Pictures" -> Icons.Filled.Image
    "Camera" -> Icons.Filled.PhotoCamera
    "Movies" -> Icons.Filled.VideoLibrary
    "Music" -> Icons.Filled.MusicNote
    else -> Icons.Filled.Folder
}

private fun volumeIcon(kind: StorageVolumeInfo.Kind): ImageVector = when (kind) {
    StorageVolumeInfo.Kind.SDCARD -> Icons.Filled.SdStorage
    StorageVolumeInfo.Kind.USB -> Icons.Filled.Usb
    else -> Icons.Filled.Storage
}
