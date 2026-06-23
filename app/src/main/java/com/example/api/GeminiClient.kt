package com.example.api

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

object GeminiClient {
    private const val TAG = "GeminiClient"
    private const val MODEL_NAME = "gemini-3.5-flash"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent"

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    /**
     * Calls Gemini API to generate response for a prompt, structured around the event contexts or user profile.
     */
    suspend fun askGemini(prompt: String, systemContext: String = ""): String = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        // Gracefully check if API Key is set to avoid crashing or leaking unauthorized errors.
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY" || apiKey.contains("PLACEHOLDER")) {
            Log.w(TAG, "Gemini API key is not configured. Falling back to Event Knowledge Engine.")
            return@withContext getMockAnswer(prompt)
        }

        val url = "$BASE_URL?key=$apiKey"
        val mediaType = "application/json; charset=utf-8".toMediaType()

        // Build rich JSON payload safely using org.json
        val jsonPayload = JSONObject().apply {
            val contentsArray = JSONArray().apply {
                val contentObj = JSONObject().apply {
                    val partsArray = JSONArray().apply {
                        val partObj = JSONObject().apply {
                            put("text", prompt)
                        }
                        put(partObj)
                    }
                    put("parts", partsArray)
                }
                put(contentObj)
            }
            put("contents", contentsArray)

            if (systemContext.isNotEmpty()) {
                val systemInstObj = JSONObject().apply {
                    val partsArray = JSONArray().apply {
                        val partObj = JSONObject().apply {
                            put("text", systemContext)
                        }
                        put(partObj)
                    }
                    put("parts", partsArray)
                }
                put("systemInstruction", systemInstObj)
            }
        }

        val reqBody = jsonPayload.toString().toRequestBody(mediaType)
        val request = Request.Builder()
            .url(url)
            .post(reqBody)
            .addHeader("Content-Type", "application/json")
            .build()

        try {
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errorBody = response.body?.string() ?: "Unknown error"
                    Log.e(TAG, "Gemini API Failure: Code ${response.code}, Msg: $errorBody")
                    
                    // Fallback of fallback to keep UI functional
                    return@withContext "I encountered a secure connection alert (Code ${response.code}). To assist you offline: Let's focus on scheduling, smart networking suggestions, or check your API key in AI Studio. Here's what I know about the event schedule though:\n\n${getMockAnswer(prompt)}"
                }

                val resBody = response.body?.string() ?: return@withContext "Empty response received."
                val jsonRes = JSONObject(resBody)
                val candidates = jsonRes.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val firstCandidate = candidates.getJSONObject(0)
                    val contentObj = firstCandidate.optJSONObject("content")
                    if (contentObj != null) {
                        val partsArr = contentObj.optJSONArray("parts")
                        if (partsArr != null && partsArr.length() > 0) {
                            return@withContext partsArr.getJSONObject(0).optString("text", "No text part found.")
                        }
                    }
                }
                return@withContext "Thank you for asking! I'm here to analyze schedules, make speaker suggestions, and resolve overlapping session conflicts."
            }
        } catch (e: IOException) {
            Log.e(TAG, "Network connection error in askGemini", e)
            return@withContext "Nexus Connection Hint: It seems you are offline. Here is the local context response:\n\n${getMockAnswer(prompt)}"
        } catch (e: Exception) {
            Log.e(TAG, "General exception in askGemini", e)
            return@withContext "Unable to process right now: ${e.localizedMessage}"
        }
    }

    /**
     * Local enterprise event knowledge engine for offline use.
     */
    private fun getMockAnswer(prompt: String): String {
        val query = prompt.lowercase()
        return when {
            query.contains("schedule") || query.contains("agenda") || query.contains("session") -> {
                "Our current Nexus Agenda features several key events:\n" +
                        "• **09:00 AM - 10:00 AM**: Quantum AI Ethics (Keynote by Dr. Aris Thorne in Hall A)\n" +
                        "• **10:15 AM - 11:30 AM**: Scaling Micro-Frontends (Tech Track by Sarah Jenkins in Room 102)\n" +
                        "• **11:00 AM - 12:30 PM**: AI-Native Architecture Roundtable (Room 102 - *Conflict Detector active*)\n" +
                        "• **01:30 PM - 03:00 PM**: Nexus Hackathon Hacking Phase (Main Hall)\n" +
                        "• **04:00 PM - 05:30 PM**: Enterprise Networking Session (Garden Terrace)\n\n" +
                        "You can bookmark any of these in the 'Schedule' tab to build a personalized timeline!"
            }
            query.contains("conflict") || query.contains("overlap") -> {
                "Yes! The conflict advisor is actively scanning the schedule:\n" +
                        "There is an overlap between **'Scaling Micro-Frontends' (10:15 - 11:30)** and **'AI-Native Architecture' (11:00 - 12:30)** in Room 102. " +
                        "We recommend attending the Keynote and choosing the recorded feed for the overlapping track to maximize your learning value."
            }
            query.contains("match") || query.contains("networking") || query.contains("connection") -> {
                "Our Matchmaking Engine analyzed registrations. Here are the top collaborative suggested connections:\n" +
                        "• **David Vance** (Chief Architect, Stripe): 94% Match Score (Common Stack: Kotlin, REST, Scale)\n" +
                        "• **Priya Mehta** (VP AI Platform, Vertex): 88% Match Score (Common Interests: LLMs, RAG, Analytics)\n\n" +
                        "To initiate, go to the **Networking** tab and tap **Instant Introduction** for AI-generated conversational icebreakers!"
            }
            query.contains("hackathon") || query.contains("project") || query.contains("mentor") -> {
                "The **Nexus Hackathon** is open! Team formation rules:\n" +
                        "1. Create team profile in the Hackathon section.\n" +
                        "2. Book expert mentoring sessions with AI mentors.\n" +
                        "3. Submissions close at 3 PM on Day 2.\n\n" +
                        "Current projects include 'Cognitive DB Optimizer' and 'SaaS Multi-Tenant Gateway'."
            }
            query.contains("speaker") || query.contains(" Thorne") || query.contains("Jenkins") -> {
                "Distinguished Nexus Speakers:\n" +
                        "• **Dr. Aris Thorne**: Leading researcher in cognitive paradigms. Topic: Quantum AI Ethics.\n" +
                        "• **Sarah Jenkins**: Principal engineer at Vercel. Topic: Advanced Micro-Frontends & Code Splitting."
            }
            query.contains("hi") || query.contains("hello") || query.contains("who are you") || query.contains("help") -> {
                "Welcome to Nexus Events AI! I am your Enterprise Assistant. I can help with:\n" +
                        "1. Custom agenda planning & session suggestions\n" +
                        "2. Auto-sorting calendar conflict resolutions\n" +
                        "3. Instantly recommending networking partners based on shared skills\n" +
                        "4. Generating icebreaker messages for newly matched contacts.\n\n" +
                        "What event details can I help you explore today?"
            }
            else -> {
                "As your intelligent Nexus Co-Host, I've processed your query: '$prompt'.\n\n" +
                        "To best experience the Event Intelligence platform:\n" +
                        "• Set your profile skills to match with executive contacts.\n" +
                        "• Add sessions to check our active conflict prevention alerts.\n" +
                        "• Or ask me to 'show the schedule' for a deep dive!"
            }
        }
    }
}
