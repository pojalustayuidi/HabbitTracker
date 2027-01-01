package com.example.habbittracker.ui.components.registerScreen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.habbittracker.ui.theme.CoinBorder
import com.example.habbittracker.ui.theme.CoinError
import com.example.habbittracker.ui.theme.CoinGreen
import com.example.habbittracker.ui.theme.CoinSurface
import com.example.habbittracker.ui.theme.CoinTextPrimary
import com.example.habbittracker.ui.theme.CoinTextSecondary

@Composable
fun CoinHabitTextField(
    imeAction: ImeAction = ImeAction.Next,
    title: String,
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit,
    leadingIcon: (@Composable () -> Unit)? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    errorMessage: String? = null,
    enabled: Boolean = true,
    onFocusChange: (Boolean) -> Unit = {},
    onPasswordVisibilityChange: (Boolean) -> Unit = {},
    hideOnBlur: Boolean = false,
    modifier: Modifier = Modifier
) {

    // Состояние видимости пароля
    var passwordVisible by remember {
        mutableStateOf(false)
    }

    // Состояние фокуса поля
    var isFocused by remember {
        mutableStateOf(false)
    }

    // Проверяем наличие ошибки
    val hasError = !errorMessage.isNullOrBlank()

    // Анимация цвета заголовка
    val titleColor by animateColorAsState(
        targetValue = when {
            hasError -> CoinError
            isFocused -> CoinGreen
            else -> CoinTextPrimary
        },
        animationSpec = tween(200),
        label = "titleColor"
    )

    // Анимация цвета иконок
    val iconColor by animateColorAsState(
        targetValue = when {
            hasError -> CoinError
            isFocused -> CoinGreen
            else -> CoinTextSecondary
        },
        animationSpec = tween(200),
        label = "iconColor"
    )

    Column(
        modifier = modifier.fillMaxWidth()
    ) {

        // Название поля
        Text(
            text = title,
            color = titleColor,
            fontSize = 15.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 4.dp)
        )

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        // Поле ввода
        OutlinedTextField(
            value = value,

            onValueChange = onValueChange,

            enabled = enabled,

            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 58.dp)
                .onFocusChanged { focusState ->

                    isFocused = focusState.isFocused

                    if (!isFocused && hideOnBlur && passwordVisible) {
                        passwordVisible = false
                        onPasswordVisibilityChange(false)
                    }
                    onFocusChange(isFocused)
                },

            singleLine = true,

            isError = hasError,

            shape = RoundedCornerShape(18.dp),

            textStyle = MaterialTheme.typography.bodyLarge.copy(
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            ),

            // Текст-подсказка
            placeholder = {
                Text(
                    text = placeholder,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Normal
                )
            },

            // Левая иконка
            leadingIcon = leadingIcon,

            // Правая иконка для пароля
            trailingIcon = if (isPassword) {

                {
                    IconButton(
                        enabled = enabled,

                        onClick = {
                            passwordVisible = !passwordVisible

                            onPasswordVisibilityChange(
                                passwordVisible
                            )
                        }
                    ) {

                        Icon(
                            imageVector = if (passwordVisible) {
                                Icons.Rounded.VisibilityOff
                            } else {
                                Icons.Rounded.Visibility
                            },

                            contentDescription = if (passwordVisible) {
                                "Скрыть пароль"
                            } else {
                                "Показать пароль"
                            },

                            tint = iconColor,

                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

            } else null,

            // Скрытие пароля
            visualTransformation = if (
                isPassword && !passwordVisible
            ) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },

            // Настройки клавиатуры
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                imeAction = imeAction
            ),

            keyboardActions = keyboardActions,

            // Цветовая схема
            colors = OutlinedTextFieldDefaults.colors(

                // Цвет текста
                focusedTextColor = CoinTextPrimary,
                unfocusedTextColor = CoinTextPrimary,
                errorTextColor = CoinTextPrimary,
                disabledTextColor = CoinTextSecondary,

                // Цвет рамки
                focusedBorderColor = CoinGreen,
                unfocusedBorderColor = CoinBorder,
                errorBorderColor = CoinError,

                // Цвет фона
                focusedContainerColor = CoinSurface,
                unfocusedContainerColor = CoinSurface,
                errorContainerColor = CoinSurface,
                disabledContainerColor = CoinSurface,

                // Цвет курсора
                cursorColor = CoinGreen,
                errorCursorColor = CoinError,

                // Цвет подсказки
                focusedPlaceholderColor =
                    CoinTextSecondary.copy(alpha = 0.75f),

                unfocusedPlaceholderColor =
                    CoinTextSecondary.copy(alpha = 0.75f),

                errorPlaceholderColor =
                    CoinTextSecondary.copy(alpha = 0.75f),

                // Цвет левой иконки
                focusedLeadingIconColor = iconColor,
                unfocusedLeadingIconColor = iconColor,
                errorLeadingIconColor = iconColor
            )
        )

        // Анимированное сообщение об ошибке
        AnimatedVisibility(
            visible = hasError,

            enter = fadeIn(
                animationSpec = tween(180)
            ) + expandVertically(
                animationSpec = tween(180)
            ),

            exit = fadeOut(
                animationSpec = tween(150)
            ) + shrinkVertically(
                animationSpec = tween(150)
            )
        ) {

            Text(
                text = errorMessage.orEmpty(),

                color = CoinError,

                fontSize = 13.sp,

                fontWeight = FontWeight.Medium,

                modifier = Modifier.padding(
                    start = 6.dp,
                    top = 6.dp
                )
            )
        }
    }
}