package com.example.carrental.data

import android.content.Context
import androidx.room.Room
import com.example.carrental.data.local.AppDatabase
import com.example.carrental.data.repository.RoomAuthRepository
import com.example.carrental.data.repository.RoomCarRepository
import com.example.carrental.data.session.SessionManager
import com.example.carrental.domain.repository.AuthRepository
import com.example.carrental.domain.repository.CarRepository
import com.example.carrental.data.repository.RoomBalanceRepository
import com.example.carrental.domain.repository.BalanceRepository
import com.example.carrental.data.repository.RoomProfileRepository
import com.example.carrental.domain.repository.ProfileRepository
import com.example.carrental.data.repository.RoomRentalRepository
import com.example.carrental.domain.repository.RentalRepository
import com.example.carrental.data.repository.RoomAdminCarRepository
import com.example.carrental.domain.repository.AdminCarRepository
import com.example.carrental.data.repository.RoomAdminVerificationRepository
import com.example.carrental.domain.repository.AdminVerificationRepository
import com.example.carrental.data.repository.RoomAdminRentalRepository
import com.example.carrental.domain.repository.AdminRentalRepository
import com.example.carrental.data.repository.RoomAdminUserRepository
import com.example.carrental.domain.repository.AdminUserRepository

class AppContainer(context: Context) {

    val database: AppDatabase = Room.databaseBuilder(
        context.applicationContext,
        AppDatabase::class.java,
        "carrental_database"
    ).build()

    val roleDao = database.roleDao()
    val userDao = database.userDao()
    val verificationRequestDao = database.verificationRequestDao()
    val brandDao = database.brandDao()
    val carDao = database.carDao()
    val rentalDao = database.rentalDao()
    val balanceTransactionDao = database.balanceTransactionDao()

    val sessionManager = SessionManager(context)

    val authRepository: AuthRepository = RoomAuthRepository(
        userDao = userDao,
        roleDao = roleDao,
        sessionManager = sessionManager
    )

    val carRepository: CarRepository = RoomCarRepository(carDao)
    val balanceRepository: BalanceRepository =
        RoomBalanceRepository(
            database = database,
            userDao = userDao,
            transactionDao = balanceTransactionDao
        )

    val profileRepository: ProfileRepository =
        RoomProfileRepository(
            database = database,
            userDao = userDao,
            verificationDao = verificationRequestDao
        )

    val rentalRepository: RentalRepository =
        RoomRentalRepository(
            database = database,
            rentalDao = rentalDao,
            userDao = userDao,
            carDao = carDao,
            verificationDao = verificationRequestDao,
            transactionDao = balanceTransactionDao
        )

    val adminCarRepository: AdminCarRepository =
        RoomAdminCarRepository(
            database = database,
            carDao = carDao,
            brandDao = brandDao
        )

    val adminVerificationRepository: AdminVerificationRepository =
        RoomAdminVerificationRepository(
            verificationDao = verificationRequestDao
        )

    val adminRentalRepository: AdminRentalRepository =
        RoomAdminRentalRepository(
            rentalDao = rentalDao
        )

    val adminUserRepository: AdminUserRepository =
        RoomAdminUserRepository(
            userDao = userDao
        )
}
