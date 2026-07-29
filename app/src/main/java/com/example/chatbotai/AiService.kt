package com.example.chatbotai

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

interface AiService {
    @POST("api/v1/chat/completions")
    fun getCompletion(
        @Body request: OpenRouterRequest
    ): Call<OpenRouterResponse>
}
