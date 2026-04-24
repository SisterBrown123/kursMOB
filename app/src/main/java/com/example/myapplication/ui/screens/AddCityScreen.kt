package com.example.myapplication.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.model.City

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCityScreen(
    searchResults: List<City>,
    isLoading: Boolean,
    error: String?,
    onSearch: (String) -> Unit,
    onCitySelect: (City) -> Unit,
    onBack: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Добавить город") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Название города") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                trailingIcon = {
                    IconButton(
                        onClick = { onSearch(searchQuery) },
                        enabled = searchQuery.isNotBlank()
                    ) {
                        Icon(Icons.Default.Search, contentDescription = "Поиск")
                    }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            error?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(searchResults) { city ->
                    SearchResultItem(
                        city = city,
                        onClick = { onCitySelect(city) }
                    )
                }
            }
        }
    }
}

@Composable
fun SearchResultItem(
    city: City,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = city.localizedName(),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = getCountryNameForSearch(city.country),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            city.population?.let { pop ->
                Text(
                    text = formatPopulation(pop),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun getCountryNameForSearch(code: String): String {
    return when (code.uppercase()) {
        "RU" -> "Россия"
        "US" -> "США"
        "GB" -> "Великобритания"
        "DE" -> "Германия"
        "FR" -> "Франция"
        "IT" -> "Италия"
        "ES" -> "Испания"
        "CN" -> "Китай"
        "JP" -> "Япония"
        "KR" -> "Южная Корея"
        "UA" -> "Украина"
        "BY" -> "Беларусь"
        "KZ" -> "Казахстан"
        "UZ" -> "Узбекистан"
        "PL" -> "Польша"
        "TR" -> "Турция"
        else -> code
    }
}

private fun formatPopulation(population: Long): String {
    return when {
        population >= 1_000_000 -> "${population / 1_000_000} млн"
        population >= 1_000 -> "${population / 1_000} тыс"
        else -> population.toString()
    }
}
