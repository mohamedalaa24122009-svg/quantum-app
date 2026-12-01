package com.example.data.repository

import android.os.Build
import com.example.core.CurriculumCatalog
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.data.model.AppConfig
import com.example.data.model.PrivateUser
import com.example.data.model.PublicProfile
import com.example.data.model.StudyPlanItem
import com.example.data.model.UserDevice
import com.example.data.model.UserNotification
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

data class RegistrationInput(
    val email: String,
    val fullName: String,
    val username: String,
    val phone: String,
    val parentPhone: String,
    val age: Int,
    val governorate: String,
    val area: String,
    val schoolName: String,
    val trackId: String,
    val specializationId: String,
    val languageCode: String
)

class QuantumUserRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observePublicProfile(userId: String): Flow<PublicProfile?> = flow {
        if (userId.isBlank()) {
            emit(null)
            return@flow
        }
        val path = "public_profiles/$userId"
        emitAll(
            db.collection("public_profiles").document(userId)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(PublicProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsErr ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observePrivateUser(userId: String): Flow<PrivateUser?> = flow {
        if (userId.isBlank()) {
            emit(null)
            return@flow
        }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(PrivateUser::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsErr ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeAppConfig(): Flow<AppConfig> = db.collection("app_config").document("global")
        .snapshots()
        .map { snap ->
            if (snap.exists()) {
                snap.toObject(AppConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) ?: AppConfig()
            } else AppConfig()
        }

    fun observeStudyPlan(userId: String): Flow<List<StudyPlanItem>> = db.collection("users")
        .document(userId).collection("study_plan")
        .snapshots()
        .map { it.toObjects(StudyPlanItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeDevices(userId: String): Flow<List<UserDevice>> = db.collection("users")
        .document(userId).collection("devices")
        .snapshots()
        .map { it.toObjects(UserDevice::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeNotifications(userId: String): Flow<List<UserNotification>> = db.collection("users")
        .document(userId).collection("notifications")
        .snapshots()
        .map { snap ->
            snap.toObjects(UserNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
        }

    fun observeLeaderboardTop10(): Flow<List<PublicProfile>> = db.collection("public_profiles")
        .whereEqualTo("accountStatus", "active")
        .whereEqualTo("allowSearch", true)
        .snapshots()
        .map { snap ->
            snap.toObjects(PublicProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.xp + (it.completedExamsCount * 40L) + (it.completedLessonsCount * 20L) }
                .take(10)
        }

    suspend fun checkIsSuperAdminOrAdmin(userId: String): String {
        val email = auth.currentUser?.email
        val verified = auth.currentUser?.isEmailVerified == true
        if (verified && email == "mohamedalaa19790@gmail.com") return "super_admin"
        return try {
            val doc = db.collection("admins").document(userId).get().await()
            if (doc.exists()) doc.getString("role") ?: "student" else "student"
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            "student"
        }
    }

    suspend fun registerStudent(input: RegistrationInput): Result<PublicProfile> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Google Sign-In required"))
        return try {
            val cleanUsername = input.username.trim().lowercase().replace(Regex("[^a-z0-9_\\-]"), "")
            require(cleanUsername.length in 3..32) { "Username must be 3-32 letters/numbers/underscores." }
            require(input.fullName.trim().length in 2..80) { "Full name is required." }
            require(input.age in 12..30) { "Age must be between 12 and 30." }

            val isCreator = auth.currentUser?.isEmailVerified == true &&
                auth.currentUser?.email == "mohamedalaa19790@gmail.com"

            // Check Beta Limit
            val configRef = db.collection("app_config").document("global")
            val configSnap = configRef.get().await()
            val config = if (configSnap.exists()) {
                configSnap.toObject(AppConfig::class.java) ?: AppConfig()
            } else AppConfig()

            if (!isCreator && config.registeredUsersCount >= config.maxBetaUsers) {
                return Result.failure(
                    IllegalStateException("Beta limit reached (${config.maxBetaUsers} students). Ask Super Admin Mohamed to expand access.")
                )
            }

            // Check unique username
            val unameLookupRef = db.collection("directory_lookup").document("uname_$cleanUsername")
            val unameSnap = unameLookupRef.get().await()
            if (unameSnap.exists() && unameSnap.getString("userId") != uid) {
                return Result.failure(IllegalStateException("Username @$cleanUsername is already taken."))
            }

            // Generate unique 6-digit Quantum ID
            var quantumId = ""
            for (attempt in 0..5) {
                val digits = Random.nextInt(100000, 999999)
                val candidate = "QTM-$digits"
                val qidSnap = db.collection("directory_lookup").document("qid_$digits").get().await()
                if (!qidSnap.exists() || qidSnap.getString("userId") == uid) {
                    quantumId = candidate
                    break
                }
            }
            if (quantumId.isBlank()) {
                quantumId = "QTM-${Random.nextInt(100000, 999999)}"
            }
            val qidDigits = quantumId.removePrefix("QTM-")

            val batch = db.batch()
            val publicRef = db.collection("public_profiles").document(uid)
            val privateRef = db.collection("users").document(uid)
            val qidLookupRef = db.collection("directory_lookup").document("qid_$qidDigits")
            val deviceRef = privateRef.collection("devices").document("primary_android")

            val publicPayload = mapOf(
                "userId" to uid,
                "quantumId" to quantumId,
                "username" to cleanUsername,
                "fullName" to input.fullName.trim(),
                "trackId" to input.trackId,
                "specializationId" to input.specializationId,
                "xp" to 50L,
                "coins" to 50L,
                "streakDays" to 1L,
                "level" to 1L,
                "completedLessonsCount" to 0L,
                "completedExamsCount" to 0L,
                "studyMinutes" to 0L,
                "profileVisibility" to "public",
                "allowFriendRequests" to true,
                "allowMessages" to true,
                "allowSearch" to true,
                "allowChallengeInvites" to true,
                "accountStatus" to "active",
                "badges" to listOf("quantum_pioneer"),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            val privatePayload = mapOf(
                "userId" to uid,
                "email" to input.email.trim(),
                "phone" to input.phone.trim(),
                "parentPhone" to input.parentPhone.trim(),
                "age" to input.age.toLong(),
                "governorate" to input.governorate.trim(),
                "area" to input.area.trim(),
                "schoolName" to input.schoolName.trim(),
                "emailVerified" to true,
                "notifyLessons" to true,
                "notifyExams" to true,
                "notifyReminders" to true,
                "notifySocial" to true,
                "themeMode" to "system",
                "languageCode" to input.languageCode,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            val devicePayload = mapOf(
                "userId" to uid,
                "deviceName" to "${Build.MANUFACTURER} ${Build.MODEL}".take(100),
                "platform" to "Android ${Build.VERSION.RELEASE}",
                "verified" to true,
                "active" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            batch.set(publicRef, publicPayload)
            batch.set(privateRef, privatePayload)
            batch.set(deviceRef, devicePayload)
            batch.set(
                unameLookupRef,
                mapOf(
                    "userId" to uid,
                    "quantumId" to quantumId,
                    "username" to cleanUsername,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                qidLookupRef,
                mapOf(
                    "userId" to uid,
                    "quantumId" to quantumId,
                    "username" to cleanUsername,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )

            // Seed default personalized daily study plan
            val dateKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            val specSubj = CurriculumCatalog.defaultSubjects.firstOrNull { it.id == input.specializationId }
            val starterPlan = listOf(
                Triple("arabic", "Arabic Language" to "اللغة العربية", 30L),
                Triple("history", "History" to "التاريخ", 20L),
                Triple(
                    specSubj?.id ?: "english",
                    (specSubj?.nameEn ?: "English Language") to (specSubj?.nameAr ?: "اللغة الإنجليزية"),
                    45L
                )
            )
            starterPlan.forEach { (subId, names, mins) ->
                val planRef = privateRef.collection("study_plan").document("plan_$subId")
                batch.set(
                    planRef,
                    mapOf(
                        "userId" to uid,
                        "subjectId" to subId,
                        "subjectNameEn" to names.first,
                        "subjectNameAr" to names.second,
                        "targetMinutes" to mins,
                        "completedMinutes" to 0L,
                        "completed" to false,
                        "dateKey" to dateKey,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            // Welcome security & onboarding notification
            val notifRef = privateRef.collection("notifications").document("welcome_notif")
            batch.set(
                notifRef,
                mapOf(
                    "userId" to uid,
                    "title" to "Welcome to QUANTUM | كوانتم",
                    "body" to "Your Quantum ID is $quantumId. +50 XP & +50 Coins awarded!",
                    "category" to "security",
                    "readFlag" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            if (configSnap.exists() && config.registeredUsersCount < config.maxBetaUsers) {
                batch.update(
                    configRef,
                    mapOf(
                        "registeredUsersCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            batch.commit().await()

            val created = publicRef.get().await()
                .toObject(PublicProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: PublicProfile(userId = uid, quantumId = quantumId, username = cleanUsername, fullName = input.fullName)
            Result.success(created)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid")
            Result.failure(e)
        }
    }

    suspend fun updateProfileAndPrivacy(
        fullName: String,
        trackId: String,
        specializationId: String,
        profileVisibility: String,
        allowFriendRequests: Boolean,
        allowMessages: Boolean,
        allowSearch: Boolean,
        allowChallengeInvites: Boolean
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            db.collection("public_profiles").document(uid).update(
                mapOf(
                    "fullName" to fullName.trim().take(80),
                    "trackId" to trackId,
                    "specializationId" to specializationId,
                    "profileVisibility" to profileVisibility,
                    "allowFriendRequests" to allowFriendRequests,
                    "allowMessages" to allowMessages,
                    "allowSearch" to allowSearch,
                    "allowChallengeInvites" to allowChallengeInvites,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "public_profiles/$uid")
            Result.failure(e)
        }
    }

    suspend fun updatePreferencesInCloud(
        notifyLessons: Boolean,
        notifyExams: Boolean,
        notifyReminders: Boolean,
        notifySocial: Boolean,
        themeMode: String,
        languageCode: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            db.collection("users").document(uid).update(
                mapOf(
                    "notifyLessons" to notifyLessons,
                    "notifyExams" to notifyExams,
                    "notifyReminders" to notifyReminders,
                    "notifySocial" to notifySocial,
                    "themeMode" to themeMode,
                    "languageCode" to languageCode,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            Result.failure(e)
        }
    }

    suspend fun toggleStudyPlanTask(plan: StudyPlanItem): Result<Unit> {
        val uid = requireUserId()
        return try {
            val newCompleted = !plan.completed
            val newMinutes = if (newCompleted) plan.targetMinutes else 0L
            db.collection("users").document(uid)
                .collection("study_plan").document(plan.id)
                .update(
                    mapOf(
                        "completed" to newCompleted,
                        "completedMinutes" to newMinutes,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            if (newCompleted) {
                awardProgress(xpDelta = 25L, coinsDelta = 10L, studyMinutesDelta = plan.targetMinutes)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid/study_plan/${plan.id}")
            Result.failure(e)
        }
    }

    suspend fun addStudyPlanTask(
        subjectId: String,
        nameEn: String,
        nameAr: String,
        targetMinutes: Long
    ): Result<Unit> {
        val uid = requireUserId()
        return try {
            val docRef = db.collection("users").document(uid).collection("study_plan").document()
            val dateKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "subjectId" to subjectId,
                    "subjectNameEn" to nameEn,
                    "subjectNameAr" to nameAr,
                    "targetMinutes" to targetMinutes.coerceIn(5L, 300L),
                    "completedMinutes" to 0L,
                    "completed" to false,
                    "dateKey" to dateKey,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "users/$uid/study_plan")
            Result.failure(e)
        }
    }

    suspend fun awardProgress(
        xpDelta: Long = 0L,
        coinsDelta: Long = 0L,
        lessonsDelta: Long = 0L,
        examsDelta: Long = 0L,
        studyMinutesDelta: Long = 0L
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            val profileRef = db.collection("public_profiles").document(uid)
            val snap = profileRef.get().await()
            val currentXp = snap.getLong("xp") ?: 0L
            val newXp = (currentXp + xpDelta).coerceAtLeast(0L)
            val newLevel = (newXp / 200L) + 1L
            val updates = mutableMapOf<String, Any>(
                "level" to newLevel,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (xpDelta != 0L) updates["xp"] = FieldValue.increment(xpDelta)
            if (coinsDelta != 0L) updates["coins"] = FieldValue.increment(coinsDelta)
            if (lessonsDelta != 0L) updates["completedLessonsCount"] = FieldValue.increment(lessonsDelta)
            if (examsDelta != 0L) updates["completedExamsCount"] = FieldValue.increment(examsDelta)
            if (studyMinutesDelta != 0L) updates["studyMinutes"] = FieldValue.increment(studyMinutesDelta)
            profileRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "public_profiles/$uid")
            Result.failure(e)
        }
    }

    suspend fun markNotificationRead(notificationId: String): Result<Unit> {
        val uid = requireUserId()
        return try {
            db.collection("users").document(uid)
                .collection("notifications").document(notificationId)
                .update(
                    mapOf(
                        "readFlag" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid/notifications/$notificationId")
            Result.failure(e)
        }
    }

    suspend fun removeDevice(deviceId: String): Result<Unit> {
        val uid = requireUserId()
        return try {
            db.collection("users").document(uid).collection("devices").document(deviceId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/$uid/devices/$deviceId")
            Result.failure(e)
        }
    }

    suspend fun deleteAccountData(): Result<Unit> {
        val uid = requireUserId()
        return try {
            val batch = db.batch()
            batch.delete(db.collection("public_profiles").document(uid))
            batch.delete(db.collection("users").document(uid))
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/$uid")
            Result.failure(e)
        }
    }
}
