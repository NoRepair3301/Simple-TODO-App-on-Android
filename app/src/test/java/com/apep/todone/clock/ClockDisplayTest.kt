package com.apep.todone.clock

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class ClockDisplayTest {
    private fun at(hour: Int, minute: Int = 5, second: Int = 56) =
        ZonedDateTime.of(2026, 8, 17, hour, minute, second, 0, ZoneId.of("Asia/Kolkata"))

    @Test
    fun `matches the design for the morning example`() {
        val display = at(6).toClockDisplay()
        assertEquals("6:05:56", display.time)
        assertEquals("AM", display.period)
        assertEquals("MON - AUG 17, 2026", display.date)
        assertEquals("IST (+0530)", display.zone)
    }

    @Test
    fun `afternoon uses twelve hour time with PM`() {
        val display = at(15, 30, 0).toClockDisplay()
        assertEquals("3:30:00", display.time)
        assertEquals("PM", display.period)
    }

    @Test
    fun `midnight and noon show as twelve`() {
        assertEquals("12:05:56", at(0).toClockDisplay().time)
        assertEquals("AM", at(0).toClockDisplay().period)
        assertEquals("12:05:56", at(12).toClockDisplay().time)
        assertEquals("PM", at(12).toClockDisplay().period)
    }

    @Test
    fun `negative offsets keep their sign`() {
        val display = ZonedDateTime.of(2026, 1, 5, 9, 0, 0, 0, ZoneId.of("America/New_York")).toClockDisplay()
        assertEquals("EST (-0500)", display.zone)
    }
}
