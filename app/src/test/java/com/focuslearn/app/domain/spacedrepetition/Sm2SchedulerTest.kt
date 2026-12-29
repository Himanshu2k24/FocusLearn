package com.focuslearn.app.domain.spacedrepetition

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Sm2SchedulerTest {

    @Test
    fun `first good recall schedules 1 day interval`() {
        val result = Sm2Scheduler.calculate(
            quality = 4,
            currentRepetitions = 0,
            currentIntervalDays = 0,
            currentEaseFactor = 2.5,
            nowMillis = 0L
        )
        assertEquals(1, result.repetitions)
        assertEquals(1, result.intervalDays)
        assertTrue(result.nextReviewAtMillis > 0L)
    }

    @Test
    fun `second good recall schedules 6 day interval`() {
        val result = Sm2Scheduler.calculate(
            quality = 4,
            currentRepetitions = 1,
            currentIntervalDays = 1,
            currentEaseFactor = 2.5,
            nowMillis = 0L
        )
        assertEquals(2, result.repetitions)
        assertEquals(6, result.intervalDays)
    }

    @Test
    fun `difficult recall resets repetitions to 0 and interval to 1`() {
        val result = Sm2Scheduler.calculate(
            quality = 1,
            currentRepetitions = 3,
            currentIntervalDays = 15,
            currentEaseFactor = 2.5,
            nowMillis = 0L
        )
        assertEquals(0, result.repetitions)
        assertEquals(1, result.intervalDays)
        assertTrue(result.easeFactor >= 1.3)
    }
}
