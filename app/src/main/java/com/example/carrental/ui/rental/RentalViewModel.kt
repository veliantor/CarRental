package com.example.carrental.ui.rental

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.carrental.data.local.dao.UserDao
import com.example.carrental.domain.repository.CarRepository
import com.example.carrental.domain.repository.RentalRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.time.LocalDate

class RentalViewModel(
    private val carId: Long,
    private val userId: Long,
    private val carRepository: CarRepository,
    private val rentalRepository: RentalRepository,
    private val userDao: UserDao
) : ViewModel() {

    private val _uiState = MutableStateFlow(RentalUiState())
    val uiState: StateFlow<RentalUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            val car = carRepository.getCarById(carId)

            if (car == null) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Автомобиль не найден"
                )
                return@launch
            }

            combine(
                rentalRepository.getCarRentals(carId),
                userDao.observeById(userId)
            ) { rentals, user ->
                _uiState.value.copy(
                    car = car,
                    rentals = rentals,
                    balance = user?.balance ?: 0L,
                    isLoading = false
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun selectStartDate(date: LocalDate) {
        val current = _uiState.value
        if (date.isBefore(LocalDate.now())) return

        _uiState.value = current.copy(
            startDate = date,
            endDate = if (current.endDate.isBefore(date)) date else current.endDate,
            errorMessage = null
        )
    }

    fun selectEndDate(date: LocalDate) {
        val current = _uiState.value
        if (date.isBefore(current.startDate)) {
            _uiState.value = current.copy(
                errorMessage = "Дата окончания не может быть раньше даты начала"
            )
            return
        }

        _uiState.value = current.copy(
            endDate = date,
            errorMessage = null
        )
    }

    fun bookCar() {
        val current = _uiState.value
        if (current.isBooking) return

        viewModelScope.launch {
            _uiState.value = current.copy(
                isBooking = true,
                errorMessage = null
            )

            val result = rentalRepository.bookCar(
                userId = userId,
                carId = carId,
                startDate = current.startDate,
                endDate = current.endDate
            )

            _uiState.value = _uiState.value.copy(
                isBooking = false,
                bookingCompleted = result.isSuccess,
                errorMessage = result.exceptionOrNull()?.message
            )
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}
