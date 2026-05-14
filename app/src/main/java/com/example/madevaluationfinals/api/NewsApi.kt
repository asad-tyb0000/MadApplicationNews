package com.example.madevaluationfinals.api

import com.example.madevaluationfinals.model.NewsResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface NewsApi {
    // Top headlines by country (browsing mode)
    @GET("top-headlines")
    suspend fun getTopHeadlines(
        @Query("category") category: String = "general",
        @Query("lang") lang: String = "en",
        @Query("country") country: String = "us",
        @Query("max") max: Int = 10,
        @Query("page") page: Int = 1,
        @Query("apikey") apiKey: String
    ): Response<NewsResponse>

    // Full keyword search - much better for finding specific topics
    @GET("search")
    suspend fun searchNews(
        @Query("q") query: String,
        @Query("lang") lang: String = "en",
        @Query("country") country: String? = null,  // null = worldwide
        @Query("max") max: Int = 10,
        @Query("page") page: Int = 1,
        @Query("sortby") sortBy: String = "relevance",
        @Query("apikey") apiKey: String
    ): Response<NewsResponse>
}
