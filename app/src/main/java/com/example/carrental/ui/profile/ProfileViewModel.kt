package com.example.carrental.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.carrental.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val userId: Long,
    private val repository: ProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private val _formState = MutableStateFlow(ProfileFormState())
    val formState: StateFlow<ProfileFormState> = _formState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                repository.getUser(userId),
                repository.getVerification(userId)
            ) { user, verification ->
                ProfileUiState(
                    user = user,
                    verification = verification,
                    isLoading = false
                )
            }.collect { newState ->
                _uiState.value = newState

                newState.user?.let { user ->
                    _formState.value = _formState.value.copy(
                        lastName = user.lastName,
                        firstName = user.firstName,
                        middleName = user.middleName,
                        email = user.email.orEmpty()
                    )
                }
            }
        }
    }

    fun updateLastName(value: String) {
        _formState.value = _formState.value.copy(lastName = value)
    }

    fun updateFirstName(value: String) {
        _formState.value = _formState.value.copy(firstName = value)
    }

    fun updateMiddleName(value: String) {
        _formState.value = _formState.value.copy(middleName = value)
    }

    fun updateEmail(value: String) {
        _formState.value = _formState.value.copy(email = value)
    }

    fun updatePassport(value: String) {
        if (value.length <= 12 && value.all { it.isDigit() || it.isWhitespace() }) {
            _formState.value = _formState.value.copy(passport = value)
        }
    }

    fun updateLicense(value: String) {
        if (value.length <= 10 && value.all { it.isDigit() }) {
            _formState.value = _formState.value.copy(license = value)
        }
    }

    fun savePersonalData() {
        val form = _formState.value

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null,
                successMessage = null
            )

            repository.updatePersonalData(
                userId = userId,
                lastName = form.lastName,
                firstName = form.firstName,
                middleName = form.middleName,
                email = form.email
            ).onSuccess {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    successMessage = "Данные сохранены"
                )
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = error.message ?: "Не удалось сохранить данные"
                )
            }
        }
    }

    fun submitVerification() {
        val form = _formState.value

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null,
                successMessage = null
            )

            repository.submitVerification(
                userId = userId,
                passportSeriesNumber = form.passport,
                licenseNumber = form.license
            ).onSuccess {
                _formState.value = _formState.value.copy(
                    passport = "",
                    license = ""
                )

                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    successMessage = "Заявка отправлена на проверку"
                )
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = error.message ?: "Не удалось отправить заявку"
                )
            }
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            successMessage = null
        )
    }
}