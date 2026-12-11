package com.example.carrental.domain.repository

import com.example.carrental.data.local.model.AdminUser
import kotlinx.coroutines.flow.Flow

interface AdminUserRepository {
    fun getAllUsers(): Flow<List<AdminUser>>
}