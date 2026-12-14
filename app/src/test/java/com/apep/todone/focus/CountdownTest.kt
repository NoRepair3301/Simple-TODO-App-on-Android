package com.apep.todone.focus

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class CountdownTest {
    private val countdown = Countdown(totalMillis = 10_000)

    @Test
    fun `does not move until started`() {
        assertEquals(10_000L, countdown.remainingAt(5_000))
        assertFalse(countdown.isRunning)
    }

    @Test
    fun `counts down from the start instant`() {
        val running = countdown.startedAt(1_000)
        assertTrue(running.isRunning)
        assertEquals(7_000L, running.remainingAt(4_000))
        assertEquals(0.3f, running.progressAt(4_000), 0.0001f)
    }

    @Test
    fun `pause banks the elapsed time and resume continues from it`() {
        val paused = countdown.startedAt(0).pausedAt(3_000)
        assertFalse(paused.isRunning)
        assertEquals(7_000L, paused.remainingAt(50_000))
        assertEquals(5_000L, paused.startedAt(60_000).remainingAt(62_000))
    }

    @Test
    fun `never goes below zero and reports finished`() {
        val running = countdown.startedAt(0)
        assertFalse(running.isFinishedAt(9_999))
        assertTrue(running.isFinishedAt(10_000))
        assertEquals(0L, running.remainingAt(99_000))
        assertEquals(1f, running.progressAt(99_000), 0f)
    }

    @Test
    fun `starting a running countdown or pausing a stopped one changes nothing`() {
        val running = countdown.startedAt(0)
        assertSame(running, running.startedAt(5_000))
        assertSame(countdown, countdown.pausedAt(5_000))
    }

    @Test
    fun `an empty countdown counts as complete`() {
        assertEquals(1f, Countdown(0).progressAt(0), 0f)
        assertTrue(Countdown(0).isFinishedAt(0))
    }
}
