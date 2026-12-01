package com.example

import com.example.core.CurriculumCatalog
import com.example.data.model.ExamAttempt
import com.example.data.model.PublicProfile
import com.example.data.model.QuantumAnalyticsAggregator
import com.example.data.model.ReadingProgress
import com.example.data.model.StudentMistake
import com.example.data.model.StudyPlanItem
import com.example.data.model.VideoProgress
import com.google.firebase.Timestamp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class QuantumAnalyticsAggregatorTest {

    @Test
    fun aggregatesStreaksXpAndUnitCompletionsFromDatabaseRecords() {
        val nowMs = 1764619200000L
        val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(nowMs))
        val subjects = CurriculumCatalog.filterSubjectsForStudent(
            CurriculumCatalog.defaultSubjects,
            trackId = "medicine",
            specializationId = "physics"
        )
        val profile = PublicProfile(
            userId = "u1",
            quantumId = "QTM-123456",
            xp = 450L,
            streakDays = 5L,
            trackId = "medicine",
            specializationId = "physics"
        )
        val videos = listOf(
            VideoProgress(
                id = "cnt_arabic_nahw_vid",
                contentId = "cnt_arabic_nahw_vid",
                subjectId = "arabic",
                positionMs = 480000L,
                durationMs = 480000L,
                completed = true,
                updatedAt = Timestamp(Date(nowMs))
            )
        )
        val readings = listOf(
            ReadingProgress(
                id = "cnt_arabic_book",
                contentId = "cnt_arabic_book",
                currentPage = 12L,
                totalPages = 12L,
                updatedAt = Timestamp(Date(nowMs))
            )
        )
        val exams = listOf(
            ExamAttempt(
                id = "att_1",
                examId = "exam_arabic_core_1",
                subjectId = "arabic",
                status = "submitted",
                score = 90L,
                correctCount = 4L,
                totalQuestions = 5L,
                elapsedSeconds = 300L,
                updatedAt = Timestamp(Date(nowMs))
            )
        )
        val plans = listOf(
            StudyPlanItem(
                id = "plan_arabic",
                subjectId = "arabic",
                targetMinutes = 30L,
                completedMinutes = 30L,
                completed = true,
                dateKey = todayKey
            ),
            StudyPlanItem(
                id = "plan_history",
                subjectId = "history",
                targetMinutes = 20L,
                completedMinutes = 0L,
                completed = false,
                dateKey = todayKey
            )
        )
        val mistakes = listOf(
            StudentMistake(id = "m1", resolved = true),
            StudentMistake(id = "m2", resolved = false)
        )

        val summary = QuantumAnalyticsAggregator.aggregate(
            profile = profile,
            subjects = subjects,
            publishedContent = CurriculumCatalog.starterContentItems,
            videoProgress = videos,
            readingProgress = readings,
            examAttempts = exams,
            studyPlan = plans,
            mistakes = mistakes,
            nowMillis = nowMs
        )

        assertEquals(5L, summary.streakDays)
        assertEquals(7L, summary.streakMilestoneTarget)
        assertEquals(3L, summary.currentLevel)
        assertEquals(50L, summary.xpIntoLevel)
        assertEquals(50L, summary.dailyTargetMinutes)
        assertEquals(30L, summary.dailyCompletedMinutes)
        assertEquals(90, summary.averageExamScore)
        assertEquals(1, summary.resolvedMistakesCount)
        assertEquals(2, summary.totalMistakesCount)
        assertEquals(7, summary.weeklyActivity.size)
        assertTrue(summary.weeklyActivity.last().minutesStudied >= 30L)

        val arabicFirstUnit = summary.unitProgressList.first { it.subjectId == "arabic" && it.unitIndex == 1 }
        assertEquals(100, arabicFirstUnit.completionPercent)
        assertTrue(summary.overallUnitCompletionPercent > 0)
    }
}
