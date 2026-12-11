package com.example.carrental.ui.rental

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.carrental.data.local.dao.UserDao
import com.example.carrental.domain.repository.CarRepository
import com.example.carrental.domain.repository.RentalRepository
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBar
import com.example.carrental.domain.model.RentalStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RentalScreen(
    carId: Long,
    userId: Long,
    carRepository: CarRepository,
    rentalRepository: RentalRepository,
    userDao: UserDao,
    onBack: () -> Unit,
    onTopUp: () -> Unit,
    onBookingComplete: () -> Unit,
    onVerificationRequired: () -> Unit
) {
    val factory = remember(carId, userId) {
        RentalViewModelFactory(
            carId = carId,
            userId = userId,
            carRepository = carRepository,
            rentalRepository = rentalRepository,
            userDao = userDao
        )
    }

    val viewModel: RentalViewModel = viewModel(
        key = "rental_${carId}_$userId",
        factory = factory
    )

    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.errorMessage) {
        val error = state.errorMessage.orEmpty()

        if (
            error.contains("документ", ignoreCase = true) ||
            error.contains("верификац", ignoreCase = true)
        ) {
            onVerificationRequired()
        }
    }

    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }

    val formatter = remember {
        DateTimeFormatter.ofPattern("dd.MM.yyyy")
    }

    LaunchedEffect(state.bookingCompleted) {
        if (state.bookingCompleted) onBookingComplete()
    }

    if (showStartPicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = state.startDate
                .atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    val date = Instant.ofEpochMilli(utcTimeMillis)
                        .atZone(ZoneOffset.UTC)
                        .toLocalDate()

                    val isPast = date.isBefore(LocalDate.now())

                    val isOccupied = state.rentals.any { rental ->
                        rental.status != RentalStatus.CANCELLED &&
                                !date.isBefore(rental.startDate) &&
                                !date.isAfter(rental.endDate)
                    }

                    return !isPast && !isOccupied
                }
            }
        )

        DatePickerDialog(
            onDismissRequest = { showStartPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let {
                        val date = Instant.ofEpochMilli(it)
                            .atZone(ZoneOffset.UTC).toLocalDate()
                        viewModel.selectStartDate(date)
                    }
                    showStartPicker = false
                }) { Text("Выбрать") }
            },
            dismissButton = {
                TextButton(onClick = { showStartPicker = false }) {
                    Text("Отмена")
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (showEndPicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = state.endDate
                .atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    val date = Instant.ofEpochMilli(utcTimeMillis)
                        .atZone(ZoneOffset.UTC)
                        .toLocalDate()

                    if (date.isBefore(state.startDate)) {
                        return false
                    }

                    val hasOverlap = state.rentals.any { rental ->
                        rental.status != RentalStatus.CANCELLED &&
                                state.startDate <= rental.endDate &&
                                date >= rental.startDate
                    }

                    return !hasOverlap
                }
            }
        )

        DatePickerDialog(
            onDismissRequest = { showEndPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let {
                        val date = Instant.ofEpochMilli(it)
                            .atZone(ZoneOffset.UTC).toLocalDate()
                        viewModel.selectEndDate(date)
                    }
                    showEndPicker = false
                }) { Text("Выбрать") }
            },
            dismissButton = {
                TextButton(onClick = { showEndPicker = false }) {
                    Text("Отмена")
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Оформление аренды") },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("Назад") }
                }
            )
        }
    ) { padding ->
        when {
            state.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = androidx.compose.ui.Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            state.car == null -> {
                Column(
                    modifier = Modifier.padding(padding).padding(20.dp)
                ) {
                    Text(state.errorMessage ?: "Автомобиль не найден")
                }
            }

            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = state.car!!.fullName,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "${state.car!!.pricePerDay} ₽ / день",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text("Дата начала")
                    OutlinedButton(
                        onClick = { showStartPicker = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(state.startDate.format(formatter))
                    }

                    Text("Дата окончания")
                    OutlinedButton(
                        onClick = { showEndPicker = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(state.endDate.format(formatter))
                    }

                    HorizontalDivider()

                    Text(
                        "Занятые периоды",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    val occupiedRentals = state.rentals.filter {
                        it.status.name != "CANCELLED"
                    }

                    if (occupiedRentals.isEmpty()) {
                        Text("Пока нет забронированных периодов")
                    } else {
                        occupiedRentals.forEach { rental ->
                            Text(
                                "${rental.startDate.format(formatter)} — " +
                                        rental.endDate.format(formatter)
                            )
                        }
                    }

                    HorizontalDivider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Количество дней")
                        Text("${state.days}")
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Стоимость")
                        Text(
                            "${state.totalPrice} ₽",
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Ваш баланс")
                        Text("${state.balance} ₽")
                    }

                    if (state.balance < state.totalPrice) {
                        Text(
                            "Недостаточно средств. Пополните баланс.",
                            color = MaterialTheme.colorScheme.error
                        )
                        OutlinedButton(
                            onClick = onTopUp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Пополнить баланс")
                        }
                    }

                    state.errorMessage?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Button(
                        onClick = viewModel::bookCar,
                        enabled = !state.isBooking &&
                                state.balance >= state.totalPrice,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (state.isBooking) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Подтвердить аренду")
                        }
                    }
                }
            }
        }
    }
}
