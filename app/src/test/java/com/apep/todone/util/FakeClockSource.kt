package com.apep.todone.util

import com.apep.todone.clock.ClockSource
import java.time.ZoneId
import java.time.ZonedDateTime

/** A [ClockSource] whose time only moves when a test says so. */
class FakeClockSource(
    var nowValue: ZonedDateTime = ZonedDateTime.of(2026, 8, 17, 6, 5, 56, 0, ZoneId.of("Asia/Kolkata")),
    var elapsedMillis: Long = 0,
    var timeZoneAutomatic: Boolean = true,
) : ClockSource {
    override fun now(): ZonedDateTime = nowValue

    override fun elapsedRealtimeMillis(): Long = elapsedMillis

    override fun isTimeZoneAutomatic(): Boolean = timeZoneAutomatic
}
