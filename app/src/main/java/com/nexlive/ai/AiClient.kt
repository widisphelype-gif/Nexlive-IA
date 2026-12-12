package com.nexlive.ai

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object AiClient {
    fun ask(provider: String, apiKey: String, modelInput: String, prompt: String): String {
        require(apiKey.isNotBlank()) { "Informe a chave de API." }
        val model = modelInput.trim().ifBlank { defaultModel(provider) }
        return when (provider) {
            "Claude (Anthropic)" -> anthropic(apiKey, model, prompt)
            "Google Gemini" -> gemini(apiKey, model, prompt)
            "OpenAI" -> openAiCompatible("https://api.openai.com/v1/chat/completions", apiKey, model, prompt)
            "Groq" -> openAiCompatible("https://api.groq.com/openai/v1/chat/completions", apiKey, model, prompt)
            "OpenRouter" -> openAiCompatible("https://openrouter.ai/api/v1/chat/completions", apiKey, model, prompt)
            "DeepSeek" -> openAiCompatible("https://api.deepseek.com/chat/completions", apiKey, model, prompt)
            "Mistral" -> openAiCompatible("https://api.mistral.ai/v1/chat/completions", apiKey, model, prompt)
            else -> error("Escolha um provedor compatível da lista.")
        }
    }

    fun defaultModel(provider: String): String = when (provider) {
        "OpenAI" -> "gpt-4o-mini"
        "Claude (Anthropic)" -> "claude-3-5-haiku-latest"
        "Google Gemini" -> "gemini-2.5-flash"
        "Groq" -> "llama-3.3-70b-versatile"
        "OpenRouter" -> "openai/gpt-4o-mini"
        "DeepSeek" -> "deepseek-chat"
        "Mistral" -> "mistral-small-latest"
        else -> ""
    }

    private fun openAiCompatible(endpoint: String, key: String, model: String, prompt: String): String {
        val body = JSONObject()
            .put("model", model)
            .put("messages", JSONArray().put(JSONObject().put("role", "user").put("content", prompt)))
            .put("temperature", 0.7)
        val response = request(endpoint, key, body, mapOf("Authorization" to "Bearer $key"))
        return response.getJSONArray("choices").getJSONObject(0)
            .getJSONObject("message").getString("content").trim()
    }

    private fun anthropic(key: String, model: String, prompt: String): String {
        val body = JSONObject()
            .put("model", model)
            .put("max_tokens", 700)
            .put("messages", JSONArray().put(JSONObject().put("role", "user").put("content", prompt)))
        val response = request(
            "https://api.anthropic.com/v1/messages", key, body,
            mapOf("x-api-key" to key, "anthropic-version" to "2023-06-01")
        )
        val content = response.getJSONArray("content")
        for (i in 0 until content.length()) {
            val item = content.getJSONObject(i)
            if (item.optString("type") == "text") return item.optString("text").trim()
        }
        error("A API do Claude não retornou texto.")
    }

    private fun gemini(key: String, model: String, prompt: String): String {
        val encodedModel = URLEncoder.encode(model, "UTF-8")
        val encodedKey = URLEncoder.encode(key, "UTF-8")
        val body = JSONObject().put(
            "contents",
            JSONArray().put(JSONObject().put(
                "parts", JSONArray().put(JSONObject().put("text", prompt))
            ))
        )
        val response = request(
            "https://generativelanguage.googleapis.com/v1beta/models/$encodedModel:generateContent?key=$encodedKey",
            null, body, emptyMap()
        )
        return response.getJSONArray("candidates").getJSONObject(0)
            .getJSONObject("content").getJSONArray("parts").getJSONObject(0)
            .getString("text").trim()
    }

    private fun request(
        endpoint: String,
        bearerKey: String?,
        body: JSONObject,
        headers: Map<String, String>
    ): JSONObject {
        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 20000
            readTimeout = 45000
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Accept", "application/json")
            headers.forEach { (name, value) -> setRequestProperty(name, value) }
        }
        try {
            connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val raw = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (code !in 200..299) {
                val detail = try {
                    JSONObject(raw).optJSONObject("error")?.optString("message")
                        ?: JSONObject(raw).optString("message")
                } catch (_: Exception) { raw.take(300) }
                error("Erro HTTP $code: ${detail.ifBlank { "verifique a chave, o modelo e os créditos da API" }}")
            }
            return JSONObject(raw)
        } finally {
            connection.disconnect()
        }
    }
}
