package com.example.carrental.domain.model

data class Car(
    val id: Long,
    val brandId: Long,
    val brandName: String,
    val model: String,
    val year: Int,
    val color: String,
    val driveType: DriveType,
    val horsepower: Int,
    val transmission: Transmission,
    val fuelType: FuelType,
    val pricePerDay: Long,
    val description: String,
    val photoPath: String,
    val isActive: Boolean
) {
    val fullName: String
        get() = "$brandName $model"
}


