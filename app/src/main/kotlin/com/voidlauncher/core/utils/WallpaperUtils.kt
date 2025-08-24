package com.voidlauncher.core.utils

import android.app.WallpaperColors
import android.app.WallpaperManager
import android.os.Build
import android.os.Handler
import android.view.Window
import androidx.core.view.WindowCompat
import androidx.core.graphics.ColorUtils

fun updateStatusBarIconsFromWallpaper(window: Window, wallpaperManager: WallpaperManager) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
        val colors: WallpaperColors? =
            wallpaperManager.getWallpaperColors(WallpaperManager.FLAG_SYSTEM)

        // Prefer secondary > primary for more variation (closer to top area in practice)
        val chosen = colors?.secondaryColor ?: colors?.primaryColor
        val primary = chosen?.toArgb() ?: 0xFFFFFF

        val luminance = ColorUtils.calculateLuminance(primary)
        val darkWallpaper = luminance < 0.5

        WindowCompat.getInsetsController(window, window.decorView)
            .isAppearanceLightStatusBars = !darkWallpaper

    } else {
        // API 24–26 → no WallpaperColors
        WindowCompat.getInsetsController(window, window.decorView)
            .isAppearanceLightStatusBars = true
    }
}


fun registerWallpaperChangeListener(
    window: Window,
    wallpaperManager: WallpaperManager
) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
        val listener = WallpaperManager.OnColorsChangedListener { _, _ ->
            updateStatusBarIconsFromWallpaper(window, wallpaperManager)
        }
        wallpaperManager.addOnColorsChangedListener(listener, Handler(window.context.mainLooper))
    }
}
