package com.example.carrental.ui.admin.users

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.carrental.domain.model.VerificationStatus
import com.example.carrental.domain.repository.AdminUserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AdminUsersViewModel(
    private val repository: AdminUserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminUsersUiState())
    val uiState: StateFlow<AdminUsersUiState> = _uiState.asStateFlow()

    init {
        loadUsers()
    }

    private fun loadUsers() {
        viewModelScope.launch {
            repository.getAllUsers()
                .catch { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = error.message ?: "Не удалось загрузить пользователей"
                        )
                    }
                }
                .collect { users ->
                    _uiState.update {
                        it.copy(
                            users = users,
                            isLoading = false,
                            error = null
                        )
                    }
                }
        }
    }

    fun updateSearch(query: String) {
        _uiState.update {
            it.copy(searchQuery = query)
        }
    }

    fun selectStatus(status: VerificationStatus?) {
        _uiState.update {
            it.copy(
                selectedStatus = status,
                onlyWithoutRequest = false
            )
        }
    }

    fun selectWithoutRequest() {
        _uiState.update {
            it.copy(
                selectedStatus = null,
                onlyWithoutRequest = true
            )
        }
    }

    fun clearFilters() {
        _uiState.update {
            it.copy(
                searchQuery = "",
                selectedStatus = null,
                onlyWithoutRequest = false
            )
        }
    }
}