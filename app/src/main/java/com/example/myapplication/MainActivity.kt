package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.ui.screens.AddCityScreen
import com.example.myapplication.ui.screens.CityListScreen
import com.example.myapplication.ui.screens.WeatherDetailScreen
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.viewmodel.WeatherViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                WeatherApp()
            }
        }
    }
}

@Composable
fun WeatherApp(viewModel: WeatherViewModel = viewModel()) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsState()

    NavHost(navController = navController, startDestination = "cityList") {
        composable("cityList") {
            CityListScreen(
                cities = uiState.savedCities,
                cityWeather = uiState.cityWeather,
                onCityClick = { city ->
                    viewModel.selectCity(city)
                    navController.navigate("weatherDetail")
                },
                onAddClick = {
                    navController.navigate("addCity")
                },
                onDeleteClick = { city ->
                    viewModel.removeCity(city)
                },
                onMoveCity = { fromIndex, toIndex ->
                    viewModel.moveCity(fromIndex, toIndex)
                }
            )
        }

        composable("addCity") {
            AddCityScreen(
                searchResults = uiState.searchResults,
                isLoading = uiState.isLoading,
                error = uiState.error,
                onSearch = { query ->
                    viewModel.searchCities(query)
                },
                onCitySelect = { city ->
                    viewModel.addCity(city)
                    navController.popBackStack()
                },
                onBack = {
                    viewModel.clearSearchResults()
                    navController.popBackStack()
                }
            )
        }

        composable("weatherDetail") {
            val selectedCity = uiState.selectedCity
            if (selectedCity != null) {
                WeatherDetailScreen(
                    city = selectedCity,
                    weather = viewModel.getWeatherForCity(selectedCity),
                    onBack = {
                        viewModel.clearSelectedCity()
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}
