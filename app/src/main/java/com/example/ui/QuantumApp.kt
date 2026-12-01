package com.example.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.core.AppLanguage
import com.example.core.CurriculumCatalog
import com.example.core.LocalQuantumStrings
import com.example.core.ThemeMode
import com.example.data.local.QuantumLocalDatabase
import com.example.data.local.UserPreferencesStore
import com.example.data.model.ContentItem
import com.example.data.model.PublicProfile
import com.example.data.model.UiState
import com.example.data.repository.QuantumAiRepository
import com.example.data.repository.QuantumLearningRepository
import com.example.data.repository.QuantumSocialAdminRepository
import com.example.data.repository.QuantumUserRepository
import com.example.ui.screens.AboutQuantumDialog
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.ActiveExamScreen
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.AiScreen
import com.example.ui.screens.BookReaderDialog
import com.example.ui.screens.ChallengesScreen
import com.example.ui.screens.ExamCenterScreen
import com.example.ui.screens.FriendsAndChatScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.MyMistakesScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.QuantumAuthScreen
import com.example.ui.screens.StudentRegistrationWizard
import com.example.ui.screens.VideoPlayerDialog
import com.example.ui.screens.attemptAutoSignIn
import com.example.ui.screens.signOutQuantum
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.QuantumCyan
import com.example.ui.theme.QuantumTheme
import com.example.ui.theme.ScholarGold
import com.example.ui.viewmodel.QuantumViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

object QuantumRoutes {
    const val HOME = "home"
    const val LIBRARY = "library"
    const val AI = "ai"
    const val CHALLENGES = "challenges"
    const val ACCOUNT = "account"
    const val EXAM_CENTER = "exam_center"
    const val ACTIVE_EXAM = "active_exam/{examId}"
    const val MY_MISTAKES = "my_mistakes"
    const val FRIENDS_CHAT = "friends_chat"
    const val NOTIFICATIONS = "notifications"
    const val ADMIN_PANEL = "admin_panel"

    fun activeExam(examId: String): String = "active_exam/$examId"
}

private data class QuantumBottomTab(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val tag: String
)

