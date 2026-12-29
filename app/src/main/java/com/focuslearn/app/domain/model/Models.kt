package com.focuslearn.app.domain.model

enum class VocabStatus {
    NEW,
    LEARNING,
    LEARNED,
    DIFFICULT
}

enum class AffairsCategory(val displayName: String) {
    ALL("All"),
    NATIONAL("National"),
    INTERNATIONAL("International"),
    ECONOMY("Economy"),
    SCIENCE_TECH("Science & Tech"),
    GOVT_SCHEMES("Govt Schemes"),
    SPORTS("Sports"),
    AWARDS("Awards"),
    APPOINTMENTS("Appointments")
}

enum class TargetExam(val label: String) {
    SSC_CGL("SSC CGL"),
    SSC_CHSL("SSC CHSL"),
    SSC_MTS("SSC MTS"),
    RAILWAY("Railway"),
    BANKING("Banking"),
    BIHAR_GOVT("Bihar Govt")
}

enum class QuizType {
    VOCAB,
    AFFAIRS
}

enum class FocusSessionStatus {
    ACTIVE,
    COMPLETED,
    CANCELLED
}

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

data class ActiveFocusState(
    val isActive: Boolean = false,
    val sessionId: Long? = null,
    val durationMinutes: Int = 0,
    val startedAtMillis: Long = 0L,
    val endAtMillis: Long = 0L,
    val remainingMillis: Long = 0L
)

data class DashboardSummary(
    val focusState: ActiveFocusState = ActiveFocusState(),
    val todayVocabTotal: Int = 0,
    val todayVocabCompleted: Int = 0,
    val totalVocabLearned: Int = 0,
    val totalVocabDifficult: Int = 0,
    val savedWordsCount: Int = 0,
    val dueForRevisionCount: Int = 0,
    val todayAffairsTotal: Int = 0,
    val todayAffairsRead: Int = 0,
    val savedAffairsCount: Int = 0,
    val todayQuizScoreText: String = "Not taken",
    val streakDays: Int = 0,
    val todayFocusMinutes: Int = 0,
    val weeklyProgress: List<DailyProgressPoint> = emptyList()
)

data class DailyProgressPoint(
    val dateKey: String,
    val shortDayLabel: String,
    val vocabCount: Int,
    val affairsCount: Int,
    val focusMinutes: Int
)
