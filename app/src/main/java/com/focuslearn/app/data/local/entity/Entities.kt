package com.focuslearn.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.focuslearn.app.domain.model.FocusSessionStatus
import com.focuslearn.app.domain.model.QuizType
import com.focuslearn.app.domain.model.VocabStatus

@Entity(
    tableName = "trusted_contacts",
    indices = [Index(value = ["normalizedPhone"], unique = true)]
)
data class TrustedContactEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phoneNumber: String,
    val normalizedPhone: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "focus_sessions")
data class FocusSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val durationMinutes: Int,
    val startedAt: Long,
    val scheduledEndAt: Long,
    val actualEndAt: Long? = null,
    val status: FocusSessionStatus = FocusSessionStatus.ACTIVE,
    val previousInterruptionFilter: Int,
    val previousPriorityCategories: Int,
    val previousCallSenders: Int,
    val previousMessageSenders: Int
)

@Entity(
    tableName = "vocab_words",
    indices = [Index(value = ["word"], unique = true)]
)
data class VocabWordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val word: String,
    val phonetic: String,
    val partOfSpeech: String,
    val englishMeaning: String,
    val hindiMeaning: String,
    val synonyms: String,      // Comma-separated
    val antonyms: String,      // Comma-separated
    val exampleEn: String,
    val exampleHi: String,
    val dayNumber: Int,        // 1..N (10 words per day)
    val isFavorite: Boolean = false,
    val status: VocabStatus = VocabStatus.NEW,
    val repetitions: Int = 0,
    val intervalDays: Int = 0,
    val easeFactor: Double = 2.5,
    val nextReviewAt: Long = 0L,
    val lastReviewedAt: Long? = null
)

@Entity(
    tableName = "current_affairs",
    indices = [Index(value = ["dedupeHash"], unique = true)]
)
data class CurrentAffairsEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dedupeHash: String,
    val title: String,
    val category: String,      // AffairsCategory name
    val examTags: String,      // Pipe-separated e.g. "SSC CGL|Banking|Railway"
    val summaryEn: String,
    val summaryHi: String,
    val keyFacts: String,      // Newline-separated key facts, dates, names, stats
    val mcqQuestion: String,
    val mcqOptions: String,    // Pipe-separated 4 options
    val mcqCorrectIndex: Int,
    val mcqExplanation: String,
    val sourceName: String,
    val sourceUrl: String,
    val publishedDate: String, // e.g. "2026-12-30"
    val updatedAt: Long,
    val isBookmarked: Boolean = false,
    val isRead: Boolean = false,
    val userSelectedOption: Int? = null
)

@Entity(tableName = "quiz_attempts")
data class QuizAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val quizType: QuizType,
    val score: Int,
    val totalQuestions: Int,
    val attemptedAt: Long = System.currentTimeMillis(),
    val dateKey: String        // yyyy-MM-dd
)

@Entity(tableName = "study_days")
data class StudyDayEntity(
    @PrimaryKey val dateKey: String, // yyyy-MM-dd
    val vocabReviewedCount: Int = 0,
    val affairsReadCount: Int = 0,
    val focusMinutes: Int = 0,
    val quizBestPercent: Int = 0
)
