package com.example.habbittracker.ui.components.auth

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.habbittracker.ui.theme.*

@Composable
internal fun RegistrationField(
    title: String, placeholder: String, value: String, onValueChange: (String) -> Unit,
    errorMessage: String?, enabled: Boolean, leadingIcon: @Composable () -> Unit,
    keyboardActions: KeyboardActions, onFocusChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier, keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next, isPassword: Boolean = false,
    onPasswordVisibilityChange: (Boolean) -> Unit = {}
) {
    var focused by remember { mutableStateOf(false) }
    var revealed by remember { mutableStateOf(false) }
    val invalid = !errorMessage.isNullOrBlank()
    val accent by animateColorAsState(when {
        invalid -> CoinError
        focused -> CoinGreen
        else -> Color(0xFF476A5D)
    }, tween(170), label = "fieldIcon")
    val chip by animateColorAsState(when {
        invalid -> CoinErrorBackground
        focused -> Color(0xFFD8F1DE)
        else -> Color(0xFFEEF4EF)
    }, tween(170), label = "fieldTint")
    val complete = !invalid && !focused && when (keyboardType) {
        KeyboardType.Email -> android.util.Patterns.EMAIL_ADDRESS.matcher(value.trim()).matches()
        KeyboardType.Text -> value.isNotBlank() && value.trim().length <= 80
        else -> false
    }
    Column(Modifier.fillMaxWidth()) {
        Text(title, color = if (focused || invalid) accent else CoinTextPrimary,
            fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 22.sp,
            letterSpacing = (-.2).sp, modifier = Modifier.padding(start = 2.dp))
        Spacer(Modifier.height(9.dp))
        OutlinedTextField(
            value = value, onValueChange = onValueChange,
            modifier = modifier.fillMaxWidth().heightIn(min = 62.dp)
                .semantics { contentDescription = title }
                .onFocusChanged {
                    focused = it.isFocused
                    if (!focused && revealed) {
                        revealed = false
                        onPasswordVisibilityChange(false)
                    }
                    onFocusChange(focused)
                },
            singleLine = true, enabled = enabled, isError = invalid,
            shape = RoundedCornerShape(19.dp),
            textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 17.sp,
                fontWeight = FontWeight.Medium, letterSpacing = 0.sp),
            placeholder = { Text(placeholder, fontSize = 16.sp, letterSpacing = 0.sp) },
            leadingIcon = {
                Box(Modifier.padding(start = 12.dp, end = 4.dp).size(36.dp)
                    .background(chip, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                    CompositionLocalProvider(LocalContentColor provides accent) { leadingIcon() }
                }
            },
            trailingIcon = if (isPassword) ({
                IconButton(enabled = enabled, onClick = {
                    revealed = !revealed
                    onPasswordVisibilityChange(revealed)
                }) {
                    Icon(if (revealed) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        if (revealed) "Скрыть пароль" else "Показать пароль", tint = accent)
                }
            }) else if (complete) ({
                Icon(Icons.Rounded.CheckCircle, null, Modifier.size(20.dp), tint = CoinGreen)
            }) else null,
            visualTransformation = if (isPassword && !revealed) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction,
                capitalization = if (keyboardType == KeyboardType.Text) KeyboardCapitalization.Words else KeyboardCapitalization.None),
            keyboardActions = keyboardActions,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFFFAFFFB), unfocusedContainerColor = Color.White,
                errorContainerColor = Color(0xFFFFF8F6), errorBorderColor = CoinError,
                focusedBorderColor = CoinGreen, unfocusedBorderColor = Color(0xFFD5DFD8),
                focusedTextColor = CoinTextPrimary, unfocusedTextColor = CoinTextPrimary,
                errorTextColor = CoinTextPrimary, cursorColor = CoinGreen,
                focusedPlaceholderColor = CoinTextSecondary, unfocusedPlaceholderColor = CoinTextSecondary
            )
        )
        if (invalid) Text(errorMessage.orEmpty(), color = CoinError, fontSize = 14.sp,
            modifier = Modifier.padding(start = 3.dp, top = 6.dp).semantics { liveRegion = LiveRegionMode.Polite })
    }
}
