package com.example.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.AppLanguage
import com.example.data.model.CurriculumSubject
import com.example.data.model.Exam
import com.example.data.model.ExamAttempt
import com.example.data.model.StudentMistake
import com.example.data.model.toParsedExamQuestion
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.EmeraldSuccess
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID

@Composable
fun ExamCenterScreen(
    studentSubjects: List<CurriculumSubject>,
    publishedExams: List<Exam>,
    examAttempts: List<ExamAttempt>,
    language: AppLanguage,
    onStartExam: (Exam) -> Unit,
    onBack: () -> Unit
) {
    val isAr = language.isArabic
    val subjectIds = remember(studentSubjects) { studentSubjects.map { it.id }.toSet() }
    var difficultyFilter by remember { mutableStateOf("all") }
    var typeFilter by remember { mutableStateOf("all") }
    var selectedQuestionCount by remember { mutableIntStateOf(10) }

    val filteredExams = remember(publishedExams, subjectIds, difficultyFilter, typeFilter) {
        publishedExams.filter { exam ->
            exam.subjectId in subjectIds &&
                (difficultyFilter == "all" || exam.difficulty == difficultyFilter) &&
                (typeFilter == "all" || exam.examType == typeFilter)
        }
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
                Text(
                    text = if (isAr) "مركز الامتحانات والتقييم" else "Quantum Examination Engine",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Difficulty, Question Count, Exam Type Config
        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(if (isAr) "تخصيص الاختبار" else "Configure Exam Filters", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf("all", "easy", "medium", "hard", "mixed")) { d ->
                            FilterChip(selected = difficultyFilter == d, onClick = { difficultyFilter = d }, label = { Text(d.uppercase()) })
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf("all", "mcq", "essay", "mixed")) { t ->
                            FilterChip(selected = typeFilter == t, onClick = { typeFilter = t }, label = { Text(t.uppercase()) })
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf(10, 20, 30, 50)) { cnt ->
                            FilterChip(selected = selectedQuestionCount == cnt, onClick = { selectedQuestionCount = cnt }, label = { Text("$cnt Qs") })
                        }
                    }
                }
            }
        }

        items(filteredExams, key = { it.id }) { exam ->
            Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(exam.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        AssistChip(onClick = {}, label = { Text("${exam.durationMinutes}m") })
                    }
                    Text(exam.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("${exam.difficulty.uppercase()} • ${exam.examType.uppercase()} • ${exam.questions.size} Qs", style = MaterialTheme.typography.labelLarge)
                        Button(onClick = { onStartExam(exam) }, modifier = Modifier.testTag("start_exam_${exam.id}")) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text(if (isAr) "ابدأ" else "Start")
                        }
                    }
                }
            }
        }

        if (examAttempts.isNotEmpty()) {
            item {
                Text(if (isAr) "سجل نتائجي السابقة" else "Exam Analytics & History", style = MaterialTheme.typography.titleLarge)
            }
            items(examAttempts, key = { it.id }) { att ->
                Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(att.title, style = MaterialTheme.typography.titleMedium)
                            Text("Attempt ${att.id.take(8)} • ${att.correctCount}/${att.totalQuestions} • ${att.elapsedSeconds}s", style = MaterialTheme.typography.bodyMedium)
                        }
                        Text("${att.score}%", style = MaterialTheme.typography.titleLarge, color = if (att.score >= 60) EmeraldSuccess else CoralAlert, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun ActiveExamScreen(
    exam: Exam,
    language: AppLanguage,
    onCreateAttempt: suspend (Exam, String) -> Result<String>,
    onAutoSave: (String, Map<String, Any>, Long) -> Unit,
    onSubmitExam: suspend (Exam, String, Map<String, Any>, Long) -> Result<ExamAttempt>,
    onBack: () -> Unit
) {
    val isAr = language.isArabic
    val scope = rememberCoroutineScope()
    val attemptId = remember(exam.id) { "att_${UUID.randomUUID().toString().take(12)}" }
    val questions = remember(exam.id) { exam.questions.mapIndexed { idx, map -> map.toParsedExamQuestion(idx) } }
    val answers = remember(exam.id) { mutableStateMapOf<String, Any>() }

    val totalDurationSec = (exam.durationMinutes * 60L).coerceAtLeast(60L)
    var remainingSec by remember(exam.id) { mutableLongStateOf(totalDurationSec) }
    var submittedAttempt by remember { mutableStateOf<ExamAttempt?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }

    LaunchedEffect(exam.id) {
        onCreateAttempt(exam, attemptId)
        while (remainingSec > 0 && submittedAttempt == null) {
            delay(1000L)
            remainingSec--
            val elapsed = totalDurationSec - remainingSec
            if (elapsed > 0 && elapsed % 10L == 0L) {
                onAutoSave(attemptId, answers.toMap(), elapsed)
            }
        }
        if (remainingSec == 0L && submittedAttempt == null && !isSubmitting) {
            isSubmitting = true
            val res = onSubmitExam(exam, attemptId, answers.toMap(), totalDurationSec)
            isSubmitting = false
            res.onSuccess { submittedAttempt = it }.onFailure { errorMsg = it.localizedMessage }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Exit Exam")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(exam.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Attempt ID: $attemptId", style = MaterialTheme.typography.labelSmall)
            }
            Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(10.dp)) {
                Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Timer, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
                    Text("${remainingSec / 60}:${(remainingSec % 60).toString().padStart(2, '0')}", fontWeight = FontWeight.Bold)
                }
            }
        }

        if (errorMsg != null) {
            Surface(color = MaterialTheme.colorScheme.errorContainer, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Text(errorMsg!!, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.padding(12.dp))
            }
        }

        val result = submittedAttempt
        if (result == null) {
            LinearProgressIndicator(
                progress = { answers.size.toFloat() / questions.size.coerceAtLeast(1) },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
            )

            questions.forEachIndexed { idx, q ->
                Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("${idx + 1}. ${q.prompt}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        if (q.type == "mcq") {
                            val selected = (answers[q.id] as? Number)?.toInt() ?: -1
                            q.options.forEachIndexed { oIdx, opt ->
                                Surface(
                                    color = if (selected == oIdx) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            answers[q.id] = oIdx
                                            onAutoSave(attemptId, answers.toMap(), totalDurationSec - remainingSec)
                                        }
                                ) {
                                    Text(opt, modifier = Modifier.padding(12.dp))
                                }
                            }
                        } else {
                            OutlinedTextField(
                                value = answers[q.id]?.toString() ?: "",
                                onValueChange = { answers[q.id] = it },
                                label = { Text(if (isAr) "إجابتك المقالية" else "Your Essay Answer") },
                                minLines = 3,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            Button(
                onClick = {
                    if (!isSubmitting) {
                        isSubmitting = true
                        scope.launch {
                            val elapsed = (totalDurationSec - remainingSec).coerceAtLeast(1L)
                            val res = onSubmitExam(exam, attemptId, answers.toMap(), elapsed)
                            isSubmitting = false
                            res.onSuccess { submittedAttempt = it }.onFailure { errorMsg = it.localizedMessage }
                        }
                    }
                },
                enabled = !isSubmitting,
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("submit_exam_button")
            ) {
                Text(if (isAr) "تسليم الامتحان" else "Submit Exam")
            }
        } else {
            // Detailed Results & Review Incorrect Answers
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isAr) "النتيجة النهائية: ${result.score}%" else "Exam Result: ${result.score}%",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text("${result.correctCount} / ${result.totalQuestions} correct • ${result.elapsedSeconds}s")
                }
            }

            Text(if (isAr) "مراجعة الإجابات" else "Review Answers & Explanations", style = MaterialTheme.typography.titleLarge)
            questions.forEachIndexed { idx, q ->
                val isWrong = q.id in result.wrongQuestionIds
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isWrong) CoralAlert.copy(alpha = 0.12f) else EmeraldSuccess.copy(alpha = 0.12f)
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("${idx + 1}. ${q.prompt}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        if (q.type == "mcq" && q.options.isNotEmpty()) {
                            Text("Correct: ${q.options.getOrElse(q.correctIndex) { "" }}", color = EmeraldSuccess, fontWeight = FontWeight.SemiBold)
                        }
                        if (q.explanation.isNotBlank()) {
                            Text(q.explanation, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                Text(if (isAr) "العودة" else "Done")
            }
        }
    }
}

