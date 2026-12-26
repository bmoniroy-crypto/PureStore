package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.unwrapFirestoreError
import com.example.data.model.AppCategory
import com.example.data.model.PureApp
import com.example.data.repository.AppRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

sealed interface DiscoveryUiState {
    data object Loading : DiscoveryUiState
    data class Error(val message: String) : DiscoveryUiState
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
        repository.observeApps(),
        selectedCategory
    ) { allApps, category ->
        val filtered = if (category == AppCategory.ALL) {
            allApps
        } else {
            allApps.filter { it.category == category }
        }
        val featured = allApps.firstOrNull { it.featured } ?: allApps.firstOrNull()
        DiscoveryUiState.Success(
            selectedCategory = category,
            featuredApp = featured,
            apps = filtered,
            totalVerifiedCount = allApps.size
        )
    }
        .map<DiscoveryUiState.Success, DiscoveryUiState> { it }
        .catch { error ->
            val firestoreError = error.unwrapFirestoreError() as? FirebaseFirestoreException
            if (firestoreError == null && error is CancellationException) throw error
            emit(DiscoveryUiState.Error((firestoreError ?: error).message ?: "Unable to load apps"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DiscoveryUiState.Loading
        )

    fun selectCategory(category: AppCategory) {
        selectedCategory.value = category
    }
}
