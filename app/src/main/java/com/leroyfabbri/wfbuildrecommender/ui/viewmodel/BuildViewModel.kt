package com.leroyfabbri.wfbuildrecommender.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.leroyfabbri.wfbuildrecommender.data.local.Build
import com.leroyfabbri.wfbuildrecommender.data.local.BuildWithMods
import com.leroyfabbri.wfbuildrecommender.data.local.Mod
import com.leroyfabbri.wfbuildrecommender.data.repository.BuildRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BuildViewModel(private val repository: BuildRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _showFavoritesOnly = MutableStateFlow(false)
    val showFavoritesOnly: StateFlow<Boolean> = _showFavoritesOnly

    val builds: StateFlow<List<BuildWithMods>> =
        combine(_searchQuery, _showFavoritesOnly) { query, favoritesOnly ->
            query to favoritesOnly
        }.flatMapLatest { (query, favoritesOnly) ->
            when {
                favoritesOnly -> repository.getFavoriteBuilds()
                else -> repository.searchBuilds(query)
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allMods: StateFlow<List<Mod>> = repository.getAllMods()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun toggleFavoritesOnly() {
        _showFavoritesOnly.value = !_showFavoritesOnly.value
    }

    fun toggleFavorite(build: Build) = viewModelScope.launch {
        repository.setFavorite(build.id, !build.isFavorite)
    }

    fun deleteBuild(build: Build) = viewModelScope.launch {
        repository.deleteBuild(build)
    }

    fun saveBuild(build: Build, equippedModIds: Set<Int>, onSaved: (Int) -> Unit = {}) =
        viewModelScope.launch {
            val id = repository.saveBuild(build, equippedModIds)
            onSaved(id.toInt())
        }

    fun buildDetailFlow(buildId: Int) = repository.getBuild(buildId)

    class Factory(private val repository: BuildRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(BuildViewModel::class.java)) {
                return BuildViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
