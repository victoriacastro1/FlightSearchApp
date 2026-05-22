package com.example.flightsearchapp.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "search_preferences")

class SearchPreferences(private val context: Context) {

    companion object {
        private val SEARCH_TEXT = stringPreferencesKey("search_text")
    }

    val searchText = context.dataStore.data.map { preferences ->
        preferences[SEARCH_TEXT] ?: ""
    }

    suspend fun saveSearchText(text: String) {
        context.dataStore.edit { preferences ->
            preferences[SEARCH_TEXT] = text
        }
    }
}