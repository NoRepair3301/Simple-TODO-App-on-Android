package com.apep.todone.domain.model

import java.util.Locale

/**
 * A duration expressed as hours, minutes and seconds.
 *
 * Minutes and seconds must be in `0..59`; use [fromTotalSeconds] to normalise arbitrary durations.
 */
data class Time(val hr: Int = 0, val min: Int = 0, val sec: Int = 0) : Comparable<Time> {
    init {
        require(hr >= 0) { "hr must not be negative" }
        require(min in 0..59) { "min must be in 0..59" }
        require(sec in 0..59) { "sec must be in 0..59" }
    }

    /** The whole duration in seconds. */
    val totalSeconds: Int get() = hr * SECONDS_PER_HOUR + min * SECONDS_PER_MINUTE + sec

    /** `true` for `00:00:00`. */
    val isZero: Boolean get() = totalSeconds == 0

    operator fun plus(other: Time): Time = fromTotalSeconds(totalSeconds + other.totalSeconds)

    /** Subtracts [other], never going below zero. */
    operator fun minus(other: Time): Time = fromTotalSeconds((totalSeconds - other.totalSeconds).coerceAtLeast(0))

    override fun compareTo(other: Time): Int = totalSeconds.compareTo(other.totalSeconds)

    /** Formats as `HH:MM:SS`. */
    fun toClockString(): String = String.format(Locale.ROOT, "%02d:%02d:%02d", hr, min, sec)

    companion object {
        private const val SECONDS_PER_MINUTE = 60
        private const val SECONDS_PER_HOUR = 3600

        val ZERO = Time()

        /** Builds a [Time] from a number of seconds; negative values are clamped to zero. */
        fun fromTotalSeconds(totalSeconds: Int): Time {
            val total = totalSeconds.coerceAtLeast(0)
            return Time(
                hr = total / SECONDS_PER_HOUR,
                min = total % SECONDS_PER_HOUR / SECONDS_PER_MINUTE,
                sec = total % SECONDS_PER_MINUTE,
            )
        }

        /** Builds a [Time] from whole minutes. */
        fun ofMinutes(minutes: Int): Time = fromTotalSeconds(minutes * SECONDS_PER_MINUTE)
    }
}
