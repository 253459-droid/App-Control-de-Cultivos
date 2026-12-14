package com.upchiapas.kt_template.auth.data.mapper

import com.upchiapas.kt_template.auth.data.dto.AuthResponse
import com.upchiapas.kt_template.auth.data.dto.LoginRequest
import com.upchiapas.kt_template.auth.data.dto.RegisterRequest
import com.upchiapas.kt_template.auth.domain.model.LoginCredentials
import com.upchiapas.kt_template.auth.domain.model.RegisterData
import com.upchiapas.kt_template.auth.domain.model.UserSession

fun LoginCredentials.toDto(): LoginRequest {
    return LoginRequest(
        email = email.trim(),
        contrasena = contrasena
    )
}

fun RegisterData.toDto(): RegisterRequest {
    return RegisterRequest(
        nombre = nombre.trim(),
        email = email.trim(),
        contrasena = contrasena
    )
}

fun AuthResponse.toDomain(email: String, nombre: String? = null): UserSession {
    return UserSession(
        token = token,
        email = email.trim(),
        nombre = nombre?.trim()
    )
}
