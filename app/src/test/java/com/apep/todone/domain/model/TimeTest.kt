package com.apep.todone.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TimeTest {
    @Test
    fun `total seconds adds all components`() {
        assertEquals(3_723, Time(1, 2, 3).totalSeconds)
    }

    @Test
    fun `fromTotalSeconds normalises overflow`() {
        assertEquals(Time(1, 1, 1), Time.fromTotalSeconds(3_661))
    }

    @Test
    fun `fromTotalSeconds clamps negatives to zero`() {
        assertEquals(Time.ZERO, Time.fromTotalSeconds(-5))
    }

    @Test
    fun `ofMinutes converts whole minutes`() {
        assertEquals(Time(1, 30, 0), Time.ofMinutes(90))
    }

    @Test
    fun `plus carries seconds into minutes`() {
        assertEquals(Time(0, 1, 5), Time(0, 0, 40) + Time(0, 0, 25))
    }

    @Test
    fun `minus never goes below zero`() {
        assertEquals(Time.ZERO, Time(0, 0, 10) - Time(0, 1, 0))
    }

    @Test
    fun `times compare by duration`() {
        assertTrue(Time(0, 5, 0) < Time(0, 5, 1))
        assertTrue(Time(1, 0, 0) > Time(0, 59, 59))
    }

    @Test
    fun `isZero is true only for zero`() {
        assertTrue(Time.ZERO.isZero)
        assertTrue(!Time(0, 0, 1).isZero)
    }

    @Test
    fun `formats as padded clock string`() {
        assertEquals("01:05:09", Time(1, 5, 9).toClockString())
    }

    @Test(expected = IllegalArgumentException::class)
    fun `minutes above 59 are rejected`() {
        Time(0, 60, 0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `negative hours are rejected`() {
        Time(-1, 0, 0)
    }
}
