package com.example.carrental.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.carrental.data.local.entity.BrandEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BrandDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(brands: List<BrandEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(brand: BrandEntity): Long

    @Query("SELECT * FROM brands ORDER BY name")
    fun getAll(): Flow<List<BrandEntity>>

    @Query("SELECT * FROM brands ORDER BY name")
    suspend fun getAllOnce(): List<BrandEntity>

    @Query("SELECT * FROM brands WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): BrandEntity?
}
