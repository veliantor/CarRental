package com.example.carrental.ui.admin

import com.example.carrental.data.local.entity.BrandEntity
import com.example.carrental.domain.model.Car

data class AdminCarsUiState(
    val cars: List<Car> = emptyList(),
    val brands: List<BrandEntity> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)