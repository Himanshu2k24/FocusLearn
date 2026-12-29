package com.focuslearn.app.focus

import android.app.AlarmManager
import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.focuslearn.app.FocusLearnApp
import com.focuslearn.app.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class FocusSessionService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var timerJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val app = application as FocusLearnApp
        when (intent?.action) {
            ACTION_START -> {
                val sessionId = intent.getLongExtra(EXTRA_SESSION_ID, -1L)
                val endAtMillis = intent.getLongExtra(EXTRA_END_AT, 0L)
                if (sessionId > 0L && endAtMillis > System.currentTimeMillis()) {
                    scheduleRestoreAlarm(this, sessionId, endAtMillis)
                    startForeground(NOTIFICATION_ID, buildNotification(endAtMillis - System.currentTimeMillis()))
                    startCountdown(app, sessionId, endAtMillis)
                }
            }
            ACTION_STOP -> {
                val sessionId = intent.getLongExtra(EXTRA_SESSION_ID, -1L)
                stopFocusAndRestore(app, sessionId, completed = false)
            }
        }
        return START_STICKY
    }

    private fun startCountdown(app: FocusLearnApp, sessionId: Long, endAtMillis: Long) {
        timerJob?.cancel()
        timerJob = serviceScope.launch {
            while (true) {
                val remaining = endAtMillis - System.currentTimeMillis()
                if (remaining <= 0L) {
                    stopFocusAndRestore(app, sessionId, completed = true)
                    break
                }
                val manager = getSystemService(android.app.NotificationManager::class.java)
                manager.notify(NOTIFICATION_ID, buildNotification(remaining))
                delay(1000L)
            }
        }
    }

    private fun stopFocusAndRestore(app: FocusLearnApp, sessionId: Long, completed: Boolean) {
        timerJob?.cancel()
        cancelRestoreAlarm(this)
        app.container.dndController.restorePreviousDnd()
        serviceScope.launch(Dispatchers.IO) {
            val activeId = if (sessionId > 0L) sessionId else app.container.focusRepository.getActiveSession()?.id
            if (activeId != null) {
                app.container.focusRepository.endSession(activeId, completed = completed)
            }
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
    }

    private fun buildNotification(remainingMillis: Long): Notification {
        val openAppIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, FocusSessionService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, FocusLearnApp.CHANNEL_FOCUS_TIMER)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Focus Mode Active")
            .setContentText("Remaining: ${formatMillis(remainingMillis)} • Starred calls allowed")
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(openAppIntent)
            .addAction(0, "End Session", stopIntent)
            .build()
    }

    override fun onDestroy() {
        timerJob?.cancel()
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        const val ACTION_START = "com.focuslearn.app.action.START_FOCUS"
        const val ACTION_STOP = "com.focuslearn.app.action.STOP_FOCUS"
        const val EXTRA_SESSION_ID = "extra_session_id"
        const val EXTRA_END_AT = "extra_end_at"
        private const val NOTIFICATION_ID = 1001
        private const val ALARM_REQUEST_CODE = 2002

        fun start(context: Context, sessionId: Long, endAtMillis: Long) {
            val intent = Intent(context, FocusSessionService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_SESSION_ID, sessionId)
                putExtra(EXTRA_END_AT, endAtMillis)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context, sessionId: Long) {
            val intent = Intent(context, FocusSessionService::class.java).apply {
                action = ACTION_STOP
                putExtra(EXTRA_SESSION_ID, sessionId)
            }
            context.startService(intent)
        }

        fun scheduleRestoreAlarm(context: Context, sessionId: Long, endAtMillis: Long) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                ALARM_REQUEST_CODE,
                Intent(context, FocusSessionAlarmReceiver::class.java).apply {
                    putExtra(EXTRA_SESSION_ID, sessionId)
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, endAtMillis, pendingIntent)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, endAtMillis, pendingIntent)
            }
        }

        fun cancelRestoreAlarm(context: Context) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                ALARM_REQUEST_CODE,
                Intent(context, FocusSessionAlarmReceiver::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.cancel(pendingIntent)
        }

        fun formatMillis(millis: Long): String {
            val totalSeconds = (millis / 1000L).coerceAtLeast(0L)
            val hours = totalSeconds / 3600
            val minutes = (totalSeconds % 3600) / 60
            val seconds = totalSeconds % 60
            return if (hours > 0) {
                String.format("%02d:%02d:%02d", hours, minutes, seconds)
            } else {
                String.format("%02d:%02d", minutes, seconds)
            }
        }
    }
}

class FocusSessionAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as FocusLearnApp
        app.container.dndController.restorePreviousDnd()
        val sessionId = intent.getLongExtra(FocusSessionService.EXTRA_SESSION_ID, -1L)
        CoroutineScope(Dispatchers.IO).launch {
            val targetId = if (sessionId > 0L) sessionId else app.container.focusRepository.getActiveSession()?.id
            if (targetId != null) {
                app.container.focusRepository.endSession(targetId, completed = true)
            }
        }
    }
}
