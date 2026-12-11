package com.example.carrental.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.carrental.data.local.entity.CarEntity
import com.example.carrental.data.local.entity.CarWithBrand
import kotlinx.coroutines.flow.Flow

@Dao
interface CarDao {

    @Insert
    suspend fun insert(car: CarEntity): Long

    @Insert
    suspend fun insertAll(cars: List<CarEntity>)

    @Update
    suspend fun update(car: CarEntity)

    @Query("SELECT * FROM cars WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): CarEntity?

    @Transaction
    @Query("SELECT * FROM cars WHERE isActive = 1 ORDER BY createdAt DESC")
    fun getActiveCarsWithBrand(): Flow<List<CarWithBrand>>

    @Transaction
    @Query("SELECT * FROM cars WHERE id = :id LIMIT 1")
    suspend fun getCarWithBrand(id: Long): CarWithBrand?

    @Transaction
    @Query("SELECT * FROM cars ORDER BY createdAt DESC")
    fun getAllCarsWithBrand(): Flow<List<CarWithBrand>>

    @Query("SELECT * FROM cars WHERE isActive = 1 ORDER BY createdAt DESC")
    fun getActiveCars(): Flow<List<CarEntity>>

    @Query("SELECT * FROM cars ORDER BY createdAt DESC")
    fun getAllCars(): Flow<List<CarEntity>>

    @Query("UPDATE cars SET isActive = :isActive WHERE id = :carId")
    suspend fun setActive(carId: Long, isActive: Boolean)

    @Query("SELECT COUNT(*) FROM cars")
    suspend fun count(): Int
}
