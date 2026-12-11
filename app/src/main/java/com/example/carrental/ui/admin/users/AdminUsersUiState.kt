package com.example.carrental.ui.admin.users

import com.example.carrental.data.local.model.AdminUser
import com.example.carrental.domain.model.VerificationStatus

data class AdminUsersUiState(
    val users: List<AdminUser> = emptyList(),
    val searchQuery: String = "",
    val selectedStatus: VerificationStatus? = null,
    val onlyWithoutRequest: Boolean = false,
    val isLoading: Boolean = true,
    val error: String? = null
) {
    val filteredUsers: List<AdminUser>
        get() = users.filter { user ->
            val matchesSearch =
                user.fullName.contains(searchQuery, ignoreCase = true) ||
                        user.login.contains(searchQuery, ignoreCase = true) ||
                        (user.email?.contains(searchQuery, ignoreCase = true) == true)

            val matchesStatus = when {
                onlyWithoutRequest -> user.verificationStatus == null
                selectedStatus != null -> user.verificationStatus == selectedStatus
                else -> true
            }

            matchesSearch && matchesStatus
        }
}