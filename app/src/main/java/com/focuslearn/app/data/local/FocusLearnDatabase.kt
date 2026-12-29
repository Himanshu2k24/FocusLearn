package com.focuslearn.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.focuslearn.app.data.local.converter.Converters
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

@Database(
    entities = [
        TrustedContactEntity::class,
        FocusSessionEntity::class,
        VocabWordEntity::class,
        CurrentAffairsEntity::class,
        QuizAttemptEntity::class,
        StudyDayEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class FocusLearnDatabase : RoomDatabase() {
    abstract fun focusDao(): FocusDao
    abstract fun vocabDao(): VocabDao
    abstract fun currentAffairsDao(): CurrentAffairsDao
    abstract fun progressDao(): ProgressDao

    companion object {
        @Volatile
        private var INSTANCE: FocusLearnDatabase? = null

        fun getInstance(context: Context): FocusLearnDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FocusLearnDatabase::class.java,
                    "focuslearn.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
