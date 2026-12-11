package com.example.carrental.ui.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.carrental.domain.model.Car
import com.example.carrental.domain.model.DriveType
import com.example.carrental.domain.model.FuelType
import com.example.carrental.domain.model.Transmission
import com.example.carrental.domain.repository.CarRepository
import com.example.carrental.ui.components.CarPhoto
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CarDetailsScreen(
    carId: Long,
    carRepository: CarRepository,
    onBackClick: () -> Unit,
    onRentClick: (Long) -> Unit
) {
    val car by produceState<Car?>(initialValue = null, carId) {
        value = carRepository.getCarById(carId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Автомобиль") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Назад"
                        )
                    }
                }
            )
        }
    ) { padding ->
        if (car == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text("Автомобиль не найден")
            }
        } else {
            CarDetailsContent(
                car = car!!,
                modifier = Modifier.padding(padding),
                onRentClick = { onRentClick(carId) }
            )
        }
    }
}

@Composable
private fun CarDetailsContent(
    car: Car,
    modifier: Modifier = Modifier,
    onRentClick: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        CarPhoto(
            photoPath = car.photoPath,
            contentDescription = car.fullName,
            height = 230.dp
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = car.fullName,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "${formatCarPrice(car.pricePerDay)} ₽ / день",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                CarDetailRow("Год выпуска", car.year.toString())
                CarDetailRow("Цвет", car.color)
                CarDetailRow("Привод", driveName(car.driveType))
                CarDetailRow("Мощность", "${car.horsepower} л.с.")
                CarDetailRow("Коробка передач", transmissionName(car.transmission))
                CarDetailRow("Топливо", fuelName(car.fuelType))
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Описание",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = car.description.ifBlank { "Описание отсутствует." },
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onRentClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Арендовать")
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun CarDetailRow(
    title: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            fontWeight = FontWeight.Medium
        )
    }
}

private fun formatCarPrice(price: Long): String {
    return NumberFormat.getIntegerInstance(Locale("ru", "RU"))
        .format(price)
}

private fun driveName(type: DriveType): String = when (type) {
    DriveType.FWD -> "Передний"
    DriveType.RWD -> "Задний"
    DriveType.AWD -> "Полный"
}

private fun transmissionName(type: Transmission): String = when (type) {
    Transmission.AT -> "Автомат"
    Transmission.MT -> "Механика"
    Transmission.CVT -> "Вариатор"
    Transmission.ROBOT -> "Робот"
}

private fun fuelName(type: FuelType): String = when (type) {
    FuelType.PETROL -> "Бензин"
    FuelType.DIESEL -> "Дизель"
    FuelType.HYBRID -> "Гибрид"
    FuelType.ELECTRIC -> "Электричество"
}