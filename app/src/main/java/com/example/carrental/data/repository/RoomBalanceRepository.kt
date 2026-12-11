package com.example.carrental.data.repository

import androidx.room.withTransaction
import com.example.carrental.data.local.AppDatabase
import com.example.carrental.data.local.dao.UserDao
import com.example.carrental.data.local.dao.BalanceTransactionDao
import com.example.carrental.data.local.entity.BalanceTransactionEntity
import com.example.carrental.domain.model.PaymentMethod
import com.example.carrental.domain.model.TransactionType
import com.example.carrental.domain.repository.BalanceRepository
import kotlinx.coroutines.flow.Flow

class RoomBalanceRepository(
    private val database: AppDatabase,
    private val userDao: UserDao,
    private val transactionDao: BalanceTransactionDao
) : BalanceRepository {

    override fun getTransactions(
        userId: Long
    ): Flow<List<BalanceTransactionEntity>> {
        return transactionDao.getByUserId(userId)
    }

    override suspend fun topUp(
        userId: Long,
        amount: Long,
        method: PaymentMethod
    ): Result<Long> {
        return runCatching {
            require(amount in 100L..100_000L) {
                "Сумма должна быть от 100 до 100 000 ₽"
            }

            database.withTransaction {
                val user = userDao.getById(userId)
                    ?: error("Пользователь не найден")

                val newBalance = user.balance + amount

                userDao.updateBalance(userId, newBalance)

                transactionDao.insert(
                    BalanceTransactionEntity(
                        userId = userId,
                        amount = amount,
                        type = TransactionType.TOPUP,
                        method = method,
                        rentalId = null,
                        createdAt = System.currentTimeMillis()
                    )
                )

                newBalance
            }
        }
    }
}