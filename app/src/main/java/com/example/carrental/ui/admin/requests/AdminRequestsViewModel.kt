package com.example.carrental.ui.admin.requests

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.carrental.domain.model.VerificationStatus
import com.example.carrental.domain.repository.AdminVerificationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AdminRequestsViewModel(
    private val repository: AdminVerificationRepository,
    private val adminId: Long
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminRequestsUiState())
    val uiState: StateFlow<AdminRequestsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getPendingRequests().collect { requests ->
                _uiState.value = _uiState.value.copy(
                    requests = requests,
                    isLoading = false,
                    error = null
                )
            }
        }
    }

    fun approve(requestId: Long) {
        review(
            requestId = requestId,
            status = VerificationStatus.APPROVED,
            comment = null
        )
    }

    fun reject(requestId: Long, comment: String) {
        if (comment.isBlank()) {
            _uiState.value = _uiState.value.copy(
                error = "Укажите причину отклонения"
            )
            return
        }

        review(
            requestId = requestId,
            status = VerificationStatus.REJECTED,
            comment = comment.trim()
        )
    }

    private fun review(
        requestId: Long,
        status: VerificationStatus,
        comment: String?
    ) {
        viewModelScope.launch {
            val result = repository.reviewRequest(
                requestId = requestId,
                status = status,
                comment = comment,
                adminId = adminId
            )

            _uiState.value = _uiState.value.copy(
                error = result.exceptionOrNull()?.message,
                message = if (result.isSuccess) {
                    if (status == VerificationStatus.APPROVED) {
                        "Заявка подтверждена"
                    } else {
                        "Заявка отклонена"
                    }
                } else null
            )
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(
            error = null,
            message = null
        )
    }
}