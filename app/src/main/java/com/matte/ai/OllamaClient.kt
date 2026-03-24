package com.matte.ai

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class OllamaClient {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private var client: HttpClient = buildClient()
    private var baseUrl: String = ""

    private fun buildClient(): HttpClient = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(json)
        }
        install(HttpTimeout) {
            requestTimeoutMillis = 120_000
            connectTimeoutMillis = 10_000
            socketTimeoutMillis = 120_000
        }
        defaultRequest {
            header("ngrok-skip-browser-warning", "true")
        }
    }

    fun configure(url: String) {
        baseUrl = url.trimEnd('/')
    }

    suspend fun chat(model: String, systemPrompt: String, userText: String): Result<String> {
        return runCatching {
            val request = ChatRequest(
                model = model,
                messages = listOf(
                    ChatMessage(role = "system", content = systemPrompt),
                    ChatMessage(role = "user", content = userText),
                ),
            )
            val response = client.post("$baseUrl/v1/chat/completions") {
                contentType(ContentType.Application.Json)
                setBody(request)
            }
            val chatResponse: ChatResponse = response.body()
            chatResponse.choices.firstOrNull()?.message?.content
                ?: throw Exception("Empty response from Ollama")
        }
    }

    suspend fun listModels(): Result<List<String>> {
        return runCatching {
            try {
                // Try OpenAI-compatible endpoint first
                val response = client.get("$baseUrl/v1/models")
                val modelsResponse: ModelsResponse = response.body()
                if (modelsResponse.data.isNotEmpty()) {
                    modelsResponse.data.map { it.id }
                } else {
                    modelsResponse.models.map { it.name }
                }
            } catch (_: Exception) {
                // Fall back to native Ollama endpoint
                val response = client.get("$baseUrl/api/tags")
                val modelsResponse: ModelsResponse = response.body()
                modelsResponse.models.map { it.name }
            }
        }
    }

    suspend fun testConnection(): Result<Boolean> {
        return runCatching {
            val response = client.get(baseUrl)
            response.status.isSuccess()
        }
    }

    fun close() {
        client.close()
    }
}
