package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.unwrapFirestoreError
import com.example.data.model.AppReport
import com.example.data.model.PureApp
import com.example.data.repository.AppRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ManifestoUiState(
    val apps: List<PureApp> = emptyList(),
    val reports: List<AppReport> = emptyList(),
    val errorMessage: String? = null
)

class ManifestoViewModel(
    private val currentUserId: String,
    private val repository: AppRepository
) : ViewModel() {

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    val uiState: StateFlow<ManifestoUiState> = combine(
        repository.observeApps(),
        repository.observeReports(currentUserId)
    ) { apps, reports ->
        ManifestoUiState(
            apps = apps,
            reports = reports,
            errorMessage = null
        )
    }
        .map<ManifestoUiState, ManifestoUiState> { it }
        .catch { error ->
            val firestoreError = error.unwrapFirestoreError() as? FirebaseFirestoreException
            if (firestoreError == null && error is CancellationException) throw error
            emit(ManifestoUiState(errorMessage = (firestoreError ?: error).message ?: "Unable to load tickets"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ManifestoUiState()
        )

    fun submitReport(appId: String, appName: String, reason: String, details: String) {
        viewModelScope.launch {
            repository.submitReport(appId, appName, reason, details)
                .onSuccess { report ->
                    _toastMessage.value = "Report logged — Ticket ${report.ticketId}"
                }
                .onFailure { error ->
                    _toastMessage.value = error.message ?: "Unable to submit report."
                }
        }
    }

    fun clearToastMessage() {
        _toastMessage.value = null
    }
}
