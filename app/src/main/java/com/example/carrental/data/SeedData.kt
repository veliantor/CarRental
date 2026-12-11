package com.example.carrental.data

import com.example.carrental.data.local.entity.BrandEntity
import com.example.carrental.data.local.entity.CarEntity
import com.example.carrental.data.local.entity.RoleEntity
import com.example.carrental.data.local.entity.UserEntity
import com.example.carrental.data.security.PasswordHasher
import com.example.carrental.domain.model.DriveType
import com.example.carrental.domain.model.FuelType
import com.example.carrental.domain.model.Transmission

suspend fun AppContainer.seedDatabase() {
    roleDao.insertAll(
        listOf(
            RoleEntity(name = "USER"),
            RoleEntity(name = "ADMIN")
        )
    )

    val adminRole = roleDao.getByName("ADMIN")
        ?: error("Роль ADMIN не найдена")

    if (userDao.countByLogin("admin") == 0) {
        val salt = PasswordHasher.generateSalt()

        userDao.insert(
            UserEntity(
                login = "admin",
                passwordHash = PasswordHasher.hashPassword("admin123", salt),
                salt = salt,
                lastName = "Администратор",
                firstName = "Система",
                middleName = "",
                roleId = adminRole.id
            )
        )
    }

    val brandNames = listOf(
        "Audi",
        "Toyota",
        "Mercedes-Benz",
        "Honda",
        "Chevrolet",
        "Renault",
        "Mazda",
        "Ford",
        "Škoda",
        "Volkswagen",
        "Nissan",
        "Kia",
        "Hyundai",
        "Lada",
        "BMW"
    )

    brandDao.insertAll(
        brandNames.map { BrandEntity(name = it) }
    )

    if (carDao.count() == 0) {
        val brands = brandDao.getAllOnce().associateBy { it.name }

        fun brandId(name: String): Long =
            brands[name]?.id ?: error("Марка $name не найдена")

        carDao.insertAll(
            listOf(
                CarEntity(
                    brandId = brandId("Audi"),
                    model = "A4",
                    year = 2022,
                    color = "Чёрный",
                    driveType = DriveType.AWD,
                    horsepower = 190,
                    transmission = Transmission.AT,
                    fuelType = FuelType.PETROL,
                    pricePerDay = 6500,
                    description = "Комфортный бизнес-седан с полным приводом.",
                    photoPath = "a4"
                ),
                CarEntity(
                    brandId = brandId("Toyota"),
                    model = "Camry",
                    year = 2023,
                    color = "Белый",
                    driveType = DriveType.FWD,
                    horsepower = 200,
                    transmission = Transmission.AT,
                    fuelType = FuelType.PETROL,
                    pricePerDay = 6000,
                    description = "Просторный и надёжный седан для поездок по городу и трассе.",
                    photoPath = "camry"
                ),
                CarEntity(
                    brandId = brandId("Mercedes-Benz"),
                    model = "C-Class",
                    year = 2022,
                    color = "Серебристый",
                    driveType = DriveType.RWD,
                    horsepower = 204,
                    transmission = Transmission.AT,
                    fuelType = FuelType.PETROL,
                    pricePerDay = 7500,
                    description = "Премиальный седан с современным оснащением.",
                    photoPath = "cclass"
                ),
                CarEntity(
                    brandId = brandId("Honda"),
                    model = "Civic",
                    year = 2021,
                    color = "Синий",
                    driveType = DriveType.FWD,
                    horsepower = 158,
                    transmission = Transmission.CVT,
                    fuelType = FuelType.PETROL,
                    pricePerDay = 4000,
                    description = "Экономичный городской автомобиль с динамичным характером.",
                    photoPath = "civic"
                ),
                CarEntity(
                    brandId = brandId("Chevrolet"),
                    model = "Cruze",
                    year = 2019,
                    color = "Чёрный",
                    driveType = DriveType.FWD,
                    horsepower = 153,
                    transmission = Transmission.AT,
                    fuelType = FuelType.PETROL,
                    pricePerDay = 3000,
                    description = "Практичный автомобиль для повседневных поездок.",
                    photoPath = "cruze"
                ),
                CarEntity(
                    brandId = brandId("Renault"),
                    model = "Duster",
                    year = 2022,
                    color = "Коричневый",
                    driveType = DriveType.AWD,
                    horsepower = 143,
                    transmission = Transmission.AT,
                    fuelType = FuelType.PETROL,
                    pricePerDay = 4500,
                    description = "Универсальный кроссовер для города и загородных поездок.",
                    photoPath = "duster"
                ),
                CarEntity(
                    brandId = brandId("Mazda"),
                    model = "6",
                    year = 2021,
                    color = "Красный",
                    driveType = DriveType.FWD,
                    horsepower = 194,
                    transmission = Transmission.AT,
                    fuelType = FuelType.PETROL,
                    pricePerDay = 5000,
                    description = "Стильный седан с выразительным дизайном.",
                    photoPath = "mazda6"
                ),
                CarEntity(
                    brandId = brandId("Ford"),
                    model = "Mustang",
                    year = 2020,
                    color = "Красный",
                    driveType = DriveType.RWD,
                    horsepower = 310,
                    transmission = Transmission.AT,
                    fuelType = FuelType.PETROL,
                    pricePerDay = 10000,
                    description = "Спортивное купе с мощным двигателем.",
                    photoPath = "mustang"
                ),
                CarEntity(
                    brandId = brandId("Škoda"),
                    model = "Octavia",
                    year = 2022,
                    color = "Белый",
                    driveType = DriveType.FWD,
                    horsepower = 150,
                    transmission = Transmission.ROBOT,
                    fuelType = FuelType.PETROL,
                    pricePerDay = 4000,
                    description = "Вместительный и практичный автомобиль.",
                    photoPath = "octavia"
                ),
                CarEntity(
                    brandId = brandId("Volkswagen"),
                    model = "Polo",
                    year = 2021,
                    color = "Красный",
                    driveType = DriveType.FWD,
                    horsepower = 110,
                    transmission = Transmission.AT,
                    fuelType = FuelType.PETROL,
                    pricePerDay = 3000,
                    description = "Компактный автомобиль для городских поездок.",
                    photoPath = "polo"
                ),
                CarEntity(
                    brandId = brandId("Nissan"),
                    model = "Qashqai",
                    year = 2022,
                    color = "Серый",
                    driveType = DriveType.FWD,
                    horsepower = 144,
                    transmission = Transmission.CVT,
                    fuelType = FuelType.PETROL,
                    pricePerDay = 4500,
                    description = "Комфортный городской кроссовер.",
                    photoPath = "qashqai"
                ),
                CarEntity(
                    brandId = brandId("Kia"),
                    model = "Rio",
                    year = 2021,
                    color = "Белый",
                    driveType = DriveType.FWD,
                    horsepower = 123,
                    transmission = Transmission.AT,
                    fuelType = FuelType.PETROL,
                    pricePerDay = 2800,
                    description = "Экономичный и удобный городской седан.",
                    photoPath = "rio"
                ),
                CarEntity(
                    brandId = brandId("Hyundai"),
                    model = "Solaris",
                    year = 2021,
                    color = "Синий",
                    driveType = DriveType.FWD,
                    horsepower = 123,
                    transmission = Transmission.AT,
                    fuelType = FuelType.PETROL,
                    pricePerDay = 2800,
                    description = "Надёжный автомобиль для повседневного использования.",
                    photoPath = "solaris"
                ),
                CarEntity(
                    brandId = brandId("Lada"),
                    model = "Vesta",
                    year = 2022,
                    color = "Серебристый",
                    driveType = DriveType.FWD,
                    horsepower = 106,
                    transmission = Transmission.MT,
                    fuelType = FuelType.PETROL,
                    pricePerDay = 2500,
                    description = "Доступный отечественный седан.",
                    photoPath = "vesta"
                ),
                CarEntity(
                    brandId = brandId("BMW"),
                    model = "X5",
                    year = 2022,
                    color = "Синий",
                    driveType = DriveType.AWD,
                    horsepower = 340,
                    transmission = Transmission.AT,
                    fuelType = FuelType.PETROL,
                    pricePerDay = 9000,
                    description = "Мощный премиальный внедорожник с полным приводом.",
                    photoPath = "x5"
                )
            )
        )
    }
}

