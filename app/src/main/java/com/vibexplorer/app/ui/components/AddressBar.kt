package com.vibexplorer.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import com.vibexplorer.app.data.StorageVolumeInfo
import com.vibexplorer.app.ui.theme.Win
import java.io.File

data class Crumb(val label: String, val path: String)

fun buildCrumbs(path: String, volumes: List<StorageVolumeInfo>): List<Crumb> {
    val match = volumes
        .filter { path == it.path || path.startsWith(it.path + "/") }
        .maxByOrNull { it.path.length }
    val crumbs = mutableListOf<Crumb>()
    if (match != null) {
        crumbs += Crumb(match.label, match.path)
        val rest = path.removePrefix(match.path).trim('/')
        if (rest.isNotEmpty()) {
            var acc = match.path
            rest.split('/').forEach { seg ->
                acc = "$acc/$seg"
                crumbs += Crumb(seg, acc)
            }
        }
    } else {
        var acc = ""
        path.trim('/').split('/').forEach { seg ->
            acc = "$acc/$seg"
            crumbs += Crumb(seg, acc)
        }
    }
    return crumbs
}

@Composable
fun AddressBar(
    path: String,
    volumes: List<StorageVolumeInfo>,
    searchQuery: String,
    canGoBack: Boolean,
    canGoForward: Boolean,
    canGoUp: Boolean,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onUp: () -> Unit,
    onNavigate: (String) -> Unit,
    onRefresh: () -> Unit,
    onSearch: (String) -> Unit,
) {
    val c = Win.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .background(c.titleBar)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        NavIcon(Icons.AutoMirrored.Filled.ArrowBack, "Back", canGoBack, onBack)
        NavIcon(Icons.AutoMirrored.Filled.ArrowForward, "Forward", canGoForward, onForward)
        NavIcon(Icons.Filled.ArrowUpward, "Up", canGoUp, onUp)

        Box(Modifier.width(6.dp))

        AddressField(
            path = path,
            volumes = volumes,
            onNavigate = onNavigate,
            onRefresh = onRefresh,
            modifier = Modifier.weight(1f),
        )

        Box(Modifier.width(8.dp))

        SearchField(searchQuery, onSearch, Modifier.width(220.dp))
    }
}

@Composable
private fun NavIcon(icon: ImageVector, desc: String, enabled: Boolean, onClick: () -> Unit) {
    val c = Win.colors
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(if (enabled && hovered) c.hover else Color.Transparent)
            .hoverable(interaction, enabled = enabled)
            .then(if (enabled) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon, desc,
            tint = if (enabled) c.textPrimary else c.textSecondary.copy(alpha = 0.4f),
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun AddressField(
    path: String,
    volumes: List<StorageVolumeInfo>,
    onNavigate: (String) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = Win.colors
    var editing by remember(path) { mutableStateOf(false) }
    var text by remember(path) { mutableStateOf(path) }

    Row(
        modifier = modifier
            .height(32.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(c.surface)
            .border(1.dp, c.divider, RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (editing) {
            BasicTextField(
                value = text,
                onValueChange = { text = it },
                singleLine = true,
                textStyle = LocalTextStyle.current.copy(color = c.textPrimary, fontSize = 13.sp),
                cursorBrush = SolidColor(c.accent),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(onGo = {
                    if (File(text).isDirectory) onNavigate(text)
                    editing = false
                }),
                modifier = Modifier.weight(1f),
            )
        } else {
            val crumbs = buildCrumbs(path, volumes)
            LazyRow(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                itemsIndexed(crumbs) { index, crumb ->
                    CrumbChip(crumb.label) { onNavigate(crumb.path) }
                    if (index < crumbs.lastIndex) {
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowRight, null,
                            tint = c.textSecondary, modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        SmallIcon(if (editing) Icons.Filled.Search else Icons.Filled.Edit, "Edit path") {
            if (editing) {
                if (File(text).isDirectory) onNavigate(text)
                editing = false
            } else {
                text = path; editing = true
            }
        }
        SmallIcon(Icons.Filled.Refresh, "Refresh", onRefresh)
    }
}

@Composable
private fun CrumbChip(label: String, onClick: () -> Unit) {
    val c = Win.colors
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(if (hovered) c.hover else Color.Transparent)
            .hoverable(interaction)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 3.dp),
    ) {
        Text(label, color = c.textPrimary, style = androidx.compose.material3.MaterialTheme.typography.bodyMedium, maxLines = 1)
    }
}

@Composable
private fun SmallIcon(icon: ImageVector, desc: String, onClick: () -> Unit) {
    val c = Win.colors
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    Box(
        modifier = Modifier
            .size(26.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(if (hovered) c.hover else Color.Transparent)
            .hoverable(interaction)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, desc, tint = c.textSecondary, modifier = Modifier.size(15.dp)) }
}

@Composable
private fun SearchField(query: String, onSearch: (String) -> Unit, modifier: Modifier) {
    val c = Win.colors
    var text by remember(query) { mutableStateOf(query) }
    Row(
        modifier = modifier
            .height(32.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(c.surface)
            .border(1.dp, c.divider, RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(Icons.Filled.Search, "Search", tint = c.textSecondary, modifier = Modifier.size(16.dp))
        BasicTextField(
            value = text,
            onValueChange = { text = it; onSearch(it) },
            singleLine = true,
            textStyle = LocalTextStyle.current.copy(color = c.textPrimary, fontSize = 13.sp),
            cursorBrush = SolidColor(c.accent),
            decorationBox = { inner ->
                if (text.isEmpty()) Text("Search", color = c.textSecondary, style = androidx.compose.material3.MaterialTheme.typography.bodyMedium)
                inner()
            },
            modifier = Modifier.weight(1f),
        )
    }
}

