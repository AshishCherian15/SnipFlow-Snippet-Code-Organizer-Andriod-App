package com.example.codesnippetorganizer.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class GroqApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.groq.com/openai/v1/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val service = retrofit.create(GroqApiService::class.java)

    suspend fun getExplanationWithKey(code: String, language: String?, key: String): String {
        if (key.isBlank()) return "Please provide a Groq API Key in Settings."

        val lang = language ?: "code"
        val prompt = """
            You are an expert developer. Analyze this $lang code snippet.
            Provide:
            1. **Purpose**: A high-level summary.
            2. **Structure**: Break down the components.
            3. **Suggestions**: 2-3 tips to improve it.
            
            Keep it concise and use bold headers.
            
            Code:
            $code
        """.trimIndent()

        return try {
            val response = service.getCompletion(
                auth = "Bearer $key",
                request = GroqRequest(
                    model = "llama3-8b-8192",
                    messages = listOf(GroqMessage(role = "user", content = prompt))
                )
            )
            response.choices.firstOrNull()?.message?.content ?: "No explanation generated."
        } catch (e: Exception) {
            "Error: ${e.localizedMessage}"
        }
    }
}
