package com.voidlauncher.launcher.domain.model

import android.graphics.drawable.Drawable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap

data class AppInfo(
    val label: String,
    val packageName: String,
    val icon: Drawable
) {
    // Lazy bitmap conversion with caching
    val iconBitmap: ImageBitmap by lazy {
        icon.toBitmap(width = 96, height = 96).asImageBitmap()
    }
}