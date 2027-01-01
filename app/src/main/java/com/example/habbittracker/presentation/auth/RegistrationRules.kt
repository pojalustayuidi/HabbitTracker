package com.example.habbittracker.presentation.auth

internal object RegistrationRules {
    fun nameError(name: String): String? = when {
        name.isBlank() -> "Введи имя"
        name.length > 80 -> "Сократи имя до 80 символов"
        else -> null
    }

    fun emailError(email: String, validFormat: Boolean): String? = when {
        email.isBlank() -> "Введи почту"
        email.length > 254 -> "Адрес слишком длинный"
        !validFormat -> "Проверь адрес почты"
        else -> null
    }

    fun passwordError(password: String): String? = when {
        password.isBlank() -> "Придумай пароль"
        password.length < 6 -> "Нужно хотя бы 6 символов"
        password.toByteArray(Charsets.UTF_8).size > 72 -> "Сократи пароль до 72 байт. Кириллица занимает по 2 байта"
        else -> null
    }
}
