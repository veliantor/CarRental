package com.example.carrental.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    foreignKeys = [
        ForeignKey(
            entity = RoleEntity::class,
            parentColumns = ["id"],
            childColumns = ["roleId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["login"], unique = true),
        Index(value = ["roleId"])
    ]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val login: String,
    val passwordHash: String,
    val salt: String,
    val lastName: String,
    val firstName: String,
    val middleName: String,
    val email: String? = null,
    val balance: Long = 0,
    val roleId: Long,
    val createdAt: Long = System.currentTimeMillis()
)
