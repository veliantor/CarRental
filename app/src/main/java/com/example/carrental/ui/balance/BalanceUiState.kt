package com.example.carrental.ui.balance

import com.example.carrental.domain.model.PaymentMethod

data class BalanceUiState(
    val amount: String = "",
    val selectedMethod: PaymentMethod = PaymentMethod.CARD,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)