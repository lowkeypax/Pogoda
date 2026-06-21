package com.example.jokeapp.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import com.google.accompanist.flowlayout.FlowRow


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationSelectionScreen(navController: NavController) {
    val regions = mapOf(
        "Pomorze" to listOf(
            "Gdańsk" to Pair("54.3520", "18.6466"),
            "Kołobrzeg" to Pair("54.1750", "15.5833"),
            "Łeba" to Pair("54.7611", "17.5586"),
            "Ustka" to Pair("54.5800", "16.8600"),
            "Hel" to Pair("54.6081", "18.8000")
        ),
        "Polskie Góry" to listOf(
            "Zakopane" to Pair("49.2992", "19.9496"),
            "Karpacz" to Pair("50.7758", "15.7557"),
            "Szklarska Poręba" to Pair("50.8270", "15.5246"),
            "Wisła" to Pair("49.6520", "18.8612"),
            "Krynica-Zdrój" to Pair("49.4215", "20.9589")
        ),
        "Mazury" to listOf(
            "Giżycko" to Pair("54.0384", "21.7646"),
            "Mikołajki" to Pair("53.7997", "21.5797"),
            "Mrągowo" to Pair("53.8676", "21.3064"),
            "Ełk" to Pair("53.8280", "22.3640"),
            "Ruciane-Nida" to Pair("53.6432", "21.5378")
        )
    )


    var selectedRegion by remember { mutableStateOf<String?>(null) }
    val selectedLocations = remember { mutableStateListOf<Pair<String, Pair<String, String>>>() }
    val sortingOptions = listOf(
        "minTemp",
        "maxTemp",
        "mostPrecipitation",
        "leastPrecipitation",
        "mostCloudCover",
        "leastCloudCover"
    )
    var selectedSortingOption by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(selectedRegion) {
        selectedRegion?.let { region ->
            selectedLocations.clear()
            selectedLocations.addAll(regions[region] ?: emptyList())
        }
    }

    val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    val daysList = remember {
        val today = LocalDate.now()
        List(16) { i -> today.plusDays(i.toLong()).format(dateFormatter) }
    }
    val selectedDates = remember { mutableStateListOf<String>() }

    val scrollState = rememberScrollState()

    Scaffold(topBar = { TopAppBar(title = { Text("Select Region & Dates") }) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(padding)
                .padding(16.dp)
        ) {
            Text("Select Region", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))

            RegionDropdown(
                regions = regions.keys.toList(),
                selectedRegion = selectedRegion,
                onRegionSelected = {
                    selectedRegion = it
                    selectedLocations.clear()
                    selectedDates.clear()
                }
            )

            Spacer(Modifier.height(16.dp))

            if (selectedRegion != null) {
                Text("Select Locations in $selectedRegion", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                val locationsInRegion = regions[selectedRegion] ?: emptyList()

                FlowRow(
                    mainAxisSpacing = 8.dp,
                    crossAxisSpacing = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    locationsInRegion.forEach { location ->
                        val isSelected = location in selectedLocations
                        val canUnselect = selectedLocations.size > 2 || !isSelected

                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                if (isSelected && canUnselect) selectedLocations.remove(location)
                                else if (!isSelected) selectedLocations.add(location)
                            },
                            label = { Text(location.first) },
                            enabled = canUnselect || !isSelected
                        )
                    }
                }
                if (selectedLocations.size == 2) {
                    Text(
                        text = "You cannot select less than two cities.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            Text("Select Dates", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(7),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.height(220.dp)
            ) {
                items(daysList) { date ->
                    val isSelected = date in selectedDates
                    Card(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .clickable {
                                if (isSelected) selectedDates.remove(date) else selectedDates.add(date)
                            },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Text(
                                text = LocalDate.parse(date, dateFormatter).dayOfMonth.toString(),
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Text("Sort Cities By", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))

            FlowRow(
                mainAxisSpacing = 8.dp,
                crossAxisSpacing = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                sortingOptions.forEach { option ->
                    val isSelected = selectedSortingOption == option
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            selectedSortingOption = if (isSelected) null else option
                        },
                        label = {
                            Text(
                                when (option) {
                                    "minTemp" -> "Coldest"
                                    "maxTemp" -> "Hottest"
                                    "mostPrecipitation" -> "Rainy"
                                    "leastPrecipitation" -> "No Rain"
                                    "mostCloudCover" -> "Cloudy"
                                    "leastCloudCover" -> "Sunny"
                                    else -> option
                                }
                            )
                        }
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    if (selectedLocations.isEmpty()) return@Button
                    val latsParam = selectedLocations.joinToString(",") { it.second.first }
                    val lonsParam = selectedLocations.joinToString(",") { it.second.second }
                    val citiesParam = selectedLocations.joinToString(",") { it.first }
                    val datesParam = if (selectedDates.isEmpty()) "" else selectedDates.joinToString(",")
                    val encodedDates = java.net.URLEncoder.encode(datesParam, "UTF-8")
                    val filterParam = if (selectedSortingOption != null) "&filter=$selectedSortingOption" else ""
                    val region = selectedRegion ?: ""

                    navController.navigate(
                        "weather?cities=$citiesParam&lats=$latsParam&lons=$lonsParam&days=16&dates=$encodedDates$filterParam&region=$region"
                    )
                },
                enabled = selectedLocations.isNotEmpty()
            ) {
                Text("Show Forecast")
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegionDropdown(
    regions: List<String>,
    selectedRegion: String?,
    onRegionSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        TextField(
            value = selectedRegion ?: "",
            onValueChange = {},
            readOnly = true,
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
            label = { Text("Region") },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            colors = ExposedDropdownMenuDefaults.textFieldColors()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            regions.forEach { region ->
                DropdownMenuItem(
                    text = { Text(region) },
                    onClick = {
                        onRegionSelected(region)
                        expanded = false
                    }
                )
            }
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MultiSelectCityDropdownExposedWithChips(
    cities: List<Pair<String, Pair<String, String>>>,
    selectedCities: List<Pair<String, Pair<String, String>>>,
    onCitySelectedChange: (List<Pair<String, Pair<String, String>>>) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            readOnly = true,
            value = "", // Keep empty because we will show chips
            onValueChange = {},
            label = { Text("Cities") },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
        )

        // Show chips for selected cities below the TextField
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            mainAxisSpacing = 8.dp,
            crossAxisSpacing = 8.dp
        ) {
            selectedCities.forEach { city ->
                AssistChip(
                    onClick = {
                        // Allow removing city by clicking chip
                        onCitySelectedChange(selectedCities.filter { it != city })
                    },
                    label = { Text(city.first) },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Remove"
                        )
                    }
                )
            }
        }

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth()
        ) {
            cities.forEach { city ->
                val checked = selectedCities.contains(city)
                DropdownMenuItem(
                    onClick = {
                        val newSelection = selectedCities.toMutableList()
                        if (checked) newSelection.remove(city)
                        else newSelection.add(city)
                        onCitySelectedChange(newSelection)
                    },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = null
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(city.first)
                        }
                    }
                )
            }
        }
    }
}
