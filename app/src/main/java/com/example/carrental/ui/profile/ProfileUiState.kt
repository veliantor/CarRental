package com.example.carrental.ui.profile

import com.example.carrental.data.local.entity.UserEntity
import com.example.carrental.data.local.entity.VerificationRequestEntity

data class ProfileUiState(
    val user: UserEntity? = null,
    val verification: VerificationRequestEntity? = null,
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

data class ProfileFormState(
    val lastName: String = "",
    val firstName: String = "",
    val middleName: String = "",
    val email: String = "",
    val passport: String = "",
    val license: String = ""
)