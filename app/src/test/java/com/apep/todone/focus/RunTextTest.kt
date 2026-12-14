package com.apep.todone.focus

import com.apep.todone.domain.model.Time
import org.junit.Assert.assertEquals
import org.junit.Test

class RunTextTest {
    @Test
    fun `under an hour shows minutes and seconds`() {
        assertEquals("04:05", Time(0, 4, 5).toRunText())
        assertEquals("00:00", Time.ZERO.toRunText())
    }

    @Test
    fun `an hour or more shows hours too`() {
        assertEquals("01:00:00", Time(1, 0, 0).toRunText())
        assertEquals("12:34:56", Time(12, 34, 56).toRunText())
    }
}
