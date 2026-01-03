package com.example.headlinesapp.presentation.savedHeadlines

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.headlinesapp.data.local.SavedArticle
import com.example.headlinesapp.data.remote.Article
import com.example.headlinesapp.data.remote.Source
import com.example.headlinesapp.presentation.components.ArticleActions
import com.example.headlinesapp.presentation.components.ArticleItem
import com.example.headlinesapp.presentation.headlines.HeadlinesViewModel
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/**
 * Screen displaying the list of news articles saved by the user in the local Room database.
 */
@Composable
fun SavedScreen(
    navController: NavController,
    modifier: Modifier = Modifier,
    viewModel: HeadlinesViewModel = hiltViewModel()
) {
    // Observe the list of saved articles from the database with lifecycle awareness.
    // This ensures data is only collected while the screen is in the foreground.
    val savedArticles by viewModel.savedArticles
        .collectAsStateWithLifecycle(initialValue = emptyList())

    if (savedArticles.isEmpty()) {
        EmptySavedState(modifier)
    } else {
        LazyColumn(modifier = modifier.fillMaxSize()) {
            items(
                items = savedArticles,
                key = { it.url } // Using URL as a unique key for list optimizations
            ) { savedArticle ->

                // Map the Room Database Entity (SavedArticle) to the UI Model (Article)
                val uiArticle = mapToUiArticle(savedArticle)

                ArticleItem(
                    article = uiArticle,
                    actions = ArticleActions(
                        onItemClick = {
                            // URL must be encoded to pass safely as a navigation argument
                            val encodedUrl = URLEncoder.encode(
                                savedArticle.url,
                                StandardCharsets.UTF_8.toString()
                            )
                            navController.navigate("webview/$encodedUrl")
                        },
                        onSaveClick = {
                            // Removing an article from this screen deletes it from the database
                            viewModel.deleteArticle(uiArticle)
                        }
                    ),
                    isSaved = true, // Articles in this screen are always saved
                )
            }
        }
    }
}

/**
 * Helper function to convert database entities to UI models.
 */
private fun mapToUiArticle(savedArticle: SavedArticle): Article {
    return Article(
        source = Source(
            id = savedArticle.sourceId,
            name = savedArticle.sourceName ?: ""
        ),
        author = savedArticle.author ?: "Unknown",
        title = savedArticle.title,
        description = savedArticle.description ?: "",
        url = savedArticle.url,
        urlToImage = savedArticle.urlToImage ?: "",
        publishedAt = savedArticle.publishedAt,
        content = null
    )
}

/**
 * UI displayed when no articles have been saved.
 */
@Composable
private fun EmptySavedState(modifier: Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "No saved headlines yet",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
