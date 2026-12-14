package com.upchiapas.kt_template.auth.domain.model

data class LoginCredentials(
    val email: String,
    val contrasena: String
)

data class RegisterData(
    val nombre: String,
    val email: String,
    val contrasena: String
)

data class UserSession(
    val token: String,
    val email: String,
    val nombre: String? = null
)
