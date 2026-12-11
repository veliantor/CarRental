package com.example.carrental.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.carrental.data.local.entity.BalanceTransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BalanceTransactionDao {

    @Insert
    suspend fun insert(transaction: BalanceTransactionEntity): Long

    @Query("""
        SELECT * FROM balance_transactions
        WHERE userId = :userId
        ORDER BY createdAt DESC
    """)
    fun getByUserId(userId: Long): Flow<List<BalanceTransactionEntity>>
}