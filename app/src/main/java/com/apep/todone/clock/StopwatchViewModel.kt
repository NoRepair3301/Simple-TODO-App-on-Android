package com.apep.todone.clock

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apep.todone.domain.model.Time
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

/** Where the stopwatch is in its start / pause / reset cycle. */
enum class StopwatchStatus { IDLE, RUNNING, PAUSED }

/** Everything the stopwatch renders. */
data class StopwatchUiState(
    val status: StopwatchStatus = StopwatchStatus.IDLE,
    val elapsedMillis: Long = 0,
) {
    /** The whole seconds elapsed, as a [Time]. */
    val time: Time get() = Time.fromTotalSeconds((elapsedMillis / MILLIS_PER_SECOND).toInt())

    /** Hundredths of a second, `0..99`. */
    val centiseconds: Int get() = (elapsedMillis % MILLIS_PER_SECOND / MILLIS_PER_CENTISECOND).toInt()

    /** `MM:SS`, or `HH:MM:SS` once an hour has passed. */
    val timeText: String
        get() = with(time) {
            if (hr > 0) toClockString() else toClockString().substring(HOURS_PREFIX_LENGTH)
        }

    /** Reset is available as soon as there is something to reset. */
    val canReset: Boolean get() = elapsedMillis > 0

    private companion object {
        const val MILLIS_PER_SECOND = 1_000L
        const val MILLIS_PER_CENTISECOND = 10L
        const val HOURS_PREFIX_LENGTH = 3
    }
}

/**
 * ViewModel of the stopwatch tool. Elapsed time is computed from the monotonic [source] clock, so
 * it stays exact however often (or rarely) the UI refreshes; [tickMillis] only sets the refresh rate.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class StopwatchViewModel(
    private val source: ClockSource,
    private val tickMillis: Long = DEFAULT_TICK_MILLIS,
) : ViewModel() {

    private data class Core(
        val status: StopwatchStatus = StopwatchStatus.IDLE,
        val bankedMillis: Long = 0,
        val startedAtMillis: Long = 0,
    ) {
        fun elapsedAt(nowMillis: Long): Long =
            bankedMillis + if (status == StopwatchStatus.RUNNING) nowMillis - startedAtMillis else 0
    }

    private val core = MutableStateFlow(Core())

    /** The stopwatch reading; refreshes every [tickMillis] while running and observed. */
    val uiState: StateFlow<StopwatchUiState> = core
        .flatMapLatest { core ->
            if (core.status == StopwatchStatus.RUNNING) {
                flow {
                    while (true) {
                        emit(core to core.elapsedAt(source.elapsedRealtimeMillis()))
                        delay(tickMillis)
                    }
                }
            } else {
                flowOf(core to core.bankedMillis)
            }
        }
        .map { (core, elapsed) -> StopwatchUiState(core.status, elapsed) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), StopwatchUiState())

    /** Starts, or resumes after a pause. */
    fun start() {
        core.update {
            if (it.status == StopwatchStatus.RUNNING) it
            else it.copy(status = StopwatchStatus.RUNNING, startedAtMillis = source.elapsedRealtimeMillis())
        }
    }

    /** Freezes the elapsed time; [start] continues from it. */
    fun pause() {
        core.update {
            if (it.status != StopwatchStatus.RUNNING) it
            else Core(StopwatchStatus.PAUSED, it.elapsedAt(source.elapsedRealtimeMillis()))
        }
    }

    /** Stops and clears the stopwatch back to `00:00.00`. */
    fun reset() {
        core.value = Core()
    }

    private companion object {
        const val DEFAULT_TICK_MILLIS = 30L
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
