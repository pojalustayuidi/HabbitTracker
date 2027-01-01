package com.example.habbittracker.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import com.example.habbittracker.data.local.TokenManager
import com.example.habbittracker.data.repository.AuthRepository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val repository: AuthRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _emailError = MutableStateFlow<String?>(null)
    val emailError = _emailError.asStateFlow()

    private val _passwordError = MutableStateFlow<String?>(null)
    val passwordError = _passwordError.asStateFlow()

    private val _nameError = MutableStateFlow<String?>(null)
    val nameError = _nameError.asStateFlow()

    private val _authState =
        MutableStateFlow<AuthState>(AuthState.Idle)

    val authState: StateFlow<AuthState> =
        _authState.asStateFlow()

    fun resetState() {
        _authState.value = AuthState.Idle
        _nameError.value = null
        _emailError.value = null
        _passwordError.value = null
    }


    fun register(
        email: String,
        nickname: String,
        password: String
    ) {
        if (_authState.value == AuthState.Loading || _authState.value == AuthState.Success) return

        val address = email.trim()
        val name = nickname.trim()
        clearServerError()
        _nameError.value = RegistrationRules.nameError(name)
        _emailError.value = RegistrationRules.emailError(
            address, android.util.Patterns.EMAIL_ADDRESS.matcher(address).matches()
        )
        _passwordError.value = RegistrationRules.passwordError(password)
        if (_nameError.value != null || _emailError.value != null || _passwordError.value != null) return

        _authState.value = AuthState.Loading
        viewModelScope.launch {
            val response = try {
                repository.register(address, name, password)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: retrofit2.HttpException) {
                _authState.value = when (e.code()) {
                    400, 422 -> AuthState.Error("Проверь данные и попробуй ещё раз")
                    401, 403 -> AuthState.Error("Сервер отклонил регистрацию (HTTP ${e.code()})")
                    404 -> AuthState.Error("Сервис регистрации не найден (HTTP 404)")
                    409 -> {
                        _emailError.value = "Эта почта уже занята. Попробуй войти"
                        AuthState.Idle
                    }
                    429 -> AuthState.Error("Слишком много попыток. Попробуй чуть позже")
                    else -> AuthState.Error("Сервер временно недоступен. Попробуй позже")
                }
                return@launch
            } catch (e: java.io.IOException) {
                _authState.value = AuthState.Error("Нет связи с сервером. Проверь интернет и повтори попытку")
                return@launch
            } catch (e: Exception) {
                _authState.value = AuthState.Error("Не удалось завершить регистрацию. Попробуй войти")
                return@launch
            }

            try {
                check(response.token.isNotBlank())
                tokenManager.saveToken(response.token)
                _authState.value = AuthState.Success
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                _authState.value = AuthState.Error("Аккаунт создан. Не удалось сохранить сеанс. Войди снова")
            }
        }
    }

    fun consumeRegistrationSuccess(): Boolean =
        _authState.compareAndSet(AuthState.Success, AuthState.Idle)

    fun onLoginEmailEdited() {
        _emailError.value = null
        clearServerError()
    }

    fun onLoginPasswordEdited() {
        _passwordError.value = null
        clearServerError()
    }

    fun onRegisterNameEdited() {
        _nameError.value = null
        clearServerError()
    }

    fun onRegisterEmailEdited() {
        _emailError.value = null
        clearServerError()
    }

    fun onRegisterPasswordEdited() {
        _passwordError.value = null
        clearServerError()
    }


    private fun clearServerError() {
        if (_authState.value is AuthState.Error) {
            _authState.value = AuthState.Idle
        }
    }

    fun login(
        email: String,
        password: String
    ) {
        if (_authState.value is AuthState.Loading) return

        _emailError.value = null
        _passwordError.value = null

        var isValid = true

        if (!android.util.Patterns.EMAIL_ADDRESS
                .matcher(email)
                .matches()
        ) {
            _emailError.value = "Некорректный Email"
            isValid = false
        }

        if (password.isBlank()) {
            _passwordError.value = "Введите пароль"
            isValid = false
        }

        if (!isValid) return

        _authState.value = AuthState.Loading

        viewModelScope.launch {
            try {
                val response = repository.login(
                    email,
                    password
                )

                tokenManager.saveToken(response.token)

                _authState.value = AuthState.Success

            } catch (e: retrofit2.HttpException) {

                val errorMessage = when (e.code()) {
                    401 -> "Неверная почта или пароль"
                    403 -> "Сервер отклонил вход (HTTP 403)"
                    404 -> "Пользователь не найден"
                    else -> "Ошибка сервера: ${e.code()}"
                }

                _authState.value =
                    AuthState.Error(errorMessage)

            } catch (e: java.io.IOException) {

                _authState.value = AuthState.Error(
                    "Не удалось связаться с сервером. Попробуйте ещё раз."
                )

            } catch (e: Exception) {

                _authState.value = AuthState.Error(
                    e.message ?: "Неизвестная ошибка"
                )
            }
        }
    }
}