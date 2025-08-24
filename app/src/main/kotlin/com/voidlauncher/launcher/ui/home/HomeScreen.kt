package com.voidlauncher.launcher.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.voidlauncher.launcher.ui.search.SearchScreen
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    innerPaddingValues: PaddingValues,
    isActive: Boolean,
    isHomeScreenVisible: (Boolean) -> Unit,
    homeEvent: SharedFlow<Unit>,
    onScrollToAppList: (suspend (Int) -> Unit) -> Unit
) {
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 2 })
    val coroutineScope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    LaunchedEffect(Unit) {
        onScrollToAppList { page ->
            pagerState.scrollToPage(page)
        }
    }

    LaunchedEffect(homeEvent) {
        homeEvent.collect {
            coroutineScope.launch {
                pagerState.scrollToPage(0)
            }
        }
    }

    LaunchedEffect(pagerState) {
        snapshotFlow {
            pagerState.currentPage to pagerState.currentPageOffsetFraction
        }.distinctUntilChanged { old, new ->
            old.first == new.first
        }.collect { (currentPage, _) ->
            isHomeScreenVisible(currentPage == 1)
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    val currentPage = pagerState.currentPage
    val pageOffset = pagerState.currentPageOffsetFraction

    val targetOpacity = when (currentPage) {
        0 -> {
            // When on page 0, opacity increases from 0.2f to 1f as we scroll towards page 1
            0.2f + (0.8f * pageOffset.coerceIn(0f, 1f))
        }
        1 -> {
            // When on page 1
            if (pageOffset >= 0f) {
                // Scrolling forward from page 1 (stays at 1f)
                1f
            } else {
                // Scrolling backward from page 1 to page 0
                // opacity decreases from 1f to 0.2f as we scroll back
                1f + (0.8f * pageOffset.coerceIn(-1f, 0f)) // pageOffset is negative when scrolling back
            }
        }
        else -> 0.2f
    }

    val opacity = targetOpacity

    val flingBehavior = PagerDefaults.flingBehavior(
        state = pagerState,
        snapPositionalThreshold = 0.1f,
        snapAnimationSpec = spring(
            stiffness = Spring.StiffnessMedium,
            dampingRatio = Spring.DampingRatioMediumBouncy
        )
    )

    BackHandler(enabled = pagerState.currentPage == 1 && isActive) {
        coroutineScope.launch {
            pagerState.animateScrollToPage(0, animationSpec = tween(200))
        }
    }

    BackHandler(enabled = pagerState.currentPage == 0) {}

    VerticalPager(
        state = pagerState,
        modifier = Modifier.fillMaxSize(),
        flingBehavior = flingBehavior,
        userScrollEnabled = isActive,
        beyondViewportPageCount = 1
    ) { page ->
        when (page) {
            0 -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Hello World Center",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                }
            }
            1 -> SearchScreen(
                opacity = opacity,
                isVisible = currentPage == 1,
                isScrollable = currentPage == 1 && pageOffset < 0.1f
            )
        }
    }
}