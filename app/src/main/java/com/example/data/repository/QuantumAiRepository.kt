package com.example.data.repository

import android.graphics.Bitmap
import com.example.core.AppLanguage
import com.example.core.CurriculumCatalog
import com.example.data.model.ContentItem
import com.example.data.model.PublicProfile
import com.example.data.model.StudentMistake
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

enum class QuantumAiMode(
    val id: String,
    val titleEn: String,
    val titleAr: String,
    val coinCost: Long
) {
    EXPLAIN("explain", "Explain", "اشرح", 0L),
    SOLVE("solve", "Solve", "حلّ", 0L),
    SUMMARIZE("summarize", "Summarize", "لخّص", 0L),
    GENERATE_QUIZ("generate_quiz", "Generate Quiz", "أنشئ اختباراً", 5L),
    STUDY_PLAN("study_plan", "Study Plan", "خطة مذاكرة", 5L),
    REVIEW_MISTAKES("review_mistakes", "Review Mistakes", "راجع أخطائي", 0L),
    ANALYZE_PROGRESS("analyze_progress", "Analyze Progress", "حلّل مستواي", 5L)
}

data class AiProviderDescriptor(
    val id: String,
    val displayName: String,
    val modelName: String,
    val isActive: Boolean
)

data class GeneratedQuizQuestion(
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

interface AiTutorProvider {
    val descriptor: AiProviderDescriptor
    fun streamTutorResponse(
        mode: QuantumAiMode,
        userPrompt: String,
        subjectName: String,
        ragContext: String,
        language: AppLanguage,
        historyTurns: List<Pair<String, String>>,
        attachmentImage: Bitmap? = null
    ): Flow<String>

    suspend fun generateStructuredQuiz(
        subjectName: String,
        topicPrompt: String,
        ragContext: String,
        language: AppLanguage
    ): Result<List<GeneratedQuizQuestion>>
}

class FirebaseAiTutorProvider : AiTutorProvider {
    override val descriptor = AiProviderDescriptor(
        id = "firebase_gemini",
        displayName = "Gemini (Firebase AI Logic)",
        modelName = "gemini-3.8-flash",
        isActive = true
    )

    private val generalModel by lazy {
        Firebase.ai.generativeModel(modelName = "gemini-3.8-flash")
    }

    private val quizSchema = Schema.obj(
        properties = mapOf(
            "questions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "prompt" to Schema.string(description = "Question text"),
                        "options" to Schema.array(
                            items = Schema.string(),
                            description = "Four multiple choice options"
                        ),
                        "correctIndex" to Schema.integer(description = "Zero-based index 0..3"),
                        "explanation" to Schema.string(description = "Step-by-step academic explanation")
                    )
                ),
                description = "List of 4 curriculum-aligned practice questions"
            )
        )
    )

    private val quizModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = quizSchema
            }
        )
    }

    override fun streamTutorResponse(
        mode: QuantumAiMode,
        userPrompt: String,
        subjectName: String,
        ragContext: String,
        language: AppLanguage,
        historyTurns: List<Pair<String, String>>,
        attachmentImage: Bitmap?
    ): Flow<String> = flow {
        val systemInstruction = buildString {
            appendLine("You are Quantum AI (كوانتم AI), an expert Egyptian 2nd-Year Baccalaureate (تانية بكالوريا المصرية 2027) tutor.")
            appendLine("Respond in ${if (language.isArabic) "clear, structured Arabic (العربية الفصحى التعليمية المبسطة)" else "clear, structured academic English"}.")
            appendLine("Mode: ${mode.titleEn} (${mode.titleAr}). Subject: $subjectName.")
            appendLine("Always give step-by-step, accurate explanations suitable for high school Baccalaureate students.")
            if (ragContext.isNotBlank()) {
                appendLine("Ground your response in the following approved curriculum excerpts and student context:")
                appendLine(ragContext.take(4500))
            }
            if (historyTurns.isNotEmpty()) {
                appendLine("Recent conversation context:")
                historyTurns.takeLast(4).forEach { (q, a) ->
                    appendLine("Student: ${q.take(300)}")
                    appendLine("Tutor: ${a.take(500)}")
                }
            }
        }

        val inputContent = content {
            text(systemInstruction)
            text("Student Request:\n$userPrompt")
            if (attachmentImage != null) {
                image(attachmentImage)
            }
        }

        val accumulated = StringBuilder()
        withTimeout(60_000L) {
            generalModel.generateContentStream(inputContent).collect { chunk ->
                val textChunk = chunk.text.orEmpty()
                if (textChunk.isNotEmpty()) {
                    accumulated.append(textChunk)
                    emit(accumulated.toString())
                }
            }
        }
        if (accumulated.isBlank()) {
            throw IllegalStateException("Quantum AI returned an empty response.")
        }
    }

    override suspend fun generateStructuredQuiz(
        subjectName: String,
        topicPrompt: String,
        ragContext: String,
        language: AppLanguage
    ): Result<List<GeneratedQuizQuestion>> {
        return try {
            val prompt = buildString {
                appendLine("Create 4 high-quality Egyptian 2nd-Year Baccalaureate 2027 multiple-choice questions for $subjectName.")
                appendLine("Language: ${if (language.isArabic) "Arabic" else "English"}.")
                appendLine("Focus topic: $topicPrompt")
                if (ragContext.isNotBlank()) {
                    appendLine("Curriculum context:\n${ragContext.take(3000)}")
                }
            }
            val response = withTimeout(60_000L) {
                quizModel.generateContent(prompt)
            }
            val rawJson = response.text ?: throw IllegalStateException("Empty quiz response.")
            val root = JSONObject(rawJson)
            val arr = root.getJSONArray("questions")
            val parsed = (0 until arr.length()).map { idx ->
                val obj = arr.getJSONObject(idx)
                val optsArr = obj.getJSONArray("options")
                val opts = (0 until optsArr.length()).map { optsArr.getString(it) }
                GeneratedQuizQuestion(
                    prompt = obj.getString("prompt"),
                    options = opts,
                    correctIndex = obj.optInt("correctIndex", 0).coerceIn(0, (opts.size - 1).coerceAtLeast(0)),
                    explanation = obj.optString("explanation", "")
                )
            }
            Result.success(parsed)
        } catch (e: TimeoutCancellationException) {
            Result.failure(Exception("Quiz generation timed out after 60 seconds. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

class QuantumAiRepository(
    private val providers: List<AiTutorProvider> = listOf(FirebaseAiTutorProvider())
) {
    val availableProviders: List<AiProviderDescriptor>
        get() = providers.map { it.descriptor }

    fun activeProvider(providerId: String = "firebase_gemini"): AiTutorProvider {
        return providers.firstOrNull { it.descriptor.id == providerId } ?: providers.first()
    }

    fun buildCurriculumRagContext(
        profile: PublicProfile?,
        subjectId: String,
        contentItems: List<ContentItem>,
        mistakes: List<StudentMistake>
    ): String {
        val sb = StringBuilder()
        if (profile != null) {
            sb.appendLine("Student Track: ${CurriculumCatalog.trackName(profile.trackId, false)} | Specialization: ${CurriculumCatalog.specializationName(profile.specializationId, false)}")
            sb.appendLine("Progress: XP=${profile.xp}, Level=${profile.level}, Streak=${profile.streakDays}d, CompletedLessons=${profile.completedLessonsCount}, CompletedExams=${profile.completedExamsCount}, StudyMinutes=${profile.studyMinutes}")
        }
        val relevantDocs = contentItems.filter { it.subjectId == subjectId }.take(4)
        if (relevantDocs.isNotEmpty()) {
            sb.appendLine("--- Approved Curriculum Excerpts ---")
            relevantDocs.forEach { item ->
                sb.appendLine("Title: ${item.title} (${item.unitTitle} -> ${item.lessonTitle})")
                sb.appendLine(item.bodyText.take(900))
            }
        }
        val subjectMistakes = mistakes.filter { !it.resolved && (subjectId == "all" || it.subjectId == subjectId) }.take(5)
        if (subjectMistakes.isNotEmpty()) {
            sb.appendLine("--- Student Recent Mistakes ---")
            subjectMistakes.forEach { m ->
                sb.appendLine("Q: ${m.questionText} | Explanation: ${m.explanation}")
            }
        }
        return sb.toString()
    }
}
