package com.example.headlinesapp.data.repository

// ✅ Fixed Imports to match the new package structure
import com.example.headlinesapp.api.NewsApiService
import com.example.headlinesapp.util.createMockArticle
import com.example.headlinesapp.util.createMockResponse
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class HeadlinesRepositoryTest {

    private val newsApiService: NewsApiService = mockk()
    private lateinit var repository: HeadlinesRepository

    @Before
    fun setup() {
        repository = HeadlinesRepository(newsApiService)
    }

    @Test
    fun `getFilteredHeadlines calls API and updates cache when cache is empty`() = runTest {
        // GIVEN
        val articles = listOf(createMockArticle("1"), createMockArticle("2"))
        val response = createMockResponse(articles)
        coEvery { newsApiService.getHeadlines() } returns response

        // WHEN - Passing empty set means no filtering
        val result = repository.getFilteredHeadlines(emptySet())

        // THEN
        coVerify(exactly = 1) { newsApiService.getHeadlines() }
        assertEquals(2, result.size)
        assertEquals(articles, result)
    }

    @Test
    fun `getFilteredHeadlines returns cached articles without calling API if cache is not empty`() = runTest {
        // GIVEN
        val articles = listOf(createMockArticle("1"))
        val response = createMockResponse(articles)
        coEvery { newsApiService.getHeadlines() } returns response

        // WHEN
        repository.getFilteredHeadlines(emptySet()) // First call to populate cache
        val result = repository.getFilteredHeadlines(emptySet()) // Second call

        // THEN
        coVerify(exactly = 1) { newsApiService.getHeadlines() }
        assertEquals(1, result.size)
    }

    @Test
    fun `getFilteredHeadlines applies filtering logic correctly`() = runTest {
        // GIVEN
        val bbcArticle = createMockArticle("1", sourceId = "bbc-news")
        val cnnArticle = createMockArticle("2", sourceId = "cnn")
        val response = createMockResponse(listOf(bbcArticle, cnnArticle))
        coEvery { newsApiService.getHeadlines() } returns response

        // WHEN - Filtering for bbc-news only
        val result = repository.getFilteredHeadlines(setOf("bbc-news"))

        // THEN
        assertEquals(1, result.size)
        assertEquals("bbc-news", result[0].source.id)
    }

    @Test
    fun `getSources returns distinct sources from cached articles`() = runTest {
        // GIVEN
        val article1 = createMockArticle("1", sourceId = "bbc", sourceName = "BBC")
        val article2 = createMockArticle("2", sourceId = "bbc", sourceName = "BBC") // Duplicate
        val article3 = createMockArticle("3", sourceId = "cnn", sourceName = "CNN")

        val response = createMockResponse(listOf(article1, article2, article3))
        coEvery { newsApiService.getHeadlines() } returns response

        // WHEN
        repository.getFilteredHeadlines(emptySet()) // Populate cache
        val sources = repository.getSources()

        // THEN
        assertEquals(2, sources.size)
        assertEquals("bbc", sources[0].id)
        assertEquals("cnn", sources[1].id)
    }
}
