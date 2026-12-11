package com.example.carrental.ui.balance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.carrental.domain.model.PaymentMethod
import com.example.carrental.domain.repository.BalanceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BalanceViewModel(
    private val userId: Long,
    private val repository: BalanceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BalanceUiState())
    val uiState: StateFlow<BalanceUiState> = _uiState.asStateFlow()

    private val _balance = MutableStateFlow(0L)
    val balance: StateFlow<Long> = _balance.asStateFlow()

    fun updateAmount(value: String) {
        if (value.isEmpty() || value.all { it.isDigit() }) {
            _uiState.value = _uiState.value.copy(
                amount = value,
                errorMessage = null,
                successMessage = null
            )
        }
    }

    fun selectMethod(method: PaymentMethod) {
        _uiState.value = _uiState.value.copy(
            selectedMethod = method
        )
    }

    fun topUp() {
        val state = _uiState.value
        val amount = state.amount.toLongOrNull()

        if (amount == null || amount !in 100L..100_000L) {
            _uiState.value = state.copy(
                errorMessage = "Введите сумму от 100 до 100 000 ₽"
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = state.copy(
                isLoading = true,
                errorMessage = null,
                successMessage = null
            )

            repository.topUp(
                userId = userId,
                amount = amount,
                method = state.selectedMethod
            ).onSuccess { newBalance ->
                _balance.value = newBalance

                _uiState.value = _uiState.value.copy(
                    amount = "",
                    isLoading = false,
                    successMessage = "Баланс успешно пополнен"
                )
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = error.message ?: "Не удалось пополнить баланс"
                )
            }
        }
    }
}