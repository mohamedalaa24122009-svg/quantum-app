package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.AppLanguage
import com.example.core.CurriculumCatalog
import com.example.core.LocalQuantumStrings
import com.example.core.QrCodeUtils
import com.example.core.ThemeMode
import com.example.data.model.AppConfig
import com.example.data.model.ChatMessage
import com.example.data.model.ChatThread
import com.example.data.model.FriendRequest
import com.example.data.model.PrivateUser
import com.example.data.model.PublicProfile
import com.example.data.model.UserDevice
import com.example.data.model.UserNotification
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.QuantumCyan
import com.example.ui.theme.ScholarGold

@Composable
fun AccountScreen(
    profile: PublicProfile,
    privateUser: PrivateUser?,
    userRole: String,
    devices: List<UserDevice>,
    unreadNotificationsCount: Int,
    themeMode: ThemeMode,
    language: AppLanguage,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetLanguage: (AppLanguage) -> Unit,
    onUpdateProfilePrivacy: (String, String, String, String, Boolean, Boolean, Boolean, Boolean) -> Unit,
    onUpdateNotificationPrefs: (Boolean, Boolean, Boolean, Boolean) -> Unit,
    onRemoveDevice: (String) -> Unit,
    onOpenFriendsChat: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenExamCenter: () -> Unit,
    onOpenMistakes: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onOpenAbout: () -> Unit,
    onSubmitSupportReport: (String, String) -> Unit,
    onDeleteAccount: () -> Unit,
    onSignOut: () -> Unit
) {
    val isAr = language.isArabic
    val strings = LocalQuantumStrings.current
    val qrBitmap = remember(profile.quantumId) {
        QrCodeUtils.generateQrBitmap(profile.quantumId.ifBlank { "QTM-000000" }, 420)
    }

    var showEditDialog by remember { mutableStateOf(false) }
    var showQrDialog by remember { mutableStateOf(false) }
    var showSupportDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    var allowFriendReq by remember(profile.allowFriendRequests) { mutableStateOf(profile.allowFriendRequests) }
    var allowMsgs by remember(profile.allowMessages) { mutableStateOf(profile.allowMessages) }
    var allowSearch by remember(profile.allowSearch) { mutableStateOf(profile.allowSearch) }
    var allowChallenges by remember(profile.allowChallengeInvites) { mutableStateOf(profile.allowChallengeInvites) }
    var visibility by remember(profile.profileVisibility) { mutableStateOf(profile.profileVisibility) }

    var notifyLessons by remember(privateUser?.notifyLessons) { mutableStateOf(privateUser?.notifyLessons ?: true) }
    var notifyExams by remember(privateUser?.notifyExams) { mutableStateOf(privateUser?.notifyExams ?: true) }
    var notifyReminders by remember(privateUser?.notifyReminders) { mutableStateOf(privateUser?.notifyReminders ?: true) }
    var notifySocial by remember(privateUser?.notifySocial) { mutableStateOf(privateUser?.notifySocial ?: true) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Profile Header + QR Preview
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MidnightNavy)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(CircleShape)
                                .background(QuantumCyan.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = profile.fullName.trim().take(2).uppercase().ifBlank { "QT" },
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = QuantumCyan
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile.fullName,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "@${profile.username} • ${profile.quantumId}",
                                style = MaterialTheme.typography.labelLarge,
                                color = QuantumCyan
                            )
                            Text(
                                text = "${CurriculumCatalog.trackName(profile.trackId, isAr)} • ${CurriculumCatalog.specializationName(profile.specializationId, isAr)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                        IconButton(
                            onClick = { showQrDialog = true },
                            modifier = Modifier.testTag("show_qr_button")
                        ) {
                            Icon(Icons.Default.QrCode2, contentDescription = "Show Quantum QR Code", tint = ScholarGold, modifier = Modifier.size(30.dp))
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AssistChip(
                            onClick = { showEditDialog = true },
                            label = { Text(if (isAr) "تعديل الملف" else "Edit Profile", color = Color.White) },
                            leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null, tint = QuantumCyan, modifier = Modifier.size(16.dp)) }
                        )
                        if (userRole == "super_admin" || userRole == "admin" || userRole == "moderator") {
                            AssistChip(
                                onClick = onOpenAdminPanel,
                                label = {
                                    Text(
                                        text = when (userRole) {
                                            "super_admin" -> "Super Admin"
                                            "admin" -> "Admin"
                                            else -> "Moderator"
                                        },
                                        color = ScholarGold
                                    )
                                },
                                leadingIcon = { Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = ScholarGold, modifier = Modifier.size(16.dp)) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        AccountStatColumn(if (isAr) "المستوى" else "Level", "Lv ${profile.level}")
                        AccountStatColumn(strings.xpLabel, "${profile.xp}")
                        AccountStatColumn(strings.coinsLabel, "${profile.coins}")
                        AccountStatColumn(strings.streakLabel, "${profile.streakDays}d")
                    }
                }
            }
        }

        // Academic Summary & Badges
        item {
            Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (isAr) "الإنجاز الأكاديمي والشارات" else "Academic Progress & Badges", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(if (isAr) "دروس مكتملة: ${profile.completedLessonsCount}" else "Lessons: ${profile.completedLessonsCount}")
                        Text(if (isAr) "امتحانات: ${profile.completedExamsCount}" else "Exams: ${profile.completedExamsCount}")
                        Text(if (isAr) "دقائق الدراسة: ${profile.studyMinutes}" else "Study: ${profile.studyMinutes}m")
                    }
                    if (profile.badges.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(profile.badges) { badge ->
                                AssistChip(
                                    onClick = {},
                                    label = { Text(badge) },
                                    leadingIcon = { Icon(Icons.Default.VerifiedUser, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Quick Hub Navigation
        item {
            Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(if (isAr) "الاختصارات السريعة" else "Quick Access", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onOpenFriendsChat,
                            modifier = Modifier.weight(1f).testTag("account_friends_button")
                        ) {
                            Icon(Icons.Default.Group, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.friendsChat)
                        }
                        OutlinedButton(
                            onClick = onOpenNotifications,
                            modifier = Modifier.weight(1f).testTag("account_notifications_button")
                        ) {
                            Icon(Icons.Default.Notifications, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (unreadNotificationsCount > 0) "${strings.notifications} ($unreadNotificationsCount)" else strings.notifications)
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onOpenExamCenter, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.examsCenter)
                        }
                        OutlinedButton(onClick = onOpenMistakes, modifier = Modifier.weight(1f)) {
                            Text(strings.myMistakes)
                        }
                    }
                    if (userRole == "super_admin" || userRole == "admin" || userRole == "moderator") {
                        Button(
                            onClick = onOpenAdminPanel,
                            modifier = Modifier.fillMaxWidth().testTag("open_admin_panel_button")
                        ) {
                            Icon(Icons.Default.AdminPanelSettings, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(strings.adminPanel)
                        }
                    }
                }
            }
        }

        // Theme & Language Switcher
        item {
            Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.DarkMode, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(if (isAr) "المظهر واللغة" else "Appearance & Language", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            ThemeMode.SYSTEM to (if (isAr) "النظام" else "System"),
                            ThemeMode.LIGHT to (if (isAr) "فاتح" else "Light"),
                            ThemeMode.DARK to (if (isAr) "داكن" else "Dark")
                        ).forEach { (mode, label) ->
                            FilterChip(
                                selected = themeMode == mode,
                                onClick = { onSetThemeMode(mode) },
                                label = { Text(label) }
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        FilterChip(
                            selected = language == AppLanguage.AR,
                            onClick = { onSetLanguage(AppLanguage.AR) },
                            label = { Text("العربية (RTL)") },
                            modifier = Modifier.testTag("lang_ar_chip")
                        )
                        FilterChip(
                            selected = language == AppLanguage.EN,
                            onClick = { onSetLanguage(AppLanguage.EN) },
                            label = { Text("English (LTR)") },
                            modifier = Modifier.testTag("lang_en_chip")
                        )
                    }
                }
            }
        }

        // Privacy Controls
        item {
            Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(if (isAr) "عناصر التحكم في الخصوصية" else "Privacy Controls", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = if (isAr) "بيانات التسجيل الخاصة (البريد، الهاتف، ولي الأمر، المحافظة، المدرسة) مخفية عن الجميع افتراضياً." else "Private registration info (email, phones, age, governorate, area, school) is always private.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("public" to (if (isAr) "عام" else "Public"), "friends" to (if (isAr) "الأصدقاء" else "Friends"), "private" to (if (isAr) "خاص" else "Private")).forEach { (vis, lbl) ->
                            FilterChip(selected = visibility == vis, onClick = { visibility = vis }, label = { Text(lbl) })
                        }
                    }
                    PrivacySwitchRow(if (isAr) "السماح بطلبات الصداقة" else "Allow Friend Requests", allowFriendReq) { allowFriendReq = it }
                    PrivacySwitchRow(if (isAr) "السماح بالرسائل المباشرة" else "Allow Direct Messages", allowMsgs) { allowMsgs = it }
                    PrivacySwitchRow(if (isAr) "الظهور في بحث الطلاب" else "Appear in Student Search", allowSearch) { allowSearch = it }
                    PrivacySwitchRow(if (isAr) "السماح بدعوات التحديات" else "Allow Challenge Invites", allowChallenges) { allowChallenges = it }

                    Button(
                        onClick = {
                            onUpdateProfilePrivacy(
                                profile.fullName,
                                profile.trackId,
                                profile.specializationId,
                                visibility,
                                allowFriendReq,
                                allowMsgs,
                                allowSearch,
                                allowChallenges
                            )
                        },
                        modifier = Modifier.fillMaxWidth().testTag("save_privacy_button")
                    ) {
                        Text(if (isAr) "حفظ إعدادات الخصوصية" else "Save Privacy Settings")
                    }
                }
            }
        }

        // Notification Settings
        item {
            Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (isAr) "إعدادات الإشعارات" else "Notification Preferences", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    PrivacySwitchRow(if (isAr) "دروس ومحتوى جديد" else "New Lessons & Library", notifyLessons) { notifyLessons = it }
                    PrivacySwitchRow(if (isAr) "تنبيهات الامتحانات" else "Exam Alerts", notifyExams) { notifyExams = it }
                    PrivacySwitchRow(if (isAr) "تذكير الدراسة اليومية" else "Daily Study Reminders", notifyReminders) { notifyReminders = it }
                    PrivacySwitchRow(if (isAr) "الرسائل والتحديات" else "Messages & Challenges", notifySocial) { notifySocial = it }
                    OutlinedButton(
                        onClick = { onUpdateNotificationPrefs(notifyLessons, notifyExams, notifyReminders, notifySocial) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (isAr) "تحديث الإشعارات" else "Save Notification Preferences")
                    }
                }
            }
        }

        // Active Devices & Sessions
        item {
            Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Devices, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(if (isAr) "الأجهزة والجلسات النشطة" else "Active Devices & Sessions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    if (devices.isEmpty()) {
                        Text(if (isAr) "جلسة واحدة نشطة على هذا الجهاز." else "1 verified Android session active.")
                    } else {
                        devices.forEach { dev ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(dev.deviceName.ifBlank { "Android Device" }, fontWeight = FontWeight.SemiBold)
                                    Text("${dev.platform} • ${if (dev.verified) "Verified" else "Pending"}", style = MaterialTheme.typography.bodySmall)
                                }
                                IconButton(onClick = { onRemoveDevice(dev.id) }) {
                                    Icon(Icons.Default.Close, contentDescription = "Revoke Session")
                                }
                            }
                        }
                    }
                }
            }
        }

        // About, Support, Logout & Delete
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onOpenAbout, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Info, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("${strings.aboutApp} • ${strings.createdBy}")
                }
                OutlinedButton(onClick = { showSupportDialog = true }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Flag, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (isAr) "إرسال ملاحظة أو بلاغ دعم فني" else "Help & Support Ticket")
                }
                Button(
                    onClick = onSignOut,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurface),
                    modifier = Modifier.fillMaxWidth().testTag("sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.logout)
                }
                TextButton(
                    onClick = { showDeleteDialog = true },
                    colors = ButtonDefaults.textButtonColors(contentColor = CoralAlert),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.DeleteForever, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (isAr) "حذف بيانات حسابي" else "Delete Account Data")
                }
            }
        }
    }

    if (showQrDialog) {
        AlertDialog(
            onDismissRequest = { showQrDialog = false },
            title = { Text("${profile.fullName} • ${profile.quantumId}") },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Surface(color = Color.White, shape = RoundedCornerShape(16.dp)) {
                        Image(
                            bitmap = qrBitmap.asImageBitmap(),
                            contentDescription = "Student Quantum QR Code",
                            modifier = Modifier.size(210.dp).padding(12.dp)
                        )
                    }
                    Text("@${profile.username} • ${profile.quantumId}", fontWeight = FontWeight.Bold)
                    Text(
                        text = if (isAr) "شارك رمز QR أو رقم كوانتم لإضافة الأصدقاء والتحديات" else "Share your QR Code or QTM ID for friend requests & group challenges",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showQrDialog = false }) { Text(if (isAr) "إغلاق" else "Close") }
            }
        )
    }

    if (showEditDialog) {
        var newName by remember { mutableStateOf(profile.fullName) }
        var newTrack by remember { mutableStateOf(profile.trackId) }
        var newSpec by remember { mutableStateOf(profile.specializationId) }
        val trackObj = CurriculumCatalog.tracks.firstOrNull { it.id == newTrack } ?: CurriculumCatalog.tracks.first()
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text(if (isAr) "تعديل الملف الشخصي" else "Edit Student Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text(if (isAr) "الاسم الكامل" else "Full Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(if (isAr) "الشعبة الدراسية:" else "Educational Track:", fontWeight = FontWeight.SemiBold)
                    CurriculumCatalog.tracks.forEach { t ->
                        FilterChip(
                            selected = newTrack == t.id,
                            onClick = {
                                newTrack = t.id
                                newSpec = t.specializations.first().id
                            },
                            label = { Text(if (isAr) t.nameAr else t.nameEn) }
                        )
                    }
                    Text(if (isAr) "التخصص:" else "Specialization:", fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        trackObj.specializations.forEach { s ->
                            FilterChip(
                                selected = newSpec == s.id,
                                onClick = { newSpec = s.id },
                                label = { Text(if (isAr) s.nameAr else s.nameEn) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (newName.isNotBlank()) {
                        onUpdateProfilePrivacy(
                            newName, newTrack, newSpec, visibility,
                            allowFriendReq, allowMsgs, allowSearch, allowChallenges
                        )
                        showEditDialog = false
                    }
                }) {
                    Text(strings.save)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text(strings.cancel) }
            }
        )
    }

    if (showSupportDialog) {
        var reason by remember { mutableStateOf("Technical Issue") }
        var details by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showSupportDialog = false },
            title = { Text(if (isAr) "الدعم الفني والبلاغات" else "Support & Report") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text(if (isAr) "الموضوع" else "Subject") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = details, onValueChange = { details = it }, label = { Text(if (isAr) "التفاصيل" else "Details") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (details.isNotBlank()) {
                        onSubmitSupportReport(reason, details)
                        showSupportDialog = false
                    }
                }) { Text(if (isAr) "إرسال" else "Send") }
            },
            dismissButton = { TextButton(onClick = { showSupportDialog = false }) { Text(strings.cancel) } }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(if (isAr) "تأكيد حذف البيانات" else "Delete Account Data?") },
            text = { Text(if (isAr) "سيتم حذف ملفك الشخصي وبياناتك الخاصة نهائياً وتسجيل خروجك." else "This permanently deletes your profile and private registration record from QUANTUM.") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteAccount()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralAlert)
                ) { Text(if (isAr) "حذف" else "Delete") }
            },
            dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text(strings.cancel) } }
        )
    }
}

