package com.upchiapas.kt_template.core.di

import android.content.Context
import com.upchiapas.kt_template.auth.data.datasource.AuthApiService
import com.upchiapas.kt_template.auth.data.repository.AuthRepositoryImpl
import com.upchiapas.kt_template.auth.domain.repository.AuthRepository
import com.upchiapas.kt_template.core.network.AuthInterceptor
import com.upchiapas.kt_template.core.session.SessionManager
import com.upchiapas.kt_template.core.session.SharedPreferencesSessionManager
import com.upchiapas.kt_template.cultivos.data.datasource.CultivosApiService
import com.upchiapas.kt_template.cultivos.data.repository.CultivosRepositoryImpl
import com.upchiapas.kt_template.cultivos.domain.repository.CultivosRepository
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

interface AppContainer {
    val sessionManager: SessionManager
    val authRepository: AuthRepository
    val cultivosRepository: CultivosRepository
}

class DefaultAppContainer(context: Context) : AppContainer {

    private val appContext: Context = context.applicationContext

    override val sessionManager: SessionManager by lazy {
        SharedPreferencesSessionManager(appContext)
    }

    private val json: Json by lazy {
        Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
        }
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(sessionManager))
            .connectTimeout(45, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .writeTimeout(45, TimeUnit.SECONDS)
            .build()
    }

    private val baseUrl = "https://api-parcela.onrender.com/"

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    private val authApiService: AuthApiService by lazy {
        retrofit.create(AuthApiService::class.java)
    }

    override val authRepository: AuthRepository by lazy {
        AuthRepositoryImpl(
            apiService = authApiService,
            sessionManager = sessionManager
        )
    }

    private val cultivosApiService: CultivosApiService by lazy {
        retrofit.create(CultivosApiService::class.java)
    }

    override val cultivosRepository: CultivosRepository by lazy {
        CultivosRepositoryImpl(apiService = cultivosApiService)
    }
}
