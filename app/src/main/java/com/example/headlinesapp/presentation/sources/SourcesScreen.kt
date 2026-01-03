package com.example.headlinesapp.presentation.sources

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * Screen allowing users to filter news headlines by selecting specific news sources.
 * Settings are persisted via [SourcesViewModel] using DataStore.
 */
@Composable
fun SourcesScreen(
    modifier: Modifier = Modifier,
    viewModel: SourcesViewModel = hiltViewModel()
) {
    // Collect the list of available sources and the user's current selections
    // with lifecycle awareness to optimize battery and resource usage.
    val sources by viewModel.sources.collectAsStateWithLifecycle()
    val selectedSources by viewModel.selectedSources.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = modifier.fillMaxSize()
    ) {
        items(
            items = sources,
            // Use source ID as key to optimize list recomposition and scroll performance
            key = { it.id ?: it.name }
        ) { source ->
            // Determine if this specific source is in the user's selection set
            val sourceKey = source.id ?: source.name
            val isSelected = selectedSources.contains(sourceKey)

            SourceItem(
                source = source,
                isSelected = isSelected,
                onCheckedChange = { checked ->
                    // Persist the change via the ViewModel
                    viewModel.onSourceToggled(source, checked)
                }
            )
        }
    }
}
