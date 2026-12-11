package com.example.carrental.data.local.model

import com.example.carrental.domain.model.RentalStatus
import java.time.LocalDate

data class UserRental(
    val id: Long,
    val carId: Long,
    val brandName: String,
    val carModel: String,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val totalPrice: Long,
    val status: RentalStatus
) {
    val carName: String
        get() = "$brandName $carModel"
}