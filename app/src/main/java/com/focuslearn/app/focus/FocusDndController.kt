package com.focuslearn.app.focus

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import com.focuslearn.app.data.prefs.FocusPreferences

/**
 * Manages Do Not Disturb (DND) strictly via Android's official NotificationManager APIs.
 * Every system call is safely guarded for Android 15 / Motorola Hello UI compatibility.
 */
class FocusDndController(
    private val context: Context,
    private val prefs: FocusPreferences
) {
    private val notificationManager: NotificationManager? =
        runCatching { context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager }
            .getOrNull()

    fun hasNotificationPolicyAccess(): Boolean {
        return runCatching {
            notificationManager?.isNotificationPolicyAccessGranted == true
        }.getOrDefault(false)
    }

    fun openNotificationPolicySettings() {
        runCatching {
            val intent = Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    data class PreviousDndSnapshot(
        val interruptionFilter: Int,
        val priorityCategories: Int,
        val callSenders: Int,
        val messageSenders: Int
    )

    fun captureCurrentState(): PreviousDndSnapshot {
        val currentFilter = runCatching {
            if (hasNotificationPolicyAccess()) {
                notificationManager?.currentInterruptionFilter
                    ?: NotificationManager.INTERRUPTION_FILTER_ALL
            } else {
                NotificationManager.INTERRUPTION_FILTER_ALL
            }
        }.getOrDefault(NotificationManager.INTERRUPTION_FILTER_ALL)

        val currentPolicy = runCatching {
            if (hasNotificationPolicyAccess()) {
                notificationManager?.notificationPolicy
            } else {
                null
            }
        }.getOrNull()

        return PreviousDndSnapshot(
            interruptionFilter = currentFilter,
            priorityCategories = currentPolicy?.priorityCategories
                ?: NotificationManager.Policy.PRIORITY_CATEGORY_ALARMS,
            callSenders = currentPolicy?.priorityCallSenders
                ?: NotificationManager.Policy.PRIORITY_SENDERS_ANY,
            messageSenders = currentPolicy?.priorityMessageSenders
                ?: NotificationManager.Policy.PRIORITY_SENDERS_ANY
        )
    }

    fun activateFocusDnd(
        sessionId: Long,
        endAtMillis: Long,
        snapshot: PreviousDndSnapshot
    ): Boolean {
        val manager = notificationManager ?: return false
        if (!hasNotificationPolicyAccess()) return false

        prefs.savePreviousDndState(
            interruptionFilter = snapshot.interruptionFilter,
            priorityCategories = snapshot.priorityCategories,
            callSenders = snapshot.callSenders,
            messageSenders = snapshot.messageSenders,
            sessionId = sessionId,
            endAtMillis = endAtMillis
        )

        val focusPolicy = NotificationManager.Policy(
            NotificationManager.Policy.PRIORITY_CATEGORY_CALLS or
                NotificationManager.Policy.PRIORITY_CATEGORY_ALARMS,
            NotificationManager.Policy.PRIORITY_SENDERS_STARRED,
            NotificationManager.Policy.PRIORITY_SENDERS_STARRED
        )

        return runCatching {
            manager.setNotificationPolicy(focusPolicy)
            manager.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_PRIORITY)
            true
        }.getOrDefault(false)
    }

    fun restorePreviousDnd(): Boolean {
        val manager = notificationManager ?: return false
        if (!hasNotificationPolicyAccess()) return false
        val backup = prefs.getDndBackup() ?: return false

        return runCatching {
            val restoredPolicy = NotificationManager.Policy(
                backup.priorityCategories,
                backup.callSenders,
                backup.messageSenders
            )
            manager.setNotificationPolicy(restoredPolicy)
            manager.setInterruptionFilter(backup.interruptionFilter)
            prefs.clearDndBackup()
            true
        }.getOrDefault(false)
    }

    fun currentInterruptionFilterLabel(): String {
        if (!hasNotificationPolicyAccess()) return "Access Needed"
        return runCatching {
            when (notificationManager?.currentInterruptionFilter) {
                NotificationManager.INTERRUPTION_FILTER_ALL -> "All Allowed (Normal)"
                NotificationManager.INTERRUPTION_FILTER_PRIORITY -> "Priority Only (Focus DND)"
                NotificationManager.INTERRUPTION_FILTER_NONE -> "Total Silence"
                NotificationManager.INTERRUPTION_FILTER_ALARMS -> "Alarms Only"
                else -> "Normal"
            }
        }.getOrDefault("Normal")
    }

    fun supportsExactAlarms(): Boolean {
        return runCatching {
            Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
                (context.getSystemService(Context.ALARM_SERVICE) as android.app.AlarmManager).canScheduleExactAlarms()
        }.getOrDefault(false)
    }
}
