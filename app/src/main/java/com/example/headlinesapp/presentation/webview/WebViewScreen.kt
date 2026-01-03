package com.example.headlinesapp.presentation.webview

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.navigation.NavController
import com.multiplatform.webview.web.WebView
import com.multiplatform.webview.web.rememberWebViewState

/**
 * A screen that displays a full-screen WebView to read news articles.
 * Uses the Multiplatform WebView library to handle web content within a Compose UI.
 *
 * @param url The encoded URL of the article to be loaded.
 * @param title The title of the article (displayed in the top bar).
 * @param navController Controller used to handle the back-stack navigation.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WebViewScreen(
    url: String,
    title: String,
    navController: NavController
) {
    // Initialize the state for the multiplatform WebView with the provided URL
    val state = rememberWebViewState(url)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                // Reset window insets to allow the app bar to sit flush against the status bar
                windowInsets = WindowInsets(0, 0, 0, 0),
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Navigate Back"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        // Multiplatform WebView implementation
        WebView(
            state = state,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            onCreated = { webView ->
                // Enable JavaScript to ensure modern news sites render correctly
                webView.settings.javaScriptEnabled = true

                // Optional: Optimize for mobile performance
                webView.settings.domStorageEnabled = true
                webView.settings.loadWithOverviewMode = true
                webView.settings.useWideViewPort = true
            }
        )
    }
}
