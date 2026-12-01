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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.AppLanguage
import com.example.core.CurriculumCatalog
import com.example.core.LocalQuantumStrings
import com.example.data.model.AppConfig
import com.example.data.model.ContentItem
import com.example.data.model.CurriculumSubject
import com.example.data.model.Exam
import com.example.data.model.ExamAttempt
import com.example.data.model.PublicProfile
import com.example.data.model.ReadingProgress
import com.example.data.model.StudentAnalyticsSummary
import com.example.data.model.StudentMistake
import com.example.data.model.StudyPlanItem
import com.example.data.model.VideoProgress
import com.example.ui.components.StudentAnalyticsModule
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.QuantumCyan
import com.example.ui.theme.ScholarGold

@Composable
fun HomeScreen(
    profile: PublicProfile,
    appConfig: AppConfig,
    analytics: StudentAnalyticsSummary,
    studentSubjects: List<CurriculumSubject>,
    studyPlan: List<StudyPlanItem>,
    publishedContent: List<ContentItem>,
    publishedExams: List<Exam>,
    videoProgress: List<VideoProgress>,
    readingProgress: List<ReadingProgress>,
    examAttempts: List<ExamAttempt>,
    mistakes: List<StudentMistake>,
    language: AppLanguage,
    onToggleStudyPlan: (StudyPlanItem) -> Unit,
    onAddStudyPlanTask: (String, String, String, Long) -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenVideo: (ContentItem) -> Unit,
    onOpenBook: (ContentItem) -> Unit,
    onOpenExam: (Exam) -> Unit,
    onOpenExamCenter: () -> Unit,
    onOpenMistakes: () -> Unit,
    onOpenAi: () -> Unit
) {
    val isAr = language.isArabic
    val strings = LocalQuantumStrings.current
    var showAddTaskDialog by remember { mutableStateOf(false) }

    val subjectIds = remember(studentSubjects) { studentSubjects.map { it.id }.toSet() }
    val filteredContent = remember(publishedContent, subjectIds) {
        publishedContent.filter { it.subjectId in subjectIds }
    }
    val filteredExams = remember(publishedExams, subjectIds) {
        publishedExams.filter { it.subjectId in subjectIds }
    }
    val watchedVideosCount = videoProgress.count { it.completed }
    val unresolvedMistakes = mistakes.filter { !it.resolved }
    val inProgressVideo = videoProgress.firstOrNull { !it.completed && it.positionMs > 0L }
    val continueVideoContent = inProgressVideo?.let { vp -> filteredContent.firstOrNull { it.id == vp.contentId } }
        ?: filteredContent.firstOrNull { it.contentType == "video" }
    val lastReading = readingProgress.maxByOrNull { it.updatedAt?.toDate()?.time ?: 0L }
    val resumeBookContent = lastReading?.let { rp -> filteredContent.firstOrNull { it.id == rp.contentId } }
        ?: filteredContent.firstOrNull { it.contentType == "pdf_book" || it.contentType == "summary" }
    val nextExam = filteredExams.firstOrNull()
    val completedTasks = studyPlan.count { it.completed }
    val planRatio = if (studyPlan.isEmpty()) 0f else completedTasks.toFloat() / studyPlan.size

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Announcement Banner
        if (appConfig.announcementText.isNotBlank()) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Text(
                            text = appConfig.announcementText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }

        // Personalized Hero Summary Card
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MidnightNavy),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_quantum_hero),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xBB0A142D), Color(0xF20A142D))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isAr) "أهلاً بك، ${profile.fullName}" else "Welcome back, ${profile.fullName}",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${CurriculumCatalog.trackName(profile.trackId, isAr)} • ${CurriculumCatalog.specializationName(profile.specializationId, isAr)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = QuantumCyan
                                )
                            }
                            Surface(
                                color = QuantumCyan.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = profile.quantumId,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = QuantumCyan,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        // XP / Coins / Streak Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatPill(
                                icon = Icons.Default.Star,
                                value = "${profile.xp}",
                                label = "${strings.xpLabel} (Lv.${profile.level})",
                                tint = QuantumCyan,
                                modifier = Modifier.weight(1f)
                            )
                            StatPill(
                                icon = Icons.Default.MonetizationOn,
                                value = "${profile.coins}",
                                label = strings.coinsLabel,
                                tint = ScholarGold,
                                modifier = Modifier.weight(1f)
                            )
                            StatPill(
                                icon = Icons.Default.LocalFireDepartment,
                                value = "${profile.streakDays}d",
                                label = strings.streakLabel,
                                tint = Color(0xFFFF6B6B),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // Study Time, Completed Exams, Watched Videos
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (isAr) "وقت المذاكرة: ${profile.studyMinutes} د" else "Study: ${profile.studyMinutes}m",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFFD1DDF7)
                            )
                            Text(
                                text = if (isAr) "امتحانات: ${profile.completedExamsCount}" else "Exams: ${profile.completedExamsCount}",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFFD1DDF7)
                            )
                            Text(
                                text = if (isAr) "فيديوهات: $watchedVideosCount" else "Videos: $watchedVideosCount",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFFD1DDF7)
                            )
                        }
                    }
                }
            }
        }

        // Student Analytics Module (Streaks, XP Accumulation, Unit Completion Charts)
        item {
            StudentAnalyticsModule(
                analytics = analytics,
                language = language,
                onOpenLibrary = onOpenLibrary,
                onOpenExamCenter = onOpenExamCenter
            )
        }

        // Daily Study Plan
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(strings.studyPlanTitle, style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = if (isAr) "$completedTasks من ${studyPlan.size} مهام مكتملة" else "$completedTasks of ${studyPlan.size} sessions completed",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { showAddTaskDialog = true },
                            modifier = Modifier.testTag("add_study_task_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add study session")
                        }
                    }

                    LinearProgressIndicator(
                        progress = { planRatio },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                    )

                    if (studyPlan.isEmpty()) {
                        Text(
                            text = if (isAr) "أضف جلسة مذاكرة لبدء خطة اليوم" else "Add a study session to start today's plan.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        studyPlan.forEach { task ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onToggleStudyPlan(task) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (task.completed) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                            contentDescription = null,
                                            tint = if (task.completed) EmeraldSuccess else MaterialTheme.colorScheme.primary
                                        )
                                        Column {
                                            Text(
                                                text = if (isAr) task.subjectNameAr else task.subjectNameEn,
                                                style = MaterialTheme.typography.titleMedium
                                            )
                                            Text(
                                                text = if (isAr) "${task.targetMinutes} دقيقة" else "${task.targetMinutes} minutes",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    AssistChip(
                                        onClick = { onToggleStudyPlan(task) },
                                        label = { Text(if (task.completed) (if (isAr) "مكتمل" else "Done") else "+25 XP") }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Smart Dashboard Cards
        item {
            Text(strings.smartCardsTitle, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    SmartDashboardCard(
                        icon = Icons.Default.Quiz,
                        title = strings.upcomingExam,
                        subtitle = nextExam?.title ?: (if (isAr) "لا يوجد امتحان" else "No exam available"),
                        actionLabel = if (isAr) "ابدأ الآن" else "Start",
                        accent = QuantumCyan,
                        onClick = { if (nextExam != null) onOpenExam(nextExam) }
                    )
                }
                item {
                    SmartDashboardCard(
                        icon = Icons.Default.ErrorOutline,
                        title = strings.recentMistakes,
                        subtitle = if (isAr) "${unresolvedMistakes.size} سؤال للمراجعة" else "${unresolvedMistakes.size} questions to review",
                        actionLabel = if (isAr) "اختبرني مجدداً" else "Test Me Again",
                        accent = Color(0xFFEF4444),
                        onClick = onOpenMistakes
                    )
                }
                item {
                    SmartDashboardCard(
                        icon = Icons.Default.PlayCircle,
                        title = strings.continueWatching,
                        subtitle = continueVideoContent?.title ?: (if (isAr) "استكشف الدروس" else "Explore videos"),
                        actionLabel = if (isAr) "مشاهدة" else "Watch",
                        accent = EmeraldSuccess,
                        onClick = {
                            if (continueVideoContent != null) onOpenVideo(continueVideoContent) else onOpenLibrary()
                        }
                    )
                }
                item {
                    SmartDashboardCard(
                        icon = Icons.Default.Book,
                        title = strings.resumeReading,
                        subtitle = resumeBookContent?.title ?: (if (isAr) "افتح المكتبة" else "Open Library"),
                        actionLabel = if (isAr) "قراءة" else "Read",
                        accent = ScholarGold,
                        onClick = {
                            if (resumeBookContent != null) onOpenBook(resumeBookContent) else onOpenLibrary()
                        }
                    )
                }
                item {
                    SmartDashboardCard(
                        icon = Icons.Default.AutoAwesome,
                        title = strings.revisionDue,
                        subtitle = if (isAr) "اطلب خطة ومراجعة من كوانتم AI" else "Ask Quantum AI for revision help",
                        actionLabel = if (isAr) "اسأل AI" else "Ask AI",
                        accent = MaterialTheme.colorScheme.tertiary,
                        onClick = onOpenAi
                    )
                }
            }
        }

        // My Track Subjects Quick Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isAr) "مواد مسارك الدراسي" else "Your Track Subjects",
                    style = MaterialTheme.typography.titleLarge
                )
                TextButton(onClick = onOpenLibrary) {
                    Text(if (isAr) "عرض الكل" else "Open Library")
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(studentSubjects, key = { it.id }) { subject ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .width(175.dp)
                            .clickable { onOpenLibrary() }
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.School, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = if (isAr) subject.nameAr else subject.nameEn,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (subject.sharedCore) (if (isAr) "مادة أساسية" else "Shared Core")
                                else (if (isAr) "تخصص" else "Specialization"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }
        }

        // Recommended Lessons
        item {
            Text(strings.recommendedLessons, style = MaterialTheme.typography.titleLarge)
        }
        items(filteredContent.take(4), key = { it.id }) { item ->
            Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (item.contentType == "video") onOpenVideo(item) else onOpenBook(item)
                    }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (item.contentType == "video") Icons.Default.PlayCircle else Icons.Default.Book,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            text = "${item.unitTitle} • ${item.difficulty.uppercase()}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Recent Activities
        item {
            Text(
                text = if (isAr) "النشاط الأخير" else "Recent Activity",
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(Modifier.height(6.dp))
            if (examAttempts.isEmpty() && videoProgress.isEmpty()) {
                Text(
                    text = if (isAr) "ابدأ أول درس أو امتحان ليظهر نشاطك هنا." else "Complete your first lesson or exam to track live activity here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        items(examAttempts.take(3), key = { it.id }) { att ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Default.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Column {
                            Text(att.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${att.correctCount}/${att.totalQuestions} • ${att.status}", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Text("${att.score}%", style = MaterialTheme.typography.titleLarge, color = EmeraldSuccess)
                }
            }
        }
    }

    if (showAddTaskDialog) {
        AddStudyTaskDialog(
            subjects = studentSubjects,
            isAr = isAr,
            onDismiss = { showAddTaskDialog = false },
            onAdd = { sub, mins ->
                onAddStudyPlanTask(sub.id, sub.nameEn, sub.nameAr, mins)
                showAddTaskDialog = false
            }
        )
    }
}

@Composable
private fun StatPill(
    icon: ImageVector,
    value: String,
    label: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color(0xFF16254D),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
                Text(value, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
            }
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFFB6C6E8), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun SmartDashboardCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String,
    accent: Color,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .width(210.dp)
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(actionLabel, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun AddStudyTaskDialog(
    subjects: List<CurriculumSubject>,
    isAr: Boolean,
    onDismiss: () -> Unit,
    onAdd: (CurriculumSubject, Long) -> Unit
) {
    var selected by remember { mutableStateOf(subjects.firstOrNull()) }
    var minutes by remember { mutableStateOf("30") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isAr) "إضافة جلسة مذاكرة" else "Add Study Session") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(subjects, key = { it.id }) { sub ->
                        FilterChip(
                            selected = selected?.id == sub.id,
                            onClick = { selected = sub },
                            label = { Text(if (isAr) sub.nameAr else sub.nameEn) }
                        )
                    }
                }
                OutlinedTextField(
                    value = minutes,
                    onValueChange = { minutes = it.filter(Char::isDigit).take(3) },
                    label = { Text(if (isAr) "المدة بالدقائق" else "Duration (minutes)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val s = selected ?: return@Button
                    onAdd(s, (minutes.toLongOrNull() ?: 30L).coerceIn(5L, 300L))
                }
            ) {
                Text(if (isAr) "إضافة" else "Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isAr) "إلغاء" else "Cancel")
            }
        }
    )
}
