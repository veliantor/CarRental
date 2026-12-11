package com.example.carrental.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.carrental.domain.model.RentalStatus
import java.time.LocalDate

@Entity(
    tableName = "rentals",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = CarEntity::class,
            parentColumns = ["id"],
            childColumns = ["carId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index("userId"),
        Index("carId"),
        Index("status")
    ]
)
data class RentalEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: Long,
    val carId: Long,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val totalPrice: Long,
    val status: RentalStatus,
    val createdAt: Long = System.currentTimeMillis()
)
