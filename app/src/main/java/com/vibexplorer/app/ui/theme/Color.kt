package com.vibexplorer.app.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Color tokens approximating the Windows 11 "Fluent" look.
 * Two sets: light and dark. Picked to read like File Explorer's Mica surfaces,
 * accent-tinted selection, and subtle hover states.
 */
data class WinColors(
    val isDark: Boolean,
    val window: Color,        // outermost Mica-ish background
    val titleBar: Color,      // command/title bar strip
    val content: Color,       // file list background
    val pane: Color,          // navigation pane background
    val surface: Color,       // cards / address bar field
    val accent: Color,
    val accentSubtle: Color,  // selection fill
    val accentBorder: Color,  // selection / focus border
    val divider: Color,
    val hover: Color,
    val pressed: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val icon: Color,
    val folderIcon: Color,
)

val LightWinColors = WinColors(
    isDark = false,
    window = Color(0xFFF3F3F3),
    titleBar = Color(0xFFF3F3F3),
    content = Color(0xFFFBFBFB),
    pane = Color(0xFFF7F7F7),
    surface = Color(0xFFFFFFFF),
    accent = Color(0xFF005FB8),
    accentSubtle = Color(0xFFEAF3FC),
    accentBorder = Color(0xFFB6D8F4),
    divider = Color(0xFFE5E5E5),
    hover = Color(0xFFF0F0F0),
    pressed = Color(0xFFE8E8E8),
    textPrimary = Color(0xFF1A1A1A),
    textSecondary = Color(0xFF5C5C5C),
    icon = Color(0xFF4A4A4A),
    folderIcon = Color(0xFFEFC14E),
)

val DarkWinColors = WinColors(
    isDark = true,
    window = Color(0xFF202020),
    titleBar = Color(0xFF272727),
    content = Color(0xFF282828),
    pane = Color(0xFF232323),
    surface = Color(0xFF2D2D2D),
    accent = Color(0xFF60CDFF),
    accentSubtle = Color(0xFF0E3A56),
    accentBorder = Color(0xFF2A6FA0),
    divider = Color(0xFF1B1B1B),
    hover = Color(0xFF323232),
    pressed = Color(0xFF383838),
    textPrimary = Color(0xFFF5F5F5),
    textSecondary = Color(0xFFB4B4B4),
    icon = Color(0xFFCFCFCF),
    folderIcon = Color(0xFFE9C46A),
)
