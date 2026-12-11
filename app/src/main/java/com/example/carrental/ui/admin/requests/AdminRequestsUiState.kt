package com.example.carrental.ui.admin.requests

import com.example.carrental.data.local.model.AdminVerificationRequest

data class AdminRequestsUiState(
    val requests: List<AdminVerificationRequest> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
    val message: String? = null
)