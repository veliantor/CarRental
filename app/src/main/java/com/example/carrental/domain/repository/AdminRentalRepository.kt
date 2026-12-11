package com.example.carrental.domain.repository

import com.example.carrental.data.local.model.AdminRental
import kotlinx.coroutines.flow.Flow

interface AdminRentalRepository {
    fun getAllRentals(): Flow<List<AdminRental>>
}