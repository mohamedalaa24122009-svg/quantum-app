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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.AppLanguage
import com.example.data.model.ChallengeRoom
import com.example.data.model.CurriculumSubject
import com.example.data.model.PublicProfile
import com.example.data.model.toParsedExamQuestion
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.QuantumCyan
import com.example.ui.theme.ScholarGold
import kotlinx.coroutines.delay

@Composable
fun ChallengesScreen(
    myProfile: PublicProfile,
    studentSubjects: List<CurriculumSubject>,
    waitingChallenges: List<ChallengeRoom>,
    myChallenges: List<ChallengeRoom>,
    leaderboardTop10: List<PublicProfile>,
    language: AppLanguage,
    onCreateChallenge: (String, String, String, Int, String, (ChallengeRoom) -> Unit) -> Unit,
    onJoinChallenge: (String, (ChallengeRoom) -> Unit) -> Unit,
    onAdvanceChallenge: (ChallengeRoom, Boolean?, Boolean) -> Unit,
    onOpenExamCenter: () -> Unit,
    onOpenMistakes: () -> Unit
) {
    val isAr = language.isArabic
    var joinCode by remember { mutableStateOf("") }
    var selectedSubject by remember(studentSubjects) { mutableStateOf(studentSubjects.firstOrNull()) }
    var difficulty by remember { mutableStateOf("medium") }
    var teamSize by remember { mutableIntStateOf(2) }
    var mode by remember { mutableStateOf("private") }
    var activeRoomId by remember { mutableStateOf<String?>(null) }

    val activeRoom = remember(activeRoomId, myChallenges, waitingChallenges) {
        (myChallenges + waitingChallenges).firstOrNull { it.id == activeRoomId }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Banner
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MidnightNavy)
            ) {
                Box(modifier = Modifier.fillMaxWidth().height(155.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.img_challenge_arena),
                        contentDescription = "Challenges Arena",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                    Box(
                        modifier = Modifier.matchParentSize().background(
                            Brush.verticalGradient(listOf(Color(0x550A142D), Color(0xEE0A142D)))
                        )
                    )
                    Column(
                        modifier = Modifier.align(Alignment.BottomStart).padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (isAr) "ساحة التحديات والامتحانات" else "Quantum Challenge Arena",
                            style = MaterialTheme.typography.headlineSmall,
                            color = QuantumCyan,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isAr) "فرق 2v2 إلى 5v5 • رموز QTM- • عملات افتراضية مجانية" else "2v2 to 5v5 Teams • QTM- Rooms • 10/20/30 Reward Coins",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // Exam Center & Mistakes Quick Actions
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onOpenExamCenter,
                    modifier = Modifier.weight(1f).testTag("open_exam_center_btn")
                ) {
                    Icon(Icons.Default.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (isAr) "الامتحانات" else "Exam Center")
                }
                OutlinedButton(
                    onClick = onOpenMistakes,
                    modifier = Modifier.weight(1f).testTag("open_mistakes_btn")
                ) {
                    Text(if (isAr) "أخطائي" else "My Mistakes")
                }
            }
        }

        // Active Challenge Room View
        if (activeRoom != null) {
            item {
                ActiveChallengeArenaCard(
                    room = activeRoom,
                    myUid = myProfile.userId,
                    isAr = isAr,
                    onStart = { onAdvanceChallenge(activeRoom, null, false) },
                    onAnswer = { correct -> onAdvanceChallenge(activeRoom, correct, false) },
                    onFinish = { onAdvanceChallenge(activeRoom, null, true) },
                    onClose = { activeRoomId = null }
                )
            }
        }

        // Create Challenge Room
        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isAr) "إنشاء تحدي جماعي" else "Create Group Challenge",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(studentSubjects, key = { it.id }) { sub ->
                            FilterChip(
                                selected = selectedSubject?.id == sub.id,
                                onClick = { selectedSubject = sub },
                                label = { Text(if (isAr) sub.nameAr else sub.nameEn) }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("easy" to "10⚡", "medium" to "20⚡", "hard" to "30⚡").forEach { (d, coins) ->
                            FilterChip(
                                selected = difficulty == d,
                                onClick = { difficulty = d },
                                label = { Text("${d.uppercase()} ($coins)") }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        (2..5).forEach { sz ->
                            FilterChip(
                                selected = teamSize == sz,
                                onClick = { teamSize = sz },
                                label = { Text("${sz}v${sz}") }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = mode == "private",
                            onClick = { mode = "private" },
                            label = { Text(if (isAr) "غرفة خاصة QTM-" else "Private QTM- Code") }
                        )
                        FilterChip(
                            selected = mode == "random",
                            onClick = { mode = "random" },
                            label = { Text(if (isAr) "فرق عشوائية" else "Random Teams") }
                        )
                    }
                    Button(
                        onClick = {
                            val sub = selectedSubject
                            onCreateChallenge(
                                sub?.id ?: "arabic",
                                if (isAr) (sub?.nameAr ?: "اللغة العربية") else (sub?.nameEn ?: "Arabic"),
                                difficulty,
                                teamSize,
                                mode
                            ) { created -> activeRoomId = created.id }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("create_challenge_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (isAr) "إنشاء غرفة التحدي" else "Launch Challenge Room")
                    }
                }
            }
        }

        // Join by Room Code QTM-
        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isAr) "انضم برمز الغرفة (QTM-)" else "Join Challenge by QTM- Code",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = joinCode,
                            onValueChange = { joinCode = it.uppercase() },
                            placeholder = { Text("QTM-XXXX") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                if (joinCode.isNotBlank()) {
                                    onJoinChallenge(joinCode) { room -> activeRoomId = room.id }
                                }
                            }
                        ) {
                            Text(if (isAr) "انضمام" else "Join")
                        }
                    }
                }
            }
        }

        // Open Rooms
        if (waitingChallenges.isNotEmpty() || myChallenges.isNotEmpty()) {
            item {
                Text(
                    text = if (isAr) "الغرف النشطة والمتاحة" else "Active & Open Rooms",
                    style = MaterialTheme.typography.titleLarge
                )
            }
            items((myChallenges + waitingChallenges).distinctBy { it.id }, key = { it.id }) { room ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().clickable {
                        if (myProfile.userId in room.participantUids) activeRoomId = room.id
                        else onJoinChallenge(room.roomCode) { activeRoomId = it.id }
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${room.roomCode} • ${room.subjectName}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${room.teamSize}v${room.teamSize} • ${room.difficulty.uppercase()} • ${room.participantUids.size} players • ${room.status}")
                        }
                        AssistChip(
                            onClick = {},
                            label = { Text("+${room.rewardCoins}⚡") }
                        )
                    }
                }
            }
        }

        // Weekly Top 10 Leaderboard
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = ScholarGold)
                Text(
                    text = if (isAr) "لوحة المتصدرين الأسبوعية (أفضل 10)" else "Weekly Top 10 Leaderboard",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        itemsIndexed(leaderboardTop10, key = { _, p -> p.userId }) { index, student ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (student.userId == myProfile.userId) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("#${index + 1}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ScholarGold)
                        Column {
                            Text(student.fullName, style = MaterialTheme.typography.titleMedium)
                            Text("${student.quantumId} • ${student.completedExamsCount} exams • ${student.completedLessonsCount} lessons", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Text("${student.xp} XP", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ActiveChallengeArenaCard(
    room: ChallengeRoom,
    myUid: String,
    isAr: Boolean,
    onStart: () -> Unit,
    onAnswer: (Boolean) -> Unit,
    onFinish: () -> Unit,
    onClose: () -> Unit
) {
    var timerSec by remember(room.id, room.currentQuestionIndex, room.status) { mutableIntStateOf(30) }
    LaunchedEffect(room.id, room.currentQuestionIndex, room.status) {
        if (room.status == "active") {
            while (timerSec > 0) {
                delay(1000L)
                timerSec--
            }
        }
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("${room.roomCode} • ${room.subjectName}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                OutlinedButton(onClick = onClose) { Text(if (isAr) "إغلاق" else "Close") }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Team A: ${room.teamAScore}", style = MaterialTheme.typography.titleMedium, color = EmeraldSuccess)
                Text("${room.status.uppercase()} • ${room.participantUids.size}P", style = MaterialTheme.typography.labelLarge)
                Text("Team B: ${room.teamBScore}", style = MaterialTheme.typography.titleMedium, color = ScholarGold)
            }

            when (room.status) {
                "waiting" -> {
                    Text(if (isAr) "شارك الرمز ${room.roomCode} مع أصدقائك أو ابدأ الآن!" else "Share room code ${room.roomCode} or start match now!")
                    if (room.hostUid == myUid) {
                        Button(onClick = onStart, modifier = Modifier.fillMaxWidth()) {
                            Text(if (isAr) "بدء التحدي" else "Start Challenge")
                        }
                    }
                }
                "active" -> {
                    val idx = room.currentQuestionIndex.toInt().coerceIn(0, (room.questions.size - 1).coerceAtLeast(0))
                    val qMap = room.questions.getOrNull(idx)
                    if (qMap != null) {
                        val q = qMap.toParsedExamQuestion(idx)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.Timer, contentDescription = null)
                            Text("Q${idx + 1}/${room.questions.size} • ${timerSec}s", style = MaterialTheme.typography.titleMedium)
                        }
                        Text(q.prompt, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        q.options.forEachIndexed { oIdx, opt ->
                            Button(
                                onClick = { onAnswer(oIdx == q.correctIndex) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(opt)
                            }
                        }
                    } else {
                        Button(onClick = onFinish, modifier = Modifier.fillMaxWidth()) {
                            Text(if (isAr) "إنهاء واستلام الجائزة" else "Finish & Claim Rewards")
                        }
                    }
                }
                "finished" -> {
                    Text(
                        text = if (isAr) "انتهى التحدي! المكافأة: +${room.rewardCoins} عملة و +35 XP"
                        else "Challenge Finished! Reward: +${room.rewardCoins} Coins & +35 XP",
                        style = MaterialTheme.typography.titleMedium,
                        color = EmeraldSuccess,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
