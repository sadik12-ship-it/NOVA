package com.sadik.nova

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object ApiClient {
    fun ask(profile: ApiProfile, apiKey: String, prompt: String): String {
        require(apiKey.isNotBlank()) { "API key is missing. Open Settings and add your key." }
        val isGemini = profile.provider.equals("Gemini", true)
        val endpoint = if (isGemini) {
            profile.baseUrl.trimEnd('/') + "/" + profile.model + ":generateContent?key=" + apiKey
        } else {
            val base = profile.baseUrl.trimEnd('/')
            if (base.endsWith("/chat/completions")) base else "$base/chat/completions"
        }
        val body = if (isGemini) {
            JSONObject().put("contents", JSONArray().put(JSONObject().put("role", "user")
                .put("parts", JSONArray().put(JSONObject().put("text", prompt)))))
                .put("generationConfig", JSONObject().put("temperature", 0.7))
        } else {
            JSONObject().put("model", profile.model)
                .put("messages", JSONArray().put(JSONObject().put("role", "user").put("content", prompt)))
        }
        val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 20000
            readTimeout = 45000
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            if (!isGemini) setRequestProperty("Authorization", "Bearer $apiKey")
        }
        try {
            conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val response = stream.bufferedReader().use { it.readText() }
            if (code !in 200..299) {
                val message = try { JSONObject(response).optJSONObject("error")?.optString("message") } catch (_: Exception) { null }
                throw IllegalStateException(message?.takeIf { it.isNotBlank() } ?: "API request failed (HTTP $code).")
            }
            val json = JSONObject(response)
            return if (isGemini) {
                json.optJSONArray("candidates")?.optJSONObject(0)?.optJSONObject("content")
                    ?.optJSONArray("parts")?.optJSONObject(0)?.optString("text")
                    ?: "The AI returned an empty response."
            } else {
                json.optJSONArray("choices")?.optJSONObject(0)?.optJSONObject("message")?.optString("content")
                    ?: "The AI returned an empty response."
            }
        } finally { conn.disconnect() }
    }
}
