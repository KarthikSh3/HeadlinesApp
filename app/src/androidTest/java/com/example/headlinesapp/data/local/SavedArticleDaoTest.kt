package com.example.headlinesapp.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.test
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SavedArticleDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var dao: SavedArticleDao

    @Before
    fun setup() {
        // Create an in-memory database so data is cleared after each test
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).allowMainThreadQueries().build()

        dao = database.savedArticleDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertArticle_and_getAllArticlesFlow_emits_correct_data() = runTest {
        val article = createFakeSavedArticle("https://test.com/1", "Title 1")

        dao.insertArticle(article)

        dao.getAllArticlesFlow().test {
            val list = awaitItem()
            assertEquals(1, list.size)
            assertEquals("Title 1", list[0].title)
        }
    }

    @Test
    fun deleteByUrl_removes_article_from_database() = runTest {
        val url = "https://test.com/delete-me"
        val article = createFakeSavedArticle(url, "To be deleted")

        dao.insertArticle(article)
        dao.deleteByUrl(url)

        dao.getAllArticlesFlow().test {
            val list = awaitItem()
            assertTrue(list.isEmpty())
        }
    }

    @Test
    fun deleteArticle_removes_specific_entity() = runTest {
        val article = createFakeSavedArticle("https://test.com/2", "Title 2")

        dao.insertArticle(article)
        dao.deleteArticle(article)

        dao.getAllArticlesFlow().test {
            val list = awaitItem()
            assertTrue(list.isEmpty())
        }
    }

    // Helper to create SavedArticle entities for testing
    private fun createFakeSavedArticle(url: String, title: String) = SavedArticle(
        url = url,
        title = title,
        description = "Description",
        author = "Author",
        urlToImage = null,
        publishedAt = "2024-01-01",
        sourceId = "bbc",
        sourceName = "BBC"
    )
}
