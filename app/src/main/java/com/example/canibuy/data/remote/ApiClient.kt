package com.example.canibuy.data.remote

import com.example.canibuy.BuildConfig
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Where the backend lives and which account the app uses. Set in app/build.gradle.kts.
 *
 * "localhost" works on a USB phone or emulator after `adb reverse tcp:3000 tcp:3000` on the PC.
 * On an emulator without adb reverse, use "http://10.0.2.2:3000/".
 */
object ApiConfig {
    val BASE_URL: String = BuildConfig.BASE_URL

    // The app has no login screen yet, so it signs in with the account created by the
    // backend's `pnpm prisma:seed` (see prisma/seed.ts in the backend).
    val DEMO_EMAIL: String = BuildConfig.DEMO_EMAIL
    val DEMO_PASSWORD: String = BuildConfig.DEMO_PASSWORD
}

/** Keeps the access token in memory and logs in again when it is missing or expired (1 hour). */
object Session {
    private val mutex = Mutex()

    @Volatile
    private var token: String? = null

    internal lateinit var authApi: CanIBuyApiService

    suspend fun token(): String = mutex.withLock {
        token ?: login().also { token = it }
    }

    /** Called after a 401: logs in again unless another request already did. */
    suspend fun refresh(rejected: String?): String = mutex.withLock {
        val current = token
        if (current != null && current != rejected) return current
        login().also { token = it }
    }

    private suspend fun login(): String =
        authApi.login(CredentialsDto(ApiConfig.DEMO_EMAIL, ApiConfig.DEMO_PASSWORD)).accessToken
}

private class AuthInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (request.url.encodedPath.startsWith("/auth/")) return chain.proceed(request)
        val token = runBlocking { Session.token() }
        return chain.proceed(request.withToken(token))
    }
}

/** OkHttp calls this on a 401: get a fresh token and retry once. */
private class TokenAuthenticator : Authenticator {
    override fun authenticate(route: Route?, response: Response): Request? {
        if (response.request.url.encodedPath.startsWith("/auth/")) return null
        if (response.priorResponse != null) return null
        val rejected = response.request.header("Authorization")?.removePrefix("Bearer ")
        val fresh = runCatching { runBlocking { Session.refresh(rejected) } }.getOrNull() ?: return null
        return response.request.withToken(fresh)
    }
}

private fun Request.withToken(token: String): Request =
    newBuilder().header("Authorization", "Bearer $token").build()

object ApiClient {
    val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    private val okHttp = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .addInterceptor(AuthInterceptor())
        .authenticator(TokenAuthenticator())
        .build()

    val service: CanIBuyApiService = Retrofit.Builder()
        .baseUrl(ApiConfig.BASE_URL)
        .client(okHttp)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(CanIBuyApiService::class.java)
        .also { Session.authApi = it }
}

/** A short message for the UI, for any error a backend call can throw. */
fun Throwable.toUserMessage(): String = when (this) {
    is HttpException -> when (code()) {
        401 -> "Can't sign in to the CanIBuy server"
        404 -> "That item no longer exists"
        409 -> "That email is already used by another account"
        in 400..499 -> "The server didn't accept that (${code()})"
        else -> "Server error (${code()})"
    }
    is IOException -> "Can't reach the CanIBuy server. Is the backend running?"
    else -> message ?: "Something went wrong"
}
