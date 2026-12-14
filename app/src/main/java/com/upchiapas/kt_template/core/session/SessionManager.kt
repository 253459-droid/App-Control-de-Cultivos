package com.upchiapas.kt_template.core.session

interface SessionManager {
    fun saveAuthToken(token: String)
    fun fetchAuthToken(): String?
    fun hasActiveSession(): Boolean
    fun clearSession()
}
