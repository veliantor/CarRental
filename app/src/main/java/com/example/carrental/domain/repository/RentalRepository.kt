package com.example.carrental.domain.repository

import com.example.carrental.data.local.entity.RentalEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import com.example.carrental.data.local.model.UserRental

interface RentalRepository {

    fun getCarRentals(carId: Long): Flow<List<RentalEntity>>

    fun getUserRentals(userId: Long): Flow<List<RentalEntity>>

    fun getCurrentRentalsForUser(userId: Long): Flow<List<UserRental>>

    suspend fun bookCar(
        userId: Long,
        carId: Long,
        startDate: LocalDate,
        endDate: LocalDate
    ): Result<Long>
}
