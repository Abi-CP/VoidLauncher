package com.voidlauncher.launcher.ui.search

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.voidlauncher.core.utils.getScreenHeight
import com.voidlauncher.launcher.domain.model.AppInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppListContent(
    apps: List<AppInfo>,
    isScrollable: Boolean,
    onAppClick: (AppInfo) -> Unit
) {
    // Group apps by first letter
    val groupedApps = remember(apps) {
        apps.groupBy { it.label.firstOrNull()?.uppercaseChar() ?: '#' }
            .toSortedMap()
    }

    val listState = rememberLazyListState()
    var isDragging by remember { mutableStateOf(false) }
    var draggedLetter by remember { mutableStateOf<Char?>(null) }

    val topPadding = 128.dp + WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomPadding = getScreenHeight() - topPadding + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().padding(top = 120.dp),
            userScrollEnabled = isScrollable,
            contentPadding = PaddingValues(
                top = topPadding,
                bottom = bottomPadding,
                start = 16.dp,
                end = 16.dp
            )
        ) {
            groupedApps.forEach { (letter, letterApps) ->
                // Sticky header for the group
                stickyHeader(key = "header_$letter") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .offset(y = 40.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Group letter indicator - sticky part
                        Box(
                            modifier = Modifier.width(48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(
                                        MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isDragging && draggedLetter != null) draggedLetter.toString() else letter.toString(),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        // Empty space for app area alignment
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                // Apps in this group
                items(
                    items = letterApps,
                    key = { app -> app.packageName }
                ) { app ->
//                    Row(
////                        modifier = Modifier.fillMaxWidth(),
////                        verticalAlignment = Alignment.CenterVertically
//                    ) {
                        // App item - scrollable part
                        Box(modifier = Modifier.padding(start = 40.dp)) {
                            AppItemCached(
                                app = app,
                                onAppClick = { onAppClick(app) }
                            )
                        }
//                    }
                }
            }
        }

        // Left alphabet slider (transparent)
        AlphabetSlider(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(top = topPadding),
            letters = groupedApps.keys.toList(),
            isTransparent = true,
            onLetterSelected = { letter ->
                val targetGroupIndex = groupedApps.keys.indexOf(letter)
                if (targetGroupIndex >= 0) {
                    // Calculate the item index including headers and separators
                    var itemIndex = 0
                    groupedApps.entries.take(targetGroupIndex).forEach { (_, apps) ->
                        itemIndex += 1 + apps.size // 1 for header + apps count
                        if (targetGroupIndex > 0) itemIndex += 1 // separator
                    }
                    listState.requestScrollToItem(itemIndex)
                }
            },
            onDragStart = { isDragging = true },
            onDragEnd = { isDragging = false },
            onDragLetter = { draggedLetter = it }
        )

        // Right alphabet slider (visible)
        AlphabetSlider(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(top = topPadding),
            letters = groupedApps.keys.toList(),
            isTransparent = false,
            onLetterSelected = { letter ->
                val targetGroupIndex = groupedApps.keys.indexOf(letter)
                if (targetGroupIndex >= 0) {
                    // Calculate the item index including headers and separators
                    var itemIndex = 0
                    groupedApps.entries.take(targetGroupIndex).forEach { (_, apps) ->
                        itemIndex += 1 + apps.size // 1 for header + apps count
                        if (targetGroupIndex > 0) itemIndex += 1 // separator
                    }
                    listState.requestScrollToItem(itemIndex)
                }
            },
            onDragStart = { isDragging = true },
            onDragEnd = { isDragging = false },
            onDragLetter = { draggedLetter = it }
        )

        // Show current dragged letter in center
        if (isDragging && draggedLetter != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .background(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.9f),
                        RoundedCornerShape(24.dp)
                    )
                    .padding(24.dp)
            ) {
                Text(
                    text = draggedLetter.toString(),
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun AlphabetSlider(
    modifier: Modifier = Modifier,
    letters: List<Char>,
    isTransparent: Boolean,
    onLetterSelected: (Char) -> Unit,
    onDragStart: () -> Unit,
    onDragEnd: () -> Unit,
    onDragLetter: (Char?) -> Unit
) {
    val density = LocalDensity.current
    val alpha = if (isTransparent) 0f else 1f

    Column(
        modifier = modifier
            .alpha(alpha)
            .padding(vertical = 8.dp)
            .pointerInput(letters) {
                detectDragGestures(
                    onDragStart = {
                        onDragStart()
                    },
                    onDragEnd = {
                        onDragEnd()
                        onDragLetter(null)
                    }
                ) { change, _ ->
                    val y = change.position.y
                    val letterHeight = with(density) { 32.dp.toPx() }
                    val letterIndex = (y / letterHeight).toInt().coerceIn(0, letters.size - 1)

                    if (letterIndex in letters.indices) {
                        val selectedLetter = letters[letterIndex]
                        onDragLetter(selectedLetter)
                        onLetterSelected(selectedLetter)
                    }
                }
            },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        letters.forEach { letter ->
            Box(
                modifier = Modifier
                    .size(32.dp, 24.dp)
                    .background(
                        MaterialTheme.colorScheme.surface.copy(alpha = if (isTransparent) 0.2f else 0.6f),
//                        RoundedCornerShape(8.dp)
                    )
                    .clickable { onLetterSelected(letter) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = letter.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (isTransparent) 0.4f else 0.8f),
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

object ImageCache {
    private val cache = mutableMapOf<String, ImageBitmap?>()

    fun get(packageName: String): ImageBitmap? = cache[packageName]
    fun put(packageName: String, bitmap: ImageBitmap?) {
        cache[packageName] = bitmap
    }
}

@Composable
private fun AppItemCached(
    app: AppInfo,
    onAppClick: () -> Unit
) {
    var imageBitmap by remember(app.packageName) {
        mutableStateOf(ImageCache.get(app.packageName))
    }
    var isImageLoading by remember(app.packageName) {
        mutableStateOf(imageBitmap == null)
    }

    // Load image bitmap asynchronously only if not cached
    LaunchedEffect(app.packageName) {
        if (imageBitmap == null) {
            withContext(Dispatchers.IO) {
                try {
                    val bitmap = app.iconBitmap
                    imageBitmap = bitmap
                    ImageCache.put(app.packageName, bitmap)
                } catch (e: Exception) {
                    ImageCache.put(app.packageName, null)
                } finally {
                    isImageLoading = false
                }
            }
        }
    }

    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onAppClick() }
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Box(
            modifier = Modifier.size(32.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isImageLoading) {
                CircularProgressIndicator(
                    color = Color.White.copy(alpha = 0.6f),
                    strokeWidth = 1.dp,
                    modifier = Modifier.size(16.dp)
                )
            } else {
                imageBitmap?.let { bitmap ->
                    Image(
                        bitmap = bitmap,
                        contentDescription = "${app.label} icon",
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        Text(
            text = app.label,
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}