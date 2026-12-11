package com.example.carrental.ui.admin.requests

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.carrental.domain.repository.AdminVerificationRepository

class AdminRequestsViewModelFactory(
    private val repository: AdminVerificationRepository,
    private val adminId: Long
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AdminRequestsViewModel::class.java)) {
            return AdminRequestsViewModel(
                repository = repository,
                adminId = adminId
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}