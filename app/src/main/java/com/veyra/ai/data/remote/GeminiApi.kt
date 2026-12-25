package com.veyra.ai.data.remote

import com.veyra.ai.BuildConfig
import com.veyra.ai.ui.ChatMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiApi {

    private const val MODEL = "gemini-3.8-flash"

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun sendMessage(messages: List<ChatMessage>): String =
        withContext(Dispatchers.IO) {

            val apiKey = BuildConfig.GEMINI_API_KEY

            if (apiKey.isBlank()) {
                throw Exception("کلید Gemini تنظیم نشده است.")
            }

            val contents = JSONArray()

            messages.forEach { message ->
                val item = JSONObject()
                item.put(
                    "role",
                    if (message.isUser) "user" else "model"
                )

                val parts = JSONArray()
                parts.put(
                    JSONObject().put("text", message.text)
                )

                item.put("parts", parts)
                contents.put(item)
            }

            val requestJson = JSONObject()
                .put("contents", contents)
                .put(
                    "generationConfig",
                    JSONObject()
                        .put("temperature", 0.8)
                        .put("maxOutputTokens", 2048)
                )

            val body = requestJson.toString()
                .toRequestBody("application/json".toMediaType())

            val request = Request.Builder()
                .url(
                    "https://generativelanguage.googleapis.com/v1beta/models/$MODEL:generateContent"
                )
                .addHeader("x-goog-api-key", apiKey)
                .addHeader("Content-Type", "application/json")
                .post(body)
                .build()

            client.newCall(request).execute().use { response ->

                val responseText = response.body?.string().orEmpty()

                if (!response.isSuccessful) {
                    val errorMessage = try {
                        JSONObject(responseText)
                            .getJSONObject("error")
                            .optString("message", "خطای ناشناخته")
                    } catch (_: Exception) {
                        "خطای ارتباط با Gemini: ${response.code}"
                    }

                    throw Exception(errorMessage)
                }

                val json = JSONObject(responseText)
                val candidates = json.optJSONArray("candidates")
                    ?: throw Exception("پاسخی از Gemini دریافت نشد.")

                if (candidates.length() == 0) {
                    throw Exception("Gemini پاسخ متنی تولید نکرد.")
                }

                val parts = candidates
                    .getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")

                val result = StringBuilder()

                for (i in 0 until parts.length()) {
                    val text = parts.getJSONObject(i).optString("text")
                    if (text.isNotBlank()) {
                        result.append(text)
                    }
                }

                result.toString().trim().ifBlank {
                    throw Exception("پاسخ Gemini خالی بود.")
                }
            }
        }
}
