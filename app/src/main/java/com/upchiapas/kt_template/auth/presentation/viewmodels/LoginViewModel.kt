package com.upchiapas.kt_template.auth.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.upchiapas.kt_template.KtApplication
import com.upchiapas.kt_template.auth.domain.model.LoginCredentials
import com.upchiapas.kt_template.auth.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(email: String) {
        _uiState.update {
            it.copy(
                email = email,
                emailError = null,
                generalError = null
            )
        }
    }

    fun onContrasenaChange(contrasena: String) {
        _uiState.update {
            it.copy(
                contrasena = contrasena,
                contrasenaError = null,
                generalError = null
            )
        }
    }

    fun onTogglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun onLoginSubmit() {
        val state = _uiState.value
        val trimmedEmail = state.email.trim()

        val emailError = when {
            trimmedEmail.isBlank() -> "El correo electrónico es obligatorio"
            !AuthValidators.isValidEmail(trimmedEmail) -> "Ingresa un formato de correo válido"
            else -> null
        }

        val contrasenaError = when {
            state.contrasena.isBlank() -> "La contraseña es obligatoria"
            else -> null
        }

        if (emailError != null || contrasenaError != null) {
            _uiState.update {
                it.copy(
                    emailError = emailError,
                    contrasenaError = contrasenaError,
                    generalError = null
                )
            }
            return
        }

        _uiState.update { it.copy(isLoading = true, generalError = null) }

        viewModelScope.launch {
            val result = authRepository.login(
                LoginCredentials(
                    email = trimmedEmail,
                    contrasena = state.contrasena
                )
            )
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, isLoginSuccess = true) }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            generalError = error.message ?: "Credenciales inválidas o error de red"
                        )
                    }
                }
            )
        }
    }

    fun onLoginHandled() {
        _uiState.update { it.copy(isLoginSuccess = false) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as KtApplication
                LoginViewModel(application.container.authRepository)
            }
        }
    }
}
