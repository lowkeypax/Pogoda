package com.example.jokeapp

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.jokeapp.ui.screens.LocationSelectionScreen
import com.example.jokeapp.ui.screens.WeatherScreen

@Composable
fun WeatherApp() {
    val navController = rememberNavController()

    Surface(
        modifier = Modifier,
        color = MaterialTheme.colorScheme.background
    ) {
        WeatherNavHost(navController = navController)
    }
}

@Composable
fun WeatherNavHost(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = "location"
    ) {
        composable("location") {
            LocationSelectionScreen(navController = navController)
        }

        composable(
            route = "weather?cities={cities}&lats={lats}&lons={lons}&days={days}&dates={dates}&filter={filter}&region={region}",
            arguments = listOf(
                navArgument("cities") { type = NavType.StringType; defaultValue = "" },
                navArgument("lats") { type = NavType.StringType },
                navArgument("lons") { type = NavType.StringType },
                navArgument("days") { type = NavType.IntType; defaultValue = 7 },
                navArgument("dates") { type = NavType.StringType; defaultValue = "" },
                navArgument("filter") { type = NavType.StringType; nullable = true },
                navArgument("region") { type = NavType.StringType }

            )
        ) { backStackEntry ->
            val cities = backStackEntry.arguments?.getString("cities")?.split(",") ?: emptyList()
            val latsString = backStackEntry.arguments?.getString("lats") ?: ""
            val lonsString = backStackEntry.arguments?.getString("lons") ?: ""
            val latList = latsString.split(",")
            val lonList = lonsString.split(",")
            val days = backStackEntry.arguments?.getInt("days") ?: 16
            val dates = backStackEntry.arguments?.getString("dates")?.takeIf { it.isNotBlank() }
            val filterBy = backStackEntry.arguments?.getString("filter")
            val selectedRegion = backStackEntry.arguments?.getString("region") ?: ""

            WeatherScreen(
                cities = cities,
                latitude = latList,
                longitude = lonList,
                forecastDays = days,
                selectedDatesParam = dates,
                selectedRegion = selectedRegion,
                filterBy = filterBy
            )
        }
    }
}