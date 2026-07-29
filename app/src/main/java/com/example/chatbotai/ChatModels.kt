package com.example.chatbotai

import com.google.gson.annotations.SerializedName

data class ChatMessage(
    val text: String,
    val sender: String // "User" or "AI"
)

data class OpenRouterRequest(
    val model: String,
    val messages: List<OpenRouterMessage>,
    val max_tokens: Int = 512,
    val temperature: Double = 0.7
)

data class OpenRouterMessage(
    val role: String,
    val content: String
)

data class OpenRouterResponse(
    val choices: List<OpenRouterChoice>?
)

data class OpenRouterChoice(
    val message: OpenRouterMessage?
)
