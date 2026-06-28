package com.vibexplorer.app

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.runtime.DisposableEffect
import com.vibexplorer.app.ui.ExplorerScreen
import com.vibexplorer.app.ui.theme.VibExplorerTheme
import com.vibexplorer.app.ui.theme.Win

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VibExplorerTheme {
                var granted by remember { mutableStateOf(hasAllFilesAccess()) }

                // Re-check whenever we return from the system settings screen.
                val lifecycleOwner = LocalLifecycleOwner.current
                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME) {
                            granted = hasAllFilesAccess()
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                }

                if (granted) {
                    ExplorerScreen()
                } else {
                    PermissionGate(onGrant = { requestAllFilesAccess() })
                }
            }
        }
    }

    private fun hasAllFilesAccess(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager()
        } else true

    private fun requestAllFilesAccess() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return
        val intent = try {
            Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
                data = Uri.parse("package:$packageName")
            }
        } catch (e: Exception) {
            Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
        }
        try {
            startActivity(intent)
        } catch (e: Exception) {
            startActivity(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION))
        }
    }
}

@Composable
private fun PermissionGate(onGrant: () -> Unit) {
    val c = Win.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.window)
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            "VibExplorer",
            color = c.textPrimary,
            fontSize = 28.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            "A desktop-style file manager for DeX.",
            color = c.textSecondary,
            modifier = Modifier.padding(top = 6.dp),
        )
        Text(
            "To browse and manage your files, VibExplorer needs the \"All files access\" permission. " +
                "Tap below, then enable it for VibExplorer in the system screen and return here.",
            color = c.textPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 24.dp).widthIn(max = 460.dp),
        )
        Button(
            onClick = onGrant,
            modifier = Modifier.padding(top = 24.dp),
        ) {
            Text("Grant file access")
        }
    }
}
