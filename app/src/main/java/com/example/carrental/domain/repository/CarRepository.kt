package com.example.carrental.domain.repository

import com.example.carrental.domain.model.Car
import kotlinx.coroutines.flow.Flow

interface CarRepository {

    fun getActiveCars(): Flow<List<Car>>

    suspend fun getCarById(id: Long): Car?
}
