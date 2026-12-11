package com.example.carrental.ui.admin.rentals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.carrental.domain.model.RentalStatus
import com.example.carrental.domain.repository.AdminRentalRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AdminRentalsViewModel(
    private val repository: AdminRentalRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminRentalsUiState())
    val uiState: StateFlow<AdminRentalsUiState> = _uiState.asStateFlow()

    init {
        loadRentals()
    }

    private fun loadRentals() {
        viewModelScope.launch {
            repository.getAllRentals()
                .catch { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = error.message ?: "Не удалось загрузить аренды"
                        )
                    }
                }
                .collect { rentals ->
                    _uiState.update {
                        it.copy(
                            rentals = rentals,
                            isLoading = false,
                            error = null
                        )
                    }
                }
        }
    }

    fun selectStatus(status: RentalStatus?) {
        _uiState.update {
            it.copy(selectedStatus = status)
        }
    }
}