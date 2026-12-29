package com.focuslearn.app.data.local.converter

import androidx.room.TypeConverter
import com.focuslearn.app.domain.model.FocusSessionStatus
import com.focuslearn.app.domain.model.QuizType
import com.focuslearn.app.domain.model.VocabStatus

class Converters {
    @TypeConverter
    fun fromVocabStatus(value: VocabStatus): String = value.name

    @TypeConverter
    fun toVocabStatus(value: String): VocabStatus =
        runCatching { VocabStatus.valueOf(value) }.getOrDefault(VocabStatus.NEW)

    @TypeConverter
    fun fromQuizType(value: QuizType): String = value.name

    @TypeConverter
    fun toQuizType(value: String): QuizType =
        runCatching { QuizType.valueOf(value) }.getOrDefault(QuizType.VOCAB)

    @TypeConverter
    fun fromFocusSessionStatus(value: FocusSessionStatus): String = value.name

    @TypeConverter
    fun toFocusSessionStatus(value: String): FocusSessionStatus =
        runCatching { FocusSessionStatus.valueOf(value) }.getOrDefault(FocusSessionStatus.CANCELLED)
}
