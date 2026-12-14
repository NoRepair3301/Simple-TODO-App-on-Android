package com.apep.todone.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PomodoroStepTest {
    @Test
    fun `single set runs sessions separated by short breaks and no trailing break`() {
        val steps = Pomodoro(workSessionPerSet = 3, sets = 1).steps()
        assertEquals(
            listOf(
                PomodoroPhase.WORK, PomodoroPhase.SHORT_BREAK,
                PomodoroPhase.WORK, PomodoroPhase.SHORT_BREAK,
                PomodoroPhase.WORK,
            ),
            steps.map { it.phase },
        )
    }

    @Test
    fun `long break closes every set except the last`() {
        val steps = Pomodoro(workSessionPerSet = 2, sets = 2).steps()
        assertEquals(
            listOf(
                PomodoroPhase.WORK, PomodoroPhase.SHORT_BREAK, PomodoroPhase.WORK, PomodoroPhase.LONG_BREAK,
                PomodoroPhase.WORK, PomodoroPhase.SHORT_BREAK, PomodoroPhase.WORK,
            ),
            steps.map { it.phase },
        )
    }

    @Test
    fun `steps carry set and session numbers`() {
        val steps = Pomodoro(workSessionPerSet = 2, sets = 2).steps()
        assertEquals(listOf(1, 1, 1, 1, 2, 2, 2), steps.map { it.set })
        assertEquals(listOf(1, 1, 2, 2, 1, 1, 2), steps.map { it.number })
    }

    @Test
    fun `step durations add up to the total duration`() {
        val pomodoro = Pomodoro(
            workDuration = Time.ofMinutes(50),
            shortBreakDuration = Time.ofMinutes(10),
            longBreakDuration = Time.ofMinutes(30),
            workSessionPerSet = 3,
            sets = 2,
        )
        assertEquals(pomodoro.totalDuration.totalSeconds, pomodoro.steps().sumOf { it.duration.totalSeconds })
    }

    @Test
    fun `isBreak is true only for breaks`() {
        val steps = Pomodoro(workSessionPerSet = 2).steps()
        assertFalse(steps.first().isBreak)
        assertTrue(steps[1].isBreak)
    }
}
