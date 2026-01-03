package com.example.headlinesapp.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

// Singleton instance of DataStore
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "sources_prefs")

/**
 * Manages user preferences for news sources using Jetpack DataStore.
 * Persists a set of unique source IDs/Names.
 */
@Singleton
class SourcesPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private object Keys {
        val SELECTED_SOURCES = stringSetPreferencesKey("selected_sources")
    }

    /**
     * Emits the current set of selected source identifiers.
     */
    val selectedSourcesFlow: Flow<Set<String>> =
        context.dataStore.data.map { prefs ->
            prefs[Keys.SELECTED_SOURCES] ?: emptySet()
        }

    /**
     * Adds or removes a source ID from the user's preferences.
     */
    suspend fun updateSource(sourceId: String, selected: Boolean) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.SELECTED_SOURCES] ?: emptySet()
            prefs[Keys.SELECTED_SOURCES] =
                if (selected) current + sourceId else current - sourceId
        }
    }
}
