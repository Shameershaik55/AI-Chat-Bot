package com.example.chatbotai

class ReplyGenerator {
    fun generateReply(message: String): String {
        val normalized = message.trim().lowercase()

        return when {
            normalized.contains("hello") || normalized.contains("hi") ->
                "Hello! I’m here to help. What would you like to know?"
            normalized.contains("how") && normalized.contains("are") ->
                "I’m doing well and ready to help. What can I do for you today?"
            normalized.contains("weather") ->
                "I can help you check the weather, but I need a location or a weather app integration."
            normalized.contains("android") ->
                "Android is a mobile operating system built by Google. I can help with app development, UI, or debugging questions."
            normalized.contains("name") ->
                "I’m your chatbot assistant."
            normalized.contains("bye") || normalized.contains("goodbye") ->
                "Goodbye! Feel free to come back anytime."
            else ->
                "I’m here to help. Please tell me a bit more so I can assist you better."
        }
    }
}
