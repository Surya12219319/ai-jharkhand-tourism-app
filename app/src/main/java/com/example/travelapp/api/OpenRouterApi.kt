package com.example.travelapp.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST

interface OpenRouterApi {

    @Headers("Content-Type: application/json")
    @POST("chat/completions")
    suspend fun sendMessage(
        @Body request: OpenRouterRequest
    ): Response<OpenRouterResponse>
}