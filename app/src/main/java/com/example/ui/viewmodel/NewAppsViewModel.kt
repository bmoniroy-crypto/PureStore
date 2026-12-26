package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.unwrapFirestoreError
import com.example.data.model.PureApp
import com.example.data.repository.AppRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

sealed interface NewAppsUiState {
    data object Loading : NewAppsUiState
    data class Error(val message: String) : NewAppsUiState
    data class Success(val apps: List<PureApp>) : NewAppsUiState
}

class NewAppsViewModel(
    repository: AppRepository
) : ViewModel() {

    val uiState: StateFlow<NewAppsUiState> = repository.observeApps()
        .map<List<PureApp>, NewAppsUiState> { NewAppsUiState.Success(it) }
        .catch { error ->
            val firestoreError = error.unwrapFirestoreError() as? FirebaseFirestoreException
            if (firestoreError == null && error is CancellationException) throw error
            emit(NewAppsUiState.Error((firestoreError ?: error).message ?: "Unable to load new apps"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = NewAppsUiState.Loading
        )
}
