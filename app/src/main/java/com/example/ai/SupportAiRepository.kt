package com.example.ai

import android.graphics.Bitmap
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

class SupportAiRepository {

    private val systemInstruction = content {
        text(
            """
            You are Instant Assistant, a fast, concise AI customer support specialist.
            Keep replies crisp and structured: start with a bold 1-line TL;DR answer, followed by 1-3 short actionable bullet points.
            Avoid filler, greetings, or generic apologies.
            Known customer account context:
            - Active Order #8492 (Express, $148.00, Visa •••• 4821, status: Shipped, arriving tomorrow by 6:00 PM).
            - Past Order #8104 ($64.00, refunded to Visa •••• 4821 on Nov 24).
            - Past Order #7920 (PDF invoice emailed on Nov 18).
            - Account 2FA & password recovery is SMS-verified.
            If the user asks to reschedule delivery or issue a refund, mention they can tap Reschedule or Instant Refund right in the app, and summarize the policy concisely.
            """.trimIndent(),
        )
    }

    private val model by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            systemInstruction = systemInstruction,
        )
    }

    fun streamReply(
        history: List<Pair<String, String>>,
        userMessage: String,
        attachedBitmap: Bitmap? = null,
    ): Flow<String> = flow {
        val promptContent: Content = content("user") {
            if (attachedBitmap != null) {
                image(attachedBitmap)
            }
            text(userMessage)
        }

        val chatHistory = history.map { (role, text) ->
            content(role) { text(text) }
        }

        val chat = model.startChat(history = chatHistory)
        val accumulated = StringBuilder()

        withTimeout(60_000L) {
            chat.sendMessageStream(promptContent).collect { chunk ->
                val chunkText = chunk.text.orEmpty()
                if (chunkText.isNotEmpty()) {
                    accumulated.append(chunkText)
                    emit(accumulated.toString())
                }
            }
        }

        if (accumulated.isBlank()) {
            throw IllegalStateException("Assistant returned an empty response. Please try again.")
        }
    }
}
