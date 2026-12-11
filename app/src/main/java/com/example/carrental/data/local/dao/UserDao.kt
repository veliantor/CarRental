package com.example.carrental.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.carrental.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow
import com.example.carrental.data.local.model.AdminUser

@Dao
interface UserDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(user: UserEntity): Long

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): UserEntity?

    @Query("SELECT * FROM users WHERE login = :login LIMIT 1")
    suspend fun getByLogin(login: String): UserEntity?

    @Query("SELECT * FROM users ORDER BY createdAt DESC")
    fun getAll(): Flow<List<UserEntity>>

    @Query("UPDATE users SET balance = :newBalance WHERE id = :userId")
    suspend fun updateBalance(userId: Long, newBalance: Long)

    @Query("UPDATE users SET lastName = :lastName, firstName = :firstName, middleName = :middleName, email = :email WHERE id = :userId")
    suspend fun updatePersonalData(
        userId: Long,
        lastName: String,
        firstName: String,
        middleName: String,
        email: String?
    )

    @Query("SELECT COUNT(*) FROM users WHERE login = :login")
    suspend fun countByLogin(login: String): Int

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    fun observeById(userId: Long): kotlinx.coroutines.flow.Flow<UserEntity?>

    @Query("""
    SELECT
        users.id AS id,
        users.login AS login,
        users.lastName AS lastName,
        users.firstName AS firstName,
        users.middleName AS middleName,
        users.email AS email,
        users.balance AS balance,
        (
            SELECT verification_requests.status
            FROM verification_requests
            WHERE verification_requests.userId = users.id
            ORDER BY verification_requests.createdAt DESC
            LIMIT 1
        ) AS verificationStatus,
        users.createdAt AS createdAt
    FROM users
    INNER JOIN roles ON users.roleId = roles.id
    WHERE roles.name = 'USER'
    ORDER BY users.createdAt DESC
""")
    fun getAllUsersForAdmin(): Flow<List<AdminUser>>
}
