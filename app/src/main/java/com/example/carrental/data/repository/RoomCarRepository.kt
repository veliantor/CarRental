package com.example.carrental.data.repository

import com.example.carrental.data.local.dao.CarDao
import com.example.carrental.data.local.entity.CarWithBrand
import com.example.carrental.domain.model.Car
import com.example.carrental.domain.repository.CarRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomCarRepository(
    private val carDao: CarDao
) : CarRepository {

    override fun getActiveCars(): Flow<List<Car>> {
        return carDao.getActiveCarsWithBrand().map { cars ->
            cars.map { it.toDomain() }
        }
    }

    override suspend fun getCarById(id: Long): Car? {
        return carDao.getCarWithBrand(id)?.toDomain()
    }

    private fun CarWithBrand.toDomain(): Car {
        return Car(
            id = car.id,
            brandId = car.brandId,
            brandName = brand.name,
            model = car.model,
            year = car.year,
            color = car.color,
            driveType = car.driveType,
            horsepower = car.horsepower,
            transmission = car.transmission,
            fuelType = car.fuelType,
            pricePerDay = car.pricePerDay,
            description = car.description,
            photoPath = car.photoPath,
            isActive = car.isActive
        )
    }
}
