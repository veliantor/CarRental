package com.example.carrental.ui.admin

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.carrental.data.local.entity.BrandEntity
import com.example.carrental.domain.model.Car
import com.example.carrental.domain.model.DriveType
import com.example.carrental.domain.model.FuelType
import com.example.carrental.domain.model.Transmission
import com.example.carrental.ui.components.CarPhoto
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CarEditorScreen(
    car: Car?,
    brands: List<BrandEntity>,
    viewModel: AdminCarsViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    var brandId by remember(car?.id, brands) {
        mutableStateOf(car?.brandId ?: brands.firstOrNull()?.id ?: 0L)
    }
    var model by remember(car?.id) { mutableStateOf(car?.model.orEmpty()) }
    var year by remember(car?.id) { mutableStateOf(car?.year?.toString() ?: "2024") }
    var color by remember(car?.id) { mutableStateOf(car?.color.orEmpty()) }
    var horsepower by remember(car?.id) {
        mutableStateOf(car?.horsepower?.toString() ?: "")
    }
    var price by remember(car?.id) {
        mutableStateOf(car?.pricePerDay?.toString() ?: "")
    }
    var description by remember(car?.id) {
        mutableStateOf(car?.description.orEmpty())
    }
    var photoPath by remember(car?.id) {
        mutableStateOf(car?.photoPath.orEmpty())
    }

    var driveType by remember(car?.id) {
        mutableStateOf(car?.driveType ?: DriveType.FWD)
    }
    var transmission by remember(car?.id) {
        mutableStateOf(car?.transmission ?: Transmission.AT)
    }
    var fuelType by remember(car?.id) {
        mutableStateOf(car?.fuelType ?: FuelType.PETROL)
    }

    var brandMenu by remember { mutableStateOf(false) }
    var driveMenu by remember { mutableStateOf(false) }
    var transmissionMenu by remember { mutableStateOf(false) }
    var fuelMenu by remember { mutableStateOf(false) }

    var brandName by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            photoPath = copyImageToApp(context, uri)
                ?: photoPath
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (car == null) "Новый автомобиль" else "Редактирование")
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Назад"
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (brands.isEmpty()) {
                Text("Сначала добавьте марку автомобиля")
            } else {
                OutlinedButton(
                    onClick = { brandMenu = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Марка: ${
                            brands.firstOrNull { it.id == brandId }?.name
                                ?: "Выберите марку"
                        }"
                    )
                }

                DropdownMenu(
                    expanded = brandMenu,
                    onDismissRequest = { brandMenu = false }
                ) {
                    brands.forEach { brand ->
                        DropdownMenuItem(
                            text = { Text(brand.name) },
                            onClick = {
                                brandId = brand.id
                                brandMenu = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = brandName,
                onValueChange = { brandName = it },
                label = { Text("Новая марка") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Button(
                onClick = {
                    viewModel.addBrand(brandName) { result ->
                        result.onSuccess { newId ->
                            brandId = newId
                            brandName = ""
                            error = null
                        }.onFailure {
                            error = it.message ?: "Не удалось добавить марку"
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Добавить марку")
            }

            OutlinedTextField(
                value = model,
                onValueChange = { model = it },
                label = { Text("Модель") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = year,
                onValueChange = { year = it.filter(Char::isDigit) },
                label = { Text("Год выпуска") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = color,
                onValueChange = { color = it },
                label = { Text("Цвет") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = horsepower,
                onValueChange = { horsepower = it.filter(Char::isDigit) },
                label = { Text("Мощность, л.с.") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = price,
                onValueChange = { price = it.filter(Char::isDigit) },
                label = { Text("Цена за день, ₽") },
                modifier = Modifier.fillMaxWidth()
            )

            EnumDropdown(
                title = "Привод",
                value = driveType,
                options = DriveType.entries.toList(),
                label = { driveName(it) },
                onSelect = { driveType = it }
            )

            EnumDropdown(
                title = "Коробка передач",
                value = transmission,
                options = Transmission.entries.toList(),
                label = { transmissionName(it) },
                onSelect = { transmission = it }
            )

            EnumDropdown(
                title = "Топливо",
                value = fuelType,
                options = FuelType.entries.toList(),
                label = { fuelName(it) },
                onSelect = { fuelType = it }
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Описание") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            Button(
                onClick = { imagePicker.launch("image/*") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Выбрать фотографию")
            }

            if (photoPath.isNotBlank()) {
                CarPhoto(
                    photoPath = photoPath,
                    contentDescription = "Фото автомобиля",
                    height = 200.dp
                )
            }

            error?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Button(
                enabled = !saving && brands.isNotEmpty(),
                onClick = {
                    val parsedYear = year.toIntOrNull()
                    val parsedHorsepower = horsepower.toIntOrNull()
                    val parsedPrice = price.toLongOrNull()

                    if (brandId <= 0L) {
                        error = "Выберите марку"
                    } else if (model.isBlank() || color.isBlank() ||
                        description.isBlank() || photoPath.isBlank()
                    ) {
                        error = "Заполните все поля и выберите фотографию"
                    } else if (parsedYear == null ||
                        parsedHorsepower == null ||
                        parsedPrice == null
                    ) {
                        error = "Проверьте числовые поля"
                    } else {
                        saving = true

                        val newCar = Car(
                            id = car?.id ?: 0L,
                            brandId = brandId,
                            brandName = brands.firstOrNull {
                                it.id == brandId
                            }?.name.orEmpty(),
                            model = model.trim(),
                            year = parsedYear,
                            color = color.trim(),
                            driveType = driveType,
                            horsepower = parsedHorsepower,
                            transmission = transmission,
                            fuelType = fuelType,
                            pricePerDay = parsedPrice,
                            description = description.trim(),
                            photoPath = photoPath,
                            isActive = car?.isActive ?: true
                        )

                        viewModel.saveCar(
                            car = newCar,
                            isNew = car == null
                        ) { result ->
                            saving = false
                            result.onSuccess {
                                onBack()
                            }.onFailure {
                                error = it.message ?: "Не удалось сохранить автомобиль"
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (saving) "Сохранение..." else "Сохранить")
            }
        }
    }
}

@Composable
private fun <T> EnumDropdown(
    title: String,
    value: T,
    options: List<T>,
    label: (T) -> String,
    onSelect: (T) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("$title: ${label(value)}")
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(label(option)) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

private fun driveName(type: DriveType) = when (type) {
    DriveType.FWD -> "Передний"
    DriveType.RWD -> "Задний"
    DriveType.AWD -> "Полный"
}

private fun transmissionName(type: Transmission) = when (type) {
    Transmission.AT -> "Автомат"
    Transmission.MT -> "Механика"
    Transmission.CVT -> "Вариатор"
    Transmission.ROBOT -> "Робот"
}

private fun fuelName(type: FuelType) = when (type) {
    FuelType.PETROL -> "Бензин"
    FuelType.DIESEL -> "Дизель"
    FuelType.HYBRID -> "Гибрид"
    FuelType.ELECTRIC -> "Электричество"
}

private fun copyImageToApp(context: Context, uri: Uri): String? {
    return try {
        val directory = File(context.filesDir, "car_photos")
        if (!directory.exists()) directory.mkdirs()

        val file = File(
            directory,
            "car_${System.currentTimeMillis()}.jpg"
        )

        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(file).use { output ->
                input.copyTo(output)
            }
        } ?: return null

        file.absolutePath
    } catch (_: Exception) {
        null
    }
}