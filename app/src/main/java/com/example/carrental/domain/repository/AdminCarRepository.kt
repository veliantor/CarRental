package com.example.carrental.domain.repository

import com.example.carrental.data.local.entity.BrandEntity
import com.example.carrental.domain.model.Car
import kotlinx.coroutines.flow.Flow

interface AdminCarRepository {
    fun getAllCars(): Flow<List<Car>>
    fun getBrands(): Flow<List<BrandEntity>>

    suspend fun addBrand(name: String): Result<Long>
    suspend fun addCar(car: Car): Result<Long>
    suspend fun updateCar(car: Car): Result<Unit>
    suspend fun setCarActive(carId: Long, isActive: Boolean): Result<Unit>
}