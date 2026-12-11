package com.example.carrental.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.carrental.domain.model.TransactionType
import com.example.carrental.domain.repository.BalanceRepository
import com.example.carrental.data.local.entity.BalanceTransactionEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class TransactionHistoryViewModel(
    repository: BalanceRepository,
    userId: Long
) : ViewModel() {

    val transactions: StateFlow<List<BalanceTransactionEntity>> =
        repository.getTransactions(userId)
            .map { items ->
                items.filter {
                    it.type == TransactionType.TOPUP ||
                            it.type == TransactionType.RENT_PAYMENT
                }
            }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                emptyList()
            )
}