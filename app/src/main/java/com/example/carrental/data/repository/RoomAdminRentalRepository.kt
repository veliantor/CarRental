package com.example.carrental.data.repository

import com.example.carrental.data.local.dao.RentalDao
import com.example.carrental.data.local.model.AdminRental
import com.example.carrental.domain.repository.AdminRentalRepository
import kotlinx.coroutines.flow.Flow

class RoomAdminRentalRepository(
    private val rentalDao: RentalDao
) : AdminRentalRepository {

    override fun getAllRentals(): Flow<List<AdminRental>> {
        return rentalDao.getAllForAdmin()
    }
}