package com.hostelfix.app.ai

import android.util.Log
import com.hostelfix.app.data.CATEGORIES
import com.hostelfix.app.data.ChatMsg
import com.hostelfix.app.data.PRIORITIES
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

// Paste your Gemini API key (from aistudio.google.com, starts with AIza) between the quotes.
// Never upload your real key to GitHub. Put "" back before every commit.
object ApiKey {
    const val GEMINI = "PASTE_YOUR_KEY_HERE"
}

data class AiResult(
    val reply: String,
    val subject: String,
    val category: String,
    val priority: String,
    val description: String
)

object ComplaintAi {
    // If this model name is ever retired, change it here.
    private const val MODEL = "gemini-3.5-flash"

    private const val SYSTEM = """You help LPU hostel students register complaints.
From the conversation, return ONE JSON object with these keys:
reply: short friendly message (max 2 sentences). If the exact problem or room is unclear, ask ONE follow-up question.
subject: max 8 words.
category: one of Electrical, Plumbing, WiFi, Cleaning, Mess, Furniture, Security, Other.
priority: Low, Medium or High (High only for safety, security, no water or no electricity).
description: 2-3 clear sentences written from the student's point of view.
If the message is not a hostel complaint, politely redirect in reply and set the other keys to empty strings.
Return only the JSON, no extra text."""

    suspend fun analyse(history: List<ChatMsg>, userText: String): AiResult = withContext(Dispatchers.IO) {
        val transcript = history.joinToString("\n") { (if (it.fromUser) "Student: " else "Assistant: ") + it.text }
        val prompt = "Conversation so far:\n$transcript\nStudent: $userText"

        val body = JSONObject()
            .put("systemInstruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", SYSTEM))))
            .put("contents", JSONArray().put(
                JSONObject().put("role", "user").put("parts", JSONArray().put(JSONObject().put("text", prompt)))
            ))
            .put("generationConfig", JSONObject().put("responseMimeType", "application/json"))

        val conn = URL("https://generativelanguage.googleapis.com/v1beta/models/${MODEL}:generateContent")
            .openConnection() as HttpURLConnection
        try {
            conn.requestMethod = "POST"
            conn.setRequestProperty("Content-Type", "application/json")
            conn.setRequestProperty("x-goog-api-key", ApiKey.GEMINI)
            conn.connectTimeout = 15000
            conn.readTimeout = 60000
            conn.doOutput = true
            conn.outputStream.use { it.write(body.toString().toByteArray()) }

            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (code !in 200..299) {
                Log.e("ComplaintAi", "Gemini error $code: $text")
                throw Exception("Gemini error $code")
            }

            // Join every text part of the reply, then read it as JSON.
            val parts = JSONObject(text).getJSONArray("candidates").getJSONObject(0)
                .getJSONObject("content").getJSONArray("parts")
            val sb = StringBuilder()
            for (i in 0 until parts.length()) sb.append(parts.getJSONObject(i).optString("text"))
            val raw = sb.toString().trim()
                .removePrefix("```json").removePrefix("```").removeSuffix("```").trim()

            val j = JSONObject(raw)
            val cat = j.optString("category")
            val pri = j.optString("priority")
            AiResult(
                reply = j.optString("reply").ifBlank { "Please check the form below." },
                subject = j.optString("subject"),
                category = if (cat in CATEGORIES) cat else "",
                priority = if (pri in PRIORITIES) pri else "",
                description = j.optString("description")
            )
        } finally {
            conn.disconnect()
        }
    }
}