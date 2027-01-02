package com.focuslearn.app.data.prefs

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Lightweight persistent store for GK/GS chapter mastery ("Rat Gaya" cards & best MCQ score).
 */
class GkProgressStore(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("gk_progress_prefs", Context.MODE_PRIVATE)

    private val _masteredCardIds = MutableStateFlow(readMastered("polity_lec1"))
    val masteredCardIds: StateFlow<Set<String>> = _masteredCardIds.asStateFlow()

    private fun readMastered(chapterId: String): Set<String> =
        prefs.getStringSet("mastered_$chapterId", emptySet())?.toSet() ?: emptySet()

    fun toggleCardMastered(chapterId: String, cardId: String) {
        val current = readMastered(chapterId).toMutableSet()
        if (!current.add(cardId)) {
            current.remove(cardId)
        }
        prefs.edit().putStringSet("mastered_$chapterId", current).apply()
        if (chapterId == "polity_lec1") {
            _masteredCardIds.value = current
        }
    }

    fun getBestMcqScore(chapterId: String): Int =
        prefs.getInt("best_score_$chapterId", 0)

    fun getLastMcqTotal(chapterId: String): Int =
        prefs.getInt("last_total_$chapterId", 0)

    fun saveMcqResult(chapterId: String, score: Int, total: Int) {
        val prevBest = getBestMcqScore(chapterId)
        prefs.edit()
            .putInt("best_score_$chapterId", maxOf(prevBest, score))
            .putInt("last_total_$chapterId", total)
            .apply()
    }

    fun resetChapterMastery(chapterId: String) {
        prefs.edit().remove("mastered_$chapterId").apply()
        if (chapterId == "polity_lec1") {
            _masteredCardIds.value = emptySet()
        }
    }
}