@Composable
fun MyMistakesScreen(
    mistakes: List<StudentMistake>,
    language: AppLanguage,
    onResolveMistake: (String) -> Unit,
    onBack: () -> Unit
) {
    val isAr = language.isArabic
    val activeMistakes = mistakes.filter { !it.resolved }
    val pickedMap = remember { mutableStateMapOf<String, Int>() }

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
                Column {
                    Text(
                        text = if (isAr) "أخطائي واختبرني مجدداً" else "My Mistakes & Test Me Again",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isAr) "${activeMistakes.size} سؤال بحاجة لمراجعة" else "${activeMistakes.size} unresolved questions",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        if (activeMistakes.isEmpty()) {
            item {
                Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldSuccess)
                        Text(if (isAr) "رائع! لا توجد أخطاء معلقة حالياً." else "Great work! You have zero unresolved mistakes.")
                    }
                }
            }
        } else {
            items(activeMistakes, key = { it.id }) { m ->
                Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = CoralAlert)
                            Text(m.subjectId.uppercase(), style = MaterialTheme.typography.labelLarge, color = CoralAlert)
                        }
                        Text(m.questionText, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        val picked = pickedMap[m.id]
                        m.options.forEachIndexed { oIdx, opt ->
                            val bg = when {
                                picked == null -> MaterialTheme.colorScheme.surfaceVariant
                                oIdx == m.correctIndex.toInt() -> EmeraldSuccess.copy(alpha = 0.22f)
                                oIdx == picked -> CoralAlert.copy(alpha = 0.22f)
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                            Surface(
                                color = bg,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth().clickable { pickedMap[m.id] = oIdx }
                            ) {
                                Text(opt, modifier = Modifier.padding(10.dp))
                            }
                        }
                        if (picked != null) {
                            Text(m.explanation, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                            if (picked == m.correctIndex.toInt()) {
                                Button(onClick = { onResolveMistake(m.id) }, modifier = Modifier.fillMaxWidth()) {
                                    Icon(Icons.Default.Refresh, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (isAr) "أتقنت هذا السؤال (+15 XP)" else "Mark Mastered (+15 XP)")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
