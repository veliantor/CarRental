package com.example.carrental.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.carrental.domain.repository.AdminCarRepository

class AdminCarsViewModelFactory(
    private val repository: AdminCarRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AdminCarsViewModel::class.java)) {
            return AdminCarsViewModel(repository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}