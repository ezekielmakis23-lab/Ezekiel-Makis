package com.example.data

import com.example.BuildConfig
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@JsonClass(generateAdapter = true)
data class GeminiPart(
    val text: String? = null
)

@JsonClass(generateAdapter = true)
data class GeminiContent(
    val parts: List<GeminiPart>
)

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    val contents: List<GeminiContent>
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(
    val content: GeminiContent? = null
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    val candidates: List<GeminiCandidate>? = null
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

object GeminiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val service: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApiService::class.java)
    }

    private suspend fun callGemini(prompt: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "API_KEY_MISSING"
        }

        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(
                    parts = listOf(GeminiPart(text = prompt))
                )
            )
        )

        try {
            val response = service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text?.trim()
                ?: "Could not generate content. Please try again."
        } catch (e: Exception) {
            "Error: ${e.localizedMessage ?: "Unknown error"}"
        }
    }

    suspend fun polishSummary(currentSummary: String, professionalTitle: String): String {
        val prompt = """
            You are an expert resume writer. Improve the following professional summary for a "$professionalTitle". 
            Make it compelling, professional, and action-oriented. Keep it concise (2-4 sentences). 
            Return ONLY the polished summary text, with no introductory text, no conversational fillers, and no surrounding quotation marks.
            
            Current summary:
            $currentSummary
        """.trimIndent()
        return callGemini(prompt)
    }

    suspend fun polishExperience(description: String, role: String): String {
        val prompt = """
            You are an expert resume writer. Improve the following work experience description for the role "$role". 
            Make it look professional, highlight key achievements, and start bullets with active verbs. 
            Format as clean bullet points using standard dashed bullets (-) or a solid cohesive block.
            Return ONLY the polished bullet points, with no intro, no "Here is the polished version", and no quotation marks.
            
            Current description:
            $description
        """.trimIndent()
        return callGemini(prompt)
    }

    suspend fun suggestSkills(professionalTitle: String): List<String> {
        val prompt = """
            You are an expert recruiter. List the top 8 essential professional/technical skills for the role "$professionalTitle". 
            Return them ONLY as a single comma-separated list on a single line (e.g., "Kotlin, Android SDK, Git, Unit Testing"). 
            Do not include bullet points, numbering, introductory text, explanations, or quotes.
        """.trimIndent()
        val result = callGemini(prompt)
        if (result == "API_KEY_MISSING" || result.startsWith("Error:")) {
            return emptyList()
        }
        return result.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
    }
}
