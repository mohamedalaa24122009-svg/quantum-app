package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.AppLanguage
import com.example.core.CurriculumCatalog
import com.example.data.model.AppConfig
import com.example.data.model.ContentItem
import com.example.data.model.Exam
import com.example.data.model.PublicProfile
import com.example.data.model.ReportTicket
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.QuantumCyan
import com.example.ui.theme.ScholarGold

@Composable
fun AdminScreen(
    userRole: String,
    appConfig: AppConfig,
    students: List<PublicProfile>,
    allContent: List<ContentItem>,
    publishedExams: List<Exam>,
    reports: List<ReportTicket>,
    language: AppLanguage,
    onSeedCurriculum: () -> Unit,
    onUpdateBetaLimit: (Long, String) -> Unit,
    onSetStudentStatus: (String, String, Long, Long) -> Unit,
    onPublishContent: (String, String, String, String, String, String, String, String, String, String, String) -> Unit,
    onUpdateContentStatus: (String, String) -> Unit,
    onCreateExam: (String, String, String, String, Long, String, List<String>, Int, String) -> Unit,
    onBroadcastNotification: (String, String) -> Unit,
    onResolveReport: (String, String) -> Unit,
    onBack: () -> Unit
) {
    val isAr = language.isArabic
    var activeSection by remember { mutableStateOf("analytics") }
    val sections = remember(isAr) {
        listOf(
            "analytics" to (if (isAr) "التحليلات" else "Analytics"),
            "students" to (if (isAr) "الطلاب وبيتا" else "Students & Beta"),
            "curriculum" to (if (isAr) "المنهج والمحتوى" else "Curriculum"),
            "exams" to (if (isAr) "الامتحانات والتنبيهات" else "Exams & Alerts"),
            "moderation" to (if (isAr) "البلاغات والسياسات" else "Moderation")
        )
    }

    Column(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
        Surface(color = MidnightNavy, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isAr) "لوحة تحكم QUANTUM" else "QUANTUM Admin Control",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "${userRole.uppercase()} • Created by Mohamed",
                        style = MaterialTheme.typography.labelMedium,
                        color = ScholarGold
                    )
                }
                Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = QuantumCyan)
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(sections) { (id, label) ->
                FilterChip(
                    selected = activeSection == id,
                    onClick = { activeSection = id },
                    label = { Text(label) },
                    modifier = Modifier.testTag("admin_tab_$id")
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (activeSection) {
                "analytics" -> {
                    item {
                        val totalXp = students.sumOf { it.xp }
                        val totalExamsTaken = students.sumOf { it.completedExamsCount }
                        val totalStudyMins = students.sumOf { it.studyMinutes }
                        val openReports = reports.count { it.status == "open" }
                        val betaRatio = (students.size.toFloat() / appConfig.maxBetaUsers.coerceAtLeast(1L)).coerceIn(0f, 1f)

                        Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(if (isAr) "ملخص المنصة الحقيقي" else "Live Platform Analytics", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(if (isAr) "سعة البيتا: ${students.size} / ${appConfig.maxBetaUsers}" else "Beta Capacity: ${students.size} / ${appConfig.maxBetaUsers}")
                                LinearProgressIndicator(
                                    progress = { betaRatio },
                                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                                )
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Published Content: ${allContent.count { it.status == "published" }}")
                                    Text("Exams: ${publishedExams.size}")
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Total Student XP: $totalXp")
                                    Text("Exams Completed: $totalExamsTaken")
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Study Minutes: $totalStudyMins")
                                    Text("Open Reports: $openReports", color = if (openReports > 0) CoralAlert else EmeraldSuccess)
                                }
                            }
                        }
                    }
                    item {
                        Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(if (isAr) "تهيئة المنهج وإعدادات التطبيق" else "Curriculum & App Config Bootstrap", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    text = if (isAr) "ينشئ مواد البكالوريا المصرية 2027 والمحتوى الأساسي والامتحانات في Firestore." else "Publishes Egyptian 2027 Baccalaureate tracks, subjects, lessons, and starter exams to Firestore.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Button(
                                    onClick = onSeedCurriculum,
                                    modifier = Modifier.fillMaxWidth().testTag("seed_curriculum_button")
                                ) {
                                    Icon(Icons.Default.CloudUpload, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text(if (isAr) "نشر المنهج القياسي 2027" else "Seed 2027 Curriculum & Config")
                                }
                            }
                        }
                    }
                }

                "students" -> {
                    item {
                        var betaLimitText by remember(appConfig.maxBetaUsers) { mutableStateOf(appConfig.maxBetaUsers.toString()) }
                        var announcement by remember(appConfig.announcementText) { mutableStateOf(appConfig.announcementText) }
                        Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(if (isAr) "الحد الأقصى لمستخدمي البيتا (Super Admin)" else "Beta User Limit Control", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(10L, 25L, 50L, 100L).forEach { preset ->
                                        FilterChip(
                                            selected = betaLimitText == preset.toString(),
                                            onClick = { betaLimitText = preset.toString() },
                                            label = { Text("$preset") }
                                        )
                                    }
                                }
                                OutlinedTextField(
                                    value = betaLimitText,
                                    onValueChange = { betaLimitText = it.filter { ch -> ch.isDigit() } },
                                    label = { Text(if (isAr) "حد مخصص" else "Custom Beta Limit") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = announcement,
                                    onValueChange = { announcement = it },
                                    label = { Text(if (isAr) "إعلان عام للطلاب" else "Global Platform Announcement") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = {
                                        val limit = betaLimitText.toLongOrNull() ?: 10L
                                        onUpdateBetaLimit(limit, announcement)
                                    },
                                    modifier = Modifier.fillMaxWidth().testTag("save_beta_limit_button")
                                ) {
                                    Text(if (isAr) "حفظ حد البيتا والإعلان" else "Save Beta Limit & Announcement")
                                }
                            }
                        }
                    }

                    item {
                        Text(if (isAr) "الطلاب المسجلون (${students.size})" else "Registered Students (${students.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    items(students, key = { it.userId }) { st ->
                        Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${st.fullName} (${st.quantumId})", fontWeight = FontWeight.Bold)
                                        Text("@${st.username} • ${st.trackId}/${st.specializationId} • ${st.xp} XP • ${st.coins} Coins", style = MaterialTheme.typography.bodySmall)
                                    }
                                    AssistChip(onClick = {}, label = { Text(st.accountStatus.uppercase()) })
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = {
                                        val next = if (st.accountStatus == "active") "suspended" else "active"
                                        onSetStudentStatus(st.userId, next, 0L, 0L)
                                    }) {
                                        Text(if (st.accountStatus == "active") "Suspend" else "Activate")
                                    }
                                    Button(onClick = { onSetStudentStatus(st.userId, st.accountStatus, 50L, 100L) }) {
                                        Text("+50 Coins / +100 XP")
                                    }
                                }
                            }
                        }
                    }
                }

                "curriculum" -> {
                    item {
                        var trackId by remember { mutableStateOf("all") }
                        var subjectId by remember { mutableStateOf("arabic") }
                        var unitTitle by remember { mutableStateOf("") }
                        var lessonTitle by remember { mutableStateOf("") }
                        var title by remember { mutableStateOf("") }
                        var description by remember { mutableStateOf("") }
                        var contentType by remember { mutableStateOf("lesson_note") }
                        var difficulty by remember { mutableStateOf("medium") }
                        var status by remember { mutableStateOf("published") }
                        var mediaUrl by remember { mutableStateOf("") }
                        var bodyText by remember { mutableStateOf("") }

                        Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(if (isAr) "إضافة أو نشر محتوى تعليمي" else "Publish Dynamic Curriculum Content", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(listOf("all", "medicine", "engineering", "business", "arts")) { t ->
                                        FilterChip(selected = trackId == t, onClick = { trackId = t }, label = { Text(t) })
                                    }
                                }
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(CurriculumCatalog.defaultSubjects) { s ->
                                        FilterChip(selected = subjectId == s.id, onClick = { subjectId = s.id }, label = { Text(if (isAr) s.nameAr else s.nameEn) })
                                    }
                                }
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(listOf("video", "pdf_book", "summary", "lesson_note", "exam_model")) { ct ->
                                        FilterChip(selected = contentType == ct, onClick = { contentType = ct }, label = { Text(ct) })
                                    }
                                }
                                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = unitTitle, onValueChange = { unitTitle = it }, label = { Text("Unit Title") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = lessonTitle, onValueChange = { lessonTitle = it }, label = { Text("Lesson Title") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = mediaUrl, onValueChange = { mediaUrl = it }, label = { Text("Online Video / PDF URL (optional)") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = bodyText, onValueChange = { bodyText = it }, label = { Text("Lesson / Book Text") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("published", "draft").forEach { st ->
                                        FilterChip(selected = status == st, onClick = { status = st }, label = { Text(st) })
                                    }
                                    listOf("easy", "medium", "hard").forEach { d ->
                                        FilterChip(selected = difficulty == d, onClick = { difficulty = d }, label = { Text(d) })
                                    }
                                }
                                Button(
                                    onClick = {
                                        if (title.isNotBlank()) {
                                            onPublishContent(trackId, subjectId, unitTitle, lessonTitle, title, description, contentType, difficulty, status, mediaUrl, bodyText)
                                            title = ""; description = ""; bodyText = ""; mediaUrl = ""
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().testTag("admin_publish_content_button")
                                ) {
                                    Text(if (isAr) "حفظ ونشر المحتوى" else "Save Content")
                                }
                            }
                        }
                    }

                    item {
                        Text(if (isAr) "المحتوى المنشور والمسودات (${allContent.size})" else "Content Library (${allContent.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    items(allContent, key = { it.id }) { item ->
                        Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("${item.title} (${item.contentType})", fontWeight = FontWeight.Bold)
                                Text("${item.subjectId} • ${item.status.uppercase()}", style = MaterialTheme.typography.bodySmall)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = { onUpdateContentStatus(item.id, "published") }) { Text("Publish") }
                                    OutlinedButton(onClick = { onUpdateContentStatus(item.id, "archived") }) { Text("Archive") }
                                }
                            }
                        }
                    }
                }

                "exams" -> {
                    item {
                        var trackId by remember { mutableStateOf("all") }
                        var subjectId by remember { mutableStateOf("arabic") }
                        var examTitle by remember { mutableStateOf("") }
                        var difficulty by remember { mutableStateOf("medium") }
                        var durationMin by remember { mutableStateOf("15") }
                        var prompt by remember { mutableStateOf("") }
                        var opt1 by remember { mutableStateOf("") }
                        var opt2 by remember { mutableStateOf("") }
                        var opt3 by remember { mutableStateOf("") }
                        var opt4 by remember { mutableStateOf("") }
                        var correctIdx by remember { mutableIntStateOf(0) }
                        var explanation by remember { mutableStateOf("") }

                        Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(if (isAr) "إنشاء ونشر امتحان جديد" else "Exam & Quiz Publisher", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(CurriculumCatalog.defaultSubjects) { s ->
                                        FilterChip(selected = subjectId == s.id, onClick = { subjectId = s.id }, label = { Text(if (isAr) s.nameAr else s.nameEn) })
                                    }
                                }
                                OutlinedTextField(value = examTitle, onValueChange = { examTitle = it }, label = { Text("Exam Title") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = durationMin, onValueChange = { durationMin = it.filter { c -> c.isDigit() } }, label = { Text("Duration (minutes)") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = prompt, onValueChange = { prompt = it }, label = { Text("Question Prompt") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = opt1, onValueChange = { opt1 = it }, label = { Text("Option 1") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = opt2, onValueChange = { opt2 = it }, label = { Text("Option 2") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = opt3, onValueChange = { opt3 = it }, label = { Text("Option 3") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = opt4, onValueChange = { opt4 = it }, label = { Text("Option 4") }, modifier = Modifier.fillMaxWidth())
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    (0..3).forEach { i ->
                                        FilterChip(selected = correctIdx == i, onClick = { correctIdx = i }, label = { Text("Correct #${i + 1}") })
                                    }
                                }
                                OutlinedTextField(value = explanation, onValueChange = { explanation = it }, label = { Text("Answer Explanation") }, modifier = Modifier.fillMaxWidth())
                                Button(
                                    onClick = {
                                        val opts = listOf(opt1, opt2, opt3, opt4).filter { it.isNotBlank() }
                                        if (examTitle.isNotBlank() && prompt.isNotBlank() && opts.size >= 2) {
                                            onCreateExam(
                                                trackId,
                                                subjectId,
                                                examTitle,
                                                difficulty,
                                                durationMin.toLongOrNull() ?: 15L,
                                                prompt,
                                                opts,
                                                correctIdx.coerceIn(0, opts.lastIndex),
                                                explanation
                                            )
                                            examTitle = ""; prompt = ""; opt1 = ""; opt2 = ""; opt3 = ""; opt4 = ""; explanation = ""
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (isAr) "نشر الامتحان" else "Publish Exam")
                                }
                            }
                        }
                    }

                    item {
                        var notifTitle by remember { mutableStateOf("") }
                        var notifBody by remember { mutableStateOf("") }
                        Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(if (isAr) "إرسال إشعار جماعي للطلاب" else "Broadcast Student Notification", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                OutlinedTextField(value = notifTitle, onValueChange = { notifTitle = it }, label = { Text("Notification Title") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = notifBody, onValueChange = { notifBody = it }, label = { Text("Notification Message") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                                Button(
                                    onClick = {
                                        if (notifTitle.isNotBlank() && notifBody.isNotBlank()) {
                                            onBroadcastNotification(notifTitle, notifBody)
                                            notifTitle = ""; notifBody = ""
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.Campaign, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (isAr) "إرسال الآن" else "Broadcast Now")
                                }
                            }
                        }
                    }
                }

                "moderation" -> {
                    item {
                        Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(if (isAr) "السياسات والإعدادات" else "Active Policies", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(appConfig.privacyPolicyText, style = MaterialTheme.typography.bodySmall)
                                Text(appConfig.termsOfServiceText, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    item {
                        Text(if (isAr) "تذاكر الدعم والبلاغات (${reports.size})" else "Moderation Reports (${reports.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    if (reports.isEmpty()) {
                        item {
                            Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                                Text(if (isAr) "لا توجد بلاغات مفتوحة." else "No reports or support tickets.", modifier = Modifier.padding(14.dp))
                            }
                        }
                    } else {
                        items(reports, key = { it.id }) { rep ->
                            Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("${rep.targetType.uppercase()} • ${rep.reason}", fontWeight = FontWeight.Bold)
                                        AssistChip(onClick = {}, label = { Text(rep.status.uppercase()) })
                                    }
                                    Text(rep.details, style = MaterialTheme.typography.bodySmall)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(onClick = { onResolveReport(rep.id, "reviewed") }) { Text("Reviewed") }
                                        Button(onClick = { onResolveReport(rep.id, "resolved") }) { Text("Resolve") }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
