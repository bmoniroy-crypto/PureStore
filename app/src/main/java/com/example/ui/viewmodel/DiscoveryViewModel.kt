package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AppCategory
import com.example.data.model.PureApp
import com.example.data.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

sealed interface DiscoveryUiState {
    data object Loading : DiscoveryUiState
    data class Success(
        val selectedCategory: AppCategory,
        val featuredApp: PureApp?,
        val apps: List<PureApp>,
        val totalVerifiedCount: Int
    ) : DiscoveryUiState
}

class DiscoveryViewModel(
    repository: AppRepository
) : ViewModel() {

    private val selectedCategory = MutableStateFlow(AppCategory.ALL)

    val uiState: StateFlow<DiscoveryUiState> = combine(
        repository.apps,
        selectedCategory
    ) { allApps, category ->
        val filtered = if (category == AppCategory.ALL) {
            allApps
        } else {
            allApps.filter { it.category == category }
        }
        val featured = allApps.firstOrNull { it.isFeatured } ?: allApps.firstOrNull()
        DiscoveryUiState.Success(
            selectedCategory = category,
            featuredApp = featured,
            apps = filtered,
            totalVerifiedCount = allApps.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DiscoveryUiState.Loading
    )

    fun selectCategory(category: AppCategory) {
        selectedCategory.value = category
    }
}
