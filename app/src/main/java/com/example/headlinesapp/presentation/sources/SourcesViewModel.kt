package com.example.headlinesapp.presentation.sources

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.headlinesapp.data.remote.Source
import com.example.headlinesapp.data.repository.HeadlinesRepository
import com.example.headlinesapp.data.local.datastore.SourcesPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SourcesViewModel @Inject constructor(
    private val repository: HeadlinesRepository,
    private val sourcesPreferences: SourcesPreferences
) : ViewModel() {

    private val _sources = MutableStateFlow<List<Source>>(emptyList())
    val sources = _sources.asStateFlow()

    // ✅ Keep this to observe selection changes reactively in the UI
    val selectedSources: StateFlow<Set<String>> =
        sourcesPreferences.selectedSourcesFlow
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptySet()
            )

    init {
        // Pull sources from existing cache in the repository
        _sources.value = repository.getSources()
    }

    fun onSourceToggled(source: Source, selected: Boolean) {
        viewModelScope.launch {
            val sourceId = source.id ?: source.name
            sourcesPreferences.updateSource(sourceId, selected)
        }
    }
}
