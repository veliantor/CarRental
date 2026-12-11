package com.example.carrental.data.repository

import androidx.room.withTransaction
import com.example.carrental.data.local.AppDatabase
import com.example.carrental.data.local.dao.RentalDao
import com.example.carrental.data.local.dao.UserDao
import com.example.carrental.data.local.dao.CarDao
import com.example.carrental.data.local.dao.VerificationRequestDao
import com.example.carrental.data.local.dao.BalanceTransactionDao
import com.example.carrental.data.local.entity.BalanceTransactionEntity
import com.example.carrental.data.local.entity.RentalEntity
import com.example.carrental.domain.model.RentalStatus
import com.example.carrental.domain.model.TransactionType
import com.example.carrental.domain.model.VerificationStatus
import com.example.carrental.domain.repository.RentalRepository
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import com.example.carrental.data.local.model.UserRental
class RoomRentalRepository(
    private val database: AppDatabase,
    private val rentalDao: RentalDao,
    private val userDao: UserDao,
    private val carDao: CarDao,
    private val verificationDao: VerificationRequestDao,
    private val transactionDao: BalanceTransactionDao
) : RentalRepository {

    override fun getCarRentals(carId: Long): Flow<List<RentalEntity>> =
        rentalDao.getByCarId(carId)

    override fun getUserRentals(userId: Long): Flow<List<RentalEntity>> =
        rentalDao.getByUserId(userId)

    override fun getCurrentRentalsForUser(
        userId: Long
    ): Flow<List<UserRental>> =
        rentalDao.getCurrentRentalsForUser(userId)

    override suspend fun bookCar(
        userId: Long,
        carId: Long,
        startDate: LocalDate,
        endDate: LocalDate
    ): Result<Long> = runCatching {

        require(!startDate.isBefore(LocalDate.now())) {
            "Нельзя выбрать прошедшую дату"
        }

        require(!endDate.isBefore(startDate)) {
            "Дата окончания не может быть раньше даты начала"
        }

        database.withTransaction {
            val verification = verificationDao.getLatestByUserIdOnce(userId)

            check(verification?.status == VerificationStatus.APPROVED) {
                "Ваши документы ещё не подтверждены"
            }

            val user = userDao.getById(userId)
                ?: error("Пользователь не найден")

            val car = carDao.getCarWithBrand(carId)?.car
                ?: error("Автомобиль не найден")

            check(car.isActive) {
                "Автомобиль сейчас недоступен"
            }

            val overlapping = rentalDao.findOverlappingRental(
                carId = carId,
                startDate = startDate.toString(),
                endDate = endDate.toString()
            )

            check(overlapping == null) {
                "Выбранный период уже занят"
            }

            val days = ChronoUnit.DAYS.between(startDate, endDate) + 1
            val totalPrice = days * car.pricePerDay

            check(user.balance >= totalPrice) {
                "Недостаточно средств на балансе"
            }

            val status = if (startDate == LocalDate.now()) {
                RentalStatus.ACTIVE
            } else {
                RentalStatus.BOOKED
            }

            val rentalId = rentalDao.insert(
                RentalEntity(
                    userId = userId,
                    carId = carId,
                    startDate = startDate,
                    endDate = endDate,
                    totalPrice = totalPrice,
                    status = status,
                    createdAt = System.currentTimeMillis()
                )
            )

            userDao.updateBalance(
                userId = userId,
                newBalance = user.balance - totalPrice
            )


            transactionDao.insert(
                BalanceTransactionEntity(
                    userId = userId,
                    amount = -totalPrice,
                    type = TransactionType.RENT_PAYMENT,
                    method = null,
                    rentalId = rentalId,
                    createdAt = System.currentTimeMillis()
                )
            )

            rentalId
        }
    }
}
