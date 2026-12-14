package com.upchiapas.kt_template.auth.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.upchiapas.kt_template.KtApplication
import com.upchiapas.kt_template.auth.domain.model.RegisterData
import com.upchiapas.kt_template.auth.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RegisterViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onNombreChange(nombre: String) {
        _uiState.update {
            it.copy(
                nombre = nombre,
                nombreError = null,
                generalError = null
            )
        }
    }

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

    fun onConfirmarContrasenaChange(confirmar: String) {
        _uiState.update {
            it.copy(
                confirmarContrasena = confirmar,
                confirmarContrasenaError = null,
                generalError = null
            )
        }
    }

    fun onTogglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun onToggleConfirmPasswordVisibility() {
        _uiState.update { it.copy(isConfirmPasswordVisible = !it.isConfirmPasswordVisible) }
    }

    fun onRegisterSubmit() {
        val state = _uiState.value
        val trimmedNombre = state.nombre.trim()
        val trimmedEmail = state.email.trim()

        val nombreError = when {
            trimmedNombre.isBlank() -> "El nombre completo es obligatorio"
            trimmedNombre.length < 3 -> "El nombre debe tener al menos 3 caracteres"
            else -> null
        }

        val emailError = when {
            trimmedEmail.isBlank() -> "El correo electrónico es obligatorio"
            !AuthValidators.isValidEmail(trimmedEmail) -> "Ingresa un formato de correo válido"
            else -> null
        }

        val contrasenaError = when {
            state.contrasena.isBlank() -> "La contraseña es obligatoria"
            state.contrasena.length < AuthValidators.MIN_PASSWORD_LENGTH ->
                "La contraseña debe tener al menos ${AuthValidators.MIN_PASSWORD_LENGTH} caracteres"
            else -> null
        }

        val confirmarError = when {
            state.confirmarContrasena.isBlank() -> "Confirma tu contraseña"
            state.contrasena != state.confirmarContrasena -> "Las contraseñas no coinciden"
            else -> null
        }

        if (nombreError != null || emailError != null || contrasenaError != null || confirmarError != null) {
            _uiState.update {
                it.copy(
                    nombreError = nombreError,
                    emailError = emailError,
                    contrasenaError = contrasenaError,
                    confirmarContrasenaError = confirmarError,
                    generalError = null
                )
            }
            return
        }

        _uiState.update { it.copy(isLoading = true, generalError = null) }

        viewModelScope.launch {
            val result = authRepository.register(
                RegisterData(
                    nombre = trimmedNombre,
                    email = trimmedEmail,
                    contrasena = state.contrasena
                )
            )
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, isRegisterSuccess = true) }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            generalError = error.message ?: "Error al registrar la cuenta"
                        )
                    }
                }
            )
        }
    }

    fun onRegisterHandled() {
        _uiState.update { it.copy(isRegisterSuccess = false) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as KtApplication
                RegisterViewModel(application.container.authRepository)
            }
        }
    }
}
