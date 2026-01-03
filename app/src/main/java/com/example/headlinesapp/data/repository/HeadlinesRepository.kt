package com.example.headlinesapp.data.repository

import com.example.headlinesapp.api.NewsApiService
import com.example.headlinesapp.data.remote.Article
import com.example.headlinesapp.data.remote.Source
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository responsible for managing news data.
 * Implements an in-memory cache to optimize network calls and provides
 * source-based filtering logic.
 */
@Singleton
class HeadlinesRepository @Inject constructor(
    private val newsApiService: NewsApiService
) {
    // In-memory cache to store headlines for the duration of the app session
    private var cachedArticles: List<Article> = emptyList()

    /**
     * Retrieves headlines from the network if the cache is empty,
     * then filters the results based on the provided set of selected sources.
     *
     * @param selectedSources A set of source IDs or names to filter by.
     * @return A list of [Article] matching the filter criteria.
     */
    suspend fun getFilteredHeadlines(selectedSources: Set<String>): List<Article> {
        if (cachedArticles.isEmpty()) {
            val response = newsApiService.getHeadlines()
            cachedArticles = response.articles
        }

        return if (selectedSources.isEmpty()) {
            cachedArticles
        } else {
            cachedArticles.filter { article ->
                val sourceKey = article.source.id ?: article.source.name
                selectedSources.contains(sourceKey)
            }
        }
    }

    /**
     * Extracts a distinct list of news sources from the currently cached articles.
     * Used primarily by the Sources selection screen.
     */
    fun getSources(): List<Source> {
        return cachedArticles
            .map { it.source }
            .distinctBy { it.id ?: it.name }
    }

}
