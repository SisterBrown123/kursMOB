package com.example.myapplication.ui.screens

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.myapplication.data.model.City
import com.example.myapplication.data.model.DayWeather
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CityListScreen(
    cities: List<City>,
    cityWeather: Map<String, List<DayWeather>>,
    onCityClick: (City) -> Unit,
    onAddClick: () -> Unit,
    onDeleteClick: (City) -> Unit,
    onMoveCity: (Int, Int) -> Unit
) {
    var draggedIndex by remember { mutableStateOf<Int?>(null) }
    var targetIndex by remember { mutableStateOf<Int?>(null) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    val itemHeights = remember { mutableStateMapOf<Int, Float>() }
    var dragStartY by remember { mutableFloatStateOf(0f) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Погода") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Icon(Icons.Default.Add, contentDescription = "Добавить город")
            }
        }
    ) { paddingValues ->
        if (cities.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Нет добавленных городов.\nНажмите + чтобы добавить.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(cities, key = { _, city -> "${city.name}_${city.country}" }) { index, city ->
                    val key = "${city.name}_${city.country}"
                    val weather = cityWeather[key]?.firstOrNull()
                    val isDragging = draggedIndex == index

                    val displacement = remember(draggedIndex, targetIndex, index) {
                        when {
                            draggedIndex == null -> 0f
                            index == draggedIndex -> 0f
                            targetIndex == null -> 0f
                            draggedIndex!! < targetIndex!! && index > draggedIndex!! && index <= targetIndex!! -> {
                                -(itemHeights[draggedIndex] ?: 0f) - 12f
                            }
                            draggedIndex!! > targetIndex!! && index < draggedIndex!! && index >= targetIndex!! -> {
                                (itemHeights[draggedIndex] ?: 0f) + 12f
                            }
                            else -> 0f
                        }
                    }

                    val animatedDisplacement by animateFloatAsState(
                        targetValue = displacement
                    )

                    val elevation by animateDpAsState(
                        targetValue = if (isDragging) 16.dp else 0.dp
                    )

                    Box(
                        modifier = Modifier
                            .zIndex(if (isDragging) 1f else 0f)
                            .offset {
                                IntOffset(
                                    0,
                                    if (isDragging) dragOffsetY.roundToInt() else animatedDisplacement.roundToInt()
                                )
                            }
                            .onGloballyPositioned { coordinates ->
                                itemHeights[index] = coordinates.size.height.toFloat()
                                if (draggedIndex == null) {
                                    dragStartY = coordinates.positionInParent().y
                                }
                            }
                            .shadow(elevation, shape = MaterialTheme.shapes.medium)
                            .pointerInput(index, cities.size) {
                                detectDragGesturesAfterLongPress(
                                    onDragStart = {
                                        draggedIndex = index
                                        targetIndex = index
                                        dragOffsetY = 0f
                                    },
                                    onDragEnd = {
                                        targetIndex?.let { target ->
                                            draggedIndex?.let { from ->
                                                if (target != from) {
                                                    onMoveCity(from, target)
                                                }
                                            }
                                        }
                                        draggedIndex = null
                                        targetIndex = null
                                        dragOffsetY = 0f
                                    },
                                    onDragCancel = {
                                        draggedIndex = null
                                        targetIndex = null
                                        dragOffsetY = 0f
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        dragOffsetY += dragAmount.y

                                        draggedIndex?.let { fromIndex ->
                                            val itemHeight = (itemHeights[fromIndex] ?: 80f) + 12f
                                            val dragDistance = dragOffsetY

                                            val newTarget = when {
                                                dragDistance > itemHeight / 2 -> {
                                                    val steps = ((dragDistance + itemHeight / 2) / itemHeight).toInt()
                                                    (fromIndex + steps).coerceAtMost(cities.size - 1)
                                                }
                                                dragDistance < -itemHeight / 2 -> {
                                                    val steps = ((-dragDistance + itemHeight / 2) / itemHeight).toInt()
                                                    (fromIndex - steps).coerceAtLeast(0)
                                                }
                                                else -> fromIndex
                                            }
                                            targetIndex = newTarget
                                        }
                                    }
                                )
                            }
                    ) {
                        CityCard(
                            city = city,
                            todayWeather = weather,
                            onClick = { onCityClick(city) },
                            onDeleteClick = { onDeleteClick(city) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CityCard(
    city: City,
    todayWeather: DayWeather?,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = city.localizedName(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = getCountryName(city.country),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (todayWeather != null) {
                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = "${todayWeather.temperatureMax.toInt()}°",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${todayWeather.temperatureMin.toInt()}°",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            IconButton(onClick = onDeleteClick) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Удалить",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

private fun getCountryName(code: String): String {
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
