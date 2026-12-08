package com.challengeme.app.core.network

import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class AuthInterceptorTest {

    private lateinit var server: MockWebServer
    private lateinit var interceptor: AuthInterceptor

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        interceptor = AuthInterceptor()
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun attachesBearerTokenWhenPresent() {
        server.enqueue(MockResponse().setBody("ok"))
        interceptor.updateToken("secret-token")

        client().newCall(
            Request.Builder().url(server.url("/secure")).build(),
        ).execute().close()

        assertEquals("Bearer secret-token", server.takeRequest().getHeader("Authorization"))
    }

    @Test
    fun omitsAuthorizationWhenTokenCleared() {
        server.enqueue(MockResponse().setBody("ok"))
        interceptor.updateToken("secret-token")
        interceptor.updateToken(null)

        client().newCall(
            Request.Builder().url(server.url("/secure")).build(),
        ).execute().close()

        assertNull(server.takeRequest().getHeader("Authorization"))
    }

    private fun client(): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(interceptor)
        .build()
}
