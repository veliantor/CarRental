package com.example.carrental.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.carrental.data.local.entity.BrandEntity
import com.example.carrental.domain.model.Car
import com.example.carrental.domain.model.DriveType
import com.example.carrental.domain.model.FuelType
import com.example.carrental.domain.model.Transmission
import com.example.carrental.domain.repository.AdminCarRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class AdminCarsViewModel(
    private val repository: AdminCarRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminCarsUiState())
    val uiState: StateFlow<AdminCarsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                repository.getAllCars(),
                repository.getBrands()
            ) { cars, brands ->
                AdminCarsUiState(
                    cars = cars,
                    brands = brands,
                    isLoading = false
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun addBrand(name: String, onResult: (Result<Long>) -> Unit) {
        viewModelScope.launch {
            onResult(repository.addBrand(name))
        }
    }

    fun saveCar(
        car: Car,
        isNew: Boolean,
        onResult: (Result<Long?>) -> Unit
    ) {
        viewModelScope.launch {
            if (isNew) {
                val result = repository.addCar(car)
                    .map { it as Long? }
                onResult(result)
            } else {
                val result = repository.updateCar(car)
                    .map { null }
                onResult(result)
            }
        }
    }

    fun setCarActive(
        carId: Long,
        isActive: Boolean,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.setCarActive(carId, isActive)
            onResult(result)
        }
    }
}