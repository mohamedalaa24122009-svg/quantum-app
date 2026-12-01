package com.example.data.model

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class DailyActivityPoint(
    val dateKey: String,
    val dayLabelEn: String,
    val dayLabelAr: String,
    val minutesStudied: Long,
    val completedActions: Int,
    val xpEstimated: Long
)

data class UnitCompletionProgress(
    val subjectId: String,
    val subjectNameEn: String,
    val subjectNameAr: String,
    val unitTitle: String,
    val unitIndex: Int,
    val totalItems: Int,
    val completedItems: Int,
    val completionFraction: Float
) {
    val completionPercent: Int
        get() = (completionFraction * 100f).toInt().coerceIn(0, 100)
}

data class SubjectCompletionSummary(
    val subjectId: String,
    val subjectNameEn: String,
    val subjectNameAr: String,
    val completionFraction: Float,
    val completedUnitsCount: Int,
    val totalUnitsCount: Int
) {
    val completionPercent: Int
        get() = (completionFraction * 100f).toInt().coerceIn(0, 100)
}

data class StudentAnalyticsSummary(
    val streakDays: Long = 0L,
    val streakMilestoneTarget: Long = 7L,
    val streakMilestoneFraction: Float = 0f,
    val totalXp: Long = 0L,
    val currentLevel: Long = 1L,
    val xpIntoLevel: Long = 0L,
    val xpPerLevel: Long = 200L,
    val levelProgressFraction: Float = 0f,
    val dailyTargetMinutes: Long = 0L,
    val dailyCompletedMinutes: Long = 0L,
    val dailyMinutesFraction: Float = 0f,
    val overallUnitCompletionFraction: Float = 0f,
    val overallUnitCompletionPercent: Int = 0,
    val completedUnitsCount: Int = 0,
    val totalUnitsCount: Int = 0,
    val averageExamScore: Int = 0,
    val submittedExamsCount: Int = 0,
    val mistakeMasteryFraction: Float = 1f,
    val resolvedMistakesCount: Int = 0,
    val totalMistakesCount: Int = 0,
    val weeklyActivity: List<DailyActivityPoint> = emptyList(),
    val subjectSummaries: List<SubjectCompletionSummary> = emptyList(),
    val unitProgressList: List<UnitCompletionProgress> = emptyList()
)

object QuantumAnalyticsAggregator {

    private const val XP_PER_LEVEL = 200L

