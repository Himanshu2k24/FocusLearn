package com.focuslearn.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.focuslearn.app.di.AppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class FocusLearnApp : Application() {

    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        createNotificationChannels()

        // Seed offline Room database on first launch
        appScope.launch {
            container.vocabRepository.ensureSeeded()
            container.currentAffairsRepository.ensureSeeded()
        }
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java)
            val focusChannel = NotificationChannel(
                CHANNEL_FOCUS_TIMER,
                getString(R.string.focus_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.focus_channel_desc)
                setShowBadge(false)
            }
            manager.createNotificationChannel(focusChannel)
        }
    }

    companion object {
        const val CHANNEL_FOCUS_TIMER = "focus_timer_channel"
    }
}
