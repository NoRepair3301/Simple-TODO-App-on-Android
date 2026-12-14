package com.apep.todone.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PomodoroTest {
    @Test
    fun `classic preset is 25 5 15 with four sessions`() {
        val classic = Pomodoro.Classic
        assertEquals(Time.ofMinutes(25), classic.workDuration)
        assertEquals(Time.ofMinutes(5), classic.shortBreakDuration)
        assertEquals(Time.ofMinutes(15), classic.longBreakDuration)
        assertEquals(4, classic.workSessionPerSet)
        assertTrue(classic.isPreset)
    }

    @Test
    fun `total work sessions multiplies sessions by sets`() {
        assertEquals(6, Pomodoro(workSessionPerSet = 3, sets = 2).totalWorkSessions)
    }

    @Test
    fun `total duration of one classic set has no trailing break`() {
        // 4 x 25 work + 3 x 5 short breaks = 115 minutes
        assertEquals(Time.ofMinutes(115), Pomodoro.Classic.totalDuration)
    }

    @Test
    fun `total duration of several sets includes long breaks between them`() {
        // 2 sets: 8 x 25 + 2 x 3 x 5 + 1 x 15 = 245 minutes
        assertEquals(Time.ofMinutes(245), Pomodoro(sets = 2).totalDuration)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `zero work duration is rejected`() {
        Pomodoro(workDuration = Time.ZERO)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `zero sets is rejected`() {
        Pomodoro(sets = 0)
    }
}
