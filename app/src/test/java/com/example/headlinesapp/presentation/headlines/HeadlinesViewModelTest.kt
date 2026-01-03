package com.example.headlinesapp.presentation.headlines

import app.cash.turbine.test
import com.example.headlinesapp.data.local.SavedArticle
import com.example.headlinesapp.data.local.datastore.SourcesPreferences
import com.example.headlinesapp.data.repository.HeadlinesRepository
import com.example.headlinesapp.data.repository.SavedArticlesRepository
import com.example.headlinesapp.util.createMockArticle
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for [HeadlinesViewModel] using MockK for dependency mocking
 * and Turbine for Flow verification.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class HeadlinesViewModelTest {

    private val headlinesRepository: HeadlinesRepository = mockk()
    private val savedRepository: SavedArticlesRepository = mockk()
    private val sourcesPreferences: SourcesPreferences = mockk()

    // UnconfinedTestDispatcher executes coroutines immediately, which is ideal for testing ViewModel init blocks
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        // Default mock behaviors to satisfy ViewModel initialization
        every { sourcesPreferences.selectedSourcesFlow } returns flowOf(emptySet())
        every { savedRepository.getSavedArticles() } returns flowOf(emptyList())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadHeadlines emits Success with ArticleUiModels when repository returns data`() = runTest {
        // GIVEN
        val mockArticles = listOf(createMockArticle("1"), createMockArticle("2"))
        coEvery { headlinesRepository.getFilteredHeadlines(any()) } returns mockArticles

        // WHEN
        val viewModel = HeadlinesViewModel(headlinesRepository, savedRepository, sourcesPreferences)

        // THEN
        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue("State should be Success", state is HeadlinesState.Success)

            val successState = state as HeadlinesState.Success
            assertEquals("Should contain 2 articles", 2, successState.articles.size)

            // Verify that Article is wrapped in ArticleUiModel
            val firstItem = successState.articles[0]
            assertEquals("Title 1", firstItem.article.title)
            assertEquals("isSaved should be false by default", false, firstItem.isSaved)
        }
    }

    @Test
    fun `uiState reflects saved status correctly when URLs match in database`() = runTest {
        // GIVEN
        val article1 = createMockArticle("1") // URL: https://news.com/1
        coEvery { headlinesRepository.getFilteredHeadlines(any()) } returns listOf(article1)

        // Mock a saved article entity with a matching URL
        val mockSavedArticle = mockk<SavedArticle>()
        every { mockSavedArticle.url } returns article1.url

        // Setup flow to emit the list containing the saved article
        every { savedRepository.getSavedArticles() } returns flowOf(listOf(mockSavedArticle))

        // WHEN
        val viewModel = HeadlinesViewModel(headlinesRepository, savedRepository, sourcesPreferences)

        // THEN
        viewModel.uiState.test {
            val state = awaitItem()
            val articles = (state as HeadlinesState.Success).articles
            assertTrue("Article should be marked as saved", articles[0].isSaved)
        }
    }

    @Test
    fun `loadHeadlines emits Error when repository throws an exception`() = runTest {
        // GIVEN
        coEvery { headlinesRepository.getFilteredHeadlines(any()) } throws Exception("API Failure")

        // WHEN
        val viewModel = HeadlinesViewModel(headlinesRepository, savedRepository, sourcesPreferences)

        // THEN
        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue("State should be Error", state is HeadlinesState.Error)
        }
    }
}
