package com.example.carrental.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.carrental.data.local.dao.*
import com.example.carrental.data.local.entity.*

@Database(
    entities = [
        RoleEntity::class,
        UserEntity::class,
        VerificationRequestEntity::class,
        BrandEntity::class,
        CarEntity::class,
        RentalEntity::class,
        BalanceTransactionEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(AppTypeConverters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun roleDao(): RoleDao
    abstract fun userDao(): UserDao
    abstract fun verificationRequestDao(): VerificationRequestDao
    abstract fun brandDao(): BrandDao
    abstract fun carDao(): CarDao
    abstract fun rentalDao(): RentalDao
    abstract fun balanceTransactionDao(): BalanceTransactionDao
}
