    package com.example.carrental.data.local

    import androidx.room.TypeConverter
    import com.example.carrental.domain.model.*
    import java.time.LocalDate

    class AppTypeConverters {

        @TypeConverter
        fun fromUserRole(value: UserRole): String = value.name

        @TypeConverter
        fun toUserRole(value: String): UserRole = UserRole.valueOf(value)

        @TypeConverter
        fun fromVerificationStatus(value: VerificationStatus): String = value.name

        @TypeConverter
        fun toVerificationStatus(value: String): VerificationStatus =
            VerificationStatus.valueOf(value)

        @TypeConverter
        fun fromRentalStatus(value: RentalStatus): String = value.name

        @TypeConverter
        fun toRentalStatus(value: String): RentalStatus = RentalStatus.valueOf(value)

        @TypeConverter
        fun fromDriveType(value: DriveType): String = value.name

        @TypeConverter
        fun toDriveType(value: String): DriveType = DriveType.valueOf(value)

        @TypeConverter
        fun fromTransmission(value: Transmission): String = value.name

        @TypeConverter
        fun toTransmission(value: String): Transmission = Transmission.valueOf(value)

        @TypeConverter
        fun fromFuelType(value: FuelType): String = value.name

        @TypeConverter
        fun toFuelType(value: String): FuelType = FuelType.valueOf(value)

        @TypeConverter
        fun fromTransactionType(value: TransactionType): String = value.name

        @TypeConverter
        fun toTransactionType(value: String): TransactionType =
            TransactionType.valueOf(value)

        @TypeConverter
        fun fromPaymentMethod(value: PaymentMethod?): String? = value?.name

        @TypeConverter
        fun toPaymentMethod(value: String?): PaymentMethod? =
            value?.let { PaymentMethod.valueOf(it) }

        @TypeConverter
        fun fromLocalDate(value: LocalDate): String = value.toString()

        @TypeConverter
        fun toLocalDate(value: String): LocalDate = LocalDate.parse(value)
    }
