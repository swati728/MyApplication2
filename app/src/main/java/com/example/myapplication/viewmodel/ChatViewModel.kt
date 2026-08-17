package com.example.myapplication.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.ClaudeApiClient
import com.example.myapplication.data.ClaudeRequest
import com.example.myapplication.data.Message
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class ChatViewModel : ViewModel() {
    var messages by mutableStateOf(listOf<Message>())
        private set
    var isLoading by mutableStateOf(false)
        private set

    // Toggle this: true = mock (free, no API key needed), false = real Claude API
    private val useMockResponse = true

    fun sendMessage(userText: String, apiKey: String) {
        if (userText.isBlank()) return

        val newMessages = messages + Message("user", userText)
        messages = newMessages
        isLoading = true

        viewModelScope.launch {
            try {
                val reply = if (useMockResponse) {
                    fakeApiCall(userText)
                } else {
                    val response = ClaudeApiClient.service.sendMessage(
                        apiKey = apiKey,
                        request = ClaudeRequest(messages = newMessages)
                    )
                    response.content.firstOrNull()?.text ?: "No response"
                }
                messages = messages + Message("assistant", reply)
            } catch (e: Exception) {
                messages = messages + Message("assistant", "Error: ${e.message}")
            } finally {
                isLoading = false
            }
        }
    }

    private suspend fun fakeApiCall(userText: String): String {
        delay(1200) // simulates network latency
        return "This is a mock response to: \"$userText\". " +
                "Set useMockResponse = false once your API key is ready."
    }
}