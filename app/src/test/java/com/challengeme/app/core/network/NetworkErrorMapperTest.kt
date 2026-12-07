package com.challengeme.app.core.network

import com.challengeme.app.core.common.AppError
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class NetworkErrorMapperTest {

    private val mapper = NetworkErrorMapper()

    @Test
    fun mapsTimeout() {
        assertEquals(AppError.Timeout, mapper.map(SocketTimeoutException()))
    }

    @Test
    fun mapsUnknownHostToNetwork() {
        assertEquals(AppError.Network, mapper.map(UnknownHostException()))
    }

    @Test
    fun mapsUnauthorized() {
        assertEquals(AppError.Unauthorized, mapper.map(httpException(401)))
    }

    @Test
    fun mapsForbidden() {
        assertEquals(AppError.Forbidden, mapper.map(httpException(403)))
    }

    @Test
    fun mapsNotFound() {
        assertEquals(AppError.NotFound, mapper.map(httpException(404)))
    }

    @Test
    fun mapsRateLimited() {
        assertEquals(AppError.RateLimited, mapper.map(httpException(429)))
    }

    @Test
    fun mapsServerError() {
        val error = mapper.map(httpException(503))
        assertTrue(error is AppError.Server)
        assertEquals(503, (error as AppError.Server).code)
    }

    private fun httpException(code: Int): HttpException {
        val body = "".toResponseBody("application/json".toMediaType())
        return HttpException(Response.error<Unit>(code, body))
    }
}
