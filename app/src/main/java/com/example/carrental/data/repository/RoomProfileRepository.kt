package com.example.carrental.data.repository

import androidx.room.withTransaction
import com.example.carrental.data.local.AppDatabase
import com.example.carrental.data.local.dao.UserDao
import com.example.carrental.data.local.dao.VerificationRequestDao
import com.example.carrental.data.local.entity.VerificationRequestEntity
import com.example.carrental.data.local.entity.UserEntity
import com.example.carrental.domain.model.VerificationStatus
import com.example.carrental.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.Flow

class RoomProfileRepository(
    private val database: AppDatabase,
    private val userDao: UserDao,
    private val verificationDao: VerificationRequestDao
) : ProfileRepository {

    override fun getUser(userId: Long): Flow<UserEntity?> {
        return userDao.observeById(userId)
    }

    override fun getVerification(
        userId: Long
    ): Flow<VerificationRequestEntity?> {
        return verificationDao.getLatestByUserId(userId)
    }

    override suspend fun updatePersonalData(
        userId: Long,
        lastName: String,
        firstName: String,
        middleName: String,
        email: String
    ): Result<Unit> = runCatching {
        require(lastName.isNotBlank()) { "Введите фамилию" }
        require(firstName.isNotBlank()) { "Введите имя" }

        userDao.updatePersonalData(
            userId = userId,
            lastName = lastName.trim(),
            firstName = firstName.trim(),
            middleName = middleName.trim(),
            email = email.trim().ifBlank { null }
        )
    }

    override suspend fun submitVerification(
        userId: Long,
        passportSeriesNumber: String,
        licenseNumber: String
    ): Result<Unit> = runCatching {
        val passport = passportSeriesNumber.filter { it.isDigit() }
        val license = licenseNumber.filter { it.isDigit() }

        require(passport.length == 10) {
            "Паспорт должен содержать 10 цифр"
        }

        require(license.length == 10) {
            "Номер ВУ должен содержать 10 цифр"
        }

        database.withTransaction {
            val previous = verificationDao.getLatestByUserIdOnce(userId)

            require(previous?.status != VerificationStatus.PENDING) {
                "Ваша заявка уже находится на проверке"
            }

            verificationDao.insert(
                VerificationRequestEntity(
                    userId = userId,
                    passportSeriesNumber = passport,
                    licenseNumber = license,
                    status = VerificationStatus.PENDING,
                    adminComment = null,
                    createdAt = System.currentTimeMillis(),
                    reviewedAt = null,
                    reviewedBy = null
                )
            )
        }
    }
}