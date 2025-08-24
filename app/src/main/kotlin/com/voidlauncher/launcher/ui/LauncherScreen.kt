package com.voidlauncher.launcher.ui

import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.voidlauncher.launcher.ui.home.HomeScreen
import com.voidlauncher.launcher.ui.home.LeftPageScreen
import com.voidlauncher.launcher.ui.home.RightPageScreen
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LauncherScreen(
    innerPaddingValues: PaddingValues = PaddingValues(),
    homeEvent: SharedFlow<Unit>
) {
    val horizontalPagerState = rememberPagerState(initialPage = 1, pageCount = { 3 })
    var isAppListVisible by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    // Store the scroll function
    var scrollToAppList: (suspend (Int) -> Unit)? by remember { mutableStateOf(null) }

    LaunchedEffect(homeEvent) {
        homeEvent.collect {
            coroutineScope.launch {
                horizontalPagerState.animateScrollToPage(
                    page = 1,
                    animationSpec = tween(durationMillis = 200)
                )
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        HorizontalPager(
            state = horizontalPagerState,
            modifier = Modifier.fillMaxSize(),
            userScrollEnabled = !isAppListVisible,
            beyondViewportPageCount = 1
        ) { page ->
            when (page) {
                0 -> LeftPageScreen()
                1 -> HomeScreen(
                    innerPaddingValues,
                    isActive = horizontalPagerState.currentPage == 1,
                    isHomeScreenVisible = { visible -> isAppListVisible = visible },
                    homeEvent = homeEvent,
                    onScrollToAppList = { scrollFn -> scrollToAppList = scrollFn }
                )
                2 -> RightPageScreen()
            }
        }
    }

    MainActionButtonComp(
        currentPage = horizontalPagerState.currentPage,
        onOpenSearch = {
            coroutineScope.launch {
                scrollToAppList?.invoke(1)
            }
        },
        isAppListVisible = isAppListVisible
    )
}