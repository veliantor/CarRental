package com.example.carrental.ui.myrentals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.carrental.data.local.model.UserRental
import com.example.carrental.domain.repository.RentalRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class MyRentalsViewModel(
    repository: RentalRepository,
    userId: Long
) : ViewModel() {

    val rentals: StateFlow<List<UserRental>> =
        repository.getCurrentRentalsForUser(userId)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                emptyList()
            )
}