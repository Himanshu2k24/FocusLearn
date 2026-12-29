package com.focuslearn.app.domain.spacedrepetition

import java.util.concurrent.TimeUnit
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * SuperMemo-2 (SM-2) spaced repetition scheduler.
 * Quality scale:
 *   5 = Easy / Mastered
 *   4 = Good / Recalled with minor effort
 *   3 = Hard / Recalled after hesitation
 *   1 = Again / Forgot (marks difficult & resets interval)
 */
object Sm2Scheduler {

    data class ScheduleResult(
        val repetitions: Int,
        val intervalDays: Int,
        val easeFactor: Double,
        val nextReviewAtMillis: Long
    )

    fun calculate(
        quality: Int,
        currentRepetitions: Int,
        currentIntervalDays: Int,
        currentEaseFactor: Double,
        nowMillis: Long = System.currentTimeMillis()
    ): ScheduleResult {
        val q = quality.coerceIn(0, 5)
        var repetitions = currentRepetitions
        var interval = currentIntervalDays
        var easeFactor = currentEaseFactor

        if (q < 3) {
            repetitions = 0
            interval = 1
        } else {
            interval = when (repetitions) {
                0 -> 1
                1 -> 6
                else -> (interval * easeFactor).roundToInt().coerceAtLeast(1)
            }
            repetitions += 1
        }

        val efDelta = 0.1 - (5 - q) * (0.08 + (5 - q) * 0.02)
        easeFactor = max(1.3, easeFactor + efDelta)

        val nextReviewAt = nowMillis + TimeUnit.DAYS.toMillis(interval.toLong())
        return ScheduleResult(
            repetitions = repetitions,
            intervalDays = interval,
            easeFactor = easeFactor,
            nextReviewAtMillis = nextReviewAt
        )
    }
}
