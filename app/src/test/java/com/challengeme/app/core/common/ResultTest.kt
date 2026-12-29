package com.challengeme.app.core.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ResultTest {

    @Test
    fun success_exposesData() {
        val result = Result.success(42)

        assertTrue(result.isSuccess)
        assertFalse(result.isError)
        assertEquals(42, result.getOrNull())
    }

    @Test
    fun error_exposesAppError() {
        val result: Result<Int> = Result.error(AppError.NotFound)

        assertTrue(result.isError)
        assertNull(result.getOrNull())
        result.onError { error ->
            assertEquals(AppError.NotFound, error)
        }
    }

    @Test
    fun map_transformsSuccess() {
        val mapped = Result.success(2).map { it * 3 }

        assertEquals(6, (mapped as Result.Success).data)
    }

    @Test
    fun map_preservesError() {
        val mapped = Result.error(AppError.Unknown("boom")).map { 1 }

        assertTrue(mapped is Result.Error)
        assertEquals(AppError.Unknown("boom"), (mapped as Result.Error).error)
    }
}
