package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AppCategory
import com.example.data.model.PureApp
import com.example.data.model.SubmissionRequest
import com.example.data.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SubmitAppUiState(
    val appName: String = "",
    val developerName: String = "",
    val repoOrApkUrl: String = "",
    val selectedCategory: AppCategory = AppCategory.UTILITIES,
    val description: String = "",
    val openSource: Boolean = true,
    val pledgeHumanCode: Boolean = false,
    val pledgeNoAiArt: Boolean = false,
    val pledgeHumanAudio: Boolean = false,
    val pledgeCommunityAudit: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val submittedApp: PureApp? = null,
    val showValidationErrors: Boolean = false
) {
    val isUrlValid: Boolean
        get() {
            val trimmed = repoOrApkUrl.trim()
            return trimmed.startsWith("https://") || trimmed.startsWith("http://")
        }

    val allDeclarationsSigned: Boolean
        get() = pledgeHumanCode && pledgeNoAiArt && pledgeHumanAudio && pledgeCommunityAudit

    val areFieldsValid: Boolean
        get() = appName.trim().length in 2..80 &&
            developerName.trim().length in 2..80 &&
            isUrlValid &&
            description.trim().length in 20..2000

    val canSubmit: Boolean
        get() = areFieldsValid && allDeclarationsSigned && !isSubmitting
}

class SubmitAppViewModel(
    private val repository: AppRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SubmitAppUiState())
    val uiState: StateFlow<SubmitAppUiState> = _uiState.asStateFlow()

    fun updateAppName(value: String) {
        _uiState.update { it.copy(appName = value.take(80), errorMessage = null) }
    }

    fun updateDeveloperName(value: String) {
        _uiState.update { it.copy(developerName = value.take(80), errorMessage = null) }
    }

    fun updateRepoOrApkUrl(value: String) {
        _uiState.update { it.copy(repoOrApkUrl = value.take(500), errorMessage = null) }
    }

    fun updateCategory(category: AppCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun updateDescription(value: String) {
        _uiState.update { it.copy(description = value.take(2000), errorMessage = null) }
    }

    fun updateOpenSource(value: Boolean) {
        _uiState.update { it.copy(openSource = value) }
    }

    fun togglePledgeHumanCode(value: Boolean) {
        _uiState.update { it.copy(pledgeHumanCode = value) }
    }

    fun togglePledgeNoAiArt(value: Boolean) {
        _uiState.update { it.copy(pledgeNoAiArt = value) }
    }

    fun togglePledgeHumanAudio(value: Boolean) {
        _uiState.update { it.copy(pledgeHumanAudio = value) }
    }

    fun togglePledgeCommunityAudit(value: Boolean) {
        _uiState.update { it.copy(pledgeCommunityAudit = value) }
    }

    fun submit() {
        val current = _uiState.value
        if (!current.canSubmit) {
            _uiState.update { it.copy(showValidationErrors = true) }
            return
        }

        _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
        viewModelScope.launch {
            repository.submitApp(
                SubmissionRequest(
                    appName = current.appName,
                    developerName = current.developerName,
                    repoOrApkUrl = current.repoOrApkUrl,
                    category = current.selectedCategory,
                    description = current.description,
                    openSource = current.openSource
                )
            )
                .onSuccess { created ->
                    _uiState.value = SubmitAppUiState(submittedApp = created)
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = error.message ?: "Unable to submit app to PureStore."
                        )
                    }
                }
        }
    }

    fun dismissSuccessBanner() {
        _uiState.update { it.copy(submittedApp = null) }
    }
}