@Composable
private fun AccountStatColumn(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ScholarGold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.75f))
    }
}

@Composable
private fun PrivacySwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun FriendsAndChatScreen(
    myProfile: PublicProfile,
    incomingRequests: List<FriendRequest>,
    outgoingRequests: List<FriendRequest>,
    chats: List<ChatThread>,
    activeMessages: List<ChatMessage>,
    language: AppLanguage,
    onSearchStudent: (String, (PublicProfile?) -> Unit) -> Unit,
    onSendFriendRequest: (PublicProfile) -> Unit,
    onRespondRequest: (FriendRequest, Boolean) -> Unit,
    onRemoveRequest: (String) -> Unit,
    onOpenChat: (String) -> Unit,
    onSendMessage: (ChatThread, String) -> Unit,
    onToggleMuteOrBlock: (ChatThread, Boolean?, Boolean?) -> Unit,
    onReportUser: (String, String, String) -> Unit,
    onBack: () -> Unit
) {
    val isAr = language.isArabic
    var query by remember { mutableStateOf("") }
    var searchResult by remember { mutableStateOf<PublicProfile?>(null) }
    var searchedOnce by remember { mutableStateOf(false) }
    var activeChatId by remember { mutableStateOf<String?>(null) }
    var messageText by remember { mutableStateOf("") }
    var reportTargetUid by remember { mutableStateOf<String?>(null) }

    val activeChat = chats.firstOrNull { it.id == activeChatId }

    Column(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(onClick = {
                if (activeChat != null) activeChatId = null else onBack()
            }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = if (activeChat != null) (if (isAr) "محادثة مباشرة" else "Direct Chat") else (if (isAr) "الأصدقاء والمحادثات" else "Friends & Direct Chat"),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            if (activeChat != null) {
                val isMuted = myProfile.userId in activeChat.mutedBy
                val isBlocked = myProfile.userId in activeChat.blockedBy
                IconButton(onClick = { onToggleMuteOrBlock(activeChat, !isMuted, null) }) {
                    Icon(Icons.Default.VolumeOff, contentDescription = "Mute Chat", tint = if (isMuted) ScholarGold else MaterialTheme.colorScheme.onSurface)
                }
                IconButton(onClick = { onToggleMuteOrBlock(activeChat, null, !isBlocked) }) {
                    Icon(Icons.Default.Block, contentDescription = "Block Chat", tint = if (isBlocked) CoralAlert else MaterialTheme.colorScheme.onSurface)
                }
                IconButton(onClick = {
                    val other = activeChat.memberUids.firstOrNull { it != myProfile.userId } ?: ""
                    reportTargetUid = other
                }) {
                    Icon(Icons.Default.Flag, contentDescription = "Report User", tint = CoralAlert)
                }
            }
        }

        if (activeChat != null) {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(activeMessages, key = { it.id }) { msg ->
                    val isMine = msg.senderId == myProfile.userId
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            color = if (isMine) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(msg.text, modifier = Modifier.padding(12.dp))
                        }
                    }
                }
            }
            if (activeChat.blockedBy.isNotEmpty()) {
                Surface(color = MaterialTheme.colorScheme.errorContainer, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (isAr) "المحادثة محظورة حالياً." else "Messaging is currently blocked in this thread.",
                        modifier = Modifier.padding(12.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = messageText,
                        onValueChange = { messageText = it },
                        placeholder = { Text(if (isAr) "اكتب رسالة..." else "Type a message...") },
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            if (messageText.isNotBlank()) {
                                onSendMessage(activeChat, messageText)
                                messageText = ""
                            }
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Search Student by QTM ID or Username
                item {
                    Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(if (isAr) "البحث برقم كوانتم أو اسم المستخدم" else "Find Student by QTM ID or @username", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(
                                    value = query,
                                    onValueChange = { query = it },
                                    placeholder = { Text("QTM-123456 or @username") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f).testTag("friend_search_input")
                                )
                                Button(
                                    onClick = {
                                        if (query.isNotBlank()) {
                                            searchedOnce = true
                                            onSearchStudent(query) { searchResult = it }
                                        }
                                    }
                                ) {
                                    Icon(Icons.Default.Search, contentDescription = "Search")
                                }
                            }
                            val found = searchResult
                            if (found != null) {
                                Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                        Column {
                                            Text(found.fullName, fontWeight = FontWeight.Bold)
                                            Text("@${found.username} • ${found.quantumId}", style = MaterialTheme.typography.bodySmall)
                                        }
                                        Button(onClick = { onSendFriendRequest(found) }) {
                                            Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(if (isAr) "إضافة" else "Add")
                                        }
                                    }
                                }
                            } else if (searchedOnce) {
                                Text(if (isAr) "لم يتم العثور على طالب مطابق أو البحث مقفول." else "No searchable student found with that QTM ID or username.")
                            }
                        }
                    }
                }

                // Incoming Requests
                val pendingIn = incomingRequests.filter { it.status == "pending" }
                if (pendingIn.isNotEmpty()) {
                    item {
                        Text(if (isAr) "طلبات الصداقة الواردة" else "Incoming Friend Requests", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    items(pendingIn, key = { it.id }) { req ->
                        Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(req.fromName, fontWeight = FontWeight.Bold)
                                    Text(req.fromQuantumId, style = MaterialTheme.typography.bodySmall)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    IconButton(onClick = { onRespondRequest(req, true) }) {
                                        Icon(Icons.Default.Check, contentDescription = "Accept", tint = EmeraldSuccess)
                                    }
                                    IconButton(onClick = { onRespondRequest(req, false) }) {
                                        Icon(Icons.Default.Close, contentDescription = "Decline", tint = CoralAlert)
                                    }
                                }
                            }
                        }
                    }
                }

                // Outgoing Requests
                val pendingOut = outgoingRequests.filter { it.status == "pending" }
                if (pendingOut.isNotEmpty()) {
                    item {
                        Text(if (isAr) "طلبات مرسلة" else "Sent Requests", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    items(pendingOut, key = { it.id }) { req ->
                        Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(req.toName, fontWeight = FontWeight.SemiBold)
                                TextButton(onClick = { onRemoveRequest(req.id) }) {
                                    Text(if (isAr) "إلغاء" else "Cancel")
                                }
                            }
                        }
                    }
                }

                // Conversations
                item {
                    Text(if (isAr) "المحادثات والأصدقاء" else "Friends & Conversations", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                if (chats.isEmpty()) {
                    item {
                        Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = if (isAr) "أضف صديقاً برقم كوانتم لبدء المحادثة والمنافسة." else "Accept a friend request to start a direct study conversation.",
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(chats, key = { it.id }) { chat ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().clickable {
                                activeChatId = chat.id
                                onOpenChat(chat.id)
                            }
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(if (isAr) "محادثة صديق" else "Study Chat", fontWeight = FontWeight.Bold)
                                    Text(chat.lastMessage, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                                }
                                Text(if (isAr) "فتح" else "Open", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    val targetReport = reportTargetUid
    if (targetReport != null) {
        var reason by remember { mutableStateOf("Inappropriate behavior") }
        var details by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { reportTargetUid = null },
            title = { Text(if (isAr) "الإبلاغ عن مستخدم" else "Report User") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text("Reason") })
                    OutlinedTextField(value = details, onValueChange = { details = it }, label = { Text("Details") }, minLines = 2)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onReportUser(targetReport, reason, details)
                    reportTargetUid = null
                }) { Text(if (isAr) "إبلاغ" else "Submit Report") }
            },
            dismissButton = { TextButton(onClick = { reportTargetUid = null }) { Text("Cancel") } }
        )
    }
}

