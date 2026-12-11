package com.example.carrental.data.local.model

import com.example.carrental.domain.model.VerificationStatus

data class AdminVerificationRequest(
    val id: Long,
    val userId: Long,
    val lastName: String,
    val firstName: String,
    val middleName: String,
    val login: String,
    val passportSeriesNumber: String,
    val licenseNumber: String,
    val status: VerificationStatus,
    val adminComment: String?,
    val createdAt: Long
) {
    val fullName: String
        get() = "$lastName $firstName $middleName"
}