package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.data.repository.AppRepository

class PureStoreViewModelFactory(
    private val repository: AppRepository,
    private val appId: String? = null
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(DiscoveryViewModel::class.java) ->
                DiscoveryViewModel(repository) as T
            modelClass.isAssignableFrom(DetailsViewModel::class.java) ->
                DetailsViewModel(requireNotNull(appId) { "appId required for DetailsViewModel" }, repository) as T
            modelClass.isAssignableFrom(SearchViewModel::class.java) ->
                SearchViewModel(repository) as T
            modelClass.isAssignableFrom(SubmitAppViewModel::class.java) ->
                SubmitAppViewModel(repository) as T
            modelClass.isAssignableFrom(ManifestoViewModel::class.java) ->
                ManifestoViewModel(repository) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
