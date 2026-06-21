package com.example.jokeapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.jokeapp.WeatherMultiState
import com.example.jokeapp.WeatherViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreen(
    cities: List<String>,
    latitude: List<String>,
    longitude: List<String>,
    forecastDays: Int,
    selectedDatesParam: String?,
    filterBy: String?,
    selectedRegion: String,
    viewModel: WeatherViewModel = viewModel()
) {
    val state by viewModel.weatherState.collectAsState()

    // Load weather when screen is launched
    LaunchedEffect(latitude, longitude, forecastDays) {
        if (latitude.size == longitude.size && latitude.isNotEmpty()) {
            viewModel.loadWeatherForCities(cities, latitude, longitude, forecastDays)
        }
    }

    val selectedDates = remember {
        mutableStateListOf<String>().apply {
            selectedDatesParam
                ?.split(",")
                ?.filter { it.isNotBlank() }
                ?.let { addAll(it) }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Weather Forecast") })
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            when (val currentState = state) {
                is WeatherMultiState.Loading -> {
                    CircularProgressIndicator()
                }

                is WeatherMultiState.Success -> {

                    val dataList = currentState.data.toMutableList()  // List<Pair<String, WeatherApiResponse>>

                    val sortedData = if (filterBy != null) {
                        val validFilter = filterBy in listOf(
                            "minMeanTemp", "maxMeanTemp",
                            "mostPrecipitation", "leastPrecipitation",
                            "mostCloudCover", "leastCloudCover"
                        )

                        if (!validFilter) {
                            dataList // fallback: no sorting
                        } else {
                            val sorted = dataList.sortedBy { (_, data) ->
                                val indices = if (selectedDates.isEmpty()) {
                                    data.daily.time.indices
                                } else {
                                    data.daily.time.withIndex()
                                        .filter { it.value in selectedDates }
                                        .map { it.index }
                                }

                                val values = when (filterBy) {
                                    "minMeanTemp", "maxMeanTemp" ->
                                        indices.map { (data.daily.temperatureMin[it] + data.daily.temperatureMax[it]) / 2 }
                                    "mostPrecipitation", "leastPrecipitation" ->
                                        indices.map { data.daily.precipitationProbabilityMax[it].toDouble() }
                                    "mostCloudCover", "leastCloudCover" ->
                                        indices.map { data.daily.cloudCoverMean[it].toDouble() }
                                    else -> emptyList()
                                }

                                values.average()
                            }

                            when (filterBy) {
                                "leastPrecipitation", "leastCloudCover", "minMeanTemp" -> sorted
                                "mostPrecipitation", "mostCloudCover", "maxMeanTemp" -> sorted.reversed()
                                else -> dataList // redundant fallback just in case
                            }
                        }
                    } else {
                        dataList // No sorting if no filter
                    }


                    // The "best" city is the first one after sorting
                    val bestCityName = sortedData.firstOrNull()?.first

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(24.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        sortedData.forEach { (cityName, data) ->
                            item {
                                // Highlight best city card with different background color or bold text
                                val isBestCity = cityName == bestCityName
                                Text(
                                    text = "🌆 $cityName (${data.latitude}, ${data.longitude})",
                                    style = if (isBestCity)
                                        MaterialTheme.typography.titleMedium.copy(color = MaterialTheme.colorScheme.primary)
                                    else MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }

                            val indices = if (selectedDates.isEmpty()) {
                                data.daily.time.indices.toList()
                            } else {
                                data.daily.time.withIndex()
                                    .filter { it.value in selectedDates }
                                    .map { it.index }
                            }

                            items(indices) { index ->
                                WeatherDayCard(
                                    date = data.daily.time[index],
                                    maxTemp = data.daily.temperatureMax[index],
                                    minTemp = data.daily.temperatureMin[index],
                                    precipitation = data.daily.precipitationProbabilityMax[index],
                                    cloudCover = data.daily.cloudCoverMean[index],
                                    highlight = (cityName == bestCityName)  // pass highlight flag
                                )
                            }

                            item {
                                Divider(modifier = Modifier.padding(vertical = 8.dp))
                            }
                        }
                    }
                }

                is WeatherMultiState.Error -> {
                    Text(
                        "Error: ${currentState.message}",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
fun WeatherDayCard(
    date: String,
    maxTemp: Double,
    minTemp: Double,
    precipitation: Int,
    cloudCover: Int,
    highlight: Boolean = false  // new param
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (highlight) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("📅 $date", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text("🌡️ Max Temp: $maxTemp°C")
            Text("🌡️ Min Temp: $minTemp°C")
            Text("🌧️ Precipitation: $precipitation%")
            Text("☁️ Cloud Cover: $cloudCover%")
        }
    }
}
