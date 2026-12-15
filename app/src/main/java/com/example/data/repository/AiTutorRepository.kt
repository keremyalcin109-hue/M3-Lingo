package com.example.data.repository

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "FirebaseAiTutor"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

interface AiTutorRepository {
    val isLiveAiEnabled: Boolean
    val statusNotice: String

    suspend fun generatePracticeTip(
        trackTitle: String,
        userName: String,
        gradeLevel: String,
        cydProgram: Boolean,
        skillLevel: String,
        nativeLanguageCode: String,
        questionPrompt: String
    ): Result<AiPracticeResponse>
}

data class AiPracticeResponse(
    val title: String,
    val content: String,
    val samplePhrases: List<Pair<String, String>>,
    val isSampleOfflineResponse: Boolean = false
)

class FirebaseAiTutorRepository : AiTutorRepository {
    override val isLiveAiEnabled: Boolean = true
    override val statusNotice: String =
        "Canlı pratik üretici aktif — tüm diller, Matematik ve Satranç için seviyene özel çalışma kartları hazırlıyor."

    private val practiceSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Short catchy title for the study card in Turkish"),
            "content" to Schema.string(description = "Friendly encouraging explanation from M3-Lingo mascot tailored to user level"),
            "items" to Schema.array(
                description = "3 to 4 helpful study examples, phrases, math formulas, or chess moves",
                items = Schema.obj(
                    properties = mapOf(
                        "term" to Schema.string(description = "Phrase, formula, or chess notation"),
                        "meaning" to Schema.string(description = "Explanation or translation")
                    )
                )
            )
        )
    )

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = practiceSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val systemPrompt = content {
        text(
            "Sen M3-Lingo uygulamasının neşeli, zeki ve teşvik edici öğrenme maskotusun. " +
                "Dünya dilleri, Matematik ve Satranç konularında ezberletmek yerine hikayeler, ses çağrışımları, görsel benzetmeler ve akılda kalıcı hafıza kancalarıyla öğreten çalışma kartları hazırlarsın."
        )
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    override suspend fun generatePracticeTip(
        trackTitle: String,
        userName: String,
        gradeLevel: String,
        cydProgram: Boolean,
        skillLevel: String,
        nativeLanguageCode: String,
        questionPrompt: String
    ): Result<AiPracticeResponse> {
        return try {
            val programNote = if (cydProgram) {
                "ÇYD (MEB Çoklu Yabancı Dil Eğitim Modeli - yoğunlaştırılmış yabancı dil sınıfı)"
            } else {
                "Standart program"
            }
            val prompt = """
                Öğrenci adı: $userName
                Sınıf düzeyi: $gradeLevel
                Dil programı: $programNote
                Öğrendiği alan: $trackTitle
                Seviye: $skillLevel
                Ana dil kodu: $nativeLanguageCode
                İsteği: $questionPrompt

                Lütfen öğrenciye $trackTitle alanında 3-4 pratik örnek/kalıp/taktik içeren akılda kalıcı bir çalışma kartı hazırla.
                İçeriğin zorluğunu ve örneklerini öğrencinin $gradeLevel seviyesine (ve ÇYD ise yoğun yabancı dil temposuna) göre uyarla.
                Anlatımda mutlaka kısa bir görsel benzetme veya hafıza kancası kullan; her örneğin açıklamasında da neden/nasıl akılda tutulacağını tek cümleyle belirt.
            """.trimIndent()

            val jsonString = runWithFallback { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                    }
                }
                buffer.toString()
            }

            if (jsonString.isBlank()) {
                return Result.failure(IllegalStateException("Boş bir yanıt döndürüldü."))
            }

            val json = JSONObject(jsonString)
            val title = json.optString("title", "$trackTitle Çalışma Kartı")
            val content = json.optString("content", "")
            val itemsArray = json.optJSONArray("items")
            val phrases = buildList {
                if (itemsArray != null) {
                    for (i in 0 until itemsArray.length()) {
                        val itemObj = itemsArray.optJSONObject(i) ?: continue
                        val term = itemObj.optString("term")
                        val meaning = itemObj.optString("meaning")
                        if (term.isNotBlank()) add(term to meaning)
                    }
                }
            }

            Result.success(
                AiPracticeResponse(
                    title = title,
                    content = content,
                    samplePhrases = phrases,
                    isSampleOfflineResponse = false
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI practice timed out after fallback", e)
            Result.failure(Exception("Yanıt zaman aşımına uğradı. Lütfen tekrar dene.", e))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Firebase AI generation failed", e)
            Result.failure(e)
        }
    }
}
