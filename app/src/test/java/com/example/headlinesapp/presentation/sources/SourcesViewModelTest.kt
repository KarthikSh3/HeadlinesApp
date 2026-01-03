package com.example.headlinesapp.presentation.sources

import app.cash.turbine.test
import com.example.headlinesapp.data.local.datastore.SourcesPreferences
import com.example.headlinesapp.data.repository.HeadlinesRepository
import com.example.headlinesapp.util.createMockSource
import io.mockk.coEvery
import io.mockk.coVerify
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
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for [SourcesViewModel] to verify source loading from cache
 * and interaction with user preferences.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class SourcesViewModelTest {

    private val repository: HeadlinesRepository = mockk()
    private val sourcesPreferences: SourcesPreferences = mockk()

    // UnconfinedTestDispatcher ensures ViewModel init blocks run immediately on the test thread
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        // Default mock behaviors required for ViewModel initialization
        every { sourcesPreferences.selectedSourcesFlow } returns flowOf(emptySet())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `init pulls sources from repository cache successfully`() = runTest {
        // GIVEN
        val mockSources = listOf(
            createMockSource("bbc", "BBC News"),
            createMockSource("cnn", "CNN")
        )
        every { repository.getSources() } returns mockSources

        // WHEN
        val viewModel = SourcesViewModel(repository, sourcesPreferences)

        // THEN
        viewModel.sources.test {
            val result = awaitItem()
            assertEquals("Should contain 2 sources", 2, result.size)
            assertEquals("BBC News", result[0].name)
        }
    }

    @Test
    fun `selectedSources state reflects the user preferences flow`() = runTest {
        // GIVEN
        val selectedSet = setOf("bbc", "cnn")
        every { sourcesPreferences.selectedSourcesFlow } returns flowOf(selectedSet)
        every { repository.getSources() } returns emptyList()

        // WHEN
        val viewModel = SourcesViewModel(repository, sourcesPreferences)

        // THEN
        viewModel.selectedSources.test {
            assertEquals("Should match the mocked preference set", selectedSet, awaitItem())
        }
    }

    @Test
    fun `onSourceToggled triggers updateSource in preferences`() = runTest {
        // GIVEN
        every { repository.getSources() } returns emptyList()
        coEvery { sourcesPreferences.updateSource(any(), any()) } returns Unit

        val viewModel = SourcesViewModel(repository, sourcesPreferences)
        val source = createMockSource("bbc", "BBC")

        // WHEN
        viewModel.onSourceToggled(source, true)

        // THEN
        // Verify that the persistence layer was called with the correct ID and state
        coVerify { sourcesPreferences.updateSource("bbc", true) }
    }
}
