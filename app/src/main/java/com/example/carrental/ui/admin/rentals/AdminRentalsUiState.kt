package com.example.carrental.ui.admin.rentals

import com.example.carrental.data.local.model.AdminRental
import com.example.carrental.domain.model.RentalStatus

data class AdminRentalsUiState(
    val rentals: List<AdminRental> = emptyList(),
    val selectedStatus: RentalStatus? = null,
    val isLoading: Boolean = true,
    val error: String? = null
) {
    val filteredRentals: List<AdminRental>
        get() = if (selectedStatus == null) {
            rentals
        } else {
            rentals.filter { it.status == selectedStatus }
        }
}