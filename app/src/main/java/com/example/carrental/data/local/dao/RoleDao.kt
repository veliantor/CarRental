package com.example.carrental.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.carrental.data.local.entity.RoleEntity

@Dao
interface RoleDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(roles: List<RoleEntity>)

    @Query("SELECT * FROM roles WHERE name = :name LIMIT 1")
    suspend fun getByName(name: String): RoleEntity?

    @Query("SELECT * FROM roles")
    suspend fun getAll(): List<RoleEntity>
}
