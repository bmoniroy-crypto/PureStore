package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.unwrapFirestoreError
import com.example.data.model.AppReview
import com.example.data.model.DownloadState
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

sealed interface DetailsUiState {
    data object Loading : DetailsUiState
    data object NotFound : DetailsUiState
    data class Error(val message: String) : DetailsUiState
    data class Success(
        val app: PureApp,
        val reviews: List<AppReview>,
        val downloadState: DownloadState,
        val isOwner: Boolean
    ) : DetailsUiState {
        val averageRating: Double?
            get() = if (reviews.isEmpty()) null else reviews.map { it.rating }.average()
    }
}

class DetailsViewModel(
    private val appId: String,
    private val currentUserId: String,
    private val repository: AppRepository
) : ViewModel() {

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    val uiState: StateFlow<DetailsUiState> = combine(
        repository.observeApps(),
        repository.observeReviews(appId),
        repository.downloadStates
    ) { apps, reviews, downloads ->
        val app = apps.firstOrNull { it.id == appId }
        if (app == null) {
            DetailsUiState.NotFound
        } else {
            DetailsUiState.Success(
                app = app,
                reviews = reviews,
                downloadState = downloads[appId] ?: DownloadState.Idle,
                isOwner = app.ownerId == currentUserId
            )
        }
    }
        .map<DetailsUiState, DetailsUiState> { it }
        .catch { error ->
            val firestoreError = error.unwrapFirestoreError() as? FirebaseFirestoreException
            if (firestoreError == null && error is CancellationException) throw error
            emit(DetailsUiState.Error((firestoreError ?: error).message ?: "Unable to load app details"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DetailsUiState.Loading
        )

    fun onDownloadClicked() {
        val current = (uiState.value as? DetailsUiState.Success)?.downloadState
        when (current) {
            is DownloadState.Downloading, DownloadState.Verifying -> repository.cancelOrResetDownload(appId)
            DownloadState.Installed -> Unit
            else -> repository.startDownload(appId)
        }
    }

    fun onResetDownload() {
        repository.cancelOrResetDownload(appId)
    }

    fun submitReview(author: String, rating: Int, comment: String) {
        viewModelScope.launch {
            repository.addReview(appId, author, rating, comment)
                .onSuccess { _actionMessage.value = "Your review was published." }
                .onFailure { _actionMessage.value = it.message ?: "Could not publish review." }
        }
    }

    fun deleteReview(reviewId: String) {
        viewModelScope.launch {
            repository.deleteReview(appId, reviewId)
                .onSuccess { _actionMessage.value = "Review removed." }
                .onFailure { _actionMessage.value = it.message ?: "Could not remove review." }
        }
    }

    fun deleteApp(onDeleted: () -> Unit) {
        viewModelScope.launch {
            repository.deleteApp(appId)
                .onSuccess { onDeleted() }
                .onFailure { _actionMessage.value = it.message ?: "Could not remove listing." }
        }
    }

    fun clearActionMessage() {
        _actionMessage.value = null
    }
}
