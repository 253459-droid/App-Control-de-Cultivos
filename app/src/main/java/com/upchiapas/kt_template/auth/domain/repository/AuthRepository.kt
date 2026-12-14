package com.upchiapas.kt_template.auth.domain.repository

import com.upchiapas.kt_template.auth.domain.model.LoginCredentials
import com.upchiapas.kt_template.auth.domain.model.RegisterData
import com.upchiapas.kt_template.auth.domain.model.UserSession

interface AuthRepository {
    suspend fun login(credentials: LoginCredentials): Result<UserSession>
    suspend fun register(data: RegisterData): Result<UserSession>
    fun hasActiveSession(): Boolean
    suspend fun logout()
}
