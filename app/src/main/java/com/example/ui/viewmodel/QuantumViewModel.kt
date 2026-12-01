package com.example.ui.viewmodel

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.AppLanguage
import com.example.core.CurriculumCatalog
import com.example.core.ThemeMode
import com.example.data.local.OfflineBookEntity
import com.example.data.local.UserPreferencesStore
import com.example.data.model.AiConversation
import com.example.data.model.AppConfig
import com.example.data.model.ChallengeRoom
import com.example.data.model.ChatMessage
import com.example.data.model.ChatThread
import com.example.data.model.ContentItem
import com.example.data.model.CurriculumSubject
import com.example.data.model.Exam
import com.example.data.model.ExamAttempt
import com.example.data.model.FriendRequest
import com.example.data.model.PrivateUser
import com.example.data.model.PublicProfile
import com.example.data.model.QuantumAnalyticsAggregator
import com.example.data.model.ReadingProgress
import com.example.data.model.ReportTicket
import com.example.data.model.StudentAnalyticsSummary
import com.example.data.model.StudentMistake
import com.example.data.model.StudyPlanItem
import com.example.data.model.UiState
import com.example.data.model.UserDevice
import com.example.data.model.UserNotification
import com.example.data.model.VideoProgress
import com.example.data.repository.GeneratedQuizQuestion
import com.example.data.repository.QuantumAiMode
import com.example.data.repository.QuantumAiRepository
import com.example.data.repository.QuantumLearningRepository
import com.example.data.repository.QuantumSocialAdminRepository
import com.example.data.repository.QuantumUserRepository
import com.example.data.repository.RegistrationInput
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class QuantumViewModel(
    private val currentUserId: String,
    private val userRepo: QuantumUserRepository,
    private val learningRepo: QuantumLearningRepository,
    private val socialAdminRepo: QuantumSocialAdminRepository,
    private val aiRepo: QuantumAiRepository,
    private val prefsStore: UserPreferencesStore
) : ViewModel() {

    private companion object {
        const val TAG = "QuantumVM"
        const val STOP_MS = 5000L
    }

    private fun <T> Flow<T>.toUiState(label: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                val root = fsError ?: error
                Log.w(TAG, "Error observing $label", root)
                emit(UiState.Error(root.localizedMessage ?: "Failed to load $label"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), UiState.Loading)

    val profileState: StateFlow<UiState<PublicProfile?>> =
        userRepo.observePublicProfile(currentUserId).toUiState("profile")

    val privateUserState: StateFlow<UiState<PrivateUser?>> =
        userRepo.observePrivateUser(currentUserId).toUiState("privateUser")

    val appConfig: StateFlow<AppConfig> =
        userRepo.observeAppConfig().stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), AppConfig())

    val subjects: StateFlow<List<CurriculumSubject>> =
        learningRepo.observeSubjects()
            .catch { Log.w(TAG, "Subjects error", it); emit(CurriculumCatalog.defaultSubjects) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), CurriculumCatalog.defaultSubjects)

    val publishedContent: StateFlow<List<ContentItem>> =
        learningRepo.observePublishedContent()
            .catch { Log.w(TAG, "Content error", it); emit(CurriculumCatalog.starterContentItems) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), CurriculumCatalog.starterContentItems)

    val publishedExams: StateFlow<List<Exam>> =
        learningRepo.observePublishedExams()
            .catch { Log.w(TAG, "Exams error", it); emit(CurriculumCatalog.starterExams) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), CurriculumCatalog.starterExams)

    val studyPlan: StateFlow<List<StudyPlanItem>> =
        userRepo.observeStudyPlan(currentUserId)
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), emptyList())

    val videoProgress: StateFlow<List<VideoProgress>> =
        learningRepo.observeVideoProgress(currentUserId)
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), emptyList())

    val readingProgress: StateFlow<List<ReadingProgress>> =
        learningRepo.observeReadingProgress(currentUserId)
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), emptyList())

    val offlineBooks: StateFlow<List<OfflineBookEntity>> =
        learningRepo.observeOfflineBooks()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), emptyList())

    val examAttempts: StateFlow<List<ExamAttempt>> =
        learningRepo.observeExamAttempts(currentUserId)
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), emptyList())

    val mistakes: StateFlow<List<StudentMistake>> =
        learningRepo.observeMistakes(currentUserId)
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), emptyList())

    val aiConversations: StateFlow<List<AiConversation>> =
        learningRepo.observeAiConversations(currentUserId)
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), emptyList())

    val notifications: StateFlow<List<UserNotification>> =
        userRepo.observeNotifications(currentUserId)
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), emptyList())

    val devices: StateFlow<List<UserDevice>> =
        userRepo.observeDevices(currentUserId)
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), emptyList())

    val leaderboardTop10: StateFlow<List<PublicProfile>> =
        userRepo.observeLeaderboardTop10()
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), emptyList())

    val waitingChallenges: StateFlow<List<ChallengeRoom>> =
        socialAdminRepo.observeWaitingChallenges()
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), emptyList())

    val myChallenges: StateFlow<List<ChallengeRoom>> =
        socialAdminRepo.observeMyChallenges(currentUserId)
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), emptyList())

    val incomingFriendRequests: StateFlow<List<FriendRequest>> =
        socialAdminRepo.observeIncomingRequests(currentUserId)
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), emptyList())

    val outgoingFriendRequests: StateFlow<List<FriendRequest>> =
        socialAdminRepo.observeOutgoingRequests(currentUserId)
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), emptyList())

    val chats: StateFlow<List<ChatThread>> =
        socialAdminRepo.observeChats(currentUserId)
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), emptyList())

    val themeMode: StateFlow<ThemeMode> =
        prefsStore.themeModeFlow.stateIn(viewModelScope, SharingStarted.Eagerly, ThemeMode.SYSTEM)

    val language: StateFlow<AppLanguage> =
        prefsStore.languageFlow.stateIn(viewModelScope, SharingStarted.Eagerly, AppLanguage.EN)

    val studentSubjects: StateFlow<List<CurriculumSubject>> =
        combine(subjects, profileState) { allSubjects, pState ->
            val p = (pState as? UiState.Success)?.data
            if (p == null) allSubjects
            else CurriculumCatalog.filterSubjectsForStudent(allSubjects, p.trackId, p.specializationId)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), CurriculumCatalog.defaultSubjects)

    val studentAnalytics: StateFlow<StudentAnalyticsSummary> =
        combine(
            combine(profileState, studentSubjects, publishedContent, studyPlan) { pState, subs, content, plan ->
                arrayOf<Any?>(pState, subs, content, plan)
            },
            combine(videoProgress, readingProgress, examAttempts, mistakes) { videos, readings, attempts, errs ->
                arrayOf<Any?>(videos, readings, attempts, errs)
            }
        ) { left, right ->
            @Suppress("UNCHECKED_CAST")
            val pState = left[0] as UiState<PublicProfile?>
            @Suppress("UNCHECKED_CAST")
            val subs = left[1] as List<CurriculumSubject>
            @Suppress("UNCHECKED_CAST")
            val content = left[2] as List<ContentItem>
            @Suppress("UNCHECKED_CAST")
            val plan = left[3] as List<StudyPlanItem>
            @Suppress("UNCHECKED_CAST")
            val videos = right[0] as List<VideoProgress>
            @Suppress("UNCHECKED_CAST")
            val readings = right[1] as List<ReadingProgress>
            @Suppress("UNCHECKED_CAST")
            val attempts = right[2] as List<ExamAttempt>
            @Suppress("UNCHECKED_CAST")
            val errs = right[3] as List<StudentMistake>

            QuantumAnalyticsAggregator.aggregate(
                profile = (pState as? UiState.Success)?.data,
                subjects = subs,
                publishedContent = content,
                videoProgress = videos,
                readingProgress = readings,
                examAttempts = attempts,
                studyPlan = plan,
                mistakes = errs
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), StudentAnalyticsSummary())

    private val _userRole = MutableStateFlow("student")
    val userRole: StateFlow<String> = _userRole.asStateFlow()

    private val _adminStudents = MutableStateFlow<List<PublicProfile>>(emptyList())
    val adminStudents: StateFlow<List<PublicProfile>> = _adminStudents.asStateFlow()

    private val _adminContent = MutableStateFlow<List<ContentItem>>(emptyList())
    val adminContent: StateFlow<List<ContentItem>> = _adminContent.asStateFlow()

    private val _adminReports = MutableStateFlow<List<ReportTicket>>(emptyList())
    val adminReports: StateFlow<List<ReportTicket>> = _adminReports.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    // Quantum AI State
    private val _aiUiState = MutableStateFlow<UiState<String>>(UiState.Success(""))
    val aiUiState: StateFlow<UiState<String>> = _aiUiState.asStateFlow()

    private val _aiStreamingText = MutableStateFlow("")
    val aiStreamingText: StateFlow<String> = _aiStreamingText.asStateFlow()

    private val _generatedQuiz = MutableStateFlow<List<GeneratedQuizQuestion>>(emptyList())
    val generatedQuiz: StateFlow<List<GeneratedQuizQuestion>> = _generatedQuiz.asStateFlow()

    private val _activeChatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val activeChatMessages: StateFlow<List<ChatMessage>> = _activeChatMessages.asStateFlow()

    private var chatJob: Job? = null
    private var aiJob: Job? = null

    init {
        viewModelScope.launch {
            val role = userRepo.checkIsSuperAdminOrAdmin(currentUserId)
            _userRole.value = role
            if (role == "super_admin" || role == "admin" || role == "moderator") {
                launch {
                    socialAdminRepo.observeAllStudentsForAdmin()
                        .catch { Log.w(TAG, "Admin students stream error", it) }
                        .collect { _adminStudents.value = it }
                }
                launch {
                    socialAdminRepo.observeAllContentForAdmin()
                        .catch { Log.w(TAG, "Admin content stream error", it) }
                        .collect { _adminContent.value = it }
                }
                launch {
                    socialAdminRepo.observeAllReportsForAdmin()
                        .catch { Log.w(TAG, "Admin reports stream error", it) }
                        .collect { _adminReports.value = it }
                }
            }
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            prefsStore.setThemeMode(mode)
            userRepo.updatePreferencesInCloud(
                notifyLessons = (privateUserState.value as? UiState.Success)?.data?.notifyLessons ?: true,
                notifyExams = (privateUserState.value as? UiState.Success)?.data?.notifyExams ?: true,
                notifyReminders = (privateUserState.value as? UiState.Success)?.data?.notifyReminders ?: true,
                notifySocial = (privateUserState.value as? UiState.Success)?.data?.notifySocial ?: true,
                themeMode = mode.key,
                languageCode = language.value.code
            )
        }
    }

    fun setLanguage(lang: AppLanguage) {
        viewModelScope.launch {
            prefsStore.setLanguage(lang)
            userRepo.updatePreferencesInCloud(
                notifyLessons = (privateUserState.value as? UiState.Success)?.data?.notifyLessons ?: true,
                notifyExams = (privateUserState.value as? UiState.Success)?.data?.notifyExams ?: true,
                notifyReminders = (privateUserState.value as? UiState.Success)?.data?.notifyReminders ?: true,
                notifySocial = (privateUserState.value as? UiState.Success)?.data?.notifySocial ?: true,
                themeMode = themeMode.value.key,
                languageCode = lang.code
            )
        }
    }

    fun registerStudent(input: RegistrationInput, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val res = userRepo.registerStudent(input)
            _isSubmitting.value = false
            res.onSuccess {
                onSuccess()
            }.onFailure {
                _statusMessage.value = it.localizedMessage ?: "Registration failed."
            }
        }
    }

    fun updateProfileAndPrivacy(
        fullName: String,
        trackId: String,
        specializationId: String,
        profileVisibility: String,
        allowFriendRequests: Boolean,
        allowMessages: Boolean,
        allowSearch: Boolean,
        allowChallengeInvites: Boolean
    ) {
        viewModelScope.launch {
            val res = userRepo.updateProfileAndPrivacy(
                fullName, trackId, specializationId, profileVisibility,
                allowFriendRequests, allowMessages, allowSearch, allowChallengeInvites
            )
            _statusMessage.value = if (res.isSuccess) "Profile & privacy updated" else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun updateNotificationPrefs(lessons: Boolean, exams: Boolean, reminders: Boolean, social: Boolean) {
        viewModelScope.launch {
            userRepo.updatePreferencesInCloud(
                lessons, exams, reminders, social, themeMode.value.key, language.value.code
            )
            _statusMessage.value = "Notification preferences saved"
        }
    }

    fun toggleStudyPlan(item: StudyPlanItem) {
        viewModelScope.launch {
            userRepo.toggleStudyPlanTask(item)
        }
    }

    fun addStudyPlanTask(subjectId: String, nameEn: String, nameAr: String, minutes: Long) {
        viewModelScope.launch {
            val res = userRepo.addStudyPlanTask(subjectId, nameEn, nameAr, minutes)
            if (res.isFailure) _statusMessage.value = res.exceptionOrNull()?.localizedMessage
        }
    }

    fun saveVideoProgress(content: ContentItem, posMs: Long, durMs: Long, completed: Boolean, speed: Double) {
        viewModelScope.launch {
            learningRepo.saveVideoProgress(content, posMs, durMs, completed, speed)
        }
    }

    fun downloadBookOffline(content: ContentItem) {
        viewModelScope.launch {
            val res = learningRepo.downloadBookOffline(content)
            _statusMessage.value = if (res.isSuccess) "Saved for offline reading" else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun removeOfflineBook(contentId: String) {
        viewModelScope.launch {
            learningRepo.removeOfflineBook(contentId)
            _statusMessage.value = "Removed offline download"
        }
    }

    fun saveReadingProgress(
        contentId: String,
        title: String,
        page: Int,
        totalPages: Int,
        bookmarks: List<Long>,
        notes: String,
        downloadedOffline: Boolean
    ) {
        viewModelScope.launch {
            learningRepo.saveReadingProgress(contentId, title, page, totalPages, bookmarks, notes, downloadedOffline)
        }
    }

    suspend fun startOrGetExamAttempt(exam: Exam, attemptId: String): Result<String> {
        return learningRepo.startOrGetExamAttempt(exam, attemptId)
    }

    fun autoSaveExam(attemptId: String, answers: Map<String, Any>, elapsedSeconds: Long) {
        viewModelScope.launch {
            learningRepo.autoSaveExamAnswers(attemptId, answers, elapsedSeconds)
        }
    }

    suspend fun submitExam(exam: Exam, attemptId: String, answers: Map<String, Any>, elapsedSeconds: Long): Result<ExamAttempt> {
        return learningRepo.submitExamAttempt(exam, attemptId, answers, elapsedSeconds)
    }

    fun resolveMistake(mistakeId: String) {
        viewModelScope.launch {
            learningRepo.resolveMistake(mistakeId)
        }
    }

    fun askQuantumAi(
        mode: QuantumAiMode,
        subjectId: String,
        subjectName: String,
        prompt: String,
        providerId: String = "firebase_gemini",
        attachmentImage: Bitmap? = null
    ) {
        val profile = (profileState.value as? UiState.Success)?.data
        if (mode.coinCost > 0 && (profile?.coins ?: 0L) < mode.coinCost) {
            _aiUiState.value = UiState.Error("Not enough Coins (${mode.coinCost} Coins required). Complete lessons or challenges to earn free Coins!")
            return
        }
        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            _aiUiState.value = UiState.Loading
            _aiStreamingText.value = ""
            _generatedQuiz.value = emptyList()
            try {
                val rag = aiRepo.buildCurriculumRagContext(profile, subjectId, publishedContent.value, mistakes.value)
                val provider = aiRepo.activeProvider(providerId)

                if (mode == QuantumAiMode.GENERATE_QUIZ) {
                    val quizRes = provider.generateStructuredQuiz(subjectName, prompt, rag, language.value)
                    quizRes.onSuccess { list ->
                        _generatedQuiz.value = list
                        val summary = list.joinToString("\n\n") { q ->
                            "${q.prompt}\n${q.options.mapIndexed { i, o -> "${i + 1}) $o" }.joinToString("\n")}\nAnswer: ${q.options.getOrElse(q.correctIndex) { "" }}"
                        }
                        _aiStreamingText.value = summary
                        _aiUiState.value = UiState.Success(summary)
                        learningRepo.saveAiConversation(mode.id, subjectId, prompt, summary, mode.coinCost)
                    }.onFailure { err ->
                        _aiUiState.value = UiState.Error(err.localizedMessage ?: "Failed to generate quiz.")
                    }
                    return@launch
                }

                val historyTurns = aiConversations.value.take(3).map { it.lastPrompt to it.lastResponse }
                var latest = ""
                provider.streamTutorResponse(
                    mode = mode,
                    userPrompt = prompt,
                    subjectName = subjectName,
                    ragContext = rag,
                    language = language.value,
                    historyTurns = historyTurns,
                    attachmentImage = attachmentImage
                ).collect { chunked ->
                    latest = chunked
                    _aiStreamingText.value = chunked
                    _aiUiState.value = UiState.Success(chunked)
                }
                if (latest.isNotBlank()) {
                    learningRepo.saveAiConversation(mode.id, subjectId, prompt, latest, mode.coinCost)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI timed out", e)
                _aiUiState.value = UiState.Error("Quantum AI timed out after 60 seconds. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI failed", e)
                _aiUiState.value = UiState.Error(e.localizedMessage ?: "Quantum AI error.")
            }
        }
    }

    fun availableAiProviders() = aiRepo.availableProviders

    fun markNotificationRead(id: String) {
        viewModelScope.launch { userRepo.markNotificationRead(id) }
    }

    fun removeDevice(deviceId: String) {
        viewModelScope.launch { userRepo.removeDevice(deviceId) }
    }

    fun searchStudent(query: String, onResult: (PublicProfile?) -> Unit) {
        viewModelScope.launch {
            val res = socialAdminRepo.searchStudentByQuantumIdOrUsername(query)
            res.onSuccess { onResult(it) }.onFailure { _statusMessage.value = it.localizedMessage }
        }
    }

    fun sendFriendRequest(target: PublicProfile) {
        val me = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val res = socialAdminRepo.sendFriendRequest(me, target)
            _statusMessage.value = if (res.isSuccess) "Friend request sent" else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun respondFriendRequest(request: FriendRequest, accept: Boolean) {
        viewModelScope.launch {
            socialAdminRepo.respondFriendRequest(request, accept)
        }
    }

    fun removeFriendRequest(requestId: String) {
        viewModelScope.launch {
            socialAdminRepo.removeFriendRequest(requestId)
        }
    }

    fun openChat(chatId: String) {
        chatJob?.cancel()
        chatJob = viewModelScope.launch {
            socialAdminRepo.observeMessages(chatId)
                .catch { Log.w(TAG, "Chat error", it) }
                .collect { _activeChatMessages.value = it }
        }
    }

    fun sendMessage(chat: ChatThread, text: String) {
        viewModelScope.launch {
            val res = socialAdminRepo.sendDirectMessage(chat, text)
            if (res.isFailure) _statusMessage.value = res.exceptionOrNull()?.localizedMessage
        }
    }

    fun toggleChatMuteOrBlock(chat: ChatThread, mute: Boolean? = null, block: Boolean? = null) {
        viewModelScope.launch {
            socialAdminRepo.toggleChatMuteOrBlock(chat, mute, block)
        }
    }

    fun submitReport(targetUid: String, targetType: String, reason: String, details: String) {
        viewModelScope.launch {
            val res = socialAdminRepo.submitReport(targetUid, targetType, reason, details)
            _statusMessage.value = if (res.isSuccess) "Report submitted to moderation team" else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun createChallenge(
        subjectId: String,
        subjectName: String,
        difficulty: String,
        teamSize: Int,
        mode: String,
        onCreated: (ChallengeRoom) -> Unit
    ) {
        val me = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val res = socialAdminRepo.createChallengeRoom(me, subjectId, subjectName, difficulty, teamSize, mode, publishedExams.value)
            res.onSuccess { onCreated(it) }.onFailure { _statusMessage.value = it.localizedMessage }
        }
    }

    fun joinChallenge(code: String, onJoined: (ChallengeRoom) -> Unit) {
        val me = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val res = socialAdminRepo.joinChallengeByCode(code, me)
            res.onSuccess { onJoined(it) }.onFailure { _statusMessage.value = it.localizedMessage }
        }
    }

    fun advanceChallenge(room: ChallengeRoom, answeredCorrect: Boolean? = null, finishNow: Boolean = false) {
        viewModelScope.launch {
            socialAdminRepo.startOrAdvanceChallenge(room, answeredCorrect, finishNow)
        }
    }

    // --- ADMIN ACTIONS ---

    fun seedCurriculumAsAdmin() {
        viewModelScope.launch {
            val res = socialAdminRepo.seedDefaultCurriculumAndConfig()
            _statusMessage.value = if (res.isSuccess) "Egyptian 2027 Curriculum & App Config seeded to Firestore!" else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun adminUpdateBetaLimit(limit: Long, announcement: String) {
        viewModelScope.launch {
            val res = socialAdminRepo.adminUpdateBetaLimit(limit, announcement)
            _statusMessage.value = if (res.isSuccess) "Beta limit updated to $limit" else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun adminSetStudentStatus(uid: String, status: String, coinsDelta: Long = 0L, xpDelta: Long = 0L) {
        viewModelScope.launch {
            val res = socialAdminRepo.adminSetStudentStatus(uid, status, coinsDelta, xpDelta)
            _statusMessage.value = if (res.isSuccess) "Student updated" else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun adminPublishContent(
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
    ) {
        viewModelScope.launch {
            val res = socialAdminRepo.adminPublishContent(
                trackId, subjectId, unitTitle, lessonTitle, title, description, contentType, difficulty, status, mediaUrl, bodyText
            )
            _statusMessage.value = if (res.isSuccess) "Content saved ($status)" else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun adminUpdateContentStatus(contentId: String, status: String) {
        viewModelScope.launch {
            socialAdminRepo.adminUpdateContentStatus(contentId, status)
        }
    }

    fun adminCreateExam(
        trackId: String,
        subjectId: String,
        title: String,
        difficulty: String,
        durationMinutes: Long,
        questionPrompt: String,
        options: List<String>,
        correctIndex: Int,
        explanation: String
    ) {
        viewModelScope.launch {
            val res = socialAdminRepo.adminCreateExam(
                trackId, subjectId, title, difficulty, durationMinutes, questionPrompt, options, correctIndex, explanation
            )
            _statusMessage.value = if (res.isSuccess) "Exam published" else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun adminBroadcastNotification(title: String, body: String) {
        viewModelScope.launch {
            val targets = adminStudents.value.ifEmpty { listOfNotNull((profileState.value as? UiState.Success)?.data) }
            targets.forEach { st ->
                socialAdminRepo.adminBroadcastNotificationToUser(st.userId, title, body)
            }
            _statusMessage.value = "Announcement sent to ${targets.size} student(s)"
        }
    }

    fun moderatorResolveReport(reportId: String, status: String) {
        viewModelScope.launch {
            socialAdminRepo.moderatorUpdateReportStatus(reportId, status)
        }
    }

    fun deleteMyAccountData(onDeleted: () -> Unit) {
        viewModelScope.launch {
            val res = userRepo.deleteAccountData()
            if (res.isSuccess) onDeleted()
            else _statusMessage.value = res.exceptionOrNull()?.localizedMessage
        }
    }
}
