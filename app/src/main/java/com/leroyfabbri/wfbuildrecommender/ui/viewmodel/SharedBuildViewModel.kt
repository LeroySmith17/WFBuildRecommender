package com.leroyfabbri.wfbuildrecommender.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.leroyfabbri.wfbuildrecommender.data.local.Build
import com.leroyfabbri.wfbuildrecommender.data.location.LocationHelper
import com.leroyfabbri.wfbuildrecommender.data.remote.GeocodingApi
import com.leroyfabbri.wfbuildrecommender.data.remote.SharedBuildEntry
import com.leroyfabbri.wfbuildrecommender.data.repository.SharedBuildRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class ShareState {
    data object Idle : ShareState()
    data object LocatingDevice : ShareState()
    data object ResolvingCountry : ShareState()
    data object Shared : ShareState()
    data class Error(val message: String) : ShareState()
}

class SharedBuildViewModel(
    private val repository: SharedBuildRepository,
    private val locationHelper: LocationHelper
) : ViewModel() {

    private val _shareState = MutableStateFlow<ShareState>(ShareState.Idle)
    val shareState: StateFlow<ShareState> = _shareState

    private val _countries = MutableStateFlow<List<String>>(emptyList())
    val countries: StateFlow<List<String>> = _countries

    private val _selectedCountry = MutableStateFlow<String?>(null)
    val selectedCountry: StateFlow<String?> = _selectedCountry

    private val _sharedBuilds = MutableStateFlow<List<SharedBuildEntry>>(emptyList())
    val sharedBuilds: StateFlow<List<SharedBuildEntry>> = _sharedBuilds

    fun shareBuild(build: Build, modNames: List<String>) {
        _shareState.value = ShareState.LocatingDevice
        viewModelScope.launch {
            val coordinates = locationHelper.getCurrentLocation()
            if (coordinates == null) {
                _shareState.value = ShareState.Error("Impossibile ottenere la posizione. Controlla che il GPS sia attivo.")
                return@launch
            }

            _shareState.value = ShareState.ResolvingCountry
            val country = GeocodingApi.reverseGeocodeCountry(coordinates.latitude, coordinates.longitude)
            if (country == null) {
                _shareState.value = ShareState.Error("Impossibile determinare la nazione dalla posizione (controlla la connessione).")
                return@launch
            }

            repository.shareBuild(
                SharedBuildEntry(
                    buildName = build.name,
                    targetCategory = build.targetCategory.name,
                    targetName = build.targetName,
                    modNames = modNames,
                    country = country,
                    sharedAt = System.currentTimeMillis()
                )
            )
            _shareState.value = ShareState.Shared
        }
    }

    fun resetShareState() {
        _shareState.value = ShareState.Idle
    }

    fun loadAvailableCountries() = viewModelScope.launch {
        _countries.value = repository.getAvailableCountries()
    }

    fun selectCountry(country: String) {
        _selectedCountry.value = country
        viewModelScope.launch {
            _sharedBuilds.value = repository.getSharedBuilds(country)
        }
    }

    class Factory(
        private val repository: SharedBuildRepository,
        private val locationHelper: LocationHelper
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(SharedBuildViewModel::class.java)) {
                return SharedBuildViewModel(repository, locationHelper) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
