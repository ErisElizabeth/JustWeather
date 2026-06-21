package com.justweather.app.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.justweather.app.data.repository.WeatherRepository
import com.justweather.app.data.repository.WeatherResult
import com.justweather.app.domain.GetWeatherUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class WeatherViewModel(
    private val repository: WeatherRepository,
    private val getWeather: GetWeatherUseCase = GetWeatherUseCase(repository),
) : ViewModel() {
    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()
    private var requestJob: Job? = null

    init {
        viewModelScope.launch {
            val savedQuery = repository.savedLocation.first().orEmpty()
            val cached = repository.cachedForecast()
            if (cached != null) {
                val query = savedQuery.ifBlank { cached.searchQuery }
                _uiState.value = WeatherUiState(
                    query = query,
                    loadState = LoadState.SUCCESS,
                    forecast = cached,
                    isFromCache = true,
                )
                if (query.isNotBlank()) refresh(query, showFullLoading = false)
            } else if (savedQuery.isBlank()) {
                _uiState.value = WeatherUiState(loadState = LoadState.EMPTY)
            } else {
                refresh(savedQuery, showFullLoading = true)
            }
        }
    }

    fun updateQuery(query: String) {
        _uiState.update { it.copy(query = query, message = null) }
    }

    fun submitLocation() = refresh(_uiState.value.query, showFullLoading = true)

    fun retry() = refresh(_uiState.value.query, showFullLoading = _uiState.value.forecast == null)

    private fun refresh(query: String, showFullLoading: Boolean) {
        requestJob?.cancel()
        requestJob = viewModelScope.launch {
            if (query.isBlank()) {
                _uiState.update {
                    it.copy(
                        loadState = LoadState.ERROR,
                        message = "Enter a ZIP code or a city and state.",
                        isRefreshing = false,
                    )
                }
                return@launch
            }
            _uiState.update {
                it.copy(
                    loadState = if (showFullLoading) LoadState.LOADING else it.loadState,
                    message = null,
                    isRefreshing = !showFullLoading,
                )
            }
            when (val result = getWeather(query)) {
                is WeatherResult.Success -> _uiState.update {
                    it.copy(
                        query = if (result.isFromCache) it.query else result.forecast.searchQuery,
                        loadState = LoadState.SUCCESS,
                        forecast = result.forecast,
                        message = null,
                        isFromCache = result.isFromCache,
                        isRefreshing = false,
                    )
                }
                is WeatherResult.Error -> _uiState.update {
                    it.copy(
                        loadState = LoadState.ERROR,
                        message = result.message,
                        isFromCache = false,
                        isRefreshing = false,
                    )
                }
            }
        }
    }

    companion object {
        fun factory(repository: WeatherRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    WeatherViewModel(repository) as T
            }
    }
}
