package com.example.data.repository

import com.example.core.CurriculumCatalog
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.data.local.OfflineBookDao
import com.example.data.local.OfflineBookEntity
import com.example.data.model.AiConversation
import com.example.data.model.ContentItem
import com.example.data.model.CurriculumSubject
import com.example.data.model.Exam
import com.example.data.model.ExamAttempt
import com.example.data.model.ReadingProgress
import com.example.data.model.StudentMistake
import com.example.data.model.VideoProgress
import com.example.data.model.toParsedExamQuestion
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class QuantumLearningRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth,
    private val offlineBookDao: OfflineBookDao,
    private val userRepo: QuantumUserRepository
) {
    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google.")
    }

    fun observeSubjects(): Flow<List<CurriculumSubject>> = db.collection("subjects")
        .whereEqualTo("active", true)
        .snapshots()
        .map { snap ->
            val remote = snap.toObjects(CurriculumSubject::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            if (remote.isEmpty()) CurriculumCatalog.defaultSubjects else remote
        }

    fun observePublishedContent(): Flow<List<ContentItem>> = db.collection("content_items")
        .whereEqualTo("status", "published")
        .snapshots()
        .map { snap ->
            val remote = snap.toObjects(ContentItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            if (remote.isEmpty()) CurriculumCatalog.starterContentItems else remote
        }

    fun observePublishedExams(): Flow<List<Exam>> = db.collection("exams")
        .whereEqualTo("status", "published")
        .snapshots()
        .map { snap ->
            val remote = snap.toObjects(Exam::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            if (remote.isEmpty()) CurriculumCatalog.starterExams else remote
        }

    fun observeVideoProgress(userId: String): Flow<List<VideoProgress>> = db.collection("users")
        .document(userId).collection("video_progress")
        .snapshots()
        .map { it.toObjects(VideoProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeReadingProgress(userId: String): Flow<List<ReadingProgress>> = db.collection("users")
        .document(userId).collection("reading_progress")
        .snapshots()
        .map { it.toObjects(ReadingProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeOfflineBooks(): Flow<List<OfflineBookEntity>> = offlineBookDao.observeAll()

    fun observeExamAttempts(userId: String): Flow<List<ExamAttempt>> = db.collection("users")
        .document(userId).collection("exam_attempts")
        .snapshots()
        .map { snap ->
            snap.toObjects(ExamAttempt::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
        }

    fun observeMistakes(userId: String): Flow<List<StudentMistake>> = db.collection("users")
        .document(userId).collection("mistakes")
        .snapshots()
        .map { snap ->
            snap.toObjects(StudentMistake::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
        }

    fun observeAiConversations(userId: String): Flow<List<AiConversation>> = db.collection("users")
        .document(userId).collection("ai_conversations")
        .snapshots()
        .map { snap ->
            snap.toObjects(AiConversation::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
        }

    suspend fun saveVideoProgress(
        content: ContentItem,
        positionMs: Long,
        durationMs: Long,
        completed: Boolean,
        playbackSpeed: Double
    ): Result<Unit> {
        val uid = requireUserId()
        val path = "users/$uid/video_progress/${content.id}"
        return try {
            val ref = db.collection("users").document(uid).collection("video_progress").document(content.id)
            val snap = ref.get().await()
            val wasCompleted = snap.exists() && (snap.getBoolean("completed") == true)
            if (!snap.exists()) {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "contentId" to content.id,
                        "subjectId" to content.subjectId,
                        "title" to content.title.take(160),
                        "positionMs" to positionMs.coerceAtLeast(0L),
                        "durationMs" to durationMs.coerceAtLeast(0L),
                        "completed" to completed,
                        "playbackSpeed" to playbackSpeed.coerceIn(0.25, 4.0),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.update(
                    mapOf(
                        "positionMs" to positionMs.coerceAtLeast(0L),
                        "durationMs" to durationMs.coerceAtLeast(0L),
                        "completed" to (completed || wasCompleted),
                        "playbackSpeed" to playbackSpeed.coerceIn(0.25, 4.0),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            if (completed && !wasCompleted) {
                userRepo.awardProgress(xpDelta = 30L, coinsDelta = 15L, lessonsDelta = 1L, studyMinutesDelta = (durationMs / 60000L).coerceAtLeast(5L))
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun downloadBookOffline(content: ContentItem): Result<Unit> {
        return try {
            offlineBookDao.upsert(
                OfflineBookEntity(
                    contentId = content.id,
                    subjectId = content.subjectId,
                    title = content.title,
                    description = content.description,
                    contentType = content.contentType,
                    bodyText = content.bodyText.ifBlank { content.description },
                    pageCount = content.pageCount.toInt().coerceAtLeast(1)
                )
            )
            saveReadingProgress(
                contentId = content.id,
                title = content.title,
                currentPage = 1,
                totalPages = content.pageCount.toInt().coerceAtLeast(1),
                bookmarks = emptyList(),
                notesText = "",
                downloadedOffline = true
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun removeOfflineBook(contentId: String): Result<Unit> {
        return try {
            offlineBookDao.deleteById(contentId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveReadingProgress(
        contentId: String,
        title: String,
        currentPage: Int,
        totalPages: Int,
        bookmarks: List<Long>,
        notesText: String,
        downloadedOffline: Boolean
    ): Result<Unit> {
        val uid = requireUserId()
        val path = "users/$uid/reading_progress/$contentId"
        return try {
            offlineBookDao.updateReaderState(
                contentId = contentId,
                page = currentPage.coerceAtLeast(1),
                bookmarksCsv = bookmarks.joinToString(","),
                notesText = notesText
            )
            val ref = db.collection("users").document(uid).collection("reading_progress").document(contentId)
            val snap = ref.get().await()
            if (!snap.exists()) {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "contentId" to contentId,
                        "title" to title.take(160),
                        "currentPage" to currentPage.coerceIn(1, 5000).toLong(),
                        "totalPages" to totalPages.coerceIn(1, 5000).toLong(),
                        "bookmarks" to bookmarks.take(200),
                        "notesText" to notesText.take(5000),
                        "downloadedOffline" to downloadedOffline,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.update(
                    mapOf(
                        "currentPage" to currentPage.coerceIn(1, 5000).toLong(),
                        "totalPages" to totalPages.coerceIn(1, 5000).toLong(),
                        "bookmarks" to bookmarks.take(200),
                        "notesText" to notesText.take(5000),
                        "downloadedOffline" to downloadedOffline,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun startOrGetExamAttempt(exam: Exam, attemptId: String): Result<String> {
        val uid = requireUserId()
        val path = "users/$uid/exam_attempts/$attemptId"
        return try {
            val ref = db.collection("users").document(uid).collection("exam_attempts").document(attemptId)
            val snap = ref.get().await()
            if (!snap.exists()) {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "examId" to exam.id,
                        "subjectId" to exam.subjectId,
                        "title" to exam.title.take(160),
                        "difficulty" to exam.difficulty,
                        "examType" to exam.examType,
                        "status" to "in_progress",
                        "score" to 0L,
                        "correctCount" to 0L,
                        "totalQuestions" to exam.questions.size.coerceAtLeast(1).toLong(),
                        "elapsedSeconds" to 0L,
                        "wrongQuestionIds" to emptyList<String>(),
                        "answers" to emptyMap<String, Any>(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(attemptId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun autoSaveExamAnswers(
        attemptId: String,
        answers: Map<String, Any>,
        elapsedSeconds: Long
    ): Result<Unit> {
        val uid = requireUserId()
        val path = "users/$uid/exam_attempts/$attemptId"
        return try {
            db.collection("users").document(uid)
                .collection("exam_attempts").document(attemptId)
                .update(
                    mapOf(
                        "answers" to answers,
                        "elapsedSeconds" to elapsedSeconds.coerceAtLeast(0L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitExamAttempt(
        exam: Exam,
        attemptId: String,
        answers: Map<String, Any>,
        elapsedSeconds: Long
    ): Result<ExamAttempt> {
        val uid = requireUserId()
        val path = "users/$uid/exam_attempts/$attemptId"
        return try {
            val attemptRef = db.collection("users").document(uid)
                .collection("exam_attempts").document(attemptId)
            val existingSnap = attemptRef.get().await()
            if (existingSnap.exists() && existingSnap.getString("status") == "submitted") {
                return Result.failure(IllegalStateException("Duplicate submission prevented: Attempt already submitted."))
            }

            val parsedQuestions = exam.questions.mapIndexed { idx, map -> map.toParsedExamQuestion(idx) }
            var correctCount = 0
            val wrongIds = mutableListOf<String>()

            val batch = db.batch()
            parsedQuestions.forEach { q ->
                val rawAns = answers[q.id]
                if (q.type == "mcq") {
                    val selected = (rawAns as? Number)?.toInt() ?: -1
                    if (selected == q.correctIndex) {
                        correctCount++
                    } else {
                        wrongIds.add(q.id)
                        val mistakeRef = db.collection("users").document(uid)
                            .collection("mistakes").document("${exam.id}_${q.id}")
                        batch.set(
                            mistakeRef,
                            mapOf(
                                "userId" to uid,
                                "subjectId" to exam.subjectId,
                                "examId" to exam.id,
                                "questionText" to q.prompt.take(1500),
                                "options" to q.options.take(6),
                                "correctIndex" to q.correctIndex.toLong(),
                                "selectedIndex" to selected.toLong(),
                                "explanation" to q.explanation.take(2000),
                                "resolved" to false,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                } else {
                    val essayText = rawAns?.toString()?.trim().orEmpty()
                    if (essayText.length >= 10) {
                        correctCount++
                    }
                }
            }

            val total = parsedQuestions.size.coerceAtLeast(1)
            val scorePct = ((correctCount * 100.0) / total).toInt().coerceIn(0, 100)

            val payload = mapOf(
                "userId" to uid,
                "examId" to exam.id,
                "subjectId" to exam.subjectId,
                "title" to exam.title.take(160),
                "difficulty" to exam.difficulty,
                "examType" to exam.examType,
                "status" to "submitted",
                "score" to scorePct.toLong(),
                "correctCount" to correctCount.toLong(),
                "totalQuestions" to total.toLong(),
                "elapsedSeconds" to elapsedSeconds.coerceAtLeast(0L),
                "wrongQuestionIds" to wrongIds,
                "answers" to answers,
                "createdAt" to (existingSnap.getTimestamp("createdAt") ?: FieldValue.serverTimestamp()),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            batch.set(attemptRef, payload)
            batch.commit().await()

            val xpEarned = 40L + (correctCount * 10L)
            val coinsEarned = 10L + (scorePct / 10L)
            userRepo.awardProgress(
                xpDelta = xpEarned,
                coinsDelta = coinsEarned,
                examsDelta = 1L,
                studyMinutesDelta = (elapsedSeconds / 60L).coerceAtLeast(1L)
            )

            val finalAttempt = attemptRef.get().await()
                .toObject(ExamAttempt::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: ExamAttempt(
                    id = attemptId,
                    userId = uid,
                    examId = exam.id,
                    subjectId = exam.subjectId,
                    title = exam.title,
                    status = "submitted",
                    score = scorePct.toLong(),
                    correctCount = correctCount.toLong(),
                    totalQuestions = total.toLong(),
                    elapsedSeconds = elapsedSeconds,
                    wrongQuestionIds = wrongIds,
                    answers = answers
                )
            Result.success(finalAttempt)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun resolveMistake(mistakeId: String): Result<Unit> {
        val uid = requireUserId()
        return try {
            db.collection("users").document(uid).collection("mistakes").document(mistakeId)
                .update(
                    mapOf(
                        "resolved" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            userRepo.awardProgress(xpDelta = 15L, coinsDelta = 5L)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid/mistakes/$mistakeId")
            Result.failure(e)
        }
    }

    suspend fun saveAiConversation(
        mode: String,
        subjectId: String,
        prompt: String,
        response: String,
        coinsSpent: Long
    ): Result<Unit> {
        val uid = requireUserId()
        return try {
            if (coinsSpent > 0L) {
                userRepo.awardProgress(coinsDelta = -coinsSpent)
            }
            val ref = db.collection("users").document(uid).collection("ai_conversations").document()
            ref.set(
                mapOf(
                    "userId" to uid,
                    "mode" to mode,
                    "subjectId" to subjectId,
                    "title" to prompt.trim().take(80),
                    "lastPrompt" to prompt.trim().take(4000),
                    "lastResponse" to response.take(16000),
                    "coinsSpent" to coinsSpent,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "users/$uid/ai_conversations")
            Result.failure(e)
        }
    }
}
