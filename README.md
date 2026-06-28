# VibExplorer

A native Android 16 file manager that looks, feels, and behaves like the Windows 10/11
File Explorer — built for desktop-style workflows on Samsung DeX (Galaxy Tab S11 Ultra).

Kotlin + Jetpack Compose, Material3 restyled into a Fluent/Mica look.

## What it does

- **Explorer layout**: address bar with back / forward / up + breadcrumb path, command
  bar (New, Cut, Copy, Paste, Rename, Delete, Sort, View), left navigation pane
  (Quick access + This PC volumes), file list, and a status bar.
- **View modes**: Details (sortable Name / Date / Type / Size columns), List, Large icons, Tiles.
- **Mouse + keyboard** (DeX): single-click select, Ctrl/Shift multi-select, double-click to open,
  right-click context menus. Shortcuts: `Ctrl+C/X/V`, `Delete`, `F2` rename, `Enter` open,
  `Backspace` up a level, `Ctrl+A` select all, `Esc` clear selection.
- **File operations**: create folder, rename (inline), copy/move via clipboard, delete,
  properties dialog. Files open in their default app via a `FileProvider` share intent.
- **Storage**: internal storage, SD card, and USB drives (via DeX), plus Quick access shortcuts
  (Downloads, Documents, Pictures, etc.).
- Light and dark themes that follow the system.

## Build

1. Open the `VibExplorer` folder in **Android Studio** (Ladybug or newer recommended).
2. Let it sync. Android Studio may offer to update AGP / Gradle / Kotlin — accepting is fine.
   If it can't find an SDK, point it at your Android SDK (it will create `local.properties`).
3. Make sure an **Android 16 (API 36)** SDK platform is installed (SDK Manager).
4. Run the `app` configuration, or build an APK: `Build > Build App Bundle(s) / APK(s) > Build APK(s)`.

From a terminal (with `ANDROID_HOME` set): `./gradlew assembleDebug`
→ output at `app/build/outputs/apk/debug/app-debug.apk`.

## Install + permission

VibExplorer uses **All files access** (`MANAGE_EXTERNAL_STORAGE`) so it can browse storage like a
desktop file manager. On first launch it shows a permission screen — tap **Grant file access**,
enable VibExplorer in the system list, and return to the app.

Sideload to the tablet: `adb install app-debug.apk`, or copy the APK over and tap it
(enable "Install unknown apps" for your file source). Launch it inside DeX and resize/maximize
the window like any desktop app.

## Honest caveats

- Visuals approximate the Fluent look. True Mica translucency/blur and the Segoe UI font aren't
  bundled (Segoe is proprietary), so the system sans-serif is used at desktop density.
- Drag-and-drop *across separate DeX windows* isn't implemented; in-app selection + copy/paste is.
- Pinned dependency versions are early-2026; if Android Studio flags newer ones, sync and accept.
