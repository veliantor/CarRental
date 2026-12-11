package com.example.carrental.ui.admin.rentals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.carrental.domain.repository.AdminRentalRepository

class AdminRentalsViewModelFactory(
    private val repository: AdminRentalRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AdminRentalsViewModel::class.java)) {
            return AdminRentalsViewModel(repository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}