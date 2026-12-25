package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.DownloadState
import com.example.data.model.PureApp
import com.example.data.repository.AppRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

sealed interface DetailsUiState {
    data object Loading : DetailsUiState
    data object NotFound : DetailsUiState
    data class Success(
        val app: PureApp,
        val downloadState: DownloadState
    ) : DetailsUiState
}

class DetailsViewModel(
    private val appId: String,
    private val repository: AppRepository
) : ViewModel() {

    val uiState: StateFlow<DetailsUiState> = combine(
        repository.apps,
        repository.downloadStates
    ) { apps, downloads ->
        val app = apps.firstOrNull { it.id == appId }
        if (app == null) {
            DetailsUiState.NotFound
        } else {
            DetailsUiState.Success(
                app = app,
                downloadState = downloads[appId] ?: DownloadState.Idle
            )
        }
    }.stateIn(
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
        repository.addReview(appId, author, rating, comment)
    }
}
