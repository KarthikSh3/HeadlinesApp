package com.example.headlinesapp.util

import com.example.headlinesapp.util.NetworkUtils.toUiMessage
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class NetworkUtilsTest {

    @Test
    fun `toUiMessage returns internet connection error for IOException`() {
        // GIVEN
        val exception = IOException()

        // WHEN
        val message = exception.toUiMessage()

        // THEN
        assertEquals("No internet connection. Please check your network settings.", message)
    }

    @Test
    fun `toUiMessage returns server error for HttpException`() {
        // GIVEN
        // We create a fake Retrofit Response with code 500
        val errorResponse = Response.error<Any>(500, "".toResponseBody(null))
        val exception = HttpException(errorResponse)

        // WHEN
        val message = exception.toUiMessage()

        // THEN
        assertEquals("Server error (Code: 500). Please try again later.", message)
    }

    @Test
    fun `toUiMessage returns generic error for unknown exceptions`() {
        // GIVEN
        val exception = IllegalStateException("Unexpected crash")

        // WHEN
        val message = exception.toUiMessage()

        // THEN
        assertEquals("An unexpected error occurred. Please try again.", message)
    }
}
