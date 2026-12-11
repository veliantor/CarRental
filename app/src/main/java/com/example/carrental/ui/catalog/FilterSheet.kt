package com.example.carrental.ui.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Button
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.carrental.domain.model.DriveType

@Composable
fun FilterSheet(
    state: CatalogUiState,
    onToggleBrand: (String) -> Unit,
    onToggleDrive: (DriveType) -> Unit,
    onToggleColor: (String) -> Unit,
    onYearFromChange: (String) -> Unit,
    onYearToChange: (String) -> Unit,
    onPriceFromChange: (String) -> Unit,
    onPriceToChange: (String) -> Unit,
    onSortChange: (CarSortField) -> Unit,
    onAscendingChange: (Boolean) -> Unit,
    onApply: () -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit
) {
    val brands = state.allCars.map { it.brandName }.distinct().sorted()
    val colors = state.allCars.map { it.color }.distinct().sorted()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Фильтры и сортировка") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Марка", style = MaterialTheme.typography.titleMedium)

                Column {
                    brands.forEach { brand ->
                        FilterChip(
                            selected = brand in state.filters.brands,
                            onClick = { onToggleBrand(brand) },
                            label = { Text(brand) }
                        )
                    }
                }

                Text("Привод", style = MaterialTheme.typography.titleMedium)

                Column {
                    DriveType.entries.forEach { type ->
                        FilterChip(
                            selected = type in state.filters.driveTypes,
                            onClick = { onToggleDrive(type) },
                            label = { Text(driveLabel(type)) }
                        )
                    }
                }

                Text("Цвет", style = MaterialTheme.typography.titleMedium)

                Column {
                    colors.forEach { color ->
                        FilterChip(
                            selected = color in state.filters.colors,
                            onClick = { onToggleColor(color) },
                            label = { Text(color) }
                        )
                    }
                }

                Text("Год выпуска", style = MaterialTheme.typography.titleMedium)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = state.filters.yearFrom,
                        onValueChange = onYearFromChange,
                        modifier = Modifier.weight(1f),
                        label = { Text("От") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        )
                    )

                    OutlinedTextField(
                        value = state.filters.yearTo,
                        onValueChange = onYearToChange,
                        modifier = Modifier.weight(1f),
                        label = { Text("До") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        )
                    )
                }

                Text("Цена за день, ₽", style = MaterialTheme.typography.titleMedium)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = state.filters.priceFrom,
                        onValueChange = onPriceFromChange,
                        modifier = Modifier.weight(1f),
                        label = { Text("От") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        )
                    )

                    OutlinedTextField(
                        value = state.filters.priceTo,
                        onValueChange = onPriceToChange,
                        modifier = Modifier.weight(1f),
                        label = { Text("До") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        )
                    )
                }

                Text("Сортировка", style = MaterialTheme.typography.titleMedium)

                Column {
                    SortOption(
                        text = "По умолчанию",
                        selected = state.filters.sortField == CarSortField.DEFAULT,
                        onClick = { onSortChange(CarSortField.DEFAULT) }
                    )

                    SortOption(
                        text = "По году",
                        selected = state.filters.sortField == CarSortField.YEAR,
                        onClick = { onSortChange(CarSortField.YEAR) }
                    )

                    SortOption(
                        text = "По цене",
                        selected = state.filters.sortField == CarSortField.PRICE,
                        onClick = { onSortChange(CarSortField.PRICE) }
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    androidx.compose.material3.Checkbox(
                        checked = state.filters.ascending,
                        onCheckedChange = onAscendingChange
                    )
                    Text("По возрастанию")
                }

                state.validationError?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = onApply) {
                Text("Применить")
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onReset) {
                    Text("Сбросить")
                }
                TextButton(onClick = onDismiss) {
                    Text("Закрыть")
                }
            }
        }
    )
}

@Composable
private fun SortOption(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick
        )
        Text(text)
    }
}

private fun driveLabel(type: DriveType): String {
    return when (type) {
        DriveType.FWD -> "Передний"
        DriveType.RWD -> "Задний"
        DriveType.AWD -> "Полный"
    }
}