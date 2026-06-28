package com.vibexplorer.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vibexplorer.app.data.FileItem
import com.vibexplorer.app.ui.theme.Win

@Composable
fun StatusBar(itemCount: Int, selected: List<FileItem>) {
    val c = Win.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(26.dp)
            .background(c.titleBar)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            "$itemCount item${if (itemCount == 1) "" else "s"}",
            color = c.textSecondary,
            style = MaterialTheme.typography.bodySmall,
        )
        if (selected.isNotEmpty()) {
            Box(Modifier.width(10.dp))
            Box(Modifier.width(1.dp).height(14.dp).background(c.divider))
            Box(Modifier.width(10.dp))
            val totalSize = selected.filter { !it.isDirectory }.sumOf { it.size }
            val sizeText = if (totalSize > 0) "  (${FileItem.formatSize(totalSize)})" else ""
            Text(
                "${selected.size} item${if (selected.size == 1) "" else "s"} selected$sizeText",
                color = c.textSecondary,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        Spacer(Modifier.weight(1f))
    }
}
