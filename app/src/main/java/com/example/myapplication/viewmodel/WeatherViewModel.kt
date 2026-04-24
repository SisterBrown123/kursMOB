package com.example.myapplication.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.City
import com.example.myapplication.data.model.DayWeather
import com.example.myapplication.data.repository.WeatherRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class WeatherUiState(
    val savedCities: List<City> = emptyList(),
    val searchResults: List<City> = emptyList(),
    val cityWeather: Map<String, List<DayWeather>> = emptyMap(),
    val selectedCity: City? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

class WeatherViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WeatherRepository(application)

    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    init {
        initializeAndLoad()
    }

    private fun initializeAndLoad() {
        viewModelScope.launch {
            repository.initializeDefaultCities()
            loadSavedCities()
        }
    }

    private fun loadSavedCities() {
        viewModelScope.launch {
            repository.getSavedCities().collect { cities ->
                _uiState.value = _uiState.value.copy(savedCities = cities)
                cities.forEach { city ->
                    loadWeatherForCity(city)
                }
            }
        }
    }

    private fun loadWeatherForCity(city: City) {
        viewModelScope.launch {
            try {
                val weather = repository.getWeather(city.latitude, city.longitude)
                val key = "${city.name}_${city.country}"
                _uiState.value = _uiState.value.copy(
                    cityWeather = _uiState.value.cityWeather + (key to weather)
                )
            } catch (e: Exception) {
            }
        }
    }

    fun searchCities(query: String) {
        if (query.isBlank()) {
            _uiState.value = _uiState.value.copy(searchResults = emptyList())
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val results = repository.searchCities(query)
                _uiState.value = _uiState.value.copy(
                    searchResults = results,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Ошибка поиска: ${e.message}"
                )
            }
        }
    }

    fun addCity(city: City) {
        viewModelScope.launch {
            repository.saveCity(city)
            _uiState.value = _uiState.value.copy(searchResults = emptyList())
            loadWeatherForCity(city)
        }
    }

    fun removeCity(city: City) {
        viewModelScope.launch {
            repository.removeCity(city)
            val key = "${city.name}_${city.country}"
            _uiState.value = _uiState.value.copy(
                cityWeather = _uiState.value.cityWeather - key
            )
        }
    }

    fun selectCity(city: City) {
        _uiState.value = _uiState.value.copy(selectedCity = city)
    }

    fun clearSelectedCity() {
        _uiState.value = _uiState.value.copy(selectedCity = null)
    }

    fun clearSearchResults() {
        _uiState.value = _uiState.value.copy(searchResults = emptyList())
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun getWeatherForCity(city: City): List<DayWeather>? {
        val key = "${city.name}_${city.country}"
        return _uiState.value.cityWeather[key]
    }

    fun moveCity(fromIndex: Int, toIndex: Int) {
        val currentList = _uiState.value.savedCities.toMutableList()
        if (fromIndex in currentList.indices && toIndex in currentList.indices) {
            val item = currentList.removeAt(fromIndex)
            currentList.add(toIndex, item)
            _uiState.value = _uiState.value.copy(savedCities = currentList)
            viewModelScope.launch {
                repository.saveCitiesOrder(currentList)
            }
        }
    }
}
