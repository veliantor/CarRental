package com.example.carrental.ui.admin.rentals

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.carrental.data.local.model.AdminRental
import com.example.carrental.domain.model.RentalStatus
import com.example.carrental.ui.admin.AdminBottomBar
import com.example.carrental.ui.navigation.Routes
import java.text.NumberFormat
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminRentalsScreen(
    factory: AdminRentalsViewModelFactory,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val viewModel: AdminRentalsViewModel = viewModel(factory = factory)
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Аренды") },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("Назад")
                    }
                }
            )
        },
        bottomBar = {
            AdminBottomBar(
                selectedRoute = Routes.ADMIN_RENTALS,
                onNavigate = onNavigate
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                text = "Всего аренд: ${state.rentals.size}",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = state.selectedStatus == null,
                    onClick = { viewModel.selectStatus(null) },
                    label = { Text("Все") }
                )

                RentalStatus.entries.forEach { status ->
                    FilterChip(
                        selected = state.selectedStatus == status,
                        onClick = { viewModel.selectStatus(status) },
                        label = { Text(statusLabel(status)) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            when {
                state.isLoading -> {
                    CircularProgressIndicator()
                }

                state.error != null -> {
                    Text(
                        text = state.error ?: "",
                        color = MaterialTheme.colorScheme.error
                    )
                }

                state.filteredRentals.isEmpty() -> {
                    Text(
                        text = "Аренды не найдены",
                        modifier = Modifier.padding(top = 24.dp)
                    )
                }

                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = state.filteredRentals,
                            key = { it.id }
                        ) { rental ->
                            AdminRentalCard(rental)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminRentalCard(
    rental: AdminRental
) {
    val dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")
    val priceFormatter = NumberFormat.getIntegerInstance(Locale("ru", "RU"))

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = rental.carName,
                style = MaterialTheme.typography.titleMedium
            )

            Text("Клиент: ${rental.fullName}")
            Text("Логин: ${rental.login}")

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Период аренды",
                style = MaterialTheme.typography.labelLarge
            )

            Text(
                "${rental.startDate.format(dateFormatter)} — " +
                        rental.endDate.format(dateFormatter)
            )

            Text(
                text = "Стоимость: ${priceFormatter.format(rental.totalPrice)} ₽",
                style = MaterialTheme.typography.titleSmall
            )

            Text(
                text = "Статус: ${statusLabel(rental.status)}",
                color = statusColor(rental.status),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

private fun statusLabel(status: RentalStatus): String {
    return when (status) {
        RentalStatus.BOOKED -> "Ожидает"
        RentalStatus.ACTIVE -> "Активна"
        RentalStatus.COMPLETED -> "Завершена"
        RentalStatus.CANCELLED -> "Отменена"
    }
}

@Composable
private fun statusColor(status: RentalStatus) =
    when (status) {
        RentalStatus.BOOKED -> MaterialTheme.colorScheme.primary
        RentalStatus.ACTIVE -> MaterialTheme.colorScheme.tertiary
        RentalStatus.COMPLETED -> MaterialTheme.colorScheme.secondary
        RentalStatus.CANCELLED -> MaterialTheme.colorScheme.error
    }