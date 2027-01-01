package com.example.habbittracker.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.rounded.Check
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import kotlinx.coroutines.delay
import androidx.compose.animation.core.*
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.habbittracker.ui.components.auth.Reaction
import com.example.habbittracker.ui.components.auth.RegistrationMascot
import com.example.habbittracker.presentation.auth.AuthState
import com.example.habbittracker.presentation.auth.AuthViewModel
import com.example.habbittracker.ui.components.auth.AuthErrorBanner
import com.example.habbittracker.ui.components.auth.RegisterForm
import com.example.habbittracker.ui.components.auth.RegisterHeader
import com.example.habbittracker.ui.theme.*

private enum class RegisterField { NAME, EMAIL, PASSWORD }

@Composable
fun RegisterScreen(
    onNextClick: () -> Unit,
    viewModel: AuthViewModel,
    onLoginClick: () -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var focused by remember { mutableStateOf<RegisterField?>(null) }
    var passwordVisible by remember { mutableStateOf(false) }

    fun focus(field: RegisterField, active: Boolean) {
        if (active) focused = field else if (focused == field) focused = null
    }

    val nameError by viewModel.nameError.collectAsState()
    val emailError by viewModel.emailError.collectAsState()
    val passwordError by viewModel.passwordError.collectAsState()
    val auth by viewModel.authState.collectAsState()
    val loading = auth is AuthState.Loading
    var leaving by remember { mutableStateOf(false) }
    var submission by remember { mutableIntStateOf(0) }
    val success = auth is AuthState.Success || leaving
    val locked = loading || success
    val serverError = (auth as? AuthState.Error)?.message
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current

    val submit: () -> Unit = {
        if (!locked) {
            submission++
            viewModel.register(nickname = name, email = email, password = password)
            if (viewModel.authState.value == AuthState.Loading) {
                focusManager.clearFocus()
                keyboard?.hide()
            }
        }
    }
    // Back dismisses editing but never returns to onboarding.
    BackHandler {
        keyboard?.hide()
        focusManager.clearFocus()
    }
    val next by rememberUpdatedState(onNextClick)
    LaunchedEffect(success) {
        if (success) {
            password = ""
            delay(1000)
            if (viewModel.consumeRegistrationSuccess()) {
                leaving = true
                next()
            }
        }
    }

    if (success) {
        RegistrationComplete()
        return
    }

    // Персонажу достаточно названия позы, текст полей ему не передаётся.
    val pose = when {
        loading -> Reaction.Loading
        passwordVisible -> Reaction.Cover
        focused == RegisterField.PASSWORD -> Reaction.Peek
        focused == RegisterField.EMAIL -> Reaction.Email
        focused == RegisterField.NAME -> Reaction.Name
        serverError != null || nameError != null || emailError != null || passwordError != null ->
            Reaction.Error
        else -> Reaction.Idle
    }

    val entrance = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        entrance.animateTo(1f, tween(480, easing = LinearEasing))
    }

    Scaffold(containerColor = CoinBackground) { bars ->
        BoxWithConstraints(
            Modifier.fillMaxSize().padding(bars).consumeWindowInsets(bars).imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            // Keep the portrait visible above the scrolling form, even with the IME open.
            val expanded = ((maxHeight.value - 415f) / 320f).coerceIn(0f, 1f)
            val toolbar = maxHeight >= 204.dp
            Column(
                Modifier.widthIn(max = 480.dp).fillMaxSize().padding(horizontal = if (maxWidth < 360.dp) 18.dp else 24.dp)
            ) {
                RegisterHeader(
                    modifier = Modifier.appear(entrance, 0f)
                        .then(if (toolbar) Modifier else Modifier.height(0.dp).clipToBounds()),
                    expanded = expanded
                ) {
                    RegistrationMascot(
                        pose = pose,
                        cursor = when (focused) {
                            RegisterField.NAME -> .12f + .70f * name.length.coerceAtMost(16) / 16f
                            RegisterField.EMAIL -> .32f + .64f * email.length.coerceAtMost(25) / 25f
                            else -> .5f
                        }
                    )
                }
                Column(
                    Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState())
                        .padding(top = (12 + 18 * expanded).dp, bottom = 12.dp)
                ) {
                    Column(Modifier.fillMaxWidth().appear(entrance, .14f)) {
                        RegisterForm(
                            name = name, email = email, password = password,
                            nameError = nameError, emailError = emailError, passwordError = passwordError,
                            enabled = !loading,
                            submission = submission,
                            onNameChange = { name = it; viewModel.onRegisterNameEdited() },
                            onEmailChange = { email = it; viewModel.onRegisterEmailEdited() },
                            onPasswordChange = { password = it; viewModel.onRegisterPasswordEdited() },
                            onNameFocusChange = { focus(RegisterField.NAME, it) },
                            onEmailFocusChange = { focus(RegisterField.EMAIL, it) },
                            onPasswordFocusChange = { focus(RegisterField.PASSWORD, it) },
                            onPasswordVisibilityChange = { passwordVisible = it },
                            onSubmit = submit
                        )
                    }
                    AuthErrorBanner(message = serverError,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                    Box(Modifier.fillMaxWidth().appear(entrance, .28f)) {
                        RegisterActions(loading, submit, onLoginClick)
                    }
                }
            }
        }
    }
}

