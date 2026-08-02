package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.db.DataRepository
import com.example.data.db.StoryEntity
import com.example.ui.components.AudioNarrator
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class MainUiState(
    val allStories: List<StoryEntity> = emptyList(),
    val filteredStories: List<StoryEntity> = emptyList(),
    val availableTags: List<String> = emptyList(),
    val activeTagIndex: Int = 0,
    val currentSegmentIndex: Int = 0,
    val selectedPollOptionIndex: Int = -1,
    val isLiked: Boolean = false,
    val isDisliked: Boolean = false,
    val isDetailOverlayOpen: Boolean = false,
    val isDrawerOpen: Boolean = false,
    val searchQuery: String = "",
    val activeCategoryFilter: String? = null,
    val isPaused: Boolean = false,
    val isPlayingAudio: Boolean = false
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    val repository = DataRepository(database)
    val audioNarrator = AudioNarrator(application)

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private var storyTimerJob: Job? = null

    init {
        viewModelScope.launch {
            repository.checkAndSeedInitialData()
            
            // Collect stories
            combine(
                repository.allStories,
                repository.userInteractions,
                _uiState.map { Pair(it.searchQuery, it.activeCategoryFilter) }.distinctUntilChanged()
            ) { stories, interactions, filterPair ->
                val (query, category) = filterPair
                var filtered = stories

                if (category != null) {
                    filtered = filtered.filter { it.category.equals(category, ignoreCase = true) }
                }

                if (query.isNotBlank()) {
                    filtered = filtered.filter {
                        it.headline.contains(query, ignoreCase = true) ||
                                it.tag.contains(query, ignoreCase = true) ||
                                it.category.contains(query, ignoreCase = true)
                    }
                }

                val tags = filtered.map { it.tag }.distinct()

                Triple(stories, filtered, tags)
            }.collect { (stories, filtered, tags) ->
                _uiState.update { current ->
                    val safeTagIdx = current.activeTagIndex.coerceIn(0, (tags.size - 1).coerceAtLeast(0))
                    current.copy(
                        allStories = stories,
                        filteredStories = filtered,
                        availableTags = tags,
                        activeTagIndex = safeTagIdx
                    )
                }
                updateCurrentStoryInteractionState()
            }
        }

        // Collect TTS play state
        viewModelScope.launch {
            audioNarrator.isPlaying.collect { playing ->
                _uiState.update { it.copy(isPlayingAudio = playing) }
            }
        }

        startStoryTimer()
    }

    private fun startStoryTimer() {
        storyTimerJob?.cancel()
        storyTimerJob = viewModelScope.launch {
            while (true) {
                delay(6000)
                if (!_uiState.value.isPaused &&
                    !_uiState.value.isDetailOverlayOpen &&
                    !_uiState.value.isDrawerOpen
                ) {
                    nextSegment()
                }
            }
        }
    }

    fun nextSegment() {
        val state = _uiState.value
        val activeTag = state.availableTags.getOrNull(state.activeTagIndex) ?: return
        val tagStories = state.filteredStories.filter { it.tag == activeTag }

        if (tagStories.isEmpty()) return

        if (state.currentSegmentIndex < tagStories.size - 1) {
            val newSegment = state.currentSegmentIndex + 1
            _uiState.update { it.copy(currentSegmentIndex = newSegment) }
            viewModelScope.launch { repository.saveTagProgress(activeTag, newSegment) }
        } else {
            // Advance to next Tag deck
            if (state.activeTagIndex < state.availableTags.size - 1) {
                val nextTagIdx = state.activeTagIndex + 1
                val nextTag = state.availableTags[nextTagIdx]
                _uiState.update { it.copy(activeTagIndex = nextTagIdx, currentSegmentIndex = 0) }
                viewModelScope.launch { repository.saveTagProgress(nextTag, 0) }
            } else {
                // Loop back to first tag deck
                _uiState.update { it.copy(activeTagIndex = 0, currentSegmentIndex = 0) }
            }
        }
        updateCurrentStoryInteractionState()
    }

    fun previousSegment() {
        val state = _uiState.value
        val activeTag = state.availableTags.getOrNull(state.activeTagIndex) ?: return
        val tagStories = state.filteredStories.filter { it.tag == activeTag }

        if (state.currentSegmentIndex > 0) {
            val prevSegment = state.currentSegmentIndex - 1
            _uiState.update { it.copy(currentSegmentIndex = prevSegment) }
            viewModelScope.launch { repository.saveTagProgress(activeTag, prevSegment) }
        } else if (state.activeTagIndex > 0) {
            val prevTagIdx = state.activeTagIndex - 1
            val prevTag = state.availableTags[prevTagIdx]
            val prevTagStoriesCount = state.filteredStories.count { it.tag == prevTag }
            val lastSegment = (prevTagStoriesCount - 1).coerceAtLeast(0)
            _uiState.update { it.copy(activeTagIndex = prevTagIdx, currentSegmentIndex = lastSegment) }
        }
        updateCurrentStoryInteractionState()
    }

    fun selectTagIndex(index: Int) {
        if (index in _uiState.value.availableTags.indices) {
            _uiState.update { it.copy(activeTagIndex = index, currentSegmentIndex = 0) }
            updateCurrentStoryInteractionState()
        }
    }

    fun setHoldPaused(paused: Boolean) {
        _uiState.update { it.copy(isPaused = paused) }
    }

    fun openDetailOverlay() {
        _uiState.update { it.copy(isDetailOverlayOpen = true) }
    }

    fun closeDetailOverlay() {
        _uiState.update { it.copy(isDetailOverlayOpen = false) }
    }

    fun openDrawer() {
        _uiState.update { it.copy(isDrawerOpen = true) }
    }

    fun closeDrawer() {
        _uiState.update { it.copy(isDrawerOpen = false) }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectCategoryFilter(category: String) {
        val currentCat = _uiState.value.activeCategoryFilter
        val newCat = if (currentCat == category) null else category
        _uiState.update {
            it.copy(
                activeCategoryFilter = newCat,
                activeTagIndex = 0,
                currentSegmentIndex = 0,
                isDrawerOpen = false
            )
        }
    }

    fun toggleLike() {
        val currentStory = getCurrentStory() ?: return
        viewModelScope.launch {
            repository.toggleLike(currentStory.id)
            updateCurrentStoryInteractionState()
        }
    }

    fun toggleDislike() {
        val currentStory = getCurrentStory() ?: return
        viewModelScope.launch {
            repository.toggleDislike(currentStory.id)
            updateCurrentStoryInteractionState()
        }
    }

    fun submitPollVote(optionIndex: Int) {
        val currentStory = getCurrentStory() ?: return
        viewModelScope.launch {
            repository.submitPollVote(currentStory.id, currentStory, optionIndex)
            updateCurrentStoryInteractionState()
        }
    }

    fun toggleAudioNarration() {
        val currentStory = getCurrentStory() ?: return
        val textToSpeak = when {
            currentStory.audioSummaryText.isNotBlank() -> currentStory.audioSummaryText
            currentStory.fullArticle.isNotBlank() -> "${currentStory.headline}. ${currentStory.fullArticle}"
            else -> "${currentStory.headline}. ${currentStory.summary}"
        }
        audioNarrator.speak(textToSpeak)
    }

    fun getCurrentStory(): StoryEntity? {
        val state = _uiState.value
        val activeTag = state.availableTags.getOrNull(state.activeTagIndex) ?: return null
        val tagStories = state.filteredStories.filter { it.tag == activeTag }
        return tagStories.getOrNull(state.currentSegmentIndex) ?: tagStories.firstOrNull()
    }

    private fun updateCurrentStoryInteractionState() {
        val story = getCurrentStory() ?: return
        viewModelScope.launch {
            repository.userInteractionDao.getInteraction(story.id).collect { interaction ->
                _uiState.update {
                    it.copy(
                        isLiked = interaction?.isLiked ?: false,
                        isDisliked = interaction?.isDisliked ?: false,
                        selectedPollOptionIndex = interaction?.selectedPollOptionIndex ?: -1
                    )
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioNarrator.shutdown()
        storyTimerJob?.cancel()
    }
}
