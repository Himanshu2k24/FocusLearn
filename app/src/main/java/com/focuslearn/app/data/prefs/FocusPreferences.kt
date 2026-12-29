package com.focuslearn.app.data.prefs

import android.content.Context
import android.content.SharedPreferences
import com.focuslearn.app.domain.model.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class FocusPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("focus_prefs", Context.MODE_PRIVATE)

    private val _themeMode = MutableStateFlow(readThemeMode())
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
        _themeMode.value = mode
    }

    private fun readThemeMode(): ThemeMode {
        val raw = prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.name)
        return runCatching { ThemeMode.valueOf(raw ?: ThemeMode.SYSTEM.name) }
            .getOrDefault(ThemeMode.SYSTEM)
    }

    fun savePreviousDndState(
        interruptionFilter: Int,
        priorityCategories: Int,
        callSenders: Int,
        messageSenders: Int,
        sessionId: Long,
        endAtMillis: Long
    ) {
        prefs.edit()
            .putBoolean(KEY_HAS_BACKUP, true)
            .putInt(KEY_PREV_FILTER, interruptionFilter)
            .putInt(KEY_PREV_CATEGORIES, priorityCategories)
            .putInt(KEY_PREV_CALL_SENDERS, callSenders)
            .putInt(KEY_PREV_MSG_SENDERS, messageSenders)
            .putLong(KEY_ACTIVE_SESSION_ID, sessionId)
            .putLong(KEY_ACTIVE_END_AT, endAtMillis)
            .apply()
    }

    data class DndBackup(
        val interruptionFilter: Int,
        val priorityCategories: Int,
        val callSenders: Int,
        val messageSenders: Int,
        val sessionId: Long,
        val endAtMillis: Long
    )

    fun getDndBackup(): DndBackup? {
        if (!prefs.getBoolean(KEY_HAS_BACKUP, false)) return null
        return DndBackup(
            interruptionFilter = prefs.getInt(KEY_PREV_FILTER, 1), // INTERRUPTION_FILTER_ALL
            priorityCategories = prefs.getInt(KEY_PREV_CATEGORIES, 0),
            callSenders = prefs.getInt(KEY_PREV_CALL_SENDERS, 0),
            messageSenders = prefs.getInt(KEY_PREV_MSG_SENDERS, 0),
            sessionId = prefs.getLong(KEY_ACTIVE_SESSION_ID, -1L),
            endAtMillis = prefs.getLong(KEY_ACTIVE_END_AT, 0L)
        )
    }

    fun clearDndBackup() {
        prefs.edit()
            .putBoolean(KEY_HAS_BACKUP, false)
            .remove(KEY_ACTIVE_SESSION_ID)
            .remove(KEY_ACTIVE_END_AT)
            .apply()
    }

    fun getVocabStartEpochDay(defaultEpochDay: Long): Long {
        val stored = prefs.getLong(KEY_VOCAB_START_DAY, -1L)
        return if (stored <= 0L) {
            prefs.edit().putLong(KEY_VOCAB_START_DAY, defaultEpochDay).apply()
            defaultEpochDay
        } else {
            stored
        }
    }

    fun setLastAffairsSyncMillis(millis: Long) {
        prefs.edit().putLong(KEY_LAST_AFFAIRS_SYNC, millis).apply()
    }

    fun getLastAffairsSyncMillis(): Long = prefs.getLong(KEY_LAST_AFFAIRS_SYNC, 0L)

    companion object {
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_HAS_BACKUP = "has_dnd_backup"
        private const val KEY_PREV_FILTER = "prev_interruption_filter"
        private const val KEY_PREV_CATEGORIES = "prev_priority_categories"
        private const val KEY_PREV_CALL_SENDERS = "prev_call_senders"
        private const val KEY_PREV_MSG_SENDERS = "prev_message_senders"
        private const val KEY_ACTIVE_SESSION_ID = "active_session_id"
        private const val KEY_ACTIVE_END_AT = "active_end_at"
        private const val KEY_VOCAB_START_DAY = "vocab_start_epoch_day"
        private const val KEY_LAST_AFFAIRS_SYNC = "last_affairs_sync_millis"
    }
}
