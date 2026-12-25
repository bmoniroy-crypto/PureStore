package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.data.model.AppCategory
import com.example.data.model.PureApp
import com.example.data.model.SubmissionRequest
import com.example.data.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SubmitAppUiState(
    val appName: String = "",
    val developerName: String = "",
    val repoOrApkUrl: String = "",
    val selectedCategory: AppCategory = AppCategory.UTILITIES,
    val description: String = "",
    val isOpenSource: Boolean = true,
    val pledgeHumanCode: Boolean = false,
    val pledgeNoAiArt: Boolean = false,
    val pledgeHumanAudio: Boolean = false,
    val pledgeCommunityAudit: Boolean = false,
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
        get() = appName.trim().length >= 2 &&
            developerName.trim().length >= 2 &&
            isUrlValid &&
            description.trim().length >= 20

    val canSubmit: Boolean
        get() = areFieldsValid && allDeclarationsSigned
}

class SubmitAppViewModel(
    private val repository: AppRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SubmitAppUiState())
    val uiState: StateFlow<SubmitAppUiState> = _uiState.asStateFlow()

    fun updateAppName(value: String) {
        _uiState.update { it.copy(appName = value) }
    }

    fun updateDeveloperName(value: String) {
        _uiState.update { it.copy(developerName = value) }
    }

    fun updateRepoOrApkUrl(value: String) {
        _uiState.update { it.copy(repoOrApkUrl = value) }
    }

    fun updateCategory(category: AppCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun updateDescription(value: String) {
        _uiState.update { it.copy(description = value) }
    }

    fun updateOpenSource(value: Boolean) {
        _uiState.update { it.copy(isOpenSource = value) }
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

        val created = repository.submitApp(
            SubmissionRequest(
                appName = current.appName,
                developerName = current.developerName,
                repoOrApkUrl = current.repoOrApkUrl,
                category = current.selectedCategory,
                description = current.description,
                isOpenSource = current.isOpenSource
            )
        )

        _uiState.value = SubmitAppUiState(submittedApp = created)
    }

    fun dismissSuccessBanner() {
        _uiState.update { it.copy(submittedApp = null) }
    }
}
