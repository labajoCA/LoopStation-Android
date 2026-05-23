package com.loopstation.shared.network

import android.content.Context
import com.loopstation.shared.data.PreferencesKeys
import com.loopstation.shared.data.dataStore
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.net.SocketTimeoutException
import java.util.concurrent.TimeUnit

/**
 * Custom interceptor to retry requests that fail due to timeouts.
 * Very useful for Render.com free tier "cold starts".
 */
class RetryInterceptor(private val maxRetries: Int = 2) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        var exception: IOException? = null
        
        for (attempt in 0..maxRetries) {
            try {
                return chain.proceed(request)
            } catch (e: SocketTimeoutException) {
                exception = e
            } catch (e: IOException) {
                exception = e
                if (attempt == maxRetries) throw e
            }
        }
        throw exception ?: IOException("Request failed after $maxRetries retries")
    }
}

class AuthInterceptor(private val context: Context) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val path = request.url.encodedPath
        
        if (path.contains("auth/login") || path.contains("auth/register")) {
            return chain.proceed(request)
        }

        val token = runBlocking {
            try {
                val prefs = context.dataStore.data.first()
                prefs[PreferencesKeys.AUTH_TOKEN]
            } catch (e: Exception) {
                null
            }
        }

        val newRequest = if (!token.isNullOrEmpty()) {
            request.newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        } else {
            request
        }
        
        return chain.proceed(newRequest)
    }
}

object RetrofitClient {
    private const val BASE_URL = "https://loopstation-backend.onrender.com"
    private const val API_V2 = "/api/v2/"

    @Volatile
    private var apiService: ApiService? = null

    fun createApiService(context: Context): ApiService {
        return apiService ?: synchronized(this) {
            apiService ?: buildService(context).also { apiService = it }
        }
    }

    private fun buildService(context: Context): ApiService {
        val gson: Gson = GsonBuilder()
            .setLenient()
            .create()

        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(RetryInterceptor())
            .addInterceptor(AuthInterceptor(context.applicationContext))
            .addInterceptor(logging)
            .connectTimeout(120, TimeUnit.SECONDS)
            .readTimeout(120, TimeUnit.SECONDS)
            .writeTimeout(120, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl("$BASE_URL$API_V2")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(ApiService::class.java)
    }

    /**
     * Utility to ensure URLs are absolute for images and audio.
     */
    fun normalizeUrl(url: String?): String? {
        if (url.isNullOrEmpty()) return null
        if (url.startsWith("http")) return url
        val cleanPath = if (url.startsWith("/")) url else "/$url"
        return "$BASE_URL$cleanPath"
    }
}
