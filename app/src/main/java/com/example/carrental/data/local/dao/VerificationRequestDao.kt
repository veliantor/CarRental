package com.example.carrental.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.carrental.data.local.entity.VerificationRequestEntity
import com.example.carrental.data.local.model.AdminVerificationRequest
import com.example.carrental.domain.model.VerificationStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface VerificationRequestDao {

    @Insert
    suspend fun insert(request: VerificationRequestEntity): Long

    @Query("""
        SELECT * FROM verification_requests
        WHERE userId = :userId
        ORDER BY createdAt DESC
        LIMIT 1
    """)
    fun getLatestByUserId(userId: Long): Flow<VerificationRequestEntity?>

    @Query("""
        SELECT * FROM verification_requests
        WHERE userId = :userId
        ORDER BY createdAt DESC
        LIMIT 1
    """)
    suspend fun getLatestByUserIdOnce(userId: Long): VerificationRequestEntity?

    @Query("""
        SELECT
            verification_requests.id AS id,
            verification_requests.userId AS userId,
            users.lastName AS lastName,
            users.firstName AS firstName,
            users.middleName AS middleName,
            users.login AS login,
            verification_requests.passportSeriesNumber AS passportSeriesNumber,
            verification_requests.licenseNumber AS licenseNumber,
            verification_requests.status AS status,
            verification_requests.adminComment AS adminComment,
            verification_requests.createdAt AS createdAt
        FROM verification_requests
        INNER JOIN users
            ON verification_requests.userId = users.id
        WHERE verification_requests.status = 'PENDING'
        ORDER BY verification_requests.createdAt ASC
    """)
    fun getPendingRequests(): Flow<List<AdminVerificationRequest>>

    @Query("""
        UPDATE verification_requests
        SET status = :status,
            adminComment = :comment,
            reviewedAt = :reviewedAt,
            reviewedBy = :adminId
        WHERE id = :requestId
          AND status = 'PENDING'
    """)
    suspend fun reviewRequest(
        requestId: Long,
        status: VerificationStatus,
        comment: String?,
        reviewedAt: Long,
        adminId: Long
    ): Int
}