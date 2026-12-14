package com.upchiapas.kt_template.auth.data.repository

import com.upchiapas.kt_template.auth.data.datasource.AuthApiService
import com.upchiapas.kt_template.auth.data.mapper.toDomain
import com.upchiapas.kt_template.auth.data.mapper.toDto
import com.upchiapas.kt_template.auth.domain.model.LoginCredentials
import com.upchiapas.kt_template.auth.domain.model.RegisterData
import com.upchiapas.kt_template.auth.domain.model.UserSession
import com.upchiapas.kt_template.auth.domain.repository.AuthRepository
import com.upchiapas.kt_template.core.session.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

class AuthRepositoryImpl(
    private val apiService: AuthApiService,
    private val sessionManager: SessionManager
) : AuthRepository {

    override suspend fun login(credentials: LoginCredentials): Result<UserSession> =
        withContext(Dispatchers.IO) {
            try {
                val response = apiService.login(credentials.toDto())
                val body = response.body()

                if (response.isSuccessful && body != null && body.token.isNotBlank()) {
                    val userSession = body.toDomain(email = credentials.email)
                    sessionManager.saveAuthToken(userSession.token)
                    Result.success(userSession)
                } else {
                    val message = when (response.code()) {
                        400, 401, 403, 404 -> "Correo o contraseña incorrectos."
                        else -> "No se pudo iniciar sesión (código ${response.code()})."
                    }
                    Result.failure(Exception(message))
                }
            } catch (e: IOException) {
                Result.failure(Exception("Error de red: verifica tu conexión a internet."))
            } catch (e: Exception) {
                Result.failure(Exception("Error inesperado al iniciar sesión: ${e.localizedMessage ?: "inténtalo de nuevo"}"))
            }
        }

    override suspend fun register(data: RegisterData): Result<UserSession> =
        withContext(Dispatchers.IO) {
            try {
                val response = apiService.register(data.toDto())
                val body = response.body()

                if (response.isSuccessful && body != null && body.token.isNotBlank()) {
                    val userSession = body.toDomain(email = data.email, nombre = data.nombre)
                    sessionManager.saveAuthToken(userSession.token)
                    Result.success(userSession)
                } else {
                    val message = when (response.code()) {
                        400, 409, 422 -> "No se pudo registrar la cuenta. Verifica que el correo no esté ya registrado."
                        else -> "Error del servidor al crear la cuenta (código ${response.code()})."
                    }
                    Result.failure(Exception(message))
                }
            } catch (e: IOException) {
                Result.failure(Exception("Error de red: verifica tu conexión a internet."))
            } catch (e: Exception) {
                Result.failure(Exception("Error inesperado al registrar la cuenta: ${e.localizedMessage ?: "inténtalo de nuevo"}"))
            }
        }

    override fun hasActiveSession(): Boolean {
        return sessionManager.hasActiveSession()
    }

    override suspend fun logout() {
        sessionManager.clearSession()
    }
}
