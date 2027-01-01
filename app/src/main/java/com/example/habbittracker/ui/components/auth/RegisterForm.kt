package com.example.habbittracker.ui.components.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp



@Composable
fun RegisterForm(
    name: String,
    email: String,
    password: String,

    nameError: String?,
    emailError: String?,
    passwordError: String?,

    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,

    onSubmit: () -> Unit,

    modifier: Modifier = Modifier,

    enabled: Boolean = true,
    submission: Int = 0,

    onNameFocusChange: (Boolean) -> Unit = {},
    onEmailFocusChange: (Boolean) -> Unit = {},
    onPasswordFocusChange: (Boolean) -> Unit = {},
    onPasswordVisibilityChange: (Boolean) -> Unit = {}
) {

    val nameFocus = remember { FocusRequester() }
    val emailFocus = remember { FocusRequester() }
    val passwordFocus = remember { FocusRequester() }

    // Не перескакиваем к следующей ошибке, пока пользователь исправляет первую.
    val hasErrors = nameError != null || emailError != null || passwordError != null
    LaunchedEffect(submission, hasErrors, enabled) {
        if (enabled && hasErrors) {
            when {
                nameError != null -> nameFocus
                emailError != null -> emailFocus
                else -> passwordFocus
            }.requestFocus()
        }
    }

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(22.dp)) {
        RegistrationField(
            modifier = Modifier.focusRequester(nameFocus),
            title = "Как тебя зовут?",
            placeholder = "Например, Саша",
            value = name,
            onValueChange = onNameChange,
            errorMessage = nameError,
            enabled = enabled,
            leadingIcon = { Icon(Icons.Outlined.Person, null, Modifier.size(22.dp)) },
            keyboardActions = KeyboardActions(onNext = { emailFocus.requestFocus() }),
            onFocusChange = onNameFocusChange
        )
        RegistrationField(
            modifier = Modifier.focusRequester(emailFocus),
            title = "Электронная почта",
            placeholder = "name@example.com",
            value = email,
            onValueChange = onEmailChange,
            errorMessage = emailError,
            enabled = enabled,
            leadingIcon = { Icon(Icons.Outlined.Email, null, Modifier.size(22.dp)) },
            keyboardType = KeyboardType.Email,
            keyboardActions = KeyboardActions(onNext = { passwordFocus.requestFocus() }),
            onFocusChange = onEmailFocusChange
        )
        Column(Modifier.fillMaxWidth()) {
            RegistrationField(
                modifier = Modifier.focusRequester(passwordFocus),
                title = "Пароль",
                placeholder = "Придумай пароль",
                value = password,
                onValueChange = onPasswordChange,
                errorMessage = passwordError,
                enabled = enabled,
                leadingIcon = { Icon(Icons.Outlined.Lock, null, Modifier.size(22.dp)) },
                keyboardType = KeyboardType.Password,
                isPassword = true,
                imeAction = ImeAction.Go,
                keyboardActions = KeyboardActions(onGo = { if (enabled) onSubmit() }),
                onFocusChange = onPasswordFocusChange,
                onPasswordVisibilityChange = { visible ->
                    if (visible) passwordFocus.requestFocus()
                    onPasswordVisibilityChange(visible)
                }
            )
            Spacer(Modifier.height(12.dp))
            PasswordStrengthIndicator(
                password = password,
                showLabel = passwordError.isNullOrBlank(),
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}
