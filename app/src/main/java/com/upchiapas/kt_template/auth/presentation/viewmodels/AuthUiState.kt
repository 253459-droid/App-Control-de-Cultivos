package com.upchiapas.kt_template.auth.presentation.viewmodels

data class LoginUiState(
    val email: String = "",
    val contrasena: String = "",
    val isPasswordVisible: Boolean = false,
    val emailError: String? = null,
    val contrasenaError: String? = null,
    val generalError: String? = null,
    val isLoading: Boolean = false,
    val isLoginSuccess: Boolean = false
)

data class RegisterUiState(
    val nombre: String = "",
    val email: String = "",
    val contrasena: String = "",
    val confirmarContrasena: String = "",
    val isPasswordVisible: Boolean = false,
    val isConfirmPasswordVisible: Boolean = false,
    val nombreError: String? = null,
    val emailError: String? = null,
    val contrasenaError: String? = null,
    val confirmarContrasenaError: String? = null,
    val generalError: String? = null,
    val isLoading: Boolean = false,
    val isRegisterSuccess: Boolean = false
)
