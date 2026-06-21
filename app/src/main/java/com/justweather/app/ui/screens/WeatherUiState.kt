package com.justweather.app.ui.screens

import com.justweather.app.data.model.WeatherSnapshot

enum class LoadState { LOADING, SUCCESS, EMPTY, ERROR }

data class WeatherUiState(
    val query: String = "",
    val loadState: LoadState = LoadState.LOADING,
    val forecast: WeatherSnapshot? = null,
    val message: String? = null,
    val isFromCache: Boolean = false,
    val isRefreshing: Boolean = false,
)
