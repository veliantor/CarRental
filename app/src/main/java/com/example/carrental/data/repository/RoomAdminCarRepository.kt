package com.example.carrental.data.repository

import androidx.room.withTransaction
import com.example.carrental.data.local.AppDatabase
import com.example.carrental.data.local.dao.BrandDao
import com.example.carrental.data.local.dao.CarDao
import com.example.carrental.data.local.entity.BrandEntity
import com.example.carrental.data.local.entity.CarEntity
import com.example.carrental.data.local.entity.CarWithBrand
import com.example.carrental.domain.model.Car
import com.example.carrental.domain.repository.AdminCarRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomAdminCarRepository(
    private val database: AppDatabase,
    private val carDao: CarDao,
    private val brandDao: BrandDao
) : AdminCarRepository {

    override fun getAllCars(): Flow<List<Car>> {
        return carDao.getAllCarsWithBrand().map { cars ->
            cars.map { it.toDomain() }
        }
    }

    override fun getBrands(): Flow<List<BrandEntity>> {
        return brandDao.getAll()
    }

    override suspend fun addBrand(name: String): Result<Long> = runCatching {
        val normalized = name.trim()
        require(normalized.isNotBlank()) { "Введите название марки" }

        database.withTransaction {
            val existing = brandDao.getAllOnce()
                .firstOrNull { it.name.equals(normalized, ignoreCase = true) }

            existing?.id ?: brandDao.insert(BrandEntity(name = normalized))
        }
    }

    override suspend fun addCar(car: Car): Result<Long> = runCatching {
        validateCar(car)

        carDao.insert(car.toEntity())
    }

    override suspend fun updateCar(car: Car): Result<Unit> = runCatching {
        validateCar(car)

        val existing = carDao.getById(car.id)
            ?: error("Автомобиль не найден")

        carDao.update(
            car.toEntity().copy(
                id = existing.id,
                createdAt = existing.createdAt
            )
        )
    }

    override suspend fun setCarActive(
        carId: Long,
        isActive: Boolean
    ): Result<Unit> = runCatching {
        require(carDao.getById(carId) != null) {
            "Автомобиль не найден"
        }

        carDao.setActive(carId, isActive)
    }

    private suspend fun validateCar(car: Car) {
        require(car.model.isNotBlank()) { "Введите модель" }
        require(car.year in 1900..2100) { "Некорректный год выпуска" }
        require(car.color.isNotBlank()) { "Укажите цвет" }
        require(car.horsepower > 0) { "Мощность должна быть больше нуля" }
        require(car.pricePerDay > 0) { "Цена должна быть больше нуля" }
        require(car.description.isNotBlank()) { "Добавьте описание" }
        require(car.photoPath.isNotBlank()) { "Выберите фотографию" }
        require(brandDao.getById(car.brandId) != null) {
            "Выбранная марка не найдена"
        }
    }

    private fun CarWithBrand.toDomain() = Car(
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

    private fun Car.toEntity() = CarEntity(
        id = id,
        brandId = brandId,
        model = model,
        year = year,
        color = color,
        driveType = driveType,
        horsepower = horsepower,
        transmission = transmission,
        fuelType = fuelType,
        pricePerDay = pricePerDay,
        description = description,
        photoPath = photoPath,
        isActive = isActive
    )
}