    fun aggregate(
        profile: PublicProfile?,
        subjects: List<CurriculumSubject>,
        publishedContent: List<ContentItem>,
        videoProgress: List<VideoProgress>,
        readingProgress: List<ReadingProgress>,
        examAttempts: List<ExamAttempt>,
        studyPlan: List<StudyPlanItem>,
        mistakes: List<StudentMistake>,
        nowMillis: Long = System.currentTimeMillis()
    ): StudentAnalyticsSummary {
        val xp = (profile?.xp ?: 0L).coerceAtLeast(0L)
        val level = (xp / XP_PER_LEVEL) + 1L
        val xpIntoLevel = xp % XP_PER_LEVEL
        val levelFraction = (xpIntoLevel.toFloat() / XP_PER_LEVEL).coerceIn(0f, 1f)

        val streakDays = (profile?.streakDays ?: 0L).coerceAtLeast(0L)
        val milestoneTarget = when {
            streakDays < 7L -> 7L
            streakDays < 14L -> 14L
            streakDays < 30L -> 30L
            else -> ((streakDays / 30L) + 1L) * 30L
        }
        val streakFraction = (streakDays.toFloat() / milestoneTarget.coerceAtLeast(1L)).coerceIn(0f, 1f)

        val dailyTarget = studyPlan.sumOf { it.targetMinutes.coerceAtLeast(0L) }
        val dailyCompleted = studyPlan.sumOf {
            if (it.completed) it.targetMinutes.coerceAtLeast(it.completedMinutes) else it.completedMinutes
        }
        val dailyMinutesFraction = if (dailyTarget > 0L) {
            (dailyCompleted.toFloat() / dailyTarget).coerceIn(0f, 1f)
        } else 0f

        val videoMap = videoProgress.associateBy { it.contentId }
        val readingMap = readingProgress.associateBy { it.contentId }
        val submittedAttempts = examAttempts.filter { it.status == "submitted" }

        val unitRows = mutableListOf<UnitCompletionProgress>()
        val subjectSummaries = mutableListOf<SubjectCompletionSummary>()

        subjects.forEach { subject ->
            val units = subject.units.ifEmpty {
                listOf(subject.nameEn)
            }
            val subjectContent = publishedContent.filter { it.subjectId == subject.id }
            val subjectExams = submittedAttempts.filter { it.subjectId == subject.id }
            val subjectPlansCompleted = studyPlan.count { it.subjectId == subject.id && it.completed }
            val subjectBestExamRatio = subjectExams.maxOfOrNull { (it.score.toFloat() / 100f).coerceIn(0f, 1f) } ?: 0f

            val subjectUnitFractions = mutableListOf<Float>()

            units.forEachIndexed { idx, unitTitle ->
                val directUnitItems = subjectContent.filter { item ->
                    item.unitTitle.equals(unitTitle, ignoreCase = true) ||
                        (item.unitTitle.isNotBlank() && (
                            unitTitle.contains(item.unitTitle, ignoreCase = true) ||
                                item.unitTitle.contains(unitTitle, ignoreCase = true)
                            ))
                }

                if (directUnitItems.isNotEmpty()) {
                    var sumItemFractions = 0f
                    var completedCount = 0
                    directUnitItems.forEach { item ->
                        val frac = itemCompletionFraction(item, videoMap[item.id], readingMap[item.id])
                        sumItemFractions += frac
                        if (frac >= 0.99f) completedCount++
                    }
                    // Include small bonus if the student also completed an exam or study task in this subject
                    val avgItemFrac = (sumItemFractions / directUnitItems.size).coerceIn(0f, 1f)
                    val blendedFrac = if (avgItemFrac < 1f && (subjectBestExamRatio > 0f || subjectPlansCompleted > 0)) {
                        (avgItemFrac * 0.85f + subjectBestExamRatio * 0.15f).coerceIn(avgItemFrac, 1f)
                    } else avgItemFrac

                    subjectUnitFractions += blendedFrac
                    unitRows += UnitCompletionProgress(
                        subjectId = subject.id,
                        subjectNameEn = subject.nameEn,
                        subjectNameAr = subject.nameAr,
                        unitTitle = unitTitle,
                        unitIndex = idx + 1,
                        totalItems = directUnitItems.size,
                        completedItems = completedCount,
                        completionFraction = blendedFrac
                    )
                } else {
                    // Derive progress for units whose lessons haven't been published yet from subject study tasks & exams
                    val derivedFromSubject = when {
                        subjectExams.isNotEmpty() && idx == 0 -> (subjectBestExamRatio * 0.8f).coerceIn(0f, 1f)
                        subjectPlansCompleted > idx -> 0.5f
                        else -> 0f
                    }
                    subjectUnitFractions += derivedFromSubject
                    unitRows += UnitCompletionProgress(
                        subjectId = subject.id,
                        subjectNameEn = subject.nameEn,
                        subjectNameAr = subject.nameAr,
                        unitTitle = unitTitle,
                        unitIndex = idx + 1,
                        totalItems = 1,
                        completedItems = if (derivedFromSubject >= 0.99f) 1 else 0,
                        completionFraction = derivedFromSubject
                    )
                }
            }

            val subjectAvg = if (subjectUnitFractions.isEmpty()) 0f else subjectUnitFractions.average().toFloat().coerceIn(0f, 1f)
            val completedUnitsInSubj = subjectUnitFractions.count { it >= 0.99f }
            subjectSummaries += SubjectCompletionSummary(
                subjectId = subject.id,
                subjectNameEn = subject.nameEn,
                subjectNameAr = subject.nameAr,
                completionFraction = subjectAvg,
                completedUnitsCount = completedUnitsInSubj,
                totalUnitsCount = units.size
            )
        }

        val overallFraction = if (unitRows.isEmpty()) 0f else unitRows.map { it.completionFraction }.average().toFloat().coerceIn(0f, 1f)
        val completedUnits = unitRows.count { it.completionFraction >= 0.99f }

        val avgScore = if (submittedAttempts.isEmpty()) 0 else submittedAttempts.map { it.score }.average().toInt().coerceIn(0, 100)
        val resolvedMistakes = mistakes.count { it.resolved }
        val mistakeMastery = if (mistakes.isEmpty()) 1f else (resolvedMistakes.toFloat() / mistakes.size).coerceIn(0f, 1f)

        val weeklyPoints = buildWeeklyActivity(
            studyPlan = studyPlan,
            videoProgress = videoProgress,
            readingProgress = readingProgress,
            examAttempts = submittedAttempts,
            nowMillis = nowMillis
        )

        return StudentAnalyticsSummary(
            streakDays = streakDays,
            streakMilestoneTarget = milestoneTarget,
            streakMilestoneFraction = streakFraction,
            totalXp = xp,
            currentLevel = level,
            xpIntoLevel = xpIntoLevel,
            xpPerLevel = XP_PER_LEVEL,
            levelProgressFraction = levelFraction,
            dailyTargetMinutes = dailyTarget,
            dailyCompletedMinutes = dailyCompleted,
            dailyMinutesFraction = dailyMinutesFraction,
            overallUnitCompletionFraction = overallFraction,
            overallUnitCompletionPercent = (overallFraction * 100f).toInt().coerceIn(0, 100),
            completedUnitsCount = completedUnits,
            totalUnitsCount = unitRows.size,
            averageExamScore = avgScore,
            submittedExamsCount = submittedAttempts.size,
            mistakeMasteryFraction = mistakeMastery,
            resolvedMistakesCount = resolvedMistakes,
            totalMistakesCount = mistakes.size,
            weeklyActivity = weeklyPoints,
            subjectSummaries = subjectSummaries,
            unitProgressList = unitRows
        )
    }

