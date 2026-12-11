package com.example.carrental.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.carrental.data.local.entity.UserEntity
import com.example.carrental.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _authenticatedUser = MutableStateFlow<UserEntity?>(null)
    val authenticatedUser: StateFlow<UserEntity?> =
        _authenticatedUser.asStateFlow()

    private val _isAuthenticated = MutableStateFlow(false)
    val isAuthenticated: StateFlow<Boolean> =
        _isAuthenticated.asStateFlow()

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    fun updateLogin(value: String) {
        _uiState.update {
            it.copy(login = value, loginError = null, errorMessage = null)
        }
    }

    fun updatePassword(value: String) {
        _uiState.update {
            it.copy(password = value, passwordError = null, errorMessage = null)
        }
    }

    fun updateConfirmPassword(value: String) {
        _uiState.update {
            it.copy(confirmPassword = value, confirmPasswordError = null)
        }
    }

    fun updateLastName(value: String) {
        _uiState.update { it.copy(lastName = value, lastNameError = null) }
    }

    fun updateFirstName(value: String) {
        _uiState.update { it.copy(firstName = value, firstNameError = null) }
    }

    fun updateMiddleName(value: String) {
        _uiState.update { it.copy(middleName = value, middleNameError = null) }
    }

    fun login() {
        val state = _uiState.value

        if (state.login.isBlank()) {
            _uiState.update { it.copy(loginError = "Введите логин") }
            return
        }

        if (state.password.isBlank()) {
            _uiState.update { it.copy(passwordError = "Введите пароль") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            authRepository.login(state.login, state.password)
                .onSuccess { user ->
                    setAuthenticatedUser(user)
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Неверный логин или пароль"
                        )
                    }
                }
        }
    }

    fun register() {
        val state = _uiState.value

        var valid = true

        if (state.login.trim().length < 3) {
            _uiState.update {
                it.copy(loginError = "Минимум 3 символа")
            }
            valid = false
        }

        if (state.password.length < 6) {
            _uiState.update {
                it.copy(passwordError = "Минимум 6 символов")
            }
            valid = false
        }

        if (state.password != state.confirmPassword) {
            _uiState.update {
                it.copy(confirmPasswordError = "Пароли не совпадают")
            }
            valid = false
        }

        if (state.lastName.isBlank()) {
            _uiState.update {
                it.copy(lastNameError = "Введите фамилию")
            }
            valid = false
        }

        if (state.firstName.isBlank()) {
            _uiState.update {
                it.copy(firstNameError = "Введите имя")
            }
            valid = false
        }

        if (state.middleName.isBlank()) {
            _uiState.update {
                it.copy(middleNameError = "Введите отчество")
            }
            valid = false
        }

        if (!valid) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null)
            }

            authRepository.register(
                login = state.login,
                password = state.password,
                lastName = state.lastName,
                firstName = state.firstName,
                middleName = state.middleName
            ).onSuccess { user ->
                setAuthenticatedUser(user)
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Не удалось зарегистрироваться"
                    )
                }
            }
        }
    }

    fun restoreSession(userId: Long) {
        viewModelScope.launch {
            val user = authRepository.getUserById(userId)
            if (user != null) {
                setAuthenticatedUser(user)
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _authenticatedUser.value = null
            _isAuthenticated.value = false
            _isAdmin.value = false
            _uiState.value = AuthUiState()
        }
    }

    private fun setAuthenticatedUser(user: UserEntity) {
        _authenticatedUser.value = user
        _isAuthenticated.value = true
        _isAdmin.value = user.roleId == 2L
        _uiState.update { it.copy(isLoading = false) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