@Composable
fun NotificationsScreen(
    notifications: List<UserNotification>,
    language: AppLanguage,
    onMarkRead: (String) -> Unit,
    onBack: () -> Unit
) {
    val isAr = language.isArabic
    var filter by remember { mutableStateOf("all") }
    val filtered = remember(notifications, filter) {
        if (filter == "all") notifications else notifications.filter { it.category == filter }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().safeDrawingPadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text(if (isAr) "الإشعارات" else "Notifications", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val cats = listOf("all" to "All", "security" to "Security", "system" to "Announcements", "lessons" to "Lessons", "exams" to "Exams")
                items(cats) { (id, lbl) ->
                    FilterChip(selected = filter == id, onClick = { filter = id }, label = { Text(lbl) })
                }
            }
        }
        if (filtered.isEmpty()) {
            item {
                Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(if (isAr) "لا توجد إشعارات حالياً." else "You're all caught up! No notifications.", modifier = Modifier.padding(18.dp))
                }
            }
        } else {
            items(filtered, key = { it.id }) { n ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (!n.readFlag) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surfaceVariant
                    ),
                    modifier = Modifier.fillMaxWidth().clickable { onMarkRead(n.id) }
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(n.title, fontWeight = FontWeight.Bold)
                            Text(n.category.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                        Text(n.body, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
fun AboutQuantumDialog(
    appConfig: AppConfig,
    language: AppLanguage,
    onDismiss: () -> Unit
) {
    val strings = LocalQuantumStrings.current
    val isAr = language.isArabic
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(strings.brandTitle, fontWeight = FontWeight.Bold)
                Text(strings.tagline, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                Surface(color = MidnightNavy, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(strings.createdBy, color = ScholarGold, fontWeight = FontWeight.Bold)
                        Text(strings.subtitleGrade, color = QuantumCyan, style = MaterialTheme.typography.bodySmall)
                    }
                }
                Text(strings.freeForStudents, fontWeight = FontWeight.SemiBold)
                HorizontalDivider()
                Text(if (isAr) "سياسة الخصوصية" else "Privacy Policy", fontWeight = FontWeight.Bold)
                Text(appConfig.privacyPolicyText, style = MaterialTheme.typography.bodySmall)
                Text(if (isAr) "شروط الاستخدام" else "Terms of Service", fontWeight = FontWeight.Bold)
                Text(appConfig.termsOfServiceText, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(if (isAr) "إغلاق" else "Close") }
        }
    )
}
