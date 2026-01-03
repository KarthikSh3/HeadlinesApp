package com.example.headlinesapp.presentation.headlines

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.headlinesapp.presentation.components.ArticleActions
import com.example.headlinesapp.presentation.components.ArticleItem
import com.example.headlinesapp.ui.theme.Dimens
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/**
 * Main screen displaying a list of current news headlines.
 *
 * This screen is "dumb" and strictly reactive; it observes [HeadlinesState]
 * which already contains the calculated "isSaved" status for each article.
 */
@Composable
fun HeadlinesScreen(
    navController: NavController,
    viewModel: HeadlinesViewModel = hiltViewModel()
) {
    // Collect the unified UI state from the ViewModel with lifecycle awareness.
    // uiState now contains List<ArticleUiModel> where 'isSaved' is pre-calculated.
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when (val state = uiState) {
        is HeadlinesState.Loading -> {
            LoadingComponent()
        }

        is HeadlinesState.Error -> {
            ErrorComponent(message = state.message)
        }

        is HeadlinesState.Success -> {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(
                    items = state.articles,
                    key = { it.article.url } // Use unique URL as key for efficient list updates
                ) { uiModel ->
                    ArticleItem(
                        article = uiModel.article,
                        isSaved = uiModel.isSaved,
                        actions = ArticleActions(
                            onItemClick = { article ->
                                // Navigation requires encoding URLs to handle special characters like '/'
                                val encodedUrl = URLEncoder.encode(
                                    article.url,
                                    StandardCharsets.UTF_8.toString()
                                )
                                navController.navigate("webview/$encodedUrl")
                            },
                            onSaveClick = { article ->
                                // Logic check is based on the state provided by the ViewModel
                                if (uiModel.isSaved) {
                                    viewModel.deleteArticle(article)
                                } else {
                                    viewModel.saveArticle(article)
                                }
                            }
                        )
                    )
                }
            }
        }
    }
}

/**
 * Centered loading indicator displayed during data fetching.
 */
@Composable
private fun LoadingComponent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

/**
 * Centered error message displayed when a network or processing error occurs.
 */
@Composable
private fun ErrorComponent(message: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(Dimens.x4)
        )
    }
}
