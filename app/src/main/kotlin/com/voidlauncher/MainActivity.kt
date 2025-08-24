package com.voidlauncher

import android.app.WallpaperManager
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.voidlauncher.core.utils.registerWallpaperChangeListener
import com.voidlauncher.core.utils.updateStatusBarIconsFromWallpaper
import com.voidlauncher.launcher.ui.LauncherScreen
import kotlinx.coroutines.flow.MutableSharedFlow

class MainActivity : ComponentActivity() {

    private val homeEvent = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    private lateinit var wallpaperManager: WallpaperManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        wallpaperManager = WallpaperManager.getInstance(this)

        updateStatusBarIconsFromWallpaper(window, wallpaperManager)
        registerWallpaperChangeListener(window, wallpaperManager)

        setContent {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = Color.Transparent
            ) { innerPadding ->
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    LauncherScreen(
                        innerPaddingValues = innerPadding,
                        homeEvent = homeEvent
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        Log.d("INTENT", "New")
        super.onNewIntent(intent)
        if (intent.action == Intent.ACTION_MAIN &&
            intent.hasCategory(Intent.CATEGORY_HOME)) {
            homeEvent.tryEmit(Unit)
        }
    }
}
