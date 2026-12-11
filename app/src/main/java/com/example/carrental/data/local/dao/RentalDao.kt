package com.example.carrental.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.carrental.data.local.entity.RentalEntity
import com.example.carrental.data.local.model.AdminRental
import kotlinx.coroutines.flow.Flow
import com.example.carrental.data.local.model.UserRental

@Dao
interface RentalDao {

    @Insert
    suspend fun insert(rental: RentalEntity): Long

    @Query("""
        SELECT * FROM rentals
        WHERE carId = :carId
          AND status != 'CANCELLED'
          AND startDate <= :endDate
          AND endDate >= :startDate
        LIMIT 1
    """)
    suspend fun findOverlappingRental(
        carId: Long,
        startDate: String,
        endDate: String
    ): RentalEntity?

    @Query("""
        SELECT * FROM rentals
        WHERE carId = :carId
          AND status != 'CANCELLED'
        ORDER BY startDate
    """)
    fun getByCarId(carId: Long): Flow<List<RentalEntity>>

    @Query("""
        SELECT * FROM rentals
        WHERE userId = :userId
        ORDER BY startDate DESC
    """)
    fun getByUserId(userId: Long): Flow<List<RentalEntity>>

    @Query("SELECT * FROM rentals WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): RentalEntity?

    @Query("""
        UPDATE rentals
        SET status = :status
        WHERE id = :rentalId
    """)
    suspend fun updateStatus(rentalId: Long, status: String)

    @Query("""
        SELECT
            rentals.id AS id,
            rentals.userId AS userId,
            rentals.carId AS carId,
            users.lastName AS lastName,
            users.firstName AS firstName,
            users.middleName AS middleName,
            users.login AS login,
            brands.name AS brandName,
            cars.model AS carModel,
            rentals.startDate AS startDate,
            rentals.endDate AS endDate,
            rentals.totalPrice AS totalPrice,
            rentals.status AS status,
            rentals.createdAt AS createdAt
        FROM rentals
        INNER JOIN users ON rentals.userId = users.id
        INNER JOIN cars ON rentals.carId = cars.id
        INNER JOIN brands ON cars.brandId = brands.id
        ORDER BY rentals.createdAt DESC
    """)
    fun getAllForAdmin(): Flow<List<AdminRental>>

    @Query("""
        SELECT
            rentals.id AS id,
            rentals.carId AS carId,
            brands.name AS brandName,
            cars.model AS carModel,
            rentals.startDate AS startDate,
            rentals.endDate AS endDate,
            rentals.totalPrice AS totalPrice,
            rentals.status AS status
        FROM rentals
        INNER JOIN cars ON rentals.carId = cars.id
        INNER JOIN brands ON cars.brandId = brands.id
        WHERE rentals.userId = :userId
          AND rentals.status IN ('BOOKED', 'ACTIVE')
        ORDER BY rentals.startDate ASC
    """)
    fun getCurrentRentalsForUser(userId: Long): Flow<List<UserRental>>
}