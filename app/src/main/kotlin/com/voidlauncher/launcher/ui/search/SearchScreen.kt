package com.voidlauncher.launcher.ui.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.voidlauncher.core.utils.AsyncState
import com.voidlauncher.launcher.data.repository.AppRepository
import com.voidlauncher.launcher.domain.model.AppInfo

@Composable
fun SearchScreen(
    opacity: Float,
    isVisible: Boolean,
    isScrollable: Boolean
) {
    val context = LocalContext.current

    // Use async state management
    var appsState by remember { mutableStateOf<AsyncState<List<AppInfo>>>(AsyncState.Loading) }

    // Load apps asynchronously
    LaunchedEffect(context) {
        if (appsState is AsyncState.Loading) {
            try {
                val apps = AppRepository.getInstalledApps(context)
                appsState = AsyncState.Success(apps)
            } catch (e: Exception) {
                appsState = AsyncState.Error(e)
            }
        }
    }

    if (!isVisible) return

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = opacity }
    ) {
        when (val state = appsState) {
            is AsyncState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            is AsyncState.Success -> {
                AppListContent(
                    apps = state.data,
                    isScrollable = isScrollable,
                    onAppClick = { app ->
                        val launchIntent = context.packageManager
                            .getLaunchIntentForPackage(app.packageName)
                        launchIntent?.let { context.startActivity(it) }
                    }
                )
            }

            is AsyncState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "Failed to load apps",
                            color = Color.White,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Button(
                            onClick = { appsState = AsyncState.Loading }
                        ) {
                            Text("Retry")
                        }
                    }
                }
            }
        }
    }
}
