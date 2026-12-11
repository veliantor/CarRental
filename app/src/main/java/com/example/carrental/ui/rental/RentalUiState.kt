package com.example.carrental.ui.rental

import com.example.carrental.domain.model.Car
import com.example.carrental.data.local.entity.RentalEntity
import java.time.LocalDate

data class RentalUiState(
    val car: Car? = null,
    val rentals: List<RentalEntity> = emptyList(),
    val balance: Long = 0L,
    val startDate: LocalDate = LocalDate.now(),
    val endDate: LocalDate = LocalDate.now(),
    val isLoading: Boolean = true,
    val isBooking: Boolean = false,
    val errorMessage: String? = null,
    val bookingCompleted: Boolean = false
) {
    val days: Long
        get() = java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate) + 1

    val totalPrice: Long
        get() = (car?.pricePerDay ?: 0L) * days
}
