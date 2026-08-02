package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.MainViewModel
import com.example.ui.components.DetailedStoryOverlay
import com.example.ui.components.NavigationDrawerOverlay
import com.example.ui.components.StoryDeckView
import com.example.ui.theme.CharcoalDark
import com.example.ui.theme.ShortNewsDeckTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShortNewsDeckTheme {
                ShortNewsDeckApp()
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ShortNewsDeckApp(viewModel: MainViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val availableTags = uiState.availableTags

    if (availableTags.isNotEmpty()) {
        val pagerState = rememberPagerState(
            initialPage = uiState.activeTagIndex.coerceIn(0, availableTags.size - 1),
            pageCount = { availableTags.size }
        )

        // Sync ViewModel activeTagIndex with Pager State
        LaunchedEffect(pagerState.currentPage) {
            if (pagerState.currentPage != uiState.activeTagIndex) {
                viewModel.selectTagIndex(pagerState.currentPage)
            }
        }

        LaunchedEffect(uiState.activeTagIndex) {
            if (pagerState.currentPage != uiState.activeTagIndex && uiState.activeTagIndex in 0 until availableTags.size) {
                pagerState.animateScrollToPage(uiState.activeTagIndex)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(CharcoalDark)
        ) {
            // Horizontal Tag Deck Pager (Swipe Left / Right between tags)
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                userScrollEnabled = !uiState.isDrawerOpen && !uiState.isDetailOverlayOpen
            ) { page ->
                val tag = availableTags[page]
                val tagStories = uiState.filteredStories.filter { it.tag == tag }

                StoryDeckView(
                    activeTag = tag,
                    tagStories = tagStories,
                    currentSegmentIndex = if (page == uiState.activeTagIndex) uiState.currentSegmentIndex else 0,
                    selectedPollOptionIndex = uiState.selectedPollOptionIndex,
                    isPaused = uiState.isPaused,
                    onTapNextSegment = { viewModel.nextSegment() },
                    onTapPreviousSegment = { viewModel.previousSegment() },
                    onHoldPauseChanged = { viewModel.setHoldPaused(it) },
                    onSwipeDownForDetails = { viewModel.openDetailOverlay() },
                    onPollOptionSelected = { viewModel.submitPollVote(it) },
                    onMovieReadReview = { viewModel.openDetailOverlay() },
                    onOpenDrawer = { viewModel.openDrawer() },
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Detailed Story Modal Sheet
            val currentStory = viewModel.getCurrentStory()
            if (uiState.isDetailOverlayOpen && currentStory != null) {
                val activeTagStories = uiState.filteredStories.filter { it.tag == currentStory.tag }
                DetailedStoryOverlay(
                    story = currentStory,
                    totalSegments = activeTagStories.size,
                    currentSegmentIndex = uiState.currentSegmentIndex,
                    isLiked = uiState.isLiked,
                    isDisliked = uiState.isDisliked,
                    isPlayingAudio = uiState.isPlayingAudio,
                    onLikeToggle = { viewModel.toggleLike() },
                    onDislikeToggle = { viewModel.toggleDislike() },
                    onAudioToggle = { viewModel.toggleAudioNarration() },
                    onDismiss = { viewModel.closeDetailOverlay() }
                )
            }

            // Navigation Drawer Overlay
            NavigationDrawerOverlay(
                isOpen = uiState.isDrawerOpen,
                searchQuery = uiState.searchQuery,
                activeCategoryFilter = uiState.activeCategoryFilter,
                isPlayingAudio = uiState.isPlayingAudio,
                onSearchQueryChange = { viewModel.setSearchQuery(it) },
                onCategorySelect = { viewModel.selectCategoryFilter(it) },
                onAudioToggle = { viewModel.toggleAudioNarration() },
                onCloseDrawer = { viewModel.closeDrawer() }
            )
        }
    } else {
        // Fallback loading / empty surface
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = CharcoalDark
        ) {}
    }
}
