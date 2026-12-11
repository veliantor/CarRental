package com.example.carrental.data.repository

import com.example.carrental.data.local.dao.RoleDao
import com.example.carrental.data.local.dao.UserDao
import com.example.carrental.data.local.entity.UserEntity
import com.example.carrental.data.security.PasswordHasher
import com.example.carrental.data.session.SessionManager
import com.example.carrental.domain.repository.AuthRepository

class RoomAuthRepository(
    private val userDao: UserDao,
    private val roleDao: RoleDao,
    private val sessionManager: SessionManager
) : AuthRepository {

    override suspend fun login(
        login: String,
        password: String
    ): Result<UserEntity> = runCatching {
        val user = userDao.getByLogin(login.trim())
            ?: error("Неверный логин или пароль")

        val validPassword = PasswordHasher.verifyPassword(
            password,
            user.salt,
            user.passwordHash
        )

        if (!validPassword) {
            error("Неверный логин или пароль")
        }

        sessionManager.saveSession(user.id)
        user
    }

    override suspend fun register(
        login: String,
        password: String,
        lastName: String,
        firstName: String,
        middleName: String
    ): Result<UserEntity> = runCatching {
        val normalizedLogin = login.trim()

        require(normalizedLogin.length >= 3) {
            "Логин должен содержать минимум 3 символа"
        }

        require(userDao.countByLogin(normalizedLogin) == 0) {
            "Этот логин уже занят"
        }

        require(password.length >= 6) {
            "Пароль должен содержать минимум 6 символов"
        }

        val userRole = roleDao.getByName("USER")
            ?: error("Роль USER не найдена")

        val salt = PasswordHasher.generateSalt()
        val passwordHash = PasswordHasher.hashPassword(password, salt)

        val user = UserEntity(
            login = normalizedLogin,
            passwordHash = passwordHash,
            salt = salt,
            lastName = lastName.trim(),
            firstName = firstName.trim(),
            middleName = middleName.trim(),
            roleId = userRole.id
        )

        val id = userDao.insert(user)
        val createdUser = user.copy(id = id)

        sessionManager.saveSession(id)
        createdUser
    }

    override suspend fun getUserById(id: Long): UserEntity? {
        return userDao.getById(id)
    }

    override suspend fun logout() {
        sessionManager.clearSession()
    }
}

