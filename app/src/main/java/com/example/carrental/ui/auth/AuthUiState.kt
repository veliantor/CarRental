package com.example.carrental.ui.auth

data class AuthUiState(
    val login: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val lastName: String = "",
    val firstName: String = "",
    val middleName: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val loginError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val lastNameError: String? = null,
    val firstNameError: String? = null,
    val middleNameError: String? = null
)
