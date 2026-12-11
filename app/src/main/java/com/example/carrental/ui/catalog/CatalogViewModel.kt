package com.example.carrental.ui.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.carrental.domain.model.Car
import com.example.carrental.domain.model.DriveType
import com.example.carrental.domain.repository.CarRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

enum class CarSortField {
    DEFAULT, YEAR, PRICE
}

data class CatalogFilters(
    val brands: Set<String> = emptySet(),
    val driveTypes: Set<DriveType> = emptySet(),
    val colors: Set<String> = emptySet(),
    val yearFrom: String = "",
    val yearTo: String = "",
    val priceFrom: String = "",
    val priceTo: String = "",
    val sortField: CarSortField = CarSortField.DEFAULT,
    val ascending: Boolean = false
)

data class CatalogUiState(
    val cars: List<Car> = emptyList(),
    val allCars: List<Car> = emptyList(),
    val searchQuery: String = "",
    val filters: CatalogFilters = CatalogFilters(),
    val isLoading: Boolean = true,
    val validationError: String? = null
) {
    val activeFiltersCount: Int
        get() {
            var count = 0
            if (filters.brands.isNotEmpty()) count++
            if (filters.driveTypes.isNotEmpty()) count++
            if (filters.colors.isNotEmpty()) count++
            if (filters.yearFrom.isNotBlank() || filters.yearTo.isNotBlank()) count++
            if (filters.priceFrom.isNotBlank() || filters.priceTo.isNotBlank()) count++
            if (filters.sortField != CarSortField.DEFAULT) count++
            return count
        }
}

class CatalogViewModel(
    private val carRepository: CarRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val filters = MutableStateFlow(CatalogFilters())
    private val validationError = MutableStateFlow<String?>(null)

    val uiState: StateFlow<CatalogUiState> =
        combine(
            carRepository.getActiveCars(),
            searchQuery,
            filters,
            validationError
        ) { cars, query, currentFilters, error ->

            var result = cars

            if (query.isNotBlank()) {
                result = result.filter {
                    it.brandName.contains(query.trim(), ignoreCase = true) ||
                            it.model.contains(query.trim(), ignoreCase = true)
                }
            }

            if (currentFilters.brands.isNotEmpty()) {
                result = result.filter {
                    it.brandName in currentFilters.brands
                }
            }

            if (currentFilters.driveTypes.isNotEmpty()) {
                result = result.filter {
                    it.driveType in currentFilters.driveTypes
                }
            }

            if (currentFilters.colors.isNotEmpty()) {
                result = result.filter {
                    it.color in currentFilters.colors
                }
            }

            val yearFrom = currentFilters.yearFrom.toIntOrNull()
            val yearTo = currentFilters.yearTo.toIntOrNull()
            val priceFrom = currentFilters.priceFrom.toLongOrNull()
            val priceTo = currentFilters.priceTo.toLongOrNull()

            if (yearFrom != null) {
                result = result.filter { it.year >= yearFrom }
            }
            if (yearTo != null) {
                result = result.filter { it.year <= yearTo }
            }
            if (priceFrom != null) {
                result = result.filter { it.pricePerDay >= priceFrom }
            }
            if (priceTo != null) {
                result = result.filter { it.pricePerDay <= priceTo }
            }

            result = when (currentFilters.sortField) {
                CarSortField.DEFAULT -> result
                CarSortField.YEAR -> {
                    if (currentFilters.ascending) {
                        result.sortedBy { it.year }
                    } else {
                        result.sortedByDescending { it.year }
                    }
                }
                CarSortField.PRICE -> {
                    if (currentFilters.ascending) {
                        result.sortedBy { it.pricePerDay }
                    } else {
                        result.sortedByDescending { it.pricePerDay }
                    }
                }
            }

            CatalogUiState(
                cars = result,
                allCars = cars,
                searchQuery = query,
                filters = currentFilters,
                isLoading = false,
                validationError = error
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CatalogUiState()
        )

    fun updateSearchQuery(value: String) {
        searchQuery.value = value
    }

    fun clearSearch() {
        searchQuery.value = ""
    }

    fun updateFilters(value: CatalogFilters) {
        filters.value = value
        validationError.value = null
    }

    fun toggleBrand(brand: String) {
        val current = filters.value
        val updated = current.brands.toMutableSet()

        if (!updated.add(brand)) {
            updated.remove(brand)
        }

        filters.value = current.copy(brands = updated)
    }

    fun toggleDriveType(type: DriveType) {
        val current = filters.value
        val updated = current.driveTypes.toMutableSet()

        if (!updated.add(type)) {
            updated.remove(type)
        }

        filters.value = current.copy(driveTypes = updated)
    }

    fun toggleColor(color: String) {
        val current = filters.value
        val updated = current.colors.toMutableSet()

        if (!updated.add(color)) {
            updated.remove(color)
        }

        filters.value = current.copy(colors = updated)
    }

    fun updateYearFrom(value: String) {
        filters.value = filters.value.copy(yearFrom = value)
    }

    fun updateYearTo(value: String) {
        filters.value = filters.value.copy(yearTo = value)
    }

    fun updatePriceFrom(value: String) {
        filters.value = filters.value.copy(priceFrom = value)
    }

    fun updatePriceTo(value: String) {
        filters.value = filters.value.copy(priceTo = value)
    }

    fun updateSortField(value: CarSortField) {
        filters.value = filters.value.copy(sortField = value)
    }

    fun updateAscending(value: Boolean) {
        filters.value = filters.value.copy(ascending = value)
    }

    fun applyFilters(): Boolean {
        val current = filters.value

        val yearFrom = current.yearFrom.toIntOrNull()
        val yearTo = current.yearTo.toIntOrNull()
        val priceFrom = current.priceFrom.toLongOrNull()
        val priceTo = current.priceTo.toLongOrNull()

        if (current.yearFrom.isNotBlank() && yearFrom == null) {
            validationError.value = "Укажите корректный год «от»"
            return false
        }

        if (current.yearTo.isNotBlank() && yearTo == null) {
            validationError.value = "Укажите корректный год «до»"
            return false
        }

        if (current.priceFrom.isNotBlank() && priceFrom == null) {
            validationError.value = "Укажите корректную цену «от»"
            return false
        }

        if (current.priceTo.isNotBlank() && priceTo == null) {
            validationError.value = "Укажите корректную цену «до»"
            return false
        }

        if (yearFrom != null && yearTo != null && yearFrom > yearTo) {
            validationError.value = "Год «от» не может быть больше года «до»"
            return false
        }

        if (priceFrom != null && priceTo != null && priceFrom > priceTo) {
            validationError.value = "Цена «от» не может быть больше цены «до»"
            return false
        }

        validationError.value = null
        return true
    }

    fun resetFilters() {
        filters.value = CatalogFilters()
        validationError.value = null
    }

    fun resetEverything() {
        searchQuery.value = ""
        resetFilters()
    }
}