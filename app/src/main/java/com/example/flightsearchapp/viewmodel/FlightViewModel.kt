package com.example.flightsearchapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.flightsearchapp.data.Airport
import com.example.flightsearchapp.data.FlightRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FlightViewModel(
    private val repository: FlightRepository
) : ViewModel() {

    private val _searchText = MutableStateFlow("")
    val searchText: StateFlow<String> = _searchText.asStateFlow()

    private val _selectedAirport = MutableStateFlow<Airport?>(null)
    val selectedAirport: StateFlow<Airport?> = _selectedAirport.asStateFlow()

    val suggestions: StateFlow<List<Airport>> =
        searchText
            .flatMapLatest { query ->
                if (query.isBlank()) {
                    flowOf(emptyList())
                } else {
                    repository.searchAirports(query)
                }
            }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                emptyList()
            )

    val destinations: StateFlow<List<Airport>> =
        selectedAirport
            .flatMapLatest { airport ->
                if (airport == null) {
                    flowOf(emptyList())
                } else {
                    repository.getDestinations(airport.iataCode)
                }
            }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                emptyList()
            )

    val favorites =
        repository.getFavorites()
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                emptyList()
            )

    init {
        viewModelScope.launch {
            repository.savedSearchText.collect { savedText ->
                _searchText.value = savedText
            }
        }
    }

    fun onSearchTextChange(text: String) {
        _searchText.value = text

        viewModelScope.launch {
            repository.saveSearchText(text)
        }

        if (text.isBlank()) {
            _selectedAirport.value = null
        }
    }

    fun selectAirport(airport: Airport) {
        _selectedAirport.value = airport
        onSearchTextChange("${airport.iataCode} - ${airport.name}")
    }

    fun isFavorite(departureCode: String, destinationCode: String) =
        repository.isFavorite(departureCode, destinationCode)

    fun toggleFavorite(
        departureCode: String,
        destinationCode: String,
        isFavorite: Boolean
    ) {
        viewModelScope.launch {
            if (isFavorite) {
                repository.removeFavorite(departureCode, destinationCode)
            } else {
                repository.addFavorite(departureCode, destinationCode)
            }
        }
    }
}