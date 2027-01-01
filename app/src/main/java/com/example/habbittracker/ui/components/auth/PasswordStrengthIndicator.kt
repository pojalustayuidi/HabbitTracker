package com.example.habbittracker.ui.components.auth

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.example.habbittracker.presentation.auth.RegistrationRules
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.habbittracker.ui.theme.CoinError
import com.example.habbittracker.ui.theme.CoinGreen
import com.example.habbittracker.ui.theme.CoinTextSecondary

// Возможные уровни надёжности пароля
private enum class PasswordStrength(
    val level: Int,
    val title: String,
    val color: Color
) {

    EMPTY(
        level = 0,
        title = "Минимум 6 символов",
        color = CoinTextSecondary
    ),

    WEAK(
        level = 1,
        title = "Слабый пароль",
        color = CoinError
    ),

    MEDIUM(
        level = 2,
        title = "Средний пароль",
        color = Color(0xFFAD5B00)
    ),

    GOOD(
        level = 3,
        title = "Хороший пароль",
        color = Color(0xFF7442AC)
    ),

    STRONG(
        level = 4,
        title = "Сильный пароль",
        color = CoinGreen
    )
}

// Упрощённая оценка пароля
private fun calculatePasswordStrength(
    password: String
): PasswordStrength {

    if (password.isEmpty()) {
        return PasswordStrength.EMPTY
    }

    if (RegistrationRules.passwordError(password) != null) {
        return PasswordStrength.WEAK
    }

    // Простые повторяющиеся символы
    if (password.toSet().size <= 2) {
        return PasswordStrength.WEAK
    }

    // Несколько распространённых шаблонов
    val commonPasswords = setOf(
        "123456",
        "12345678",
        "123456789",
        "1234567890",
        "password",
        "password123",
        "qwerty",
        "qwerty123"
    )

    if (password.lowercase() in commonPasswords) {
        return PasswordStrength.WEAK
    }

    var score = 0

    // Длина пароля
    if (password.length >= 8) {
        score++
    }

    if (password.length >= 12) {
        score++
    }

    if (password.length >= 16) {
        score++
    }

    // Разные регистры букв
    if (
        password.any { it.isUpperCase() } &&
        password.any { it.isLowerCase() }
    ) {
        score++
    }

    // Наличие цифр
    if (password.any { it.isDigit() }) {
        score++
    }

    // Наличие специальных символов
    if (password.any {
            !it.isLetterOrDigit() && !it.isWhitespace()
        }
    ) {
        score++
    }

    return when {
        password.length < 8 -> PasswordStrength.WEAK

        score >= 5 && password.length >= 12 ->
            PasswordStrength.STRONG

        score >= 3 ->
            PasswordStrength.GOOD

        score >= 2 ->
            PasswordStrength.MEDIUM

        else ->
            PasswordStrength.WEAK
    }
}

@Composable
fun PasswordStrengthIndicator(
    password: String,
    modifier: Modifier = Modifier,
    showLabel: Boolean = true
) {

    val strength = remember(password) { calculatePasswordStrength(password) }
    val hint = when {
        password.isEmpty() -> strength.title
        password.length < 6 -> "Минимум 6 символов"
        else -> RegistrationRules.passwordError(password) ?: strength.title
    }

    // Цвет незаполненных сегментов
    val inactiveColor = Color(0xFFE1E7E1)

    // Плавное изменение цвета текста
    val animatedTextColor by animateColorAsState(
        targetValue = if (password.length < 6) CoinTextSecondary else strength.color,
        animationSpec = tween(250),
        label = "passwordStrengthTextColor"
    )

    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        if (showLabel) {
            Text(
                text = hint, color = animatedTextColor,
                fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f).padding(end = 12.dp)
            )
        }
        Row(
            modifier = if (showLabel) Modifier.width(86.dp) else Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            repeat(4) { index ->
                val color by animateColorAsState(
                    if (password.length in 1..5 && index == 0) Color(0xFFE7AB46) else if (index < strength.level) strength.color else inactiveColor,
                    animationSpec = tween(210, delayMillis = index * 30),
                    label = "passwordSegment$index"
                )
                Box(Modifier.weight(1f).height(5.dp).clip(CircleShape).background(color))
            }
        }
    }
}
