package com.focuslearn.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.focuslearn.app.data.local.entity.CurrentAffairsEntity
import com.focuslearn.app.data.local.entity.FocusSessionEntity
import com.focuslearn.app.data.local.entity.QuizAttemptEntity
import com.focuslearn.app.data.local.entity.StudyDayEntity
import com.focuslearn.app.data.local.entity.TrustedContactEntity
import com.focuslearn.app.data.local.entity.VocabWordEntity
import com.focuslearn.app.domain.model.FocusSessionStatus
import com.focuslearn.app.domain.model.VocabStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface FocusDao {
    @Query("SELECT * FROM trusted_contacts ORDER BY addedAt ASC")
    fun observeTrustedContacts(): Flow<List<TrustedContactEntity>>

    @Query("SELECT COUNT(*) FROM trusted_contacts")
    suspend fun getTrustedContactCount(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertContact(contact: TrustedContactEntity): Long

    @Delete
    suspend fun deleteContact(contact: TrustedContactEntity)

    @Insert
    suspend fun insertSession(session: FocusSessionEntity): Long

    @Update
    suspend fun updateSession(session: FocusSessionEntity)

    @Query("SELECT * FROM focus_sessions WHERE id = :id LIMIT 1")
    suspend fun getSessionById(id: Long): FocusSessionEntity?

    @Query("SELECT * FROM focus_sessions WHERE status = :status ORDER BY startedAt DESC LIMIT 1")
    fun observeActiveSession(status: FocusSessionStatus = FocusSessionStatus.ACTIVE): Flow<FocusSessionEntity?>

    @Query("SELECT * FROM focus_sessions WHERE status = :status ORDER BY startedAt DESC LIMIT 1")
    suspend fun getActiveSession(status: FocusSessionStatus = FocusSessionStatus.ACTIVE): FocusSessionEntity?

    @Query("SELECT * FROM focus_sessions ORDER BY startedAt DESC LIMIT 10")
    fun observeRecentSessions(): Flow<List<FocusSessionEntity>>
}

@Dao
interface VocabDao {
    @Query("SELECT * FROM vocab_words ORDER BY dayNumber ASC, id ASC")
    fun observeAllWords(): Flow<List<VocabWordEntity>>

    @Query("SELECT * FROM vocab_words WHERE dayNumber = :dayNumber ORDER BY id ASC")
    fun observeWordsByDay(dayNumber: Int): Flow<List<VocabWordEntity>>

    @Query("SELECT * FROM vocab_words WHERE isFavorite = 1 ORDER BY word ASC")
    fun observeFavoriteWords(): Flow<List<VocabWordEntity>>

    @Query("SELECT * FROM vocab_words WHERE status = :status ORDER BY word ASC")
    fun observeWordsByStatus(status: VocabStatus): Flow<List<VocabWordEntity>>

    @Query("SELECT * FROM vocab_words WHERE nextReviewAt > 0 AND nextReviewAt <= :nowMillis ORDER BY nextReviewAt ASC")
    fun observeDueForReview(nowMillis: Long): Flow<List<VocabWordEntity>>

    @Query("SELECT * FROM vocab_words WHERE id = :id LIMIT 1")
    suspend fun getWordById(id: Long): VocabWordEntity?

    @Query("SELECT COUNT(*) FROM vocab_words")
    suspend fun getWordCount(): Int

    @Query("SELECT COUNT(*) FROM vocab_words WHERE status = :status")
    fun observeCountByStatus(status: VocabStatus): Flow<Int>

    @Query("SELECT COUNT(*) FROM vocab_words WHERE isFavorite = 1")
    fun observeFavoriteCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM vocab_words WHERE nextReviewAt > 0 AND nextReviewAt <= :nowMillis")
    fun observeDueCount(nowMillis: Long): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(words: List<VocabWordEntity>)

    @Update
    suspend fun updateWord(word: VocabWordEntity)

    @Query("SELECT MAX(dayNumber) FROM vocab_words")
    suspend fun getMaxDayNumber(): Int?
}

@Dao
interface CurrentAffairsDao {
    @Query("SELECT * FROM current_affairs ORDER BY publishedDate DESC, id DESC")
    fun observeAllArticles(): Flow<List<CurrentAffairsEntity>>

    @Query("SELECT * FROM current_affairs WHERE isBookmarked = 1 ORDER BY publishedDate DESC, id DESC")
    fun observeBookmarked(): Flow<List<CurrentAffairsEntity>>

    @Query("SELECT * FROM current_affairs WHERE category = :category ORDER BY publishedDate DESC, id DESC")
    fun observeByCategory(category: String): Flow<List<CurrentAffairsEntity>>

    @Query("SELECT * FROM current_affairs WHERE id = :id LIMIT 1")
    suspend fun getArticleById(id: Long): CurrentAffairsEntity?

    @Query("SELECT COUNT(*) FROM current_affairs")
    suspend fun getArticleCount(): Int

    @Query("SELECT COUNT(*) FROM current_affairs WHERE isBookmarked = 1")
    fun observeBookmarkedCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM current_affairs WHERE isRead = 1 AND publishedDate = :dateKey")
    fun observeTodayReadCount(dateKey: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM current_affairs WHERE publishedDate = :dateKey")
    fun observeTodayTotalCount(dateKey: String): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnoreDuplicates(articles: List<CurrentAffairsEntity>): List<Long>

    @Update
    suspend fun updateArticle(article: CurrentAffairsEntity)
}

@Dao
interface ProgressDao {
    @Query("SELECT * FROM study_days WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getStudyDay(dateKey: String): StudyDayEntity?

    @Query("SELECT * FROM study_days WHERE dateKey = :dateKey LIMIT 1")
    fun observeStudyDay(dateKey: String): Flow<StudyDayEntity?>

    @Query("SELECT * FROM study_days ORDER BY dateKey DESC LIMIT 14")
    fun observeRecentStudyDays(): Flow<List<StudyDayEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStudyDay(studyDay: StudyDayEntity)

    @Insert
    suspend fun insertQuizAttempt(attempt: QuizAttemptEntity)

    @Query("SELECT * FROM quiz_attempts WHERE dateKey = :dateKey ORDER BY attemptedAt DESC LIMIT 1")
    fun observeLatestQuizForDate(dateKey: String): Flow<QuizAttemptEntity?>

    @Query("SELECT * FROM quiz_attempts ORDER BY attemptedAt DESC LIMIT 20")
    fun observeRecentQuizAttempts(): Flow<List<QuizAttemptEntity>>
}
