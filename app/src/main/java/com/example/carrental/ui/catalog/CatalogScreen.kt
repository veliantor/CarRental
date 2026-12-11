
package com.example.carrental.ui.catalog

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.carrental.domain.repository.CarRepository
import com.example.carrental.ui.author.AuthorActivity
import com.example.carrental.ui.components.CarCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    carRepository: CarRepository,
    onCarClick: (Long) -> Unit,
    onProfileClick: () -> Unit,
    onFilterClick: () -> Unit
) {
    val context = LocalContext.current

    val catalogViewModel: CatalogViewModel = viewModel(
        factory = CatalogViewModelFactory(carRepository)
    )

    val state by catalogViewModel.uiState.collectAsState()
    var showFilters by remember { mutableStateOf(false) }

    if (showFilters) {
        FilterSheet(
            state = state,
            onToggleBrand = catalogViewModel::toggleBrand,
            onToggleDrive = catalogViewModel::toggleDriveType,
            onToggleColor = catalogViewModel::toggleColor,
            onYearFromChange = catalogViewModel::updateYearFrom,
            onYearToChange = catalogViewModel::updateYearTo,
            onPriceFromChange = catalogViewModel::updatePriceFrom,
            onPriceToChange = catalogViewModel::updatePriceTo,
            onSortChange = catalogViewModel::updateSortField,
            onAscendingChange = catalogViewModel::updateAscending,
            onApply = {
                if (catalogViewModel.applyFilters()) {
                    showFilters = false
                }
            },
            onReset = {
                catalogViewModel.resetFilters()
            },
            onDismiss = {
                showFilters = false
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("CarRental")
                },
                actions = {
                    // Информация об авторе
                    IconButton(
                        onClick = {
                            context.startActivity(
                                Intent(context, AuthorActivity::class.java)
                            )
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Об авторе"
                        )
                    }

                    // Фильтры
                    IconButton(onClick = { showFilters = true }) {
                        BadgedBox(
                            badge = {
                                if (state.activeFiltersCount > 0) {
                                    Badge {
                                        Text(state.activeFiltersCount.toString())
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.FilterList,
                                contentDescription = "Фильтры"
                            )
                        }
                    }

                    // Профиль
                    IconButton(onClick = onProfileClick) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "Профиль"
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = catalogViewModel::updateSearchQuery,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                label = {
                    Text("Поиск автомобиля")
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null
                    )
                },
                singleLine = true
            )

            when {
                state.isLoading -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                state.cars.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Ничего не найдено",
                            style = MaterialTheme.typography.titleMedium
                        )

                        TextButton(
                            onClick = catalogViewModel::resetEverything
                        ) {
                            Text("Сбросить фильтры")
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            horizontal = 16.dp,
                            vertical = 12.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(
                            items = state.cars,
                            key = { it.id }
                        ) { car ->
                            CarCard(
                                car = car,
                                onClick = {
                                    onCarClick(car.id)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
