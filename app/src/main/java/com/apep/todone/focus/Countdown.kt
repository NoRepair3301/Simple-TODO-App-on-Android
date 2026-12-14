package com.apep.todone.focus

import android.os.SystemClock

/** Monotonic time, abstracted so countdowns can be tested without waiting. */
fun interface ElapsedTimeSource {
    /** Milliseconds since boot; unaffected by wall-clock changes. */
    fun elapsedRealtimeMillis(): Long
}

/** [ElapsedTimeSource] backed by [SystemClock.elapsedRealtime]. */
object SystemElapsedTimeSource : ElapsedTimeSource {
    override fun elapsedRealtimeMillis(): Long = SystemClock.elapsedRealtime()
}

/**
 * The arithmetic of a pausable countdown, free of coroutines so it is easy to reason about.
 *
 * @property totalMillis The full length of the countdown.
 * @property bankedMillis Time already counted down before the current run started.
 * @property startedAtMillis When the current run started, or `null` while paused or not started.
 */
data class Countdown(
    val totalMillis: Long,
    val bankedMillis: Long = 0,
    val startedAtMillis: Long? = null,
) {
    init {
        require(totalMillis >= 0) { "totalMillis must not be negative" }
    }

    val isRunning: Boolean get() = startedAtMillis != null

    /** Time counted down so far at [nowMillis], never more than [totalMillis]. */
    fun elapsedAt(nowMillis: Long): Long {
        val running = startedAtMillis?.let { nowMillis - it } ?: 0
        return (bankedMillis + running).coerceIn(0, totalMillis)
    }

    /** Time left at [nowMillis]. */
    fun remainingAt(nowMillis: Long): Long = totalMillis - elapsedAt(nowMillis)

    /** `true` once nothing is left at [nowMillis]. */
    fun isFinishedAt(nowMillis: Long): Boolean = remainingAt(nowMillis) <= 0

    /** Fraction elapsed at [nowMillis], `0f..1f`; an empty countdown counts as complete. */
    fun progressAt(nowMillis: Long): Float =
        if (totalMillis == 0L) 1f else elapsedAt(nowMillis).toFloat() / totalMillis

    /** Starts or resumes at [nowMillis]; a running countdown is returned unchanged. */
    fun startedAt(nowMillis: Long): Countdown =
        if (isRunning) this else copy(startedAtMillis = nowMillis)

    /** Freezes the countdown at [nowMillis]. */
    fun pausedAt(nowMillis: Long): Countdown =
        if (!isRunning) this else copy(bankedMillis = elapsedAt(nowMillis), startedAtMillis = null)
}
