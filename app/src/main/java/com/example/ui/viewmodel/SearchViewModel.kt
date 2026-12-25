package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.PureApp
import com.example.data.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

data class SearchFilters(
    val query: String = "",
    val noAiCodeOnly: Boolean = false,
    val noAiArtOnly: Boolean = false,
    val openSourceOnly: Boolean = false
) {
    val hasActiveFilters: Boolean
        get() = query.isNotBlank() || noAiCodeOnly || noAiArtOnly || openSourceOnly
}

data class SearchUiState(
    val filters: SearchFilters = SearchFilters(),
    val results: List<PureApp> = emptyList(),
    val totalCount: Int = 0
)

class SearchViewModel(
    repository: AppRepository
) : ViewModel() {

    private val filters = MutableStateFlow(SearchFilters())

    val uiState: StateFlow<SearchUiState> = combine(
        repository.apps,
        filters
    ) { allApps, active ->
        val normalizedQuery = active.query.trim().lowercase()
        val matched = allApps.filter { app ->
            val matchesQuery = normalizedQuery.isEmpty() ||
                app.name.lowercase().contains(normalizedQuery) ||
                app.developerName.lowercase().contains(normalizedQuery) ||
                app.description.lowercase().contains(normalizedQuery) ||
                app.tagline.lowercase().contains(normalizedQuery) ||
                app.category.label.lowercase().contains(normalizedQuery)

            val matchesNoAiCode = !active.noAiCodeOnly || app.isNoAiCode
            val matchesNoAiArt = !active.noAiArtOnly || app.isNoAiArt
            val matchesOpenSource = !active.openSourceOnly || app.isOpenSource

            matchesQuery && matchesNoAiCode && matchesNoAiArt && matchesOpenSource
        }

        SearchUiState(
            filters = active,
            results = matched,
            totalCount = allApps.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SearchUiState()
    )

    fun updateQuery(query: String) {
        filters.update { it.copy(query = query) }
    }

    fun toggleNoAiCode() {
        filters.update { it.copy(noAiCodeOnly = !it.noAiCodeOnly) }
    }

    fun toggleNoAiArt() {
        filters.update { it.copy(noAiArtOnly = !it.noAiArtOnly) }
    }

    fun toggleOpenSource() {
        filters.update { it.copy(openSourceOnly = !it.openSourceOnly) }
    }

    fun resetFilters() {
        filters.value = SearchFilters()
    }
}
