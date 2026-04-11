package com.example.codesnippetorganizer.data.remote

import com.google.gson.annotations.SerializedName

data class GroqRequest(
    val model: String = "llama3-8b-8192",
    val messages: List<GroqMessage>
)

data class GroqMessage(
    val role: String,
    val content: String
)

data class GroqResponse(
    val choices: List<GroqChoice>
)

data class GroqChoice(
    val message: GroqMessage
)

interface GroqApiService {
    @androidx.room.Transaction
    @retrofit2.http.POST("chat/completions")
    suspend fun getCompletion(
        @retrofit2.http.Header("Authorization") auth: String,
        @retrofit2.http.Body request: GroqRequest
    ): GroqResponse
}
