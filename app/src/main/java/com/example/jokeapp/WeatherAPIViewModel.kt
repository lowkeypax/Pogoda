package com.example.jokeapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jokeapp.model.WeatherApiResponse
import com.example.jokeapp.retrofit.RetrofitInstance
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class WeatherMultiState {
    object Loading : WeatherMultiState()
    data class Success(val data: List<Pair<String, WeatherApiResponse>>) : WeatherMultiState()
    data class Error(val message: String) : WeatherMultiState()
}

class WeatherViewModel : ViewModel() {

    private val _weatherState = MutableStateFlow<WeatherMultiState>(WeatherMultiState.Loading)
    val weatherState: StateFlow<WeatherMultiState> = _weatherState

    fun loadWeatherForCities(
        cities: List<String>,
        latitudes: List<String>,
        longitudes: List<String>,
        forecastDays: Int = 16
    ) {
        _weatherState.value = WeatherMultiState.Loading

        viewModelScope.launch {
            try {
                val latParam = latitudes.joinToString(",")
                val lonParam = longitudes.joinToString(",")

                val response: List<WeatherApiResponse> = RetrofitInstance.api.getForecast(
                    latitudes = latParam,
                    longitudes = lonParam,
                    forecastDays = forecastDays
                )

                // Pair each city name with its response by index
                val dataWithNames = cities.zip(response)

                _weatherState.value = WeatherMultiState.Success(dataWithNames)
            } catch (e: Exception) {
                _weatherState.value = WeatherMultiState.Error(e.localizedMessage ?: "Unknown error")
            }
        }
    }

}