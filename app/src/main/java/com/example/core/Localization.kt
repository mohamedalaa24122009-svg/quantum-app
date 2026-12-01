package com.example.core

import androidx.compose.runtime.compositionLocalOf

enum class AppLanguage(val code: String) {
    AR("ar"),
    EN("en");

    val isArabic: Boolean get() = this == AR
}

enum class ThemeMode(val key: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark")
}

data class QuantumStrings(
    val isArabic: Boolean,
    val brandTitle: String = if (isArabic) "كوانتم | QUANTUM" else "QUANTUM | كوانتم",
    val tagline: String = if (isArabic) "تعلّم. تحدَّ. تطوّر." else "Learn. Challenge. Evolve.",
    val createdBy: String = if (isArabic) "تم التطوير بواسطة محمد" else "Created by Mohamed",
    val subtitleGrade: String = if (isArabic) "تانية بكالوريا المصرية 2027" else "Egyptian 2nd-Year Baccalaureate 2027",
    val navHome: String = if (isArabic) "الرئيسية" else "Home",
    val navLibrary: String = if (isArabic) "المكتبة" else "Library",
    val navAi: String = if (isArabic) "الذكاء" else "AI",
    val navChallenges: String = if (isArabic) "التحديات" else "Challenges",
    val navAccount: String = if (isArabic) "حسابي" else "Account",
    val signInGoogle: String = if (isArabic) "الدخول بحساب Google" else "Sign in with Google",
    val freeForStudents: String = if (isArabic) "منصة مجانية 100% للطلاب • بدون إعلانات أو رسوم" else "100% Free for Students • No Ads or Billing",
    val loading: String = if (isArabic) "جاري التحميل..." else "Loading...",
    val retry: String = if (isArabic) "إعادة المحاولة" else "Retry",
    val save: String = if (isArabic) "حفظ" else "Save",
    val cancel: String = if (isArabic) "إلغاء" else "Cancel",
    val notifications: String = if (isArabic) "الإشعارات" else "Notifications",
    val examsCenter: String = if (isArabic) "مركز الامتحانات" else "Exam Center",
    val myMistakes: String = if (isArabic) "أخطائي" else "My Mistakes",
    val friendsChat: String = if (isArabic) "الأصدقاء والمحادثات" else "Friends & Chat",
    val adminPanel: String = if (isArabic) "لوحة المشرف" else "Admin Panel",
    val aboutApp: String = if (isArabic) "عن كوانتم" else "About Quantum",
    val studyPlanTitle: String = if (isArabic) "خطة الدراسة اليومية" else "Today's Study Plan",
    val smartCardsTitle: String = if (isArabic) "بطاقات التعلم الذكية" else "Smart Learning Cards",
    val upcomingExam: String = if (isArabic) "امتحان قادم" else "Upcoming Exam",
    val recentMistakes: String = if (isArabic) "أخطاء للمراجعة" else "Recent Mistakes",
    val continueWatching: String = if (isArabic) "متابعة المشاهدة" else "Continue Watching",
    val resumeReading: String = if (isArabic) "استكمال القراءة" else "Resume Reading",
    val revisionDue: String = if (isArabic) "مراجعة مستحقة" else "Revision Due",
    val recommendedLessons: String = if (isArabic) "دروس مقترحة" else "Recommended Lessons",
    val xpLabel: String = if (isArabic) "نقاط الخبرة" else "XP",
    val coinsLabel: String = if (isArabic) "العملات" else "Coins",
    val streakLabel: String = if (isArabic) "السلسلة" else "Streak",
    val logout: String = if (isArabic) "تسجيل الخروج" else "Sign Out"
)

val LocalQuantumStrings = compositionLocalOf { QuantumStrings(isArabic = false) }
val LocalAppLanguage = compositionLocalOf { AppLanguage.EN }
