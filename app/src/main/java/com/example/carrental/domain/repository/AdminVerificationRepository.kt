package com.example.carrental.domain.repository

import com.example.carrental.data.local.model.AdminVerificationRequest
import com.example.carrental.domain.model.VerificationStatus
import kotlinx.coroutines.flow.Flow

interface AdminVerificationRepository {

    fun getPendingRequests(): Flow<List<AdminVerificationRequest>>

    suspend fun reviewRequest(
        requestId: Long,
        status: VerificationStatus,
        comment: String?,
        adminId: Long
    ): Result<Unit>
}