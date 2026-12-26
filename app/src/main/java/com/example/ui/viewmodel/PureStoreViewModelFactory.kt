package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.data.repository.AppRepository

class PureStoreViewModelFactory(
    private val repository: AppRepository,
    private val currentUserId: String,
    private val appId: String? = null
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(DiscoveryViewModel::class.java) ->
                DiscoveryViewModel(repository) as T
            modelClass.isAssignableFrom(NewAppsViewModel::class.java) ->
                NewAppsViewModel(repository) as T
            modelClass.isAssignableFrom(DetailsViewModel::class.java) ->
                DetailsViewModel(
                    appId = requireNotNull(appId) { "appId required for DetailsViewModel" },
                    currentUserId = currentUserId,
                    repository = repository
                ) as T
            modelClass.isAssignableFrom(SearchViewModel::class.java) ->
                SearchViewModel(repository) as T
            modelClass.isAssignableFrom(SubmitAppViewModel::class.java) ->
                SubmitAppViewModel(repository) as T
            modelClass.isAssignableFrom(ManifestoViewModel::class.java) ->
                ManifestoViewModel(currentUserId, repository) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
