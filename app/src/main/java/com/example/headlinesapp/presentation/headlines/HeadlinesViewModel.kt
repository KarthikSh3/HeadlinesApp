package com.example.headlinesapp.presentation.headlines

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.headlinesapp.data.local.SavedArticle
import com.example.headlinesapp.data.remote.Article
import com.example.headlinesapp.data.repository.HeadlinesRepository
import com.example.headlinesapp.data.repository.SavedArticlesRepository
import com.example.headlinesapp.data.local.datastore.SourcesPreferences
import com.example.headlinesapp.util.NetworkUtils.toUiMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * UI State representing the different phases of the Headlines Screen.
 */
sealed class HeadlinesState {
    data object Loading : HeadlinesState()
    data class Success(val articles: List<ArticleUiModel>) : HeadlinesState()
    data class Error(val message: String) : HeadlinesState()
}

/**
 * ViewModel responsible for fetching headlines, filtering by sources,
 * and managing article bookmarks (Room Database).
 */
@HiltViewModel
class HeadlinesViewModel @Inject constructor(
    private val headlinesRepository: HeadlinesRepository,
    private val savedRepository: SavedArticlesRepository,
    private val sourcesPreferences: SourcesPreferences
) : ViewModel() {

    // Internal Raw State (from Network)
    private val _rawHeadlinesState = MutableStateFlow<HeadlinesState>(HeadlinesState.Loading)

    // Observe saved article URLs from Room for reactive heart icon updates
    val savedArticleUrls: StateFlow<Set<String>> =
        savedRepository.getSavedArticles()
            .map { articles -> articles.map { it.url }.toSet() }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptySet()
            )

    /**
     * Unified UI State: Combines Network data with Local "isSaved" status.
     * This moves all logic out of the Compose Screen.
     */
    val uiState: StateFlow<HeadlinesState> = combine(
        _rawHeadlinesState,
        savedArticleUrls
    ) { state, savedUrls ->
        when (state) {
            is HeadlinesState.Success -> {
                // Map the pure Article data to the UI-specific model
                val mappedArticles = state.articles.map { uiModel ->
                    uiModel.copy(isSaved = savedUrls.contains(uiModel.article.url))
                }
                HeadlinesState.Success(mappedArticles)
            }
            else -> state
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HeadlinesState.Loading
    )

    // Full saved articles for the SavedScreen
    val savedArticles: StateFlow<List<SavedArticle>> =
        savedRepository.getSavedArticles()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )

    init {
        // Automatically reload when selected sources change in DataStore
        viewModelScope.launch {
            sourcesPreferences.selectedSourcesFlow.collect {
                loadHeadlines()
            }
        }
    }

    /**
     * Fetches headlines from the Repository.
     * Note: Filtering logic now resides in HeadlinesRepository.
     */
    private fun loadHeadlines() {
        viewModelScope.launch {
            _rawHeadlinesState.value = HeadlinesState.Loading
            try {
                val selected = sourcesPreferences.selectedSourcesFlow.first()
                val articles = headlinesRepository.getFilteredHeadlines(selected)

                // Initial wrap of articles into ArticleUiModel
                val uiModels = articles.map { ArticleUiModel(it, false) }
                _rawHeadlinesState.value = HeadlinesState.Success(uiModels)
            } catch (e: Exception) {
                _rawHeadlinesState.value = HeadlinesState.Error(e.toUiMessage())
            }
        }
    }

    /**
     * Converts a UI Article model to a Room Entity and saves it.
     */
    fun saveArticle(article: Article) {
        viewModelScope.launch {
            val entity = SavedArticle(
                url = article.url,
                title = article.title,
                description = article.description,
                author = article.author,
                urlToImage = article.urlToImage,
                publishedAt = article.publishedAt,
                sourceId = article.source.id,
                sourceName = article.source.name
            )
            savedRepository.saveArticle(entity)
        }
    }

    /**
     * Removes an article from the local database using its unique URL.
     */
    fun deleteArticle(article: Article) {
        viewModelScope.launch {
            savedRepository.deleteByUrl(article.url)
        }
    }
}
