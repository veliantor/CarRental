package com.example.carrental.data.repository

import com.example.carrental.data.local.dao.VerificationRequestDao
import com.example.carrental.domain.model.VerificationStatus
import com.example.carrental.domain.repository.AdminVerificationRepository
import kotlinx.coroutines.flow.Flow
import com.example.carrental.data.local.model.AdminVerificationRequest

class RoomAdminVerificationRepository(
    private val verificationDao: VerificationRequestDao
) : AdminVerificationRepository {

    override fun getPendingRequests(): Flow<List<AdminVerificationRequest>> {
        return verificationDao.getPendingRequests()
    }

    override suspend fun reviewRequest(
        requestId: Long,
        status: VerificationStatus,
        comment: String?,
        adminId: Long
    ): Result<Unit> {
        return runCatching {
            require(status == VerificationStatus.APPROVED ||
                    status == VerificationStatus.REJECTED) {
                "Недопустимый статус заявки"
            }

            if (status == VerificationStatus.REJECTED) {
                require(!comment.isNullOrBlank()) {
                    "Укажите причину отклонения"
                }
            }

            val updated = verificationDao.reviewRequest(
                requestId = requestId,
                status = status,
                comment = comment?.trim()?.takeIf { it.isNotEmpty() },
                reviewedAt = System.currentTimeMillis(),
                adminId = adminId
            )

            check(updated > 0) {
                "Заявка уже обработана или не найдена"
            }
        }
    }
}