    private fun itemCompletionFraction(
        item: ContentItem,
        video: VideoProgress?,
        reading: ReadingProgress?
    ): Float {
        return if (item.contentType == "video") {
            when {
                video == null -> 0f
                video.completed -> 1f
                video.durationMs > 0L -> (video.positionMs.toFloat() / video.durationMs).coerceIn(0f, 0.98f)
                else -> 0f
            }
        } else {
            when {
                reading == null -> 0f
                reading.totalPages > 0L -> {
                    val ratio = reading.currentPage.toFloat() / reading.totalPages
                    if (reading.currentPage >= reading.totalPages) 1f else ratio.coerceIn(0f, 0.98f)
                }
                else -> 0f
            }
        }
    }

    private fun buildWeeklyActivity(
        studyPlan: List<StudyPlanItem>,
        videoProgress: List<VideoProgress>,
        readingProgress: List<ReadingProgress>,
        examAttempts: List<ExamAttempt>,
        nowMillis: Long
    ): List<DailyActivityPoint> {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val dayEnFormat = SimpleDateFormat("EEE", Locale.ENGLISH)
        val dayArFormat = SimpleDateFormat("EEE", Locale("ar", "EG"))

        val minutesByDate = mutableMapOf<String, Long>()
        val actionsByDate = mutableMapOf<String, Int>()
        val xpByDate = mutableMapOf<String, Long>()

        studyPlan.filter { it.completed }.forEach { task ->
            val key = task.dateKey.ifBlank {
                dateFormat.format(task.updatedAt?.toDate() ?: Date(nowMillis))
            }
            val mins = task.completedMinutes.coerceAtLeast(task.targetMinutes)
            minutesByDate[key] = (minutesByDate[key] ?: 0L) + mins
            actionsByDate[key] = (actionsByDate[key] ?: 0) + 1
            xpByDate[key] = (xpByDate[key] ?: 0L) + 25L
        }

        videoProgress.forEach { vp ->
            val dt = vp.updatedAt?.toDate() ?: vp.createdAt?.toDate()
            if (dt != null) {
                val key = dateFormat.format(dt)
                val mins = (vp.positionMs / 60000L).coerceAtLeast(if (vp.completed) 5L else 1L)
                minutesByDate[key] = (minutesByDate[key] ?: 0L) + mins
                actionsByDate[key] = (actionsByDate[key] ?: 0) + 1
                if (vp.completed) xpByDate[key] = (xpByDate[key] ?: 0L) + 30L
            }
        }

        readingProgress.forEach { rp ->
            val dt = rp.updatedAt?.toDate() ?: rp.createdAt?.toDate()
            if (dt != null) {
                val key = dateFormat.format(dt)
                val mins = (rp.currentPage * 3L).coerceAtLeast(3L)
                minutesByDate[key] = (minutesByDate[key] ?: 0L) + mins
                actionsByDate[key] = (actionsByDate[key] ?: 0) + 1
                xpByDate[key] = (xpByDate[key] ?: 0L) + 10L
            }
        }

        examAttempts.forEach { att ->
            val dt = att.updatedAt?.toDate() ?: att.createdAt?.toDate()
            if (dt != null) {
                val key = dateFormat.format(dt)
                val mins = (att.elapsedSeconds / 60L).coerceAtLeast(2L)
                minutesByDate[key] = (minutesByDate[key] ?: 0L) + mins
                actionsByDate[key] = (actionsByDate[key] ?: 0) + 1
                xpByDate[key] = (xpByDate[key] ?: 0L) + (att.correctCount * 15L).coerceAtLeast(20L)
            }
        }

        val cal = Calendar.getInstance()
        cal.timeInMillis = nowMillis
        val result = mutableListOf<DailyActivityPoint>()
        for (offset in 6 downTo 0) {
            val dayCal = Calendar.getInstance().apply {
                timeInMillis = nowMillis
                add(Calendar.DAY_OF_YEAR, -offset)
            }
            val date = dayCal.time
            val key = dateFormat.format(date)
            result += DailyActivityPoint(
                dateKey = key,
                dayLabelEn = dayEnFormat.format(date).take(3),
                dayLabelAr = dayArFormat.format(date),
                minutesStudied = minutesByDate[key] ?: 0L,
                completedActions = actionsByDate[key] ?: 0,
                xpEstimated = xpByDate[key] ?: 0L
            )
        }
        return result
    }
}
