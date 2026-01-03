package com.example.headlinesapp.api

import com.example.headlinesapp.data.remote.NewsResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface NewsApiService {

    @GET("v2/everything")
    suspend fun getHeadlines(
        @Query("q") query: String? = "news",
        @Query("from") from: String? = null,
        @Query("to") to: String? = null,
        @Query("language") language: String = "en"
    ): NewsResponse
}