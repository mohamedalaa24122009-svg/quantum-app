package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.AppLanguage
import com.example.data.model.AiConversation
import com.example.data.model.CurriculumSubject
import com.example.data.model.PublicProfile
import com.example.data.model.UiState
import com.example.data.repository.AiProviderDescriptor
import com.example.data.repository.GeneratedQuizQuestion
import com.example.data.repository.QuantumAiMode
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.QuantumCyan
import com.example.ui.theme.ScholarGold

@Composable
fun AiScreen(
    profile: PublicProfile,
    studentSubjects: List<CurriculumSubject>,
    providers: List<AiProviderDescriptor>,
    aiUiState: UiState<String>,
    streamingText: String,
    generatedQuiz: List<GeneratedQuizQuestion>,
    conversations: List<AiConversation>,
    language: AppLanguage,
    onAskAi: (QuantumAiMode, String, String, String, String, Bitmap?) -> Unit
) {
    val isAr = language.isArabic
    val context = LocalContext.current
    var selectedMode by remember { mutableStateOf(QuantumAiMode.EXPLAIN) }
    var selectedSubject by remember(studentSubjects) { mutableStateOf(studentSubjects.firstOrNull()) }
    var promptText by remember { mutableStateOf("") }
    var attachedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var showHistory by remember { mutableStateOf(false) }
    val selectedQuizAnswers = remember(generatedQuiz) { mutableStateMapOf<Int, Int>() }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                val bmp = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    val src = ImageDecoder.createSource(context.contentResolver, uri)
                    ImageDecoder.decodeBitmap(src) { decoder, info, _ ->
                        val maxDim = 1024
                        val ratio = maxOf(info.size.width, info.size.height).toFloat() / maxDim
                        if (ratio > 1f) {
                            decoder.setTargetSize(
                                (info.size.width / ratio).toInt().coerceAtLeast(1),
                                (info.size.height / ratio).toInt().coerceAtLeast(1)
                            )
                        }
                    }
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                }
                attachedBitmap = bmp
            } catch (_: Exception) {}
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header Card
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MidnightNavy)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_ai_core),
                        contentDescription = "Quantum AI Core",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(64.dp).clip(CircleShape)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isAr) "مساعد كوانتم الذكي" else "Quantum AI Tutor",
                            style = MaterialTheme.typography.headlineSmall,
                            color = QuantumCyan,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${providers.firstOrNull()?.displayName ?: "Gemini"} • RAG Curriculum",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = ScholarGold, modifier = Modifier.size(16.dp))
                            Text(
                                text = if (isAr) "رصيدك: ${profile.coins} عملة" else "Balance: ${profile.coins} Coins",
                                style = MaterialTheme.typography.labelLarge,
                                color = ScholarGold
                            )
                        }
                    }
                    IconButton(onClick = { showHistory = !showHistory }) {
                        Icon(Icons.Default.History, contentDescription = "AI History", tint = Color.White)
                    }
                }
            }
        }

        // Mode Chips (All 7 Modes)
        item {
            Text(
                text = if (isAr) "اختر وضع المساعدة" else "Select AI Mode",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(QuantumAiMode.entries, key = { it.id }) { mode ->
                    val label = buildString {
                        append(if (isAr) mode.titleAr else mode.titleEn)
                        if (mode.coinCost > 0) append(" (${mode.coinCost}⚡)")
                    }
                    FilterChip(
                        selected = selectedMode == mode,
                        onClick = { selectedMode = mode },
                        label = { Text(label) }
                    )
                }
            }
        }

        // Subject Context Chips (RAG grounding)
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(studentSubjects, key = { it.id }) { sub ->
                    FilterChip(
                        selected = selectedSubject?.id == sub.id,
                        onClick = { selectedSubject = sub },
                        label = { Text(if (isAr) sub.nameAr else sub.nameEn) }
                    )
                }
            }
        }

        // Prompt Box + Photo Attachment
        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = promptText,
                        onValueChange = { promptText = it },
                        label = {
                            Text(
                                if (isAr) "اكتب سؤالك أو الموضوع المطلوب..."
                                else "Ask a question, paste a problem, or request a study plan..."
                            )
                        },
                        minLines = 2,
                        maxLines = 5,
                        modifier = Modifier.fillMaxWidth().testTag("ai_prompt_input")
                    )

                    if (attachedBitmap != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Image(
                                bitmap = attachedBitmap!!.asImageBitmap(),
                                contentDescription = "Attached study image",
                                modifier = Modifier.size(56.dp).clip(RoundedCornerShape(10.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Text(if (isAr) "تم إرفاق صورة للتحليل" else "Image attached for AI vision", modifier = Modifier.weight(1f))
                            IconButton(onClick = { attachedBitmap = null }) {
                                Icon(Icons.Default.Close, contentDescription = "Remove attachment")
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        ) {
                            Icon(Icons.Default.AttachFile, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isAr) "إرفاق صورة" else "Attach Photo")
                        }

                        Button(
                            onClick = {
                                val sub = selectedSubject
                                val subId = sub?.id ?: "arabic"
                                val subName = if (isAr) (sub?.nameAr ?: "المادة") else (sub?.nameEn ?: "Subject")
                                val effectivePrompt = promptText.ifBlank {
                                    when (selectedMode) {
                                        QuantumAiMode.REVIEW_MISTAKES -> "Review my recent mistakes in $subName and explain how to avoid them."
                                        QuantumAiMode.ANALYZE_PROGRESS -> "Analyze my current study progress, XP, and exam readiness."
                                        QuantumAiMode.STUDY_PLAN -> "Build a 7-day revision plan for $subName."
                                        else -> "Explain the key concepts of $subName."
                                    }
                                }
                                onAskAi(
                                    selectedMode,
                                    subId,
                                    subName,
                                    effectivePrompt,
                                    providers.firstOrNull()?.id ?: "firebase_gemini",
                                    attachedBitmap
                                )
                            },
                            enabled = aiUiState !is UiState.Loading,
                            modifier = Modifier.testTag("ai_send_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isAr) "إرسال" else "Ask Quantum AI")
                        }
                    }
                }
            }
        }

        // AI Response Display
        item {
            when (aiUiState) {
                is UiState.Loading -> {
                    Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp))
                            Text(if (isAr) "جاري التحليل من المنهج..." else "Quantum AI is analyzing your curriculum...")
                        }
                    }
                }
                is UiState.Error -> {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = aiUiState.message,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
                is UiState.Success -> {
                    if (generatedQuiz.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = if (isAr) "اختبار تفاعلي مولّد بالذكاء الاصطناعي" else "AI-Generated Practice Quiz",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            generatedQuiz.forEachIndexed { qIdx, q ->
                                Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text("${qIdx + 1}. ${q.prompt}", style = MaterialTheme.typography.titleMedium)
                                        val picked = selectedQuizAnswers[qIdx]
                                        q.options.forEachIndexed { oIdx, opt ->
                                            val bg = when {
                                                picked == null -> MaterialTheme.colorScheme.surfaceVariant
                                                oIdx == q.correctIndex -> EmeraldSuccess.copy(alpha = 0.22f)
                                                oIdx == picked -> Color(0xFFEF4444).copy(alpha = 0.22f)
                                                else -> MaterialTheme.colorScheme.surfaceVariant
                                            }
                                            Surface(
                                                color = bg,
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable { selectedQuizAnswers[qIdx] = oIdx }
                                            ) {
                                                Text(opt, modifier = Modifier.padding(10.dp))
                                            }
                                        }
                                        if (picked != null && q.explanation.isNotBlank()) {
                                            Text(
                                                text = q.explanation,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else if (streamingText.isNotBlank()) {
                        Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Text(
                                        text = if (isAr) "إجابة كوانتم AI" else "Quantum AI Response",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(text = streamingText, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                }
            }
        }

        // Conversation History
        if (showHistory && conversations.isNotEmpty()) {
            item {
                Text(
                    text = if (isAr) "سجل المحادثات" else "Conversation History",
                    style = MaterialTheme.typography.titleLarge
                )
            }
            items(conversations, key = { it.id }) { conv ->
                Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        AssistChip(onClick = {}, label = { Text("${conv.mode.uppercase()} • ${conv.subjectId}") })
                        Text(conv.lastPrompt, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(conv.lastResponse, style = MaterialTheme.typography.bodyMedium, maxLines = 4, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}
