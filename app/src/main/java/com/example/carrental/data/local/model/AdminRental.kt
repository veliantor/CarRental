package com.example.carrental.data.local.model

import com.example.carrental.domain.model.RentalStatus
import java.time.LocalDate

data class AdminRental(
    val id: Long,
    val userId: Long,
    val carId: Long,
    val lastName: String,
    val firstName: String,
    val middleName: String,
    val login: String,
    val brandName: String,
    val carModel: String,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val totalPrice: Long,
    val status: RentalStatus,
    val createdAt: Long
) {
    val fullName: String
        get() = "$lastName $firstName $middleName"

    val carName: String
        get() = "$brandName $carModel"
}