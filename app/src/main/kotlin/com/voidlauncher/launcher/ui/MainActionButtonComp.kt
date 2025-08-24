package com.voidlauncher.launcher.ui

import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.*
import com.voidlauncher.core.utils.getScreenHeight
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun MainActionButtonComp(
    modifier: Modifier = Modifier,
    currentPage: Int,
    onOpenSearch: () -> Unit,
    isAppListVisible: Boolean
) {
    var inputText by remember { mutableStateOf(TextFieldValue("")) }
    val offsetY = remember { Animatable(0f) }
    val coroutineScope = rememberCoroutineScope()
    var searchWentUp by remember { mutableStateOf(false) }

    val density = LocalDensity.current
    val configuration = LocalConfiguration.current

    // Memoize expensive calculation with proper dependencies
    val targetOffsetY = remember(density, configuration) {
        with(density) {
            val screenHeightPx = configuration.screenHeightDp.dp.toPx()
            val fabBottomOffset = 16.dp.toPx() + 56.dp.toPx()
            val targetYFromTop = 16.dp.toPx()
            -(screenHeightPx - fabBottomOffset - targetYFromTop)
        }
    }



    // Memoize fab icon calculation
    val fabIcon = remember(currentPage) {
        when (currentPage) {
            0 -> Icons.Default.MoreVert
            1 -> Icons.Default.Search
            2 -> Icons.Default.Add
            else -> Icons.Default.Search
        }
    }

    // Memoize search mode condition
    val isSearchMode = remember(currentPage, isAppListVisible, searchWentUp) {
        currentPage == 1 && (isAppListVisible || searchWentUp)
    }

    // Optimize animation reset
    LaunchedEffect(isAppListVisible) {
        if (!isAppListVisible) {
            launch {
                offsetY.animateTo(0f, animationSpec = tween(200))
            }
            inputText = TextFieldValue("")
            searchWentUp = false
        }
    }

    // Memoize back handler condition
    val backHandlerEnabled = remember(isAppListVisible, searchWentUp) {
        isAppListVisible || searchWentUp
    }

    BackHandler(enabled = backHandlerEnabled) {
        coroutineScope.launch {
            inputText = TextFieldValue("")
            offsetY.animateTo(0f, animationSpec = tween(200))
            searchWentUp = false
        }
    }

    // Memoize FAB click handler
    val onFABClick = remember(currentPage, targetOffsetY, coroutineScope) {
        {
            Log.d("TIME", "FAB Clicked")

            if (currentPage == 1) {
                coroutineScope.launch {
                    offsetY.animateTo(targetOffsetY, animationSpec = tween(200))
                    searchWentUp = true
                    onOpenSearch()
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        if (isSearchMode) {
            // Optimized search TextField
            SearchTextFieldSection(
                inputText = inputText,
                onValueChange = { inputText = it },
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            // Optimized FAB
            AnimatedFAB(
                icon = fabIcon,
                offsetY = offsetY.value,
                onClick = onFABClick,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
            )
        }
    }
}

// Separate composables for better recomposition scope
@Composable
private fun SearchTextFieldSection(
    inputText: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier
) {
    Log.d("TIME", "Search Field pre")
    Box(
        modifier = modifier
            .padding(top = 16.dp, start = 16.dp, end = 16.dp)
    ) {
        TextField(
            value = inputText,
            onValueChange = onValueChange,
            placeholder = { Text("Search apps...") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            // Add performance optimizations
            keyboardOptions = KeyboardOptions.Default.copy(
                imeAction = ImeAction.Search
            )
        )
    }
    Log.d("TIME", "Search Field post")

}

@Composable
private fun AnimatedFAB(
    icon: ImageVector,
    offsetY: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier.graphicsLayer {
            translationY = offsetY
        }
    ) {
        Icon(icon, contentDescription = "Main Action")
    }
}





//@Preview(showBackground = true)
//@Composable
//private fun MainActionButtonCompPreview() {
//    MainActionButtonComp()
//}