@Composable
private fun RegisterActions(loading: Boolean, submit: () -> Unit, login: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(top = 28.dp)) {
        Button(
            onClick = submit,
            enabled = !loading,
            shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = CoinGreen, contentColor = Color.White,
                disabledContainerColor = CoinGreen,
                disabledContentColor = Color.White
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 1.dp)
        ) {
            Crossfade(
                loading, modifier = Modifier.fillMaxWidth(),
                animationSpec = tween(160), label = "registerProgress"
            ) { busy ->
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    if (busy) {
                        CircularProgressIndicator(
                            Modifier.size(24.dp).semantics {
                                contentDescription = "Создаём аккаунт"
                            },
                            color = Color.White, strokeWidth = 2.dp
                        )
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "Создать аккаунт", fontSize = 18.sp, fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center, modifier = Modifier.weight(1f, fill = false)
                            )
                            Spacer(Modifier.width(12.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        TextButton(onClick = login, enabled = !loading, modifier = Modifier.fillMaxWidth()) {
            Text(
                buildAnnotatedString {
                    append("Уже есть аккаунт? ")
                    withStyle(SpanStyle(color = CoinGreen, fontWeight = FontWeight.Bold)) { append("Войти") }
                },
                color = CoinTextSecondary, textAlign = TextAlign.Center, fontSize = 16.sp
            )
        }
    }
}

@Composable
private fun RegistrationComplete() {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) { progress.animateTo(1f, tween(320, easing = LinearOutSlowInEasing)) }
    Column(
        Modifier.fillMaxSize().background(CoinBackground).safeDrawingPadding()
            .verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            Modifier.size(104.dp).graphicsLayer {
                scaleX = .72f + .28f * progress.value
                scaleY = scaleX
                alpha = progress.value
            }.background(CoinLightGreen, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Rounded.Check, contentDescription = null, tint = Color.White,
                modifier = Modifier.size(76.dp).background(CoinGreen, CircleShape).padding(14.dp)
            )
        }
        Spacer(Modifier.height(20.dp))
        Text(
            "Аккаунт создан", color = CoinTextPrimary, fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
        )
    }
}

// Keep layout and input available throughout the entrance.
private fun Modifier.appear(progress: Animatable<Float, AnimationVector1D>, start: Float) =
    graphicsLayer {
        val t = ((progress.value - start) / .72f).coerceIn(0f, 1f)
        val eased = LinearOutSlowInEasing.transform(t)
        alpha = .64f + .36f * eased
        translationY = 12.dp.toPx() * (1f - eased)
    }
