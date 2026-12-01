package com.example.data.repository

import com.example.core.CurriculumCatalog
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.data.model.AppConfig
import com.example.data.model.ChallengeRoom
import com.example.data.model.ChatMessage
import com.example.data.model.ChatThread
import com.example.data.model.ContentItem
import com.example.data.model.CurriculumSubject
import com.example.data.model.Exam
import com.example.data.model.FriendRequest
import com.example.data.model.PublicProfile
import com.example.data.model.ReportTicket
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

class QuantumSocialAdminRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth,
    private val userRepo: QuantumUserRepository
) {
    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google.")
    }

    // --- SOCIAL: FRIENDS & DIRECT MESSAGES ---

    fun observeIncomingRequests(uid: String): Flow<List<FriendRequest>> = db.collection("friend_requests")
        .whereEqualTo("toUid", uid)
        .snapshots()
        .map { it.toObjects(FriendRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeOutgoingRequests(uid: String): Flow<List<FriendRequest>> = db.collection("friend_requests")
        .whereEqualTo("fromUid", uid)
        .snapshots()
        .map { it.toObjects(FriendRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeSearchableStudents(): Flow<List<PublicProfile>> = db.collection("public_profiles")
        .whereEqualTo("accountStatus", "active")
        .whereEqualTo("allowSearch", true)
        .snapshots()
        .map { it.toObjects(PublicProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeChats(uid: String): Flow<List<ChatThread>> = db.collection("chats")
        .whereArrayContains("memberUids", uid)
        .snapshots()
        .map { it.toObjects(ChatThread::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeMessages(chatId: String): Flow<List<ChatMessage>> = db.collection("chats")
        .document(chatId).collection("messages")
        .snapshots()
        .map { snap ->
            snap.toObjects(ChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedBy { it.createdAt?.toDate()?.time ?: Long.MAX_VALUE }
        }

    suspend fun searchStudentByQuantumIdOrUsername(query: String): Result<PublicProfile?> {
        return try {
            val clean = query.trim()
            val lookupId = if (clean.uppercase().startsWith("QTM-")) {
                "qid_${clean.uppercase().removePrefix("QTM-")}"
            } else {
                "uname_${clean.lowercase().removePrefix("@")}"
            }
            val lookupSnap = db.collection("directory_lookup").document(lookupId).get().await()
            val targetUid = lookupSnap.getString("userId") ?: return Result.success(null)
            val profileSnap = db.collection("public_profiles").document(targetUid).get().await()
            val profile = profileSnap.toObject(PublicProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            Result.success(if (profile?.allowSearch == true) profile else null)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "directory_lookup")
            Result.failure(e)
        }
    }

    suspend fun sendFriendRequest(myProfile: PublicProfile, target: PublicProfile): Result<Unit> {
        val uid = requireUserId()
        return try {
            require(target.userId != uid) { "Cannot add yourself." }
            require(target.allowFriendRequests) { "This student is not accepting friend requests." }
            val docId = "${uid}_${target.userId}"
            db.collection("friend_requests").document(docId).set(
                mapOf(
                    "fromUid" to uid,
                    "toUid" to target.userId,
                    "fromName" to myProfile.fullName.take(80),
                    "fromQuantumId" to myProfile.quantumId,
                    "toName" to target.fullName.take(80),
                    "status" to "pending",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "friend_requests")
            Result.failure(e)
        }
    }

    suspend fun respondFriendRequest(request: FriendRequest, accept: Boolean): Result<Unit> {
        val uid = requireUserId()
        return try {
            val status = if (accept) "accepted" else "rejected"
            db.collection("friend_requests").document(request.id).update(
                mapOf(
                    "status" to status,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (accept) {
                val sorted = listOf(uid, request.fromUid).sorted()
                val chatId = "${sorted[0]}_${sorted[1]}"
                val chatRef = db.collection("chats").document(chatId)
                if (!chatRef.get().await().exists()) {
                    chatRef.set(
                        mapOf(
                            "memberUids" to sorted,
                            "mutedBy" to emptyList<String>(),
                            "blockedBy" to emptyList<String>(),
                            "lastMessage" to "Connected on QUANTUM",
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "friend_requests/${request.id}")
            Result.failure(e)
        }
    }

    suspend fun removeFriendRequest(requestId: String): Result<Unit> {
        return try {
            db.collection("friend_requests").document(requestId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "friend_requests/$requestId")
            Result.failure(e)
        }
    }

    suspend fun sendDirectMessage(chat: ChatThread, text: String): Result<Unit> {
        val uid = requireUserId()
        return try {
            val clean = text.trim().take(2000)
            require(clean.isNotEmpty()) { "Message cannot be empty." }
            require(chat.blockedBy.isEmpty()) { "Messaging is blocked in this conversation." }
            val batch = db.batch()
            val msgRef = db.collection("chats").document(chat.id).collection("messages").document()
            batch.set(
                msgRef,
                mapOf(
                    "senderId" to uid,
                    "text" to clean,
                    "memberUids" to chat.memberUids,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("chats").document(chat.id),
                mapOf(
                    "lastMessage" to clean.take(200),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "chats/${chat.id}/messages")
            Result.failure(e)
        }
    }

    suspend fun toggleChatMuteOrBlock(chat: ChatThread, mute: Boolean?, block: Boolean?): Result<Unit> {
        val uid = requireUserId()
        return try {
            val newMuted = if (mute == null) chat.mutedBy else {
                if (mute) (chat.mutedBy + uid).distinct() else chat.mutedBy - uid
            }
            val newBlocked = if (block == null) chat.blockedBy else {
                if (block) (chat.blockedBy + uid).distinct() else chat.blockedBy - uid
            }
            db.collection("chats").document(chat.id).update(
                mapOf(
                    "mutedBy" to newMuted,
                    "blockedBy" to newBlocked,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "chats/${chat.id}")
            Result.failure(e)
        }
    }

    suspend fun submitReport(targetUid: String, targetType: String, reason: String, details: String): Result<Unit> {
        val uid = requireUserId()
        return try {
            db.collection("reports").document().set(
                mapOf(
                    "reporterUid" to uid,
                    "targetUid" to targetUid.take(128),
                    "targetType" to targetType,
                    "reason" to reason.trim().take(120),
                    "details" to details.trim().take(2000),
                    "status" to "open",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "reports")
            Result.failure(e)
        }
    }

    // --- GROUP CHALLENGES (2v2 .. 5v5, QTM- ROOMS) ---

    fun observeWaitingChallenges(): Flow<List<ChallengeRoom>> = db.collection("challenges")
        .whereEqualTo("status", "waiting")
        .snapshots()
        .map { it.toObjects(ChallengeRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeMyChallenges(uid: String): Flow<List<ChallengeRoom>> = db.collection("challenges")
        .whereArrayContains("participantUids", uid)
        .snapshots()
        .map { it.toObjects(ChallengeRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    suspend fun createChallengeRoom(
        hostProfile: PublicProfile,
        subjectId: String,
        subjectName: String,
        difficulty: String,
        teamSize: Int,
        mode: String,
        exams: List<Exam>
    ): Result<ChallengeRoom> {
        val uid = requireUserId()
        return try {
            val codeSuffix = (1..4).map { "ABCDEFGHJKLMNPQRSTUVWXYZ23456789".random() }.joinToString("")
            val roomCode = "QTM-$codeSuffix"
            val rewardCoins = when (difficulty) {
                "easy" -> 10L
                "hard" -> 30L
                else -> 20L
            }
            val matchingQuestions = exams.filter { it.subjectId == subjectId }
                .flatMap { it.questions }
                .ifEmpty { CurriculumCatalog.starterExams.first().questions }
                .take(5)

            val roomRef = db.collection("challenges").document(roomCode)
            val payload = mapOf(
                "roomCode" to roomCode,
                "hostUid" to uid,
                "subjectId" to subjectId,
                "subjectName" to subjectName.take(80),
                "difficulty" to difficulty,
                "teamSize" to teamSize.coerceIn(2, 5).toLong(),
                "mode" to mode,
                "status" to "waiting",
                "rewardCoins" to rewardCoins,
                "participantUids" to listOf(uid),
                "teamAScore" to 0L,
                "teamBScore" to 0L,
                "participants" to mapOf(
                    uid to mapOf("name" to hostProfile.fullName, "team" to "A", "score" to 0L)
                ),
                "questions" to matchingQuestions,
                "currentQuestionIndex" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            roomRef.set(payload).await()
            val room = roomRef.get().await()
                .toObject(ChallengeRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: ChallengeRoom(id = roomCode, roomCode = roomCode, hostUid = uid)
            Result.success(room)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "challenges")
            Result.failure(e)
        }
    }

    suspend fun joinChallengeByCode(roomCodeInput: String, myProfile: PublicProfile): Result<ChallengeRoom> {
        val uid = requireUserId()
        return try {
            val code = roomCodeInput.trim().uppercase()
            require(code.startsWith("QTM-")) { "Room code must start with QTM-" }
            val ref = db.collection("challenges").document(code)
            val snap = ref.get().await()
            if (!snap.exists()) return Result.failure(IllegalStateException("Challenge room $code not found."))
            val room = snap.toObject(ChallengeRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)!!
            if (room.status == "finished") return Result.failure(IllegalStateException("Challenge already finished."))
            if (uid !in room.participantUids) {
                val maxPlayers = (room.teamSize * 2).toInt()
                if (room.participantUids.size >= maxPlayers) {
                    return Result.failure(IllegalStateException("Room is full ($maxPlayers players)."))
                }
                val team = if (room.participantUids.size % 2 == 0) "A" else "B"
                val newParticipants = room.participants.toMutableMap()
                newParticipants[uid] = mapOf("name" to myProfile.fullName, "team" to team, "score" to 0L)
                ref.update(
                    mapOf(
                        "participantUids" to (room.participantUids + uid),
                        "participants" to newParticipants,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(ref.get().await().toObject(ChallengeRoom::class.java) ?: room)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "challenges/$roomCodeInput")
            Result.failure(e)
        }
    }

    suspend fun startOrAdvanceChallenge(
        room: ChallengeRoom,
        answeredCorrect: Boolean? = null,
        finishNow: Boolean = false
    ): Result<Unit> {
        val uid = requireUserId()
        return try {
            val ref = db.collection("challenges").document(room.id)
            val myEntry = (room.participants[uid] as? Map<*, *>)
            val myTeam = myEntry?.get("team")?.toString() ?: "A"
            val myOldScore = (myEntry?.get("score") as? Number)?.toLong() ?: 0L
            val delta = if (answeredCorrect == true) 10L else 0L

            val updatedParticipants = room.participants.toMutableMap()
            if (answeredCorrect != null && myEntry != null) {
                updatedParticipants[uid] = mapOf(
                    "name" to (myEntry["name"]?.toString() ?: "Student"),
                    "team" to myTeam,
                    "score" to (myOldScore + delta)
                )
            }

            val nextIndex = if (answeredCorrect != null) {
                (room.currentQuestionIndex + 1).coerceAtMost(room.questions.size.toLong())
            } else room.currentQuestionIndex

            val isFinished = finishNow || (nextIndex >= room.questions.size.toLong() && room.status == "active")
            val nextStatus = when {
                isFinished -> "finished"
                room.status == "waiting" -> "active"
                else -> "active"
            }

            ref.update(
                mapOf(
                    "status" to nextStatus,
                    "teamAScore" to (room.teamAScore + if (myTeam == "A") delta else 0L),
                    "teamBScore" to (room.teamBScore + if (myTeam == "B") delta else 0L),
                    "participants" to updatedParticipants,
                    "currentQuestionIndex" to nextIndex,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            if (isFinished) {
                userRepo.awardProgress(xpDelta = 35L, coinsDelta = room.rewardCoins)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "challenges/${room.id}")
            Result.failure(e)
        }
    }

    // --- ADMIN & SUPER ADMIN PANEL ---

    fun observeAllStudentsForAdmin(): Flow<List<PublicProfile>> = db.collection("public_profiles")
        .snapshots()
        .map { it.toObjects(PublicProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeAllContentForAdmin(): Flow<List<ContentItem>> = db.collection("content_items")
        .snapshots()
        .map { it.toObjects(ContentItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeAllReportsForAdmin(): Flow<List<ReportTicket>> = db.collection("reports")
        .snapshots()
        .map { it.toObjects(ReportTicket::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    suspend fun seedDefaultCurriculumAndConfig(): Result<Unit> {
        val uid = requireUserId()
        return try {
            val batch = db.batch()
            val configRef = db.collection("app_config").document("global")
            if (!configRef.get().await().exists()) {
                val cfg = AppConfig()
                batch.set(
                    configRef,
                    mapOf(
                        "maxBetaUsers" to cfg.maxBetaUsers,
                        "registeredUsersCount" to 1L,
                        "maintenanceMode" to cfg.maintenanceMode,
                        "creatorName" to cfg.creatorName,
                        "announcementText" to cfg.announcementText,
                        "privacyPolicyText" to cfg.privacyPolicyText,
                        "termsOfServiceText" to cfg.termsOfServiceText,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            CurriculumCatalog.defaultSubjects.forEach { subj ->
                batch.set(
                    db.collection("subjects").document(subj.id),
                    mapOf(
                        "nameEn" to subj.nameEn,
                        "nameAr" to subj.nameAr,
                        "trackIds" to subj.trackIds,
                        "specializationIds" to subj.specializationIds,
                        "sharedCore" to subj.sharedCore,
                        "units" to subj.units,
                        "active" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            CurriculumCatalog.starterContentItems.forEach { item ->
                batch.set(
                    db.collection("content_items").document(item.id),
                    mapOf(
                        "trackId" to item.trackId,
                        "subjectId" to item.subjectId,
                        "unitTitle" to item.unitTitle,
                        "lessonTitle" to item.lessonTitle,
                        "topicTitle" to item.topicTitle,
                        "title" to item.title,
                        "description" to item.description,
                        "contentType" to item.contentType,
                        "difficulty" to item.difficulty,
                        "status" to item.status,
                        "mediaUrl" to item.mediaUrl,
                        "bodyText" to item.bodyText,
                        "durationSeconds" to item.durationSeconds,
                        "pageCount" to item.pageCount,
                        "authorId" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            CurriculumCatalog.starterExams.forEach { exam ->
                batch.set(
                    db.collection("exams").document(exam.id),
                    mapOf(
                        "trackId" to exam.trackId,
                        "subjectId" to exam.subjectId,
                        "title" to exam.title,
                        "description" to exam.description,
                        "difficulty" to exam.difficulty,
                        "examType" to exam.examType,
                        "durationMinutes" to exam.durationMinutes,
                        "questionCount" to exam.questionCount,
                        "status" to exam.status,
                        "questions" to exam.questions,
                        "authorId" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "admin_seed")
            Result.failure(e)
        }
    }

    suspend fun adminUpdateBetaLimit(newLimit: Long, announcement: String): Result<Unit> {
        return try {
            val ref = db.collection("app_config").document("global")
            val snap = ref.get().await()
            if (!snap.exists()) {
                val cfg = AppConfig(maxBetaUsers = newLimit, announcementText = announcement)
                ref.set(
                    mapOf(
                        "maxBetaUsers" to cfg.maxBetaUsers,
                        "registeredUsersCount" to 1L,
                        "maintenanceMode" to false,
                        "creatorName" to "Mohamed",
                        "announcementText" to announcement.take(1000),
                        "privacyPolicyText" to cfg.privacyPolicyText,
                        "termsOfServiceText" to cfg.termsOfServiceText,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.update(
                    mapOf(
                        "maxBetaUsers" to newLimit.coerceIn(1L, 1000000L),
                        "announcementText" to announcement.take(1000),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "app_config/global")
            Result.failure(e)
        }
    }

    suspend fun adminSetStudentStatus(targetUid: String, status: String, coinsDelta: Long = 0L, xpDelta: Long = 0L): Result<Unit> {
        return try {
            val updates = mutableMapOf<String, Any>(
                "accountStatus" to status,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (coinsDelta != 0L) updates["coins"] = FieldValue.increment(coinsDelta)
            if (xpDelta != 0L) updates["xp"] = FieldValue.increment(xpDelta)
            db.collection("public_profiles").document(targetUid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "public_profiles/$targetUid")
            Result.failure(e)
        }
    }

    suspend fun adminPublishContent(
        trackId: String,
        subjectId: String,
        unitTitle: String,
        lessonTitle: String,
        title: String,
        description: String,
        contentType: String,
        difficulty: String,
        status: String,
        mediaUrl: String,
        bodyText: String
    ): Result<Unit> {
        val uid = requireUserId()
        return try {
            db.collection("content_items").document().set(
                mapOf(
                    "trackId" to trackId,
                    "subjectId" to subjectId,
                    "unitTitle" to unitTitle.ifBlank { "Unit 1" }.take(120),
                    "lessonTitle" to lessonTitle.ifBlank { title }.take(120),
                    "topicTitle" to title.take(120),
                    "title" to title.take(160),
                    "description" to description.take(1500),
                    "contentType" to contentType,
                    "difficulty" to difficulty,
                    "status" to status,
                    "mediaUrl" to mediaUrl.take(1000),
                    "bodyText" to bodyText.take(25000),
                    "durationSeconds" to if (contentType == "video") 300L else 0L,
                    "pageCount" to if (contentType != "video") 5L else 0L,
                    "authorId" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "content_items")
            Result.failure(e)
        }
    }

    suspend fun adminUpdateContentStatus(contentId: String, newStatus: String): Result<Unit> {
        return try {
            db.collection("content_items").document(contentId).update(
                mapOf(
                    "status" to newStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "content_items/$contentId")
            Result.failure(e)
        }
    }

    suspend fun adminCreateExam(
        trackId: String,
        subjectId: String,
        title: String,
        difficulty: String,
        durationMinutes: Long,
        questionPrompt: String,
        options: List<String>,
        correctIndex: Int,
        explanation: String
    ): Result<Unit> {
        val uid = requireUserId()
        return try {
            val qMap = mapOf(
                "id" to "q1",
                "type" to "mcq",
                "prompt" to questionPrompt.take(1000),
                "options" to options.take(4),
                "correctIndex" to correctIndex,
                "explanation" to explanation.take(1000)
            )
            db.collection("exams").document().set(
                mapOf(
                    "trackId" to trackId,
                    "subjectId" to subjectId,
                    "title" to title.take(160),
                    "description" to "Published by Quantum Admin",
                    "difficulty" to difficulty,
                    "examType" to "mcq",
                    "durationMinutes" to durationMinutes.coerceIn(5L, 180L),
                    "questionCount" to 1L,
                    "status" to "published",
                    "questions" to listOf(qMap),
                    "authorId" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "exams")
            Result.failure(e)
        }
    }

    suspend fun adminBroadcastNotificationToUser(targetUid: String, title: String, body: String): Result<Unit> {
        return try {
            db.collection("users").document(targetUid).collection("notifications").document().set(
                mapOf(
                    "userId" to targetUid,
                    "title" to title.take(160),
                    "body" to body.take(1000),
                    "category" to "announcement",
                    "readFlag" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "users/$targetUid/notifications")
            Result.failure(e)
        }
    }

    suspend fun moderatorUpdateReportStatus(reportId: String, newStatus: String): Result<Unit> {
        return try {
            db.collection("reports").document(reportId).update(
                mapOf(
                    "status" to newStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "reports/$reportId")
            Result.failure(e)
        }
    }
}
