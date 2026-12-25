package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AppReport
import com.example.data.model.PureApp
import com.example.data.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class ManifestoUiState(
    val apps: List<PureApp> = emptyList(),
    val reports: List<AppReport> = emptyList(),
    val latestReport: AppReport? = null
)

class ManifestoViewModel(
    private val repository: AppRepository
) : ViewModel() {

    private val latestReport = MutableStateFlow<AppReport?>(null)

    val uiState: StateFlow<ManifestoUiState> = combine(
        repository.apps,
        repository.reports,
        latestReport
    ) { apps, reports, latest ->
        ManifestoUiState(
            apps = apps,
            reports = reports,
            latestReport = latest
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ManifestoUiState()
    )

    fun submitReport(appId: String, appName: String, reason: String, details: String) {
        val created = repository.submitReport(appId, appName, reason, details)
        latestReport.value = created
    }

    fun clearLatestReport() {
        latestReport.value = null
    }
}
