package com.example.carrental.ui.rental

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.carrental.data.local.dao.UserDao
import com.example.carrental.domain.repository.CarRepository
import com.example.carrental.domain.repository.RentalRepository

class RentalViewModelFactory(
    private val carId: Long,
    private val userId: Long,
    private val carRepository: CarRepository,
    private val rentalRepository: RentalRepository,
    private val userDao: UserDao
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RentalViewModel::class.java)) {
            return RentalViewModel(
                carId = carId,
                userId = userId,
                carRepository = carRepository,
                rentalRepository = rentalRepository,
                userDao = userDao
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
