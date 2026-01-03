package com.example.headlinesapp.util

import retrofit2.HttpException
import java.io.IOException

/**
 * Utility object for handling network-related exceptions and
 * converting them into user-friendly UI messages.
 */
object NetworkUtils {

    /**
     * Extension function on [Throwable] to provide a human-readable
     * error message based on the type of exception.
     *
     * @return A descriptive string suitable for displaying to the user.
     */
    fun Throwable.toUiMessage(): String =
        when (this) {
            // Triggered by network failures (no internet, DNS issues, etc.)
            is IOException -> "No internet connection. Please check your network settings."

            // Triggered by HTTP errors (4xx, 5xx responses from the server)
            is HttpException -> "Server error (Code: ${code()}). Please try again later."

            // Fallback for unexpected runtime exceptions
            else -> "An unexpected error occurred. Please try again."
        }
}
