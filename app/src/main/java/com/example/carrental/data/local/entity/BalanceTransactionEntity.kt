package com.example.carrental.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.carrental.domain.model.PaymentMethod
import com.example.carrental.domain.model.TransactionType

@Entity(
    tableName = "balance_transactions",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = RentalEntity::class,
            parentColumns = ["id"],
            childColumns = ["rentalId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index("userId"),
        Index("rentalId")
    ]
)
data class BalanceTransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: Long,
    val amount: Long,
    val type: TransactionType,
    val method: PaymentMethod? = null,
    val rentalId: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)
