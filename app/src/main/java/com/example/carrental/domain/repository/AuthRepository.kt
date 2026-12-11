package com.example.carrental.domain.repository

import com.example.carrental.data.local.entity.UserEntity

interface AuthRepository {

    suspend fun login(
        login: String,
        password: String
    ): Result<UserEntity>

    suspend fun register(
        login: String,
        password: String,
        lastName: String,
        firstName: String,
        middleName: String
    ): Result<UserEntity>

    suspend fun getUserById(id: Long): UserEntity?

    suspend fun logout()
}
