package com.upchiapas.kt_template.core.session

import android.content.Context
import android.content.SharedPreferences

class SharedPreferencesSessionManager(context: Context) : SessionManager {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREF_NAME = "cultivos_session"
        private const val KEY_USER_TOKEN = "user_token"
    }

    override fun saveAuthToken(token: String) {
        prefs.edit().putString(KEY_USER_TOKEN, token).apply()
    }

    override fun fetchAuthToken(): String? {
        return prefs.getString(KEY_USER_TOKEN, null)
    }

    override fun hasActiveSession(): Boolean {
        return !fetchAuthToken().isNullOrBlank()
    }

    override fun clearSession() {
        prefs.edit().remove(KEY_USER_TOKEN).apply()
    }
}
