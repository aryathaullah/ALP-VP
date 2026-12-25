package com.example.canibuy.service

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import androidx.core.content.edit
import com.example.canibuy.BuildConfig
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Where the backend lives. Set in app/build.gradle.kts.
 *
 * "localhost" works on a USB phone or emulator after `adb reverse tcp:3000 tcp:3000` on the PC.
 * On an emulator without adb reverse, use "http://10.0.2.2:3000/".
 */
object ApiConfig {
    val BASE_URL: String = BuildConfig.BASE_URL
}

object Session {
    private var prefs: SharedPreferences? = null

    @Volatile
    var token: String? = null
        set(value) {
            field = value
            prefs?.edit { if (value == null) remove("token") else putString("token", value) }
        }

    fun init(context: Context) {
        prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)
        token = prefs?.getString("token", null)?.takeUnless { it.isExpired() }
    }
}

private fun String.isExpired(): Boolean = runCatching {
    val payload = String(Base64.decode(split(".")[1], Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING))
    val exp = Json.parseToJsonElement(payload).jsonObject["exp"]!!.jsonPrimitive.long
    exp * 1000 <= System.currentTimeMillis() + 60_000
}.getOrDefault(true)

private class AuthInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (request.url.encodedPath.startsWith("/auth/")) return chain.proceed(request)
        val token = Session.token ?: return chain.proceed(request)
        return chain.proceed(request.withToken(token))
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
        .build()

    val service: CanIBuyApiService = Retrofit.Builder()
        .baseUrl(ApiConfig.BASE_URL)
        .client(okHttp)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(CanIBuyApiService::class.java)
}

/** A short message for the UI, for any error a backend call can throw. */
fun Throwable.toUserMessage(): String = when (this) {
    is HttpException -> when (code()) {
        401 -> "Your session has ended. Please log in again."
        404 -> "That item no longer exists"
        409 -> "That email is already used by another account"
        in 400..499 -> "The server didn't accept that (${code()})"
        else -> "Server error (${code()})"
    }
    is IOException -> "Can't reach the CanIBuy server. Is the backend running?"
    else -> message ?: "Something went wrong"
}
