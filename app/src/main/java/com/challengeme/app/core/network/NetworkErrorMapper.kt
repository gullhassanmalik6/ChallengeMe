package com.challengeme.app.core.network

import com.challengeme.app.core.common.AppError
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NetworkErrorMapper @Inject constructor() {

    fun map(throwable: Throwable): AppError = when (throwable) {
        is SocketTimeoutException -> AppError.Timeout
        is UnknownHostException -> AppError.Network
        is IOException -> AppError.Network
        is HttpException -> mapHttpCode(throwable.code())
        else -> AppError.Unknown(throwable.message)
    }

    fun mapHttpCode(code: Int): AppError = when (code) {
        401 -> AppError.Unauthorized
        403 -> AppError.Forbidden
        404 -> AppError.NotFound
        408 -> AppError.Timeout
        422 -> AppError.Validation()
        429 -> AppError.RateLimited
        in 500..599 -> AppError.Server(code)
        else -> AppError.Unknown("HTTP $code")
    }
}
