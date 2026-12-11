package com.example.carrental.domain.repository

import com.example.carrental.data.local.entity.BalanceTransactionEntity
import kotlinx.coroutines.flow.Flow

interface BalanceRepository {

    fun getTransactions(userId: Long): Flow<List<BalanceTransactionEntity>>

    suspend fun topUp(
        userId: Long,
        amount: Long,
        method: com.example.carrental.domain.model.PaymentMethod
    ): Result<Long>
}