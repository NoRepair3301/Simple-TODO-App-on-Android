package com.apep.todone.clock

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.time.ZonedDateTime

/** The tools of the Clock screen. */
enum class ClockMode { CLOCK, STOPWATCH }

/** Colour choices for the digital readout; the UI maps each to a concrete colour. */
enum class ClockAccent { BLUE, GREEN, ORANGE, PINK, WHITE }

/**
 * Everything the Clock screen renders.
 *
 * @property now The instant being displayed.
 * @property isDimmed Whether the screen brightness is turned down for night use.
 * @property timeZoneMismatch `true` when the device is not set to follow the network time zone.
 */
data class ClockUiState(
    val mode: ClockMode = ClockMode.CLOCK,
    val now: ZonedDateTime,
    val accent: ClockAccent = ClockAccent.BLUE,
    val isDimmed: Boolean = false,
    val timeZoneMismatch: Boolean = false,
    val timeZoneAlertDismissed: Boolean = false,
) {
    /** Formatted strings for [now]. */
    val display: ClockDisplay get() = now.toClockDisplay()

    /** The "your time is not set to match your time zone" banner is showing. */
    val showTimeZoneAlert: Boolean get() = timeZoneMismatch && !timeZoneAlertDismissed
}

/** ViewModel of the Clock screen: the ticking clock plus its display preferences. */
class ClockViewModel(private val source: ClockSource) : ViewModel() {

    private data class Local(
        val mode: ClockMode = ClockMode.CLOCK,
        val accent: ClockAccent = ClockAccent.BLUE,
        val isDimmed: Boolean = false,
        val alertDismissed: Boolean = false,
    )

    private val local = MutableStateFlow(Local())

    /** Emits the current time, then once at the start of every second while observed. */
    private val ticks = flow {
        while (true) {
            val now = source.now()
            emit(now)
            delay(MILLIS_PER_SECOND - now.nano / NANOS_PER_MILLI)
        }
    }

    /** The clock and its display options; ticks once a second while something observes it. */
    val uiState: StateFlow<ClockUiState> = combine(local, ticks) { local, now ->
        ClockUiState(
            mode = local.mode,
            now = now,
            accent = local.accent,
            isDimmed = local.isDimmed,
            timeZoneMismatch = !source.isTimeZoneAutomatic(),
            timeZoneAlertDismissed = local.alertDismissed,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = ClockUiState(now = source.now(), timeZoneMismatch = !source.isTimeZoneAutomatic()),
    )

    private val fullScreen = MutableStateFlow(false)

    /** Whether the Clock is in full-screen mode; the shell hides its chrome while `true`. */
    val isFullScreen: StateFlow<Boolean> = fullScreen.asStateFlow()

    /** Switches between the clock and the stopwatch. */
    fun selectMode(mode: ClockMode) {
        local.update { it.copy(mode = mode) }
    }

    /** Switches to the next colour of the digital readout. */
    fun cycleAccent() {
        local.update { it.copy(accent = ClockAccent.entries[(it.accent.ordinal + 1) % ClockAccent.entries.size]) }
    }

    /** Turns the dimmed night display on or off. */
    fun toggleDim() {
        local.update { it.copy(isDimmed = !it.isDimmed) }
    }

    /** Enters or leaves full-screen mode (press and hold on the clock). */
    fun toggleFullScreen() {
        val next = !fullScreen.value
        fullScreen.value = next
    }

    /** Hides the time zone banner; the warning icon stays. */
    fun dismissTimeZoneAlert() {
        local.update { it.copy(alertDismissed = true) }
    }

    private companion object {
        const val MILLIS_PER_SECOND = 1_000L
        const val NANOS_PER_MILLI = 1_000_000L
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
