package com.challengeme.app.core.network

import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Attaches a bearer token when one is available.
 * Token storage/auth integration is intentionally deferred (no Firebase in Phase 1).
 */
@Singleton
class AuthInterceptor @Inject constructor() : Interceptor {

    @Volatile
    private var accessToken: String? = null

    fun updateToken(token: String?) {
        accessToken = token
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val token = accessToken
        val request = if (token.isNullOrBlank()) {
            chain.request()
        } else {
            chain.request().newBuilder()
                .header(HEADER_AUTHORIZATION, "Bearer $token")
                .build()
        }
        return chain.proceed(request)
    }

    private companion object {
        const val HEADER_AUTHORIZATION = "Authorization"
    }
}
