package com.example.myapplication.data
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Body
import retrofit2.http.Header

data class Message(val role: String, val content: String)

data class ClaudeRequest(
    val model: String = "claude-sonnet-4-6",
    val max_tokens: Int = 1024,
    val messages: List<Message>
)

data class ClaudeResponseContent(val type: String, val text: String?)
data class ClaudeResponse(val content: List<ClaudeResponseContent>)

interface ClaudeApiService {
    @Headers("Content-Type: application/json")
    @POST("v1/messages")
    suspend fun sendMessage(
        @Header("x-api-key") apiKey: String,
        @Header("anthropic-version") version: String = "2023-06-01",
        @Body request: ClaudeRequest
    ): ClaudeResponse
}

object ClaudeApiClient {
    val service: ClaudeApiService = Retrofit.Builder()
        .baseUrl("https://api.anthropic.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ClaudeApiService::class.java)
}