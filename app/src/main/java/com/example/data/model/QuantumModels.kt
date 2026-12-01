package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class PublicProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val quantumId: String = "",
    val username: String = "",
    val fullName: String = "",
    val trackId: String = "medicine",
    val specializationId: String = "physics",
    val xp: Long = 0L,
    val coins: Long = 50L,
    val streakDays: Long = 1L,
    val level: Long = 1L,
    val completedLessonsCount: Long = 0L,
    val completedExamsCount: Long = 0L,
    val studyMinutes: Long = 0L,
    val profileVisibility: String = "public",
    val allowFriendRequests: Boolean = true,
    val allowMessages: Boolean = true,
    val allowSearch: Boolean = true,
    val allowChallengeInvites: Boolean = true,
    val accountStatus: String = "active",
    val badges: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PrivateUser(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val phone: String = "",
    val parentPhone: String = "",
    val age: Long = 17L,
    val governorate: String = "Cairo",
    val area: String = "",
    val schoolName: String = "",
    val emailVerified: Boolean = true,
    val notifyLessons: Boolean = true,
    val notifyExams: Boolean = true,
    val notifyReminders: Boolean = true,
    val notifySocial: Boolean = true,
    val themeMode: String = "system",
    val languageCode: String = "ar",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserDevice(
    @DocumentId val id: String = "",
    val userId: String = "",
    val deviceName: String = "",
    val platform: String = "Android",
    val verified: Boolean = true,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudyPlanItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val subjectId: String = "",
    val subjectNameEn: String = "",
    val subjectNameAr: String = "",
    val targetMinutes: Long = 30L,
    val completedMinutes: Long = 0L,
    val completed: Boolean = false,
    val dateKey: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class VideoProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val contentId: String = "",
    val subjectId: String = "",
    val title: String = "",
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val completed: Boolean = false,
    val playbackSpeed: Double = 1.0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ReadingProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val contentId: String = "",
    val title: String = "",
    val currentPage: Long = 1L,
    val totalPages: Long = 1L,
    val bookmarks: List<Long> = emptyList(),
    val notesText: String = "",
    val downloadedOffline: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ExamAttempt(
    @DocumentId val id: String = "",
    val userId: String = "",
    val examId: String = "",
    val subjectId: String = "",
    val title: String = "",
    val difficulty: String = "medium",
    val examType: String = "mcq",
    val status: String = "in_progress",
    val score: Long = 0L,
    val correctCount: Long = 0L,
    val totalQuestions: Long = 1L,
    val elapsedSeconds: Long = 0L,
    val wrongQuestionIds: List<String> = emptyList(),
    val answers: Map<String, Any> = emptyMap(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudentMistake(
    @DocumentId val id: String = "",
    val userId: String = "",
    val subjectId: String = "",
    val examId: String = "",
    val questionText: String = "",
    val options: List<String> = emptyList(),
    val correctIndex: Long = 0L,
    val selectedIndex: Long = -1L,
    val explanation: String = "",
    val resolved: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AiConversation(
    @DocumentId val id: String = "",
    val userId: String = "",
    val mode: String = "explain",
    val subjectId: String = "arabic",
    val title: String = "",
    val lastPrompt: String = "",
    val lastResponse: String = "",
    val coinsSpent: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserNotification(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = "system",
    val readFlag: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminRole(
    @DocumentId val id: String = "",
    val userId: String = "",
    val role: String = "admin",
    val email: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppConfig(
    @DocumentId val id: String = "global",
    val maxBetaUsers: Long = 10L,
    val registeredUsersCount: Long = 0L,
    val maintenanceMode: Boolean = false,
    val creatorName: String = "Mohamed",
    val announcementText: String = "Welcome to QUANTUM | كوانتم — Egyptian Baccalaureate 2027 Beta!",
    val privacyPolicyText: String = "Student registration details (email, phone, guardian phone, school, governorate, area) are strictly private and protected by zero-trust security rules.",
    val termsOfServiceText: String = "QUANTUM is 100% free for Egyptian Baccalaureate students with zero ads and zero automatic billing. Virtual Coins have no monetary value.",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CurriculumSubject(
    @DocumentId val id: String = "",
    val nameEn: String = "",
    val nameAr: String = "",
    val trackIds: List<String> = emptyList(),
    val specializationIds: List<String> = emptyList(),
    val sharedCore: Boolean = false,
    val units: List<String> = emptyList(),
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ContentItem(
    @DocumentId val id: String = "",
    val trackId: String = "all",
    val subjectId: String = "",
    val unitTitle: String = "",
    val lessonTitle: String = "",
    val topicTitle: String = "",
    val title: String = "",
    val description: String = "",
    val contentType: String = "lesson_note",
    val difficulty: String = "medium",
    val status: String = "published",
    val mediaUrl: String = "",
    val bodyText: String = "",
    val durationSeconds: Long = 0L,
    val pageCount: Long = 1L,
    val authorId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Exam(
    @DocumentId val id: String = "",
    val trackId: String = "all",
    val subjectId: String = "",
    val title: String = "",
    val description: String = "",
    val difficulty: String = "medium",
    val examType: String = "mcq",
    val durationMinutes: Long = 20L,
    val questionCount: Long = 5L,
    val status: String = "published",
    val questions: List<Map<String, Any>> = emptyList(),
    val authorId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class ParsedExamQuestion(
    val id: String,
    val type: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

fun Map<String, Any>.toParsedExamQuestion(fallbackIndex: Int): ParsedExamQuestion {
    val rawOpts = (this["options"] as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList()
    return ParsedExamQuestion(
        id = this["id"]?.toString() ?: "q_${fallbackIndex + 1}",
        type = this["type"]?.toString() ?: "mcq",
        prompt = this["prompt"]?.toString() ?: "",
        options = rawOpts,
        correctIndex = (this["correctIndex"] as? Number)?.toInt() ?: 0,
        explanation = this["explanation"]?.toString() ?: ""
    )
}

@Keep
@IgnoreExtraProperties
data class FriendRequest(
    @DocumentId val id: String = "",
    val fromUid: String = "",
    val toUid: String = "",
    val fromName: String = "",
    val fromQuantumId: String = "",
    val toName: String = "",
    val status: String = "pending",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatThread(
    @DocumentId val id: String = "",
    val memberUids: List<String> = emptyList(),
    val mutedBy: List<String> = emptyList(),
    val blockedBy: List<String> = emptyList(),
    val lastMessage: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val senderId: String = "",
    val text: String = "",
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChallengeRoom(
    @DocumentId val id: String = "",
    val roomCode: String = "",
    val hostUid: String = "",
    val subjectId: String = "",
    val subjectName: String = "",
    val difficulty: String = "medium",
    val teamSize: Long = 2L,
    val mode: String = "random",
    val status: String = "waiting",
    val rewardCoins: Long = 20L,
    val participantUids: List<String> = emptyList(),
    val teamAScore: Long = 0L,
    val teamBScore: Long = 0L,
    val participants: Map<String, Any> = emptyMap(),
    val questions: List<Map<String, Any>> = emptyList(),
    val currentQuestionIndex: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ReportTicket(
    @DocumentId val id: String = "",
    val reporterUid: String = "",
    val targetUid: String = "",
    val targetType: String = "support",
    val reason: String = "",
    val details: String = "",
    val status: String = "open",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
