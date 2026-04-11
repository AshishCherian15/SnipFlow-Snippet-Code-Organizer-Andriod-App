package com.example.codesnippetorganizer.data.remote

import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.generationConfig

class GeminiApi {
    suspend fun getExplanationWithKey(code: String, language: String?, key: String): String {
        if (key.isBlank()) return "Please provide a Gemini API Key in Settings."
        
        val generativeModel = GenerativeModel(
            modelName = "gemini-1.5-flash",
            apiKey = key,
            generationConfig = generationConfig {
                temperature = 0.7f
                maxOutputTokens = 1024
            }
        )

        val lang = language ?: "code"
        val prompt = """
            Analyze this $lang code.
            Provide:
            1. **Purpose**: Summary.
            2. **Structure**: Components.
            3. **Suggestions**: Improvements.
            
            Code:
            $code
        """.trimIndent()

        return try {
            val response = generativeModel.generateContent(prompt)
            response.text ?: "No response from Gemini."
        } catch (e: Exception) {
            "Error: ${e.localizedMessage}"
        }
    }
}
