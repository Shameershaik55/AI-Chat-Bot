package com.example.chatbotai

import org.junit.Assert.assertTrue
import org.junit.Test

class ReplyGeneratorTest {

    @Test
    fun generatesFriendlyReplyForGreeting() {
        val generator = ReplyGenerator()

        val reply = generator.generateReply("hello there")

        assertTrue(reply.contains("Hello", ignoreCase = true))
    }

    @Test
    fun generatesHelpfulReplyForUnknownMessage() {
        val generator = ReplyGenerator()

        val reply = generator.generateReply("Tell me about Android")

        assertTrue(reply.contains("help", ignoreCase = true))
    }
}