@Composable
fun QuantumAppRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefsStore = remember(context) { UserPreferencesStore(context) }
    val themeMode by prefsStore.themeModeFlow.collectAsStateWithLifecycle(initialValue = ThemeMode.SYSTEM)
    val language by prefsStore.languageFlow.collectAsStateWithLifecycle(initialValue = AppLanguage.EN)
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose {
            Firebase.auth.removeAuthStateListener(listener)
        }
    }

    LaunchedEffect(Unit) {
        if (currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    QuantumTheme(themeMode = themeMode, language = language) {
        val user = currentUser
        if (user == null) {
            QuantumAuthScreen(
                language = language,
                onToggleLanguage = { lang -> scope.launch { prefsStore.setLanguage(lang) } },
                onAuthSuccess = { currentUser = Firebase.auth.currentUser }
            )
        } else {
            key(user.uid) {
                val vm: QuantumViewModel = viewModel(
                    key = user.uid,
                    factory = viewModelFactory {
                        initializer {
                            val appCtx = context.applicationContext
                            val dbId = appCtx.getString(R.string.firestore_database_id)
                            val db = FirebaseFirestore.getInstance(dbId)
                            val auth = Firebase.auth
                            val localDb = QuantumLocalDatabase.getInstance(appCtx)
                            val userRepo = QuantumUserRepository(db, auth)
                            val learningRepo = QuantumLearningRepository(db, auth, localDb.offlineBookDao(), userRepo)
                            val socialAdminRepo = QuantumSocialAdminRepository(db, auth, userRepo)
                            val aiRepo = QuantumAiRepository()
                            QuantumViewModel(
                                currentUserId = user.uid,
                                userRepo = userRepo,
                                learningRepo = learningRepo,
                                socialAdminRepo = socialAdminRepo,
                                aiRepo = aiRepo,
                                prefsStore = prefsStore
                            )
                        }
                    }
                )

                QuantumAuthenticatedFlow(
                    viewModel = vm,
                    googleEmail = user.email.orEmpty(),
                    googleDisplayName = user.displayName.orEmpty(),
                    themeMode = themeMode,
                    language = language,
                    onSignOut = {
                        signOutQuantum(credentialManager, scope) {
                            currentUser = null
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun QuantumAuthenticatedFlow(
    viewModel: QuantumViewModel,
    googleEmail: String,
    googleDisplayName: String,
    themeMode: ThemeMode,
    language: AppLanguage,
    onSignOut: () -> Unit
) {
    val strings = LocalQuantumStrings.current
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val appConfig by viewModel.appConfig.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    when (val state = profileState) {
        is UiState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MidnightNavy),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.quantum_icon_fg),
                        contentDescription = "QUANTUM Logo",
                        modifier = Modifier.size(84.dp).clip(CircleShape)
                    )
                    Text(
                        text = strings.brandTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(strings.tagline, style = MaterialTheme.typography.bodyMedium, color = QuantumCyan)
                    CircularProgressIndicator(color = QuantumCyan)
                    Text(strings.createdBy, style = MaterialTheme.typography.labelMedium, color = ScholarGold)
                }
            }
        }

        is UiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(48.dp))
                    Text(state.message, style = MaterialTheme.typography.bodyLarge)
                    OutlinedButton(onClick = onSignOut) {
                        Text(strings.logout)
                    }
                }
            }
        }

        is UiState.Success -> {
            val profile = state.data
            if (profile == null) {
                StudentRegistrationWizard(
                    googleEmail = googleEmail,
                    googleDisplayName = googleDisplayName,
                    appConfig = appConfig,
                    isSubmitting = isSubmitting,
                    statusMessage = statusMessage,
                    language = language,
                    onSubmit = { input ->
                        viewModel.clearStatusMessage()
                        viewModel.registerStudent(input) {
                            // Profile listener updates automatically to show dashboard
                        }
                    },
                    onSignOut = onSignOut
                )
            } else {
                QuantumMainShell(
                    viewModel = viewModel,
                    profile = profile,
                    themeMode = themeMode,
                    language = language,
                    onSignOut = onSignOut
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuantumMainShell(
    viewModel: QuantumViewModel,
    profile: PublicProfile,
    themeMode: ThemeMode,
    language: AppLanguage,
    onSignOut: () -> Unit
) {
    val strings = LocalQuantumStrings.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: QuantumRoutes.HOME

    val appConfig by viewModel.appConfig.collectAsStateWithLifecycle()
    val studentAnalytics by viewModel.studentAnalytics.collectAsStateWithLifecycle()
    val privateUserState by viewModel.privateUserState.collectAsStateWithLifecycle()
    val studentSubjects by viewModel.studentSubjects.collectAsStateWithLifecycle()
    val publishedContent by viewModel.publishedContent.collectAsStateWithLifecycle()
    val publishedExams by viewModel.publishedExams.collectAsStateWithLifecycle()
    val studyPlan by viewModel.studyPlan.collectAsStateWithLifecycle()
    val videoProgress by viewModel.videoProgress.collectAsStateWithLifecycle()
    val readingProgress by viewModel.readingProgress.collectAsStateWithLifecycle()
    val offlineBooks by viewModel.offlineBooks.collectAsStateWithLifecycle()
    val examAttempts by viewModel.examAttempts.collectAsStateWithLifecycle()
    val mistakes by viewModel.mistakes.collectAsStateWithLifecycle()
    val aiConversations by viewModel.aiConversations.collectAsStateWithLifecycle()
    val aiUiState by viewModel.aiUiState.collectAsStateWithLifecycle()
    val aiStreamingText by viewModel.aiStreamingText.collectAsStateWithLifecycle()
    val generatedQuiz by viewModel.generatedQuiz.collectAsStateWithLifecycle()
    val waitingChallenges by viewModel.waitingChallenges.collectAsStateWithLifecycle()
    val myChallenges by viewModel.myChallenges.collectAsStateWithLifecycle()
    val leaderboardTop10 by viewModel.leaderboardTop10.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val devices by viewModel.devices.collectAsStateWithLifecycle()
    val incomingRequests by viewModel.incomingFriendRequests.collectAsStateWithLifecycle()
    val outgoingRequests by viewModel.outgoingFriendRequests.collectAsStateWithLifecycle()
    val chats by viewModel.chats.collectAsStateWithLifecycle()
    val activeMessages by viewModel.activeChatMessages.collectAsStateWithLifecycle()
    val userRole by viewModel.userRole.collectAsStateWithLifecycle()
    val adminStudents by viewModel.adminStudents.collectAsStateWithLifecycle()
    val adminContent by viewModel.adminContent.collectAsStateWithLifecycle()
    val adminReports by viewModel.adminReports.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusMessage) {
        val msg = statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    var activeBook by remember { mutableStateOf<ContentItem?>(null) }
    var activeVideo by remember { mutableStateOf<ContentItem?>(null) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showOverflowMenu by remember { mutableStateOf(false) }

    val tabs = remember(strings) {
        listOf(
            QuantumBottomTab(QuantumRoutes.HOME, strings.navHome, Icons.Default.Home, "nav_home"),
            QuantumBottomTab(QuantumRoutes.LIBRARY, strings.navLibrary, Icons.Default.LibraryBooks, "nav_library"),
            QuantumBottomTab(QuantumRoutes.AI, strings.navAi, Icons.Default.AutoAwesome, "nav_ai"),
            QuantumBottomTab(QuantumRoutes.CHALLENGES, strings.navChallenges, Icons.Default.EmojiEvents, "nav_challenges"),
            QuantumBottomTab(QuantumRoutes.ACCOUNT, strings.navAccount, Icons.Default.AccountCircle, "nav_account")
        )
    }

    val isMainTab = currentRoute in tabs.map { it.route }
    val unreadCount = remember(notifications) { notifications.count { !it.readFlag } }

    fun navigateTab(route: String) {
        navController.navigate(route) {
            popUpTo(QuantumRoutes.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useRail && isMainTab) {
                NavigationRail(
                    modifier = Modifier.fillMaxHeight(),
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    Spacer(Modifier.height(12.dp))
                    tabs.forEach { tab ->
                        NavigationRailItem(
                            selected = currentRoute == tab.route,
                            onClick = { navigateTab(tab.route) },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                            modifier = Modifier.testTag(tab.tag)
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    if (isMainTab) {
                        TopAppBar(
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            title = {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Image(
                                        painter = painterResource(R.drawable.quantum_icon_fg),
                                        contentDescription = "QUANTUM",
                                        modifier = Modifier.size(28.dp).clip(CircleShape)
                                    )
                                    Text(
                                        text = strings.brandTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            },
                            actions = {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        text = "${profile.coins} C",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { navController.navigate(QuantumRoutes.NOTIFICATIONS) },
                                    modifier = Modifier.testTag("top_notifications_button")
                                ) {
                                    BadgedBox(badge = {
                                        if (unreadCount > 0) {
                                            Badge { Text("$unreadCount") }
                                        }
                                    }) {
                                        Icon(Icons.Default.Notifications, contentDescription = strings.notifications)
                                    }
                                }
                                Box {
                                    IconButton(
                                        onClick = { showOverflowMenu = true },
                                        modifier = Modifier.testTag("top_overflow_menu_button")
                                    ) {
                                        Icon(Icons.Default.MoreVert, contentDescription = "More Options")
                                    }
                                    DropdownMenu(
                                        expanded = showOverflowMenu,
                                        onDismissRequest = { showOverflowMenu = false }
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text(strings.examsCenter) },
                                            leadingIcon = { Icon(Icons.Default.Quiz, contentDescription = null) },
                                            onClick = {
                                                showOverflowMenu = false
                                                navController.navigate(QuantumRoutes.EXAM_CENTER)
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text(strings.myMistakes) },
                                            leadingIcon = { Icon(Icons.Default.ErrorOutline, contentDescription = null) },
                                            onClick = {
                                                showOverflowMenu = false
                                                navController.navigate(QuantumRoutes.MY_MISTAKES)
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text(strings.friendsChat) },
                                            leadingIcon = { Icon(Icons.Default.Group, contentDescription = null) },
                                            onClick = {
                                                showOverflowMenu = false
                                                navController.navigate(QuantumRoutes.FRIENDS_CHAT)
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text(strings.notifications) },
                                            leadingIcon = { Icon(Icons.Default.Notifications, contentDescription = null) },
                                            onClick = {
                                                showOverflowMenu = false
                                                navController.navigate(QuantumRoutes.NOTIFICATIONS)
                                            }
                                        )
                                        if (userRole == "super_admin" || userRole == "admin" || userRole == "moderator") {
                                            DropdownMenuItem(
                                                text = { Text(strings.adminPanel) },
                                                leadingIcon = { Icon(Icons.Default.AdminPanelSettings, contentDescription = null) },
                                                onClick = {
                                                    showOverflowMenu = false
                                                    navController.navigate(QuantumRoutes.ADMIN_PANEL)
                                                }
                                            )
                                        }
                                        DropdownMenuItem(
                                            text = { Text(strings.aboutApp) },
                                            leadingIcon = { Icon(Icons.Default.Info, contentDescription = null) },
                                            onClick = {
                                                showOverflowMenu = false
                                                showAboutDialog = true
                                            }
                                        )
                                    }
                                }
                            }
                        )
                    }
                },
                bottomBar = {
                    if (!useRail && isMainTab) {
                        NavigationBar {
                            tabs.forEach { tab ->
                                NavigationBarItem(
                                    selected = currentRoute == tab.route,
                                    onClick = { navigateTab(tab.route) },
                                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                                    label = { Text(tab.label, maxLines = 1) },
                                    modifier = Modifier.testTag(tab.tag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = QuantumRoutes.HOME,
                    modifier = Modifier.fillMaxSize().padding(innerPadding)
                ) {
                    composable(QuantumRoutes.HOME) {
                        HomeScreen(
                            profile = profile,
                            appConfig = appConfig,
                            analytics = studentAnalytics,
                            studentSubjects = studentSubjects,
                            studyPlan = studyPlan,
                            publishedContent = publishedContent,
                            publishedExams = publishedExams,
                            videoProgress = videoProgress,
                            readingProgress = readingProgress,
                            examAttempts = examAttempts,
                            mistakes = mistakes,
                            language = language,
                            onToggleStudyPlan = { viewModel.toggleStudyPlan(it) },
                            onAddStudyPlanTask = { subId, en, ar, mins -> viewModel.addStudyPlanTask(subId, en, ar, mins) },
                            onOpenLibrary = { navigateTab(QuantumRoutes.LIBRARY) },
                            onOpenVideo = { activeVideo = it },
                            onOpenBook = { activeBook = it },
                            onOpenExam = { navController.navigate(QuantumRoutes.activeExam(it.id)) },
                            onOpenExamCenter = { navController.navigate(QuantumRoutes.EXAM_CENTER) },
                            onOpenMistakes = { navController.navigate(QuantumRoutes.MY_MISTAKES) },
                            onOpenAi = { navigateTab(QuantumRoutes.AI) }
                        )
                    }

                    composable(QuantumRoutes.LIBRARY) {
                        LibraryScreen(
                            studentSubjects = studentSubjects,
                            publishedContent = publishedContent,
                            offlineBooks = offlineBooks,
                            videoProgress = videoProgress,
                            readingProgress = readingProgress,
                            language = language,
                            onDownloadOffline = { viewModel.downloadBookOffline(it) },
                            onRemoveOffline = { viewModel.removeOfflineBook(it) },
                            onOpenBook = { activeBook = it },
                            onOpenVideo = { activeVideo = it }
                        )
                    }

                    composable(QuantumRoutes.AI) {
                        AiScreen(
                            profile = profile,
                            studentSubjects = studentSubjects,
                            providers = viewModel.availableAiProviders(),
                            aiUiState = aiUiState,
                            streamingText = aiStreamingText,
                            generatedQuiz = generatedQuiz,
                            conversations = aiConversations,
                            language = language,
                            onAskAi = { mode, subId, subName, prompt, providerId, bmp ->
                                viewModel.askQuantumAi(mode, subId, subName, prompt, providerId, bmp)
                            }
                        )
                    }

                    composable(QuantumRoutes.CHALLENGES) {
                        ChallengesScreen(
                            myProfile = profile,
                            studentSubjects = studentSubjects,
                            waitingChallenges = waitingChallenges,
                            myChallenges = myChallenges,
                            leaderboardTop10 = leaderboardTop10,
                            language = language,
                            onCreateChallenge = { subId, subName, diff, teamSize, mode, cb ->
                                viewModel.createChallenge(subId, subName, diff, teamSize, mode, cb)
                            },
                            onJoinChallenge = { code, cb -> viewModel.joinChallenge(code, cb) },
                            onAdvanceChallenge = { room, correct, finish ->
                                viewModel.advanceChallenge(room, correct, finish)
                            },
                            onOpenExamCenter = { navController.navigate(QuantumRoutes.EXAM_CENTER) },
                            onOpenMistakes = { navController.navigate(QuantumRoutes.MY_MISTAKES) }
                        )
                    }

                    composable(QuantumRoutes.ACCOUNT) {
                        val privateUser = (privateUserState as? UiState.Success)?.data
                        AccountScreen(
                            profile = profile,
                            privateUser = privateUser,
                            userRole = userRole,
                            devices = devices,
                            unreadNotificationsCount = unreadCount,
                            themeMode = themeMode,
                            language = language,
                            onSetThemeMode = { viewModel.setThemeMode(it) },
                            onSetLanguage = { viewModel.setLanguage(it) },
                            onUpdateProfilePrivacy = { name, tr, sp, vis, fr, msg, srch, ch ->
                                viewModel.updateProfileAndPrivacy(name, tr, sp, vis, fr, msg, srch, ch)
                            },
                            onUpdateNotificationPrefs = { l, e, r, s ->
                                viewModel.updateNotificationPrefs(l, e, r, s)
                            },
                            onRemoveDevice = { viewModel.removeDevice(it) },
                            onOpenFriendsChat = { navController.navigate(QuantumRoutes.FRIENDS_CHAT) },
                            onOpenNotifications = { navController.navigate(QuantumRoutes.NOTIFICATIONS) },
                            onOpenExamCenter = { navController.navigate(QuantumRoutes.EXAM_CENTER) },
                            onOpenMistakes = { navController.navigate(QuantumRoutes.MY_MISTAKES) },
                            onOpenAdminPanel = { navController.navigate(QuantumRoutes.ADMIN_PANEL) },
                            onOpenAbout = { showAboutDialog = true },
                            onSubmitSupportReport = { reason, details ->
                                viewModel.submitReport("support", "support", reason, details)
                            },
                            onDeleteAccount = {
                                viewModel.deleteMyAccountData { onSignOut() }
                            },
                            onSignOut = onSignOut
                        )
                    }

                    composable(QuantumRoutes.EXAM_CENTER) {
                        ExamCenterScreen(
                            studentSubjects = studentSubjects,
                            publishedExams = publishedExams,
                            examAttempts = examAttempts,
                            language = language,
                            onStartExam = { exam -> navController.navigate(QuantumRoutes.activeExam(exam.id)) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = QuantumRoutes.ACTIVE_EXAM,
                        arguments = listOf(navArgument("examId") { type = NavType.StringType })
                    ) { entry ->
                        val examId = entry.arguments?.getString("examId").orEmpty()
                        val exam = publishedExams.firstOrNull { it.id == examId }
                            ?: CurriculumCatalog.starterExams.firstOrNull { it.id == examId }
                            ?: CurriculumCatalog.starterExams.first()
                        ActiveExamScreen(
                            exam = exam,
                            language = language,
                            onCreateAttempt = { ex, attId -> viewModel.startOrGetExamAttempt(ex, attId) },
                            onAutoSave = { attId, ans, sec -> viewModel.autoSaveExam(attId, ans, sec) },
                            onSubmitExam = { ex, attId, ans, sec -> viewModel.submitExam(ex, attId, ans, sec) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(QuantumRoutes.MY_MISTAKES) {
                        MyMistakesScreen(
                            mistakes = mistakes,
                            language = language,
                            onResolveMistake = { viewModel.resolveMistake(it) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(QuantumRoutes.FRIENDS_CHAT) {
                        FriendsAndChatScreen(
                            myProfile = profile,
                            incomingRequests = incomingRequests,
                            outgoingRequests = outgoingRequests,
                            chats = chats,
                            activeMessages = activeMessages,
                            language = language,
                            onSearchStudent = { q, cb -> viewModel.searchStudent(q, cb) },
                            onSendFriendRequest = { viewModel.sendFriendRequest(it) },
                            onRespondRequest = { req, acc -> viewModel.respondFriendRequest(req, acc) },
                            onRemoveRequest = { viewModel.removeFriendRequest(it) },
                            onOpenChat = { viewModel.openChat(it) },
                            onSendMessage = { chat, txt -> viewModel.sendMessage(chat, txt) },
                            onToggleMuteOrBlock = { chat, m, b -> viewModel.toggleChatMuteOrBlock(chat, m, b) },
                            onReportUser = { targetUid, reason, details ->
                                viewModel.submitReport(targetUid, "user", reason, details)
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(QuantumRoutes.NOTIFICATIONS) {
                        NotificationsScreen(
                            notifications = notifications,
                            language = language,
                            onMarkRead = { viewModel.markNotificationRead(it) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(QuantumRoutes.ADMIN_PANEL) {
                        AdminScreen(
                            userRole = userRole,
                            appConfig = appConfig,
                            students = adminStudents,
                            allContent = adminContent,
                            publishedExams = publishedExams,
                            reports = adminReports,
                            language = language,
                            onSeedCurriculum = { viewModel.seedCurriculumAsAdmin() },
                            onUpdateBetaLimit = { limit, ann -> viewModel.adminUpdateBetaLimit(limit, ann) },
                            onSetStudentStatus = { uid, st, c, x -> viewModel.adminSetStudentStatus(uid, st, c, x) },
                            onPublishContent = { tr, sub, unit, les, ttl, desc, ct, diff, st, url, body ->
                                viewModel.adminPublishContent(tr, sub, unit, les, ttl, desc, ct, diff, st, url, body)
                            },
                            onUpdateContentStatus = { cid, st -> viewModel.adminUpdateContentStatus(cid, st) },
                            onCreateExam = { tr, sub, ttl, diff, dur, prompt, opts, cIdx, expl ->
                                viewModel.adminCreateExam(tr, sub, ttl, diff, dur, prompt, opts, cIdx, expl)
                            },
                            onBroadcastNotification = { ttl, body -> viewModel.adminBroadcastNotification(ttl, body) },
                            onResolveReport = { rid, st -> viewModel.moderatorResolveReport(rid, st) },
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }

    val book = activeBook
    if (book != null) {
        BookReaderDialog(
            content = book,
            initialProgress = readingProgress.firstOrNull { it.contentId == book.id },
            offlineBook = offlineBooks.firstOrNull { it.contentId == book.id },
            language = language,
            onSaveProgress = { page, total, bookmarks, notes, isOff ->
                viewModel.saveReadingProgress(book.id, book.title, page, total, bookmarks, notes, isOff)
            },
            onDownloadOffline = { viewModel.downloadBookOffline(book) },
            onDismiss = { activeBook = null }
        )
    }

    val video = activeVideo
    if (video != null) {
        val subjectIds = remember(studentSubjects) { studentSubjects.map { it.id }.toSet() }
        val allVideos = remember(publishedContent, subjectIds) {
            publishedContent.filter { it.contentType == "video" && it.subjectId in subjectIds }
        }
        VideoPlayerDialog(
            content = video,
            allVideos = allVideos,
            initialProgress = videoProgress.firstOrNull { it.contentId == video.id },
            language = language,
            onSelectVideo = { activeVideo = it },
            onSaveProgress = { item, pos, dur, done, spd ->
                viewModel.saveVideoProgress(item, pos, dur, done, spd)
            },
            onDismiss = { activeVideo = null }
        )
    }

    if (showAboutDialog) {
        AboutQuantumDialog(
            appConfig = appConfig,
            language = language,
            onDismiss = { showAboutDialog = false }
        )
    }
}
