package com.example.carrental.domain.logic

object AuthValidators {

    fun validateLogin(login: String): String? {
        return when {
            login.isBlank() -> "Введите логин"
            login.trim().length < 3 -> "Минимум 3 символа"
            else -> null
        }
    }

    fun validatePassword(password: String): String? {
        return when {
            password.isBlank() -> "Введите пароль"
            password.length < 6 -> "Минимум 6 символов"
            else -> null
        }
    }

    fun validatePasswordConfirmation(
        password: String,
        confirmation: String
    ): String? {
        return when {
            confirmation.isBlank() -> "Повторите пароль"
            password != confirmation -> "Пароли не совпадают"
            else -> null
        }
    }

    fun validateRequired(value: String, fieldName: String): String? {
        return if (value.isBlank()) "Введите $fieldName" else null
    }
}
