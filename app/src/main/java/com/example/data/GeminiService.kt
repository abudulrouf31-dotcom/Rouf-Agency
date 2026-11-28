package com.example.data

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import com.example.BuildConfig

object GeminiService {
    private const val TAG = "GeminiService"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    suspend fun getDailyHadithReflection(hadith: Hadith): Pair<String, String>? = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e(TAG, "Gemini API key is not configured or placeholder.")
            return@withContext null
        }

        val prompt = """
            Given the following authentic Hadith:
            English: "${hadith.englishText}"
            Urdu: "${hadith.urduText}"

            Provide a beautiful, short, inspiring 1-2 sentence spiritual and practical reflection of this Hadith for a modern audience, in BOTH English and Urdu.
            Return the response as a single valid JSON object with this exact schema:
            {
              "reflectionEnglish": "A concise inspiring 1-2 sentence English reflection.",
              "reflectionUrdu": "خوبصورت اور اثر انگیز 1-2 جملوں پر مشتمل اردو تشریح یا عکاسی۔"
            }
            Do NOT wrap in any ```json code blocks or markdown. Return ONLY the raw JSON object.
        """.trimIndent()

        try {
            val jsonBody = JSONObject().apply {
                put("contents", org.json.JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", org.json.JSONArray().apply {
                            put(JSONObject().apply {
                                put("text", prompt)
                            })
                        })
                    })
                })
            }

            val request = Request.Builder()
                .url("$BASE_URL?key=$apiKey")
                .post(jsonBody.toString().toRequestBody("application/json".toMediaType()))
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    Log.e(TAG, "Request failed with code: ${response.code}")
                    return@withContext null
                }

                val bodyStr = response.body?.string() ?: return@withContext null
                val rootJson = JSONObject(bodyStr)
                val textResponse = rootJson
                    .getJSONArray("candidates")
                    .getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text")
                    .trim()

                // Clean-up any accidental markdown code wrap
                val cleanedText = textResponse
                    .removePrefix("```json")
                    .removePrefix("```")
                    .removeSuffix("```")
                    .trim()

                val resultJson = JSONObject(cleanedText)
                val reflectionEn = resultJson.getString("reflectionEnglish")
                val reflectionUr = resultJson.getString("reflectionUrdu")

                Pair(reflectionEn, reflectionUr)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during getDailyHadithReflection", e)
            null
        }
    }

    suspend fun fetchDynamicHadith(): Hadith? = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e(TAG, "Gemini API Key is not configured.")
            return@withContext null
        }

        val prompt = """
            You are a qualified scholar of Islamic Hadith literature. Fetch and generate exactly one beautiful, highly inspiring, authentic Hadith from Sahih al-Bukhari, Sahih Muslim, or another canonical book. 
            Focus on themes of peace, charity, brotherhood, gratitude, patience, character, or helping others.
            Return the response as a single valid JSON object with this exact schema:
            {
              "englishText": "English translation of the authentic Hadith",
              "urduText": "صحیح اردو ترجمہ",
              "narratorEnglish": "Narrator name, e.g. Narrated by Abu Hurairah (RA)",
              "narratorUrdu": "روایت کرنے والے کا نام، جیسے حضرت ابو ہریرہ رضی اللہ عنہ سے روایت ہے",
              "sourceEnglish": "Book book reference, e.g. Sahih al-Bukhari 13",
              "sourceUrdu": "کتاب کا حوالہ، جیسے صحیح بخاری ۱۳",
              "topicEnglish": "Hadith topic, e.g., Sincerity",
              "topicUrdu": "موضوع جیسے اخلاص"
            }
            Do NOT wrap in markdown or code blocks. Return ONLY the raw JSON object.
        """.trimIndent()

        try {
            val jsonBody = JSONObject().apply {
                put("contents", org.json.JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", org.json.JSONArray().apply {
                            put(JSONObject().apply {
                                put("text", prompt)
                            })
                        })
                    })
                })
            }

            val request = Request.Builder()
                .url("$BASE_URL?key=$apiKey")
                .post(jsonBody.toString().toRequestBody("application/json".toMediaType()))
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext null
                val bodyStr = response.body?.string() ?: return@withContext null
                val rootJson = JSONObject(bodyStr)
                val textResponse = rootJson
                    .getJSONArray("candidates")
                    .getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text")
                    .trim()

                val cleanedText = textResponse
                    .removePrefix("```json")
                    .removePrefix("```")
                    .removeSuffix("```")
                    .trim()

                val resJson = JSONObject(cleanedText)
                Hadith(
                    englishText = resJson.getString("englishText"),
                    urduText = resJson.getString("urduText"),
                    narratorEnglish = resJson.getString("narratorEnglish"),
                    narratorUrdu = resJson.getString("narratorUrdu"),
                    sourceEnglish = resJson.getString("sourceEnglish"),
                    sourceUrdu = resJson.getString("sourceUrdu"),
                    topicEnglish = resJson.getString("topicEnglish"),
                    topicUrdu = resJson.getString("topicUrdu")
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during fetchDynamicHadith", e)
            null
        }
    }
}
