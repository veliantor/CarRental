package com.example.carrental.data.repository

import com.example.carrental.data.local.dao.UserDao
import com.example.carrental.data.local.model.AdminUser
import com.example.carrental.domain.repository.AdminUserRepository
import kotlinx.coroutines.flow.Flow

class RoomAdminUserRepository(
    private val userDao: UserDao
) : AdminUserRepository {

    override fun getAllUsers(): Flow<List<AdminUser>> {
        return userDao.getAllUsersForAdmin()
    }
}