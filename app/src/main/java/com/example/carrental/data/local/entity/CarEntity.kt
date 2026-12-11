package com.example.carrental.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.carrental.domain.model.DriveType
import com.example.carrental.domain.model.FuelType
import com.example.carrental.domain.model.Transmission

@Entity(
    tableName = "cars",
    foreignKeys = [
        ForeignKey(
            entity = BrandEntity::class,
            parentColumns = ["id"],
            childColumns = ["brandId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index("brandId"), Index("isActive")]
)
data class CarEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val brandId: Long,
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
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
