package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.core.AppLanguage
import com.example.data.model.DailyActivityPoint
import com.example.data.model.StudentAnalyticsSummary
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.IndigoAccent
import com.example.ui.theme.QuantumCyan
import com.example.ui.theme.ScholarGold

@Composable
fun StudentAnalyticsModule(
    analytics: StudentAnalyticsSummary,
    language: AppLanguage,
    onOpenLibrary: () -> Unit,
    onOpenExamCenter: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isAr = language.isArabic
    var selectedSubjectFilter by remember { mutableStateOf("all") }
    var showAllUnits by remember { mutableStateOf(false) }

    val filteredUnits = remember(analytics.unitProgressList, selectedSubjectFilter) {
        if (selectedSubjectFilter == "all") analytics.unitProgressList
        else analytics.unitProgressList.filter { it.subjectId == selectedSubjectFilter }
    }
    val visibleUnits = remember(filteredUnits, showAllUnits) {
        if (showAllUnits || selectedSubjectFilter != "all") filteredUnits else filteredUnits.take(4)
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("student_analytics_module")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Module Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Analytics,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column {
                        Text(
                            text = if (isAr) "تحليلات التقدم الأكاديمي" else "Academic Progress Analytics",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isAr) {
                                "${analytics.completedUnitsCount} من ${analytics.totalUnitsCount} وحدة مكتملة • متوسط الامتحانات ${analytics.averageExamScore}%"
                            } else {
                                "${analytics.completedUnitsCount} of ${analytics.totalUnitsCount} units mastered • Avg exam ${analytics.averageExamScore}%"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 3 Circular Progress Charts: Daily Streak, XP Accumulation, Unit Completion
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CircularMetricCard(
                    title = if (isAr) "سلسلة الدراسة" else "Daily Streak",
                    centerText = "${analytics.streakDays}d",
                    subtitle = if (isAr) "الهدف ${analytics.streakMilestoneTarget} أيام" else "Goal ${analytics.streakMilestoneTarget}d",
                    progress = analytics.streakMilestoneFraction,
                    accentColor = CoralAlert,
                    icon = Icons.Default.LocalFireDepartment,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("analytics_streak_ring")
                )
                CircularMetricCard(
                    title = if (isAr) "تراكم XP" else "XP Growth",
                    centerText = "Lv.${analytics.currentLevel}",
                    subtitle = "${analytics.xpIntoLevel}/${analytics.xpPerLevel} XP",
                    progress = analytics.levelProgressFraction,
                    accentColor = QuantumCyan,
                    icon = Icons.Default.Star,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("analytics_xp_ring")
                )
                CircularMetricCard(
                    title = if (isAr) "إنجاز الوحدات" else "Curriculum",
                    centerText = "${analytics.overallUnitCompletionPercent}%",
                    subtitle = if (isAr) "${analytics.completedUnitsCount}/${analytics.totalUnitsCount} وحدة" else "${analytics.completedUnitsCount}/${analytics.totalUnitsCount} units",
                    progress = analytics.overallUnitCompletionFraction,
                    accentColor = EmeraldSuccess,
                    icon = Icons.Default.MenuBook,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("analytics_curriculum_ring")
                )
            }

            // XP Level + Daily Study Goal + Exam Mastery Progress Bars
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LabeledProgressBar(
                        label = if (isAr) "التقدم نحو المستوى ${analytics.currentLevel + 1}" else "XP to Level ${analytics.currentLevel + 1}",
                        valueLabel = "${analytics.xpIntoLevel} / ${analytics.xpPerLevel} XP (${analytics.totalXp} total)",
                        progress = analytics.levelProgressFraction,
                        color = QuantumCyan
                    )
                    LabeledProgressBar(
                        label = if (isAr) "وقت خطة اليوم" else "Today's Study Minutes",
                        valueLabel = if (analytics.dailyTargetMinutes > 0L) {
                            "${analytics.dailyCompletedMinutes} / ${analytics.dailyTargetMinutes} min"
                        } else {
                            if (isAr) "أضف جلسة دراسة" else "No plan targets today"
                        },
                        progress = analytics.dailyMinutesFraction,
                        color = ScholarGold
                    )
                    LabeledProgressBar(
                        label = if (isAr) "إتقان الأخطاء والاختبارات" else "Exams & Mistake Mastery",
                        valueLabel = if (analytics.totalMistakesCount > 0) {
                            "${analytics.resolvedMistakesCount}/${analytics.totalMistakesCount} resolved • ${analytics.averageExamScore}% avg"
                        } else {
                            if (analytics.submittedExamsCount > 0) "${analytics.averageExamScore}% avg (${analytics.submittedExamsCount} exams)"
                            else if (isAr) "جاهز لأول اختبار" else "Ready for first exam"
                        },
                        progress = if (analytics.submittedExamsCount > 0) {
                            ((analytics.averageExamScore / 100f) * 0.6f + analytics.mistakeMasteryFraction * 0.4f).coerceIn(0f, 1f)
                        } else analytics.mistakeMasteryFraction,
                        color = IndigoAccent,
                        modifier = Modifier.clickable { onOpenExamCenter() }
                    )
                }
            }

            // 7-Day Activity & XP Accumulation Bar Chart
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.AutoGraph, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Text(
                            text = if (isAr) "النشاط الأسبوعي وتراكم النقاط (آخر 7 أيام)" else "7-Day Study & XP Cadence",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = if (isAr) "${analytics.weeklyActivity.sumOf { it.minutesStudied }} د" else "${analytics.weeklyActivity.sumOf { it.minutesStudied }} min",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                WeeklyActivityBarChart(
                    points = analytics.weeklyActivity,
                    isAr = isAr,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("analytics_weekly_bar_chart")
                )
            }

            // Academic Units Completion Section with Subject Filter Chips
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isAr) "نسب إنجاز الوحدات الدراسية" else "Academic Units Completion",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (filteredUnits.size > 4 && selectedSubjectFilter == "all") {
                        TextButton(
                            onClick = { showAllUnits = !showAllUnits },
                            modifier = Modifier.testTag("toggle_all_units_button")
                        ) {
                            Text(
                                if (showAllUnits) (if (isAr) "عرض أقل" else "Show Less")
                                else (if (isAr) "عرض الكل (${filteredUnits.size})" else "View All (${filteredUnits.size})")
                            )
                        }
                    }
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedSubjectFilter == "all",
                            onClick = { selectedSubjectFilter = "all" },
                            label = { Text(if (isAr) "كل المواد" else "All Subjects") }
                        )
                    }
                    items(analytics.subjectSummaries, key = { it.subjectId }) { sub ->
                        FilterChip(
                            selected = selectedSubjectFilter == sub.subjectId,
                            onClick = { selectedSubjectFilter = sub.subjectId },
                            label = {
                                Text(
                                    text = "${if (isAr) sub.subjectNameAr else sub.subjectNameEn} (${sub.completionPercent}%)",
                                    maxLines = 1
                                )
                            }
                        )
                    }
                }

                if (visibleUnits.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (isAr) "اختر مسارك أو ابدأ بمشاهدة الدروس لتتبع وحداتك الدراسية." else "Start a lesson or book in your Library to track unit mastery.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                } else {
                    visibleUnits.forEach { unit ->
                        val animatedUnitProgress by animateFloatAsState(
                            targetValue = unit.completionFraction,
                            animationSpec = tween(durationMillis = 650),
                            label = "unit_progress_${unit.subjectId}_${unit.unitIndex}"
                        )
                        val barColor = when {
                            unit.completionPercent >= 99 -> EmeraldSuccess
                            unit.completionPercent >= 40 -> QuantumCyan
                            else -> MaterialTheme.colorScheme.primary
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenLibrary() }
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isAr) unit.subjectNameAr else unit.subjectNameEn,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = unit.unitTitle,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (unit.completionPercent >= 99) {
                                            Icon(
                                                Icons.Default.CheckCircle,
                                                contentDescription = null,
                                                tint = EmeraldSuccess,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Text(
                                            text = "${unit.completionPercent}%",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = barColor
                                        )
                                    }
                                }
                                LinearProgressIndicator(
                                    progress = { animatedUnitProgress },
                                    color = barColor,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CircularMetricCard(
    title: String,
    centerText: String,
    subtitle: String,
    progress: Float,
    accentColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    ringSize: Dp = 74.dp
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 750),
        label = "circular_metric_$title"
    )
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier.size(ringSize),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(ringSize)) {
                    val strokeWidth = 7.dp.toPx()
                    val diameter = size.minDimension - strokeWidth
                    val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
                    val arcSize = Size(diameter, diameter)

                    drawArc(
                        color = trackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    if (animatedProgress > 0f) {
                        drawArc(
                            color = accentColor,
                            startAngle = -90f,
                            sweepAngle = 360f * animatedProgress,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = centerText,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun LabeledProgressBar(
    label: String,
    valueLabel: String,
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 650),
        label = "bar_$label"
    )
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        LinearProgressIndicator(
            progress = { animated },
            color = color,
            trackColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
        )
    }
}

@Composable
private fun WeeklyActivityBarChart(
    points: List<DailyActivityPoint>,
    isAr: Boolean,
    modifier: Modifier = Modifier
) {
    val maxVal = remember(points) {
        points.maxOfOrNull { maxOf(it.minutesStudied, it.xpEstimated) }?.coerceAtLeast(30L) ?: 30L
    }
    val primaryColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (points.isEmpty() || points.all { it.minutesStudied == 0L && it.xpEstimated == 0L }) {
                Text(
                    text = if (isAr) {
                        "أكمل جلسة دراسة أو درس فيديو أو امتحان ليظهر مخطط النشاط الأسبوعي هنا."
                    } else {
                        "Complete a study task, video, reading, or exam to populate your 7-day cadence."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                points.forEach { pt ->
                    val scoreVal = maxOf(pt.minutesStudied, pt.xpEstimated)
                    val targetRatio = (scoreVal.toFloat() / maxVal).coerceIn(0f, 1f)
                    val animatedHeightRatio by animateFloatAsState(
                        targetValue = targetRatio,
                        animationSpec = tween(durationMillis = 650),
                        label = "day_${pt.dateKey}"
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (pt.xpEstimated > 0L) {
                            Text(
                                text = "+${pt.xpEstimated}",
                                style = MaterialTheme.typography.labelSmall,
                                color = primaryColor,
                                maxLines = 1
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Canvas(
                            modifier = Modifier
                                .width(18.dp)
                                .height(54.dp)
                        ) {
                            val corner = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                            drawRoundRect(
                                color = trackColor,
                                topLeft = Offset.Zero,
                                size = size,
                                cornerRadius = corner
                            )
                            if (animatedHeightRatio > 0f) {
                                val barH = (size.height * animatedHeightRatio).coerceAtLeast(6.dp.toPx())
                                drawRoundRect(
                                    brush = Brush.verticalGradient(listOf(QuantumCyan, primaryColor)),
                                    topLeft = Offset(0f, size.height - barH),
                                    size = Size(size.width, barH),
                                    cornerRadius = corner
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (isAr) pt.dayLabelAr else pt.dayLabelEn,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
