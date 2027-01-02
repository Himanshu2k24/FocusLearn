package com.focuslearn.app.di

import android.content.Context
import com.focuslearn.app.data.local.FocusLearnDatabase
import com.focuslearn.app.data.prefs.FocusPreferences
import com.focuslearn.app.data.prefs.GkProgressStore
import com.focuslearn.app.data.remote.CurrentAffairsRemote
import com.focuslearn.app.data.repository.CurrentAffairsRepository
import com.focuslearn.app.data.repository.DashboardRepository
import com.focuslearn.app.data.repository.FocusRepository
import com.focuslearn.app.data.repository.VocabRepository
import com.focuslearn.app.focus.FocusDndController

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    val database: FocusLearnDatabase = FocusLearnDatabase.getInstance(appContext)
    val preferences: FocusPreferences = FocusPreferences(appContext)
    val gkProgressStore: GkProgressStore = GkProgressStore(appContext)
    val dndController: FocusDndController = FocusDndController(appContext, preferences)
    private val affairsRemote: CurrentAffairsRemote = CurrentAffairsRemote()

    val focusRepository: FocusRepository = FocusRepository(
        focusDao = database.focusDao(),
        progressDao = database.progressDao()
    )

    val vocabRepository: VocabRepository = VocabRepository(
        vocabDao = database.vocabDao(),
        progressDao = database.progressDao(),
        prefs = preferences
    )

    val currentAffairsRepository: CurrentAffairsRepository = CurrentAffairsRepository(
        dao = database.currentAffairsDao(),
        progressDao = database.progressDao(),
        remote = affairsRemote,
        prefs = preferences
    )

    val dashboardRepository: DashboardRepository = DashboardRepository(
        focusDao = database.focusDao(),
        vocabDao = database.vocabDao(),
        affairsDao = database.currentAffairsDao(),
        progressDao = database.progressDao(),
        vocabRepo = vocabRepository
    )
}
