package com.example.carrental.domain.model

enum class UserRole {
    USER, ADMIN
}

enum class VerificationStatus {
    PENDING, APPROVED, REJECTED
}

enum class RentalStatus {
    BOOKED, ACTIVE, COMPLETED, CANCELLED
}

enum class DriveType {
    FWD, RWD, AWD
}

enum class Transmission {
    AT, MT, CVT, ROBOT
}

enum class FuelType {
    PETROL, DIESEL, HYBRID, ELECTRIC
}

enum class TransactionType {
    TOPUP, RENT_PAYMENT, RENT_EXTENSION, REFUND
}

enum class PaymentMethod {
    CARD, SBP, WALLET
}
