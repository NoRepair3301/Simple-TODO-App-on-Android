package com.apep.todone.clock

import android.content.Context
import android.provider.Settings
import android.os.SystemClock
import java.time.ZonedDateTime

/**
 * Where the clock and stopwatch get their time from. Abstracted so ViewModels can be tested with a
 * fake instead of the wall clock.
 */
interface ClockSource {
    /** The current date and time in the device's time zone. */
    fun now(): ZonedDateTime

    /** Monotonic milliseconds since boot; unaffected by the user changing the wall clock. */
    fun elapsedRealtimeMillis(): Long

    /** `false` when the user has switched off "set time zone automatically" on the device. */
    fun isTimeZoneAutomatic(): Boolean
}

/** [ClockSource] backed by the Android system clock and settings. */
class SystemClockSource(context: Context) : ClockSource {
    private val resolver = context.applicationContext.contentResolver

    override fun now(): ZonedDateTime = ZonedDateTime.now()

    override fun elapsedRealtimeMillis(): Long = SystemClock.elapsedRealtime()

    override fun isTimeZoneAutomatic(): Boolean =
        Settings.Global.getInt(resolver, Settings.Global.AUTO_TIME_ZONE, 1) != 0
}
