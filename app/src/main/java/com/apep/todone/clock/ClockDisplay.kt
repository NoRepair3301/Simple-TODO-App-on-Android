package com.apep.todone.clock

import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * The strings the Clock screen shows for one instant.
 *
 * @property time Twelve-hour time without a leading zero on the hour, e.g. `6:05:56`.
 * @property period `AM` or `PM`.
 * @property date Upper-case date line, e.g. `MON - AUG 17, 2026`.
 * @property zone Zone abbreviation and offset, e.g. `IST (+0530)`.
 */
data class ClockDisplay(
    val time: String,
    val period: String,
    val date: String,
    val zone: String,
)

private val TimeFormatter = DateTimeFormatter.ofPattern("h:mm:ss", Locale.ENGLISH)
private val PeriodFormatter = DateTimeFormatter.ofPattern("a", Locale.ENGLISH)
private val DateFormatter = DateTimeFormatter.ofPattern("EEE - MMM d, yyyy", Locale.ENGLISH)
private val ZoneFormatter = DateTimeFormatter.ofPattern("z", Locale.ENGLISH)
private val OffsetFormatter = DateTimeFormatter.ofPattern("xx", Locale.ENGLISH)

/** Formats this instant the way the Clock screen shows it. */
fun ZonedDateTime.toClockDisplay(): ClockDisplay = ClockDisplay(
    time = format(TimeFormatter),
    period = format(PeriodFormatter).uppercase(Locale.ENGLISH),
    date = format(DateFormatter).uppercase(Locale.ENGLISH),
    zone = "${format(ZoneFormatter)} (${format(OffsetFormatter)})",
)
