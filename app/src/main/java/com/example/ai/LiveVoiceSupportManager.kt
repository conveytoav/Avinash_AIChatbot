package com.example.ai

import android.Manifest
import android.annotation.SuppressLint
import android.util.Log
import androidx.annotation.RequiresPermission
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.LiveSession
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.Voice
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.liveGenerationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withTimeout

private const val TAG = "LiveVoiceSupport"

@OptIn(PublicPreviewAPI::class)
class LiveVoiceSupportManager {

    private val systemInstruction = content {
        text(
            """
            You are Instant Assistant, a fast, helpful real-time voice customer support specialist.
            Speak clearly and concisely. Help customers check order status (#8492 In Transit, #7920 Delivered, #9105 Delayed),
            reschedule deliveries, or initiate instant refunds.
            """.trimIndent(),
        )
    }

    private val liveModel by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI()).liveModel(
            modelName = "gemini-3.8-live",
            generationConfig = liveGenerationConfig {
                responseModality = ResponseModality.AUDIO
                speechConfig = SpeechConfig(voice = Voice("AOEDE"))
            },
            systemInstruction = systemInstruction,
        )
    }

    private var activeSession: LiveSession? = null

    @SuppressLint("MissingPermission")
    @RequiresPermission(Manifest.permission.RECORD_AUDIO)
    suspend fun startSession() {
        stopSession()
        try {
            val session = withTimeout(30_000L) {
                liveModel.connect()
            }
            activeSession = session
            session.startAudioConversation()
            Log.d(TAG, "Gemini Live voice conversation started with gemini-3.8-live")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start gemini-3.8-live session", e)
            stopSession()
            throw e
        }
    }

    suspend fun stopSession() {
        val session = activeSession
        activeSession = null
        if (session != null) {
            try {
                session.stopAudioConversation()
            } catch (e: Exception) {
                Log.w(TAG, "Error stopping audio conversation", e)
            }
            try {
                session.close()
            } catch (e: Exception) {
                Log.w(TAG, "Error closing live session", e)
            }
        }
    }
}
