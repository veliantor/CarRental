package com.example.carrental.data.local.model

import com.example.carrental.domain.model.VerificationStatus

data class AdminUser(
    val id: Long,
    val login: String,
    val lastName: String,
    val firstName: String,
    val middleName: String,
    val email: String?,
    val balance: Long,
    val verificationStatus: VerificationStatus?,
    val createdAt: Long
) {
    val fullName: String
        get() = "$lastName $firstName $middleName"
}