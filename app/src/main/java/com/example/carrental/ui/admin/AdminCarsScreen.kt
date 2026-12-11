package com.example.carrental.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.carrental.domain.model.Car
import com.example.carrental.ui.components.CarPhoto
import java.text.NumberFormat
import java.util.Locale
import com.example.carrental.ui.navigation.Routes
import com.example.carrental.ui.admin.AdminBottomBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminCarsScreen(
    factory: AdminCarsViewModelFactory,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val viewModel: AdminCarsViewModel = viewModel(factory = factory)
    val state by viewModel.uiState.collectAsState()

    var selectedCar by remember { mutableStateOf<Car?>(null) }
    var showForm by remember { mutableStateOf(false) }
    var carToDeactivate by remember { mutableStateOf<Car?>(null) }

    if (showForm) {
        CarEditorScreen(
            car = selectedCar,
            brands = state.brands,
            viewModel = viewModel,
            onBack = {
                showForm = false
                selectedCar = null
            }
        )
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Автомобили") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Назад"
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            selectedCar = null
                            showForm = true
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Добавить автомобиль"
                        )
                    }
                }
            )
        },
        bottomBar = {
            AdminBottomBar(
                selectedRoute = Routes.ADMIN_CARS,
                onNavigate = onNavigate
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = "Всего автомобилей: ${state.cars.size}",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(vertical = 12.dp)
            )

            if (state.isLoading) {
                Text("Загрузка...")
            } else if (state.cars.isEmpty()) {
                Text("Автомобилей пока нет")
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.cars, key = { it.id }) { car ->
                        AdminCarItem(
                            car = car,
                            onEdit = {
                                selectedCar = car
                                showForm = true
                            },
                            onToggleActive = {
                                if (car.isActive) {
                                    carToDeactivate = car
                                } else {
                                    viewModel.setCarActive(car.id, true) {}
                                }
                            }
                        )
                    }
                }
            }
        }
    }


    carToDeactivate?.let { car ->
        AlertDialog(
            onDismissRequest = { carToDeactivate = null },
            title = { Text("Скрыть автомобиль?") },
            text = {
                Text(
                    "${car.fullName} перестанет отображаться в каталоге. " +
                            "Существующие записи об аренде сохранятся."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.setCarActive(car.id, false) {}
                        carToDeactivate = null
                    }
                ) {
                    Text("Скрыть")
                }
            },
            dismissButton = {
                TextButton(onClick = { carToDeactivate = null }) {
                    Text("Отмена")
                }
            }
        )
    }
}

@Composable
private fun AdminCarItem(
    car: Car,
    onEdit: () -> Unit,
    onToggleActive: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CarPhoto(
                photoPath = car.photoPath,
                contentDescription = car.fullName,
                height = 160.dp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        car.fullName,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        "${car.year} · ${
                            NumberFormat.getIntegerInstance(Locale("ru", "RU"))
                                .format(car.pricePerDay)
                        } ₽/день"
                    )
                    Text(
                        if (car.isActive) "Активен" else "Скрыт",
                        color = if (car.isActive) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.error
                        }
                    )
                }

                IconButton(onClick = onEdit) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Редактировать"
                    )
                }
            }

            OutlinedButton(
                onClick = onToggleActive,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (car.isActive) "Скрыть из каталога" else "Вернуть в каталог")
            }
        }
    }
}