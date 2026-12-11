package com.example.carrental.domain.repository

import com.example.carrental.data.local.entity.UserEntity
import com.example.carrental.data.local.entity.VerificationRequestEntity
import kotlinx.coroutines.flow.Flow

interface ProfileRepository {

    fun getUser(userId: Long): Flow<UserEntity?>

    fun getVerification(userId: Long): Flow<VerificationRequestEntity?>

    suspend fun updatePersonalData(
        userId: Long,
        lastName: String,
        firstName: String,
        middleName: String,
        email: String
    ): Result<Unit>

    suspend fun submitVerification(
        userId: Long,
        passportSeriesNumber: String,
        licenseNumber: String
    ): Result<Unit>
}