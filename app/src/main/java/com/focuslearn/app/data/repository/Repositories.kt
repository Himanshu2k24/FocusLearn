package com.focuslearn.app.data.repository

import com.focuslearn.app.data.local.dao.CurrentAffairsDao
import com.focuslearn.app.data.local.dao.FocusDao
import com.focuslearn.app.data.local.dao.ProgressDao
import com.focuslearn.app.data.local.dao.VocabDao
import com.focuslearn.app.data.local.entity.CurrentAffairsEntity
import com.focuslearn.app.data.local.entity.FocusSessionEntity
import com.focuslearn.app.data.local.entity.QuizAttemptEntity
import com.focuslearn.app.data.local.entity.StudyDayEntity
import com.focuslearn.app.data.local.entity.TrustedContactEntity
import com.focuslearn.app.data.local.entity.VocabWordEntity
import com.focuslearn.app.data.local.seed.SeedData
import com.focuslearn.app.data.prefs.FocusPreferences
import com.focuslearn.app.data.remote.CurrentAffairsRemote
import com.focuslearn.app.domain.model.ActiveFocusState
import com.focuslearn.app.domain.model.DailyProgressPoint
import com.focuslearn.app.domain.model.DashboardSummary
import com.focuslearn.app.domain.model.FocusSessionStatus
import com.focuslearn.app.domain.model.QuizType
import com.focuslearn.app.domain.model.VocabStatus
import com.focuslearn.app.domain.spacedrepetition.Sm2Scheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

class FocusRepository(
    private val focusDao: FocusDao,
    private val progressDao: ProgressDao
) {
    val trustedContacts: Flow<List<TrustedContactEntity>> = focusDao.observeTrustedContacts()
    val activeSession: Flow<FocusSessionEntity?> = focusDao.observeActiveSession()
    val recentSessions: Flow<List<FocusSessionEntity>> = focusDao.observeRecentSessions()

    suspend fun addTrustedContact(name: String, phone: String): Result<Unit> {
        val cleanedPhone = phone.replace(Regex("[^0-9+]"), "")
        if (name.isBlank() || cleanedPhone.length < 7) {
            return Result.failure(IllegalArgumentException("Enter a valid name and phone number."))
        }
        val count = focusDao.getTrustedContactCount()
        if (count >= 3) {
            return Result.failure(IllegalStateException("You can select up to 3 trusted contacts."))
        }
        val inserted = focusDao.insertContact(
            TrustedContactEntity(
                name = name.trim(),
                phoneNumber = phone.trim(),
                normalizedPhone = cleanedPhone
            )
        )
        return if (inserted == -1L) {
            Result.failure(IllegalStateException("This contact is already in your trusted list."))
        } else {
            Result.success(Unit)
        }
    }

    suspend fun removeTrustedContact(contact: TrustedContactEntity) {
        focusDao.deleteContact(contact)
    }

    suspend fun createSession(
        durationMinutes: Int,
        previousInterruptionFilter: Int,
        previousPriorityCategories: Int,
        previousCallSenders: Int,
        previousMessageSenders: Int
    ): FocusSessionEntity {
        val now = System.currentTimeMillis()
        val endAt = now + durationMinutes * 60_000L
        val session = FocusSessionEntity(
            durationMinutes = durationMinutes,
            startedAt = now,
            scheduledEndAt = endAt,
            status = FocusSessionStatus.ACTIVE,
            previousInterruptionFilter = previousInterruptionFilter,
            previousPriorityCategories = previousPriorityCategories,
            previousCallSenders = previousCallSenders,
            previousMessageSenders = previousMessageSenders
        )
        val id = focusDao.insertSession(session)
        return session.copy(id = id)
    }

    suspend fun endSession(sessionId: Long, completed: Boolean) {
        val session = focusDao.getSessionById(sessionId) ?: return
        if (session.status != FocusSessionStatus.ACTIVE) return
        val now = System.currentTimeMillis()
        val updated = session.copy(
            actualEndAt = now,
            status = if (completed) FocusSessionStatus.COMPLETED else FocusSessionStatus.CANCELLED
        )
        focusDao.updateSession(updated)

        val elapsedMinutes = ((now - session.startedAt) / 60_000L).toInt().coerceAtLeast(1)
        val dateKey = LocalDate.now().toString()
        val existing = progressDao.getStudyDay(dateKey) ?: StudyDayEntity(dateKey = dateKey)
        progressDao.upsertStudyDay(existing.copy(focusMinutes = existing.focusMinutes + elapsedMinutes))
    }

    suspend fun getActiveSession(): FocusSessionEntity? = focusDao.getActiveSession()
}

class VocabRepository(
    private val vocabDao: VocabDao,
    private val progressDao: ProgressDao,
    private val prefs: FocusPreferences
) {
    val allWords: Flow<List<VocabWordEntity>> = vocabDao.observeAllWords()
    val favoriteWords: Flow<List<VocabWordEntity>> = vocabDao.observeFavoriteWords()
    val difficultWords: Flow<List<VocabWordEntity>> = vocabDao.observeWordsByStatus(VocabStatus.DIFFICULT)
    val learnedCount: Flow<Int> = vocabDao.observeCountByStatus(VocabStatus.LEARNED)
    val difficultCount: Flow<Int> = vocabDao.observeCountByStatus(VocabStatus.DIFFICULT)
    val favoriteCount: Flow<Int> = vocabDao.observeFavoriteCount()

    fun observeDueWords(nowMillis: Long = System.currentTimeMillis()): Flow<List<VocabWordEntity>> =
        vocabDao.observeDueForReview(nowMillis)

    suspend fun ensureSeeded() {
        if (vocabDao.getWordCount() == 0) {
            vocabDao.insertAll(SeedData.vocabularyWords)
        }
    }

    suspend fun getTodayDayNumber(): Int {
        val today = LocalDate.now().toEpochDay()
        val startDay = prefs.getVocabStartEpochDay(today)
        val maxDay = vocabDao.getMaxDayNumber() ?: 1
        val offset = (today - startDay).coerceAtLeast(0L)
        return ((offset % maxDay) + 1L).toInt()
    }

    suspend fun observeTodayWords(): Flow<List<VocabWordEntity>> =
        vocabDao.observeWordsByDay(getTodayDayNumber())

    suspend fun toggleFavorite(word: VocabWordEntity) {
        vocabDao.updateWord(word.copy(isFavorite = !word.isFavorite))
    }

    suspend fun reviewWord(word: VocabWordEntity, quality: Int) {
        val result = Sm2Scheduler.calculate(
            quality = quality,
            currentRepetitions = word.repetitions,
            currentIntervalDays = word.intervalDays,
            currentEaseFactor = word.easeFactor
        )
        val newStatus = when {
            quality <= 1 -> VocabStatus.DIFFICULT
            result.repetitions >= 2 -> VocabStatus.LEARNED
            else -> VocabStatus.LEARNING
        }
        vocabDao.updateWord(
            word.copy(
                status = newStatus,
                repetitions = result.repetitions,
                intervalDays = result.intervalDays,
                easeFactor = result.easeFactor,
                nextReviewAt = result.nextReviewAtMillis,
                lastReviewedAt = System.currentTimeMillis()
            )
        )
        recordVocabActivity()
    }

    suspend fun markStatus(word: VocabWordEntity, status: VocabStatus) {
        val quality = when (status) {
            VocabStatus.LEARNED -> 5
            VocabStatus.DIFFICULT -> 1
            VocabStatus.LEARNING -> 3
            VocabStatus.NEW -> 0
        }
        if (status == VocabStatus.NEW) {
            vocabDao.updateWord(word.copy(status = VocabStatus.NEW, repetitions = 0, intervalDays = 0, nextReviewAt = 0L))
        } else {
            reviewWord(word, quality)
        }
    }

    suspend fun recordQuizAttempt(score: Int, total: Int) {
        val dateKey = LocalDate.now().toString()
        progressDao.insertQuizAttempt(
            QuizAttemptEntity(
                quizType = QuizType.VOCAB,
                score = score,
                totalQuestions = total,
                dateKey = dateKey
            )
        )
        val percent = if (total > 0) (score * 100) / total else 0
        val existing = progressDao.getStudyDay(dateKey) ?: StudyDayEntity(dateKey = dateKey)
        progressDao.upsertStudyDay(
            existing.copy(quizBestPercent = maxOf(existing.quizBestPercent, percent))
        )
    }

    private suspend fun recordVocabActivity() {
        val dateKey = LocalDate.now().toString()
        val existing = progressDao.getStudyDay(dateKey) ?: StudyDayEntity(dateKey = dateKey)
        progressDao.upsertStudyDay(existing.copy(vocabReviewedCount = existing.vocabReviewedCount + 1))
    }
}

class CurrentAffairsRepository(
    private val dao: CurrentAffairsDao,
    private val progressDao: ProgressDao,
    private val remote: CurrentAffairsRemote,
    private val prefs: FocusPreferences
) {
    val allArticles: Flow<List<CurrentAffairsEntity>> = dao.observeAllArticles()
    val bookmarkedArticles: Flow<List<CurrentAffairsEntity>> = dao.observeBookmarked()
    val bookmarkedCount: Flow<Int> = dao.observeBookmarkedCount()

    suspend fun ensureSeeded() {
        if (dao.getArticleCount() == 0) {
            dao.insertAllIgnoreDuplicates(SeedData.verifiedStarterAffairs())
        }
    }

    suspend fun syncLatestAffairs(): CurrentAffairsRemote.FetchResult {
        val result = remote.fetchDailyAffairs()
        if (result.items.isNotEmpty()) {
            dao.insertAllIgnoreDuplicates(result.items)
            prefs.setLastAffairsSyncMillis(System.currentTimeMillis())
        }
        return result
    }

    fun getLastSyncMillis(): Long = prefs.getLastAffairsSyncMillis()

    suspend fun toggleBookmark(article: CurrentAffairsEntity) {
        dao.updateArticle(article.copy(isBookmarked = !article.isBookmarked))
    }

    suspend fun markRead(article: CurrentAffairsEntity) {
        if (article.isRead) return
        dao.updateArticle(article.copy(isRead = true))
        val dateKey = LocalDate.now().toString()
        val existing = progressDao.getStudyDay(dateKey) ?: StudyDayEntity(dateKey = dateKey)
        progressDao.upsertStudyDay(existing.copy(affairsReadCount = existing.affairsReadCount + 1))
    }

    suspend fun answerMcq(article: CurrentAffairsEntity, optionIndex: Int) {
        val wasUnanswered = article.userSelectedOption == null
        dao.updateArticle(article.copy(userSelectedOption = optionIndex, isRead = true))
        if (wasUnanswered) {
            val isCorrect = optionIndex == article.mcqCorrectIndex
            val dateKey = LocalDate.now().toString()
            progressDao.insertQuizAttempt(
                QuizAttemptEntity(
                    quizType = QuizType.AFFAIRS,
                    score = if (isCorrect) 1 else 0,
                    totalQuestions = 1,
                    dateKey = dateKey
                )
            )
            val existing = progressDao.getStudyDay(dateKey) ?: StudyDayEntity(dateKey = dateKey)
            progressDao.upsertStudyDay(existing.copy(affairsReadCount = existing.affairsReadCount + 1))
        }
    }
}

class DashboardRepository(
    private val focusDao: FocusDao,
    private val vocabDao: VocabDao,
    private val affairsDao: CurrentAffairsDao,
    private val progressDao: ProgressDao,
    private val vocabRepo: VocabRepository
) {
    fun observeDashboard(): Flow<DashboardSummary> {
        val today = LocalDate.now()
        val todayKey = today.toString()

        val coreFlow = combine(
            focusDao.observeActiveSession(),
            vocabDao.observeCountByStatus(VocabStatus.LEARNED),
            vocabDao.observeCountByStatus(VocabStatus.DIFFICULT),
            vocabDao.observeFavoriteCount(),
            vocabDao.observeDueCount(System.currentTimeMillis())
        ) { activeSession, learned, difficult, savedWords, dueCount ->
            arrayOf(activeSession, learned, difficult, savedWords, dueCount)
        }

        val activityFlow = combine(
            affairsDao.observeTodayTotalCount(todayKey),
            affairsDao.observeTodayReadCount(todayKey),
            affairsDao.observeBookmarkedCount(),
            progressDao.observeLatestQuizForDate(todayKey),
            progressDao.observeRecentStudyDays()
        ) { affairsTotal, affairsRead, savedAffairs, latestQuiz, recentDays ->
            arrayOf(affairsTotal, affairsRead, savedAffairs, latestQuiz, recentDays)
        }

        return combine(
            coreFlow,
            activityFlow,
            vocabDao.observeAllWords()
        ) { core, activity, allWords ->
            @Suppress("UNCHECKED_CAST")
            val activeSession = core[0] as? FocusSessionEntity
            val learned = core[1] as Int
            val difficult = core[2] as Int
            val savedWords = core[3] as Int
            val dueCount = core[4] as Int

            val affairsTotal = activity[0] as Int
            val affairsRead = activity[1] as Int
            val savedAffairs = activity[2] as Int
            val latestQuiz = activity[3] as? QuizAttemptEntity
            @Suppress("UNCHECKED_CAST")
            val recentDays = activity[4] as List<StudyDayEntity>

            val dayNumber = vocabRepo.getTodayDayNumber()
            val todayWords = allWords.filter { it.dayNumber == dayNumber }
            val todayWordsCompleted = todayWords.count { it.status != VocabStatus.NEW }

            val dayMap = recentDays.associateBy { it.dateKey }
            val weeklyPoints = (6 downTo 0).map { offset ->
                val d = today.minusDays(offset.toLong())
                val key = d.toString()
                val sd = dayMap[key]
                DailyProgressPoint(
                    dateKey = key,
                    shortDayLabel = d.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.ENGLISH).take(3),
                    vocabCount = sd?.vocabReviewedCount ?: 0,
                    affairsCount = sd?.affairsReadCount ?: 0,
                    focusMinutes = sd?.focusMinutes ?: 0
                )
            }

            val streak = calculateStreak(today, dayMap)
            val focusState = if (activeSession != null && activeSession.scheduledEndAt > System.currentTimeMillis()) {
                ActiveFocusState(
                    isActive = true,
                    sessionId = activeSession.id,
                    durationMinutes = activeSession.durationMinutes,
                    startedAtMillis = activeSession.startedAt,
                    endAtMillis = activeSession.scheduledEndAt,
                    remainingMillis = (activeSession.scheduledEndAt - System.currentTimeMillis()).coerceAtLeast(0L)
                )
            } else {
                ActiveFocusState()
            }

            val quizText = latestQuiz?.let { "${it.score}/${it.totalQuestions}" } ?: "Not taken"
            val todayFocusMinutes = dayMap[todayKey]?.focusMinutes ?: 0

            DashboardSummary(
                focusState = focusState,
                todayVocabTotal = todayWords.size,
                todayVocabCompleted = todayWordsCompleted,
                totalVocabLearned = learned,
                totalVocabDifficult = difficult,
                savedWordsCount = savedWords,
                dueForRevisionCount = dueCount,
                todayAffairsTotal = affairsTotal,
                todayAffairsRead = affairsRead,
                savedAffairsCount = savedAffairs,
                todayQuizScoreText = quizText,
                streakDays = streak,
                todayFocusMinutes = todayFocusMinutes,
                weeklyProgress = weeklyPoints
            )
        }
    }

    private fun calculateStreak(today: LocalDate, dayMap: Map<String, StudyDayEntity>): Int {
        var streak = 0
        for (i in 0..30) {
            val d = today.minusDays(i.toLong()).toString()
            val s = dayMap[d]
            val active = s != null && (s.vocabReviewedCount > 0 || s.affairsReadCount > 0 || s.focusMinutes > 0)
            if (active) {
                streak++
            } else if (i > 0) {
                break
            }
        }
        return streak
    }
}
