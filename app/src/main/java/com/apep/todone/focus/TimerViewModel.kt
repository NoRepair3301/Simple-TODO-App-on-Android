package com.apep.todone.focus

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apep.todone.domain.model.Time
import com.apep.todone.domain.model.Timer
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

/** Where a countdown is in its life: shared by the classic timer and the pomodoro. */
enum class RunPhase {
    /** Being configured; nothing is counting. */
    ADD,

    /** Counting down. */
    RUN,

    /** Counting is frozen and can be resumed. */
    PAUSE,

    /** Ended early by the user. */
    STOP,

    /** The countdown reached zero. */
    TIME_UP,

    /** Dismissed; the screen returns to setup. */
    END,
}

/** Everything the classic timer run screen renders. */
data class TimerUiState(
    val timer: Timer = Timer(),
    val phase: RunPhase = RunPhase.ADD,
    val totalMillis: Long = 0,
    val remainingMillis: Long = 0,
) {
    /** Remaining time rounded up to whole seconds, so `00:00:00` only shows at zero. */
    val remaining: Time get() = Time.fromTotalSeconds(((remainingMillis + MILLIS_PER_SECOND - 1) / MILLIS_PER_SECOND).toInt())

    /** Fraction of the countdown that has elapsed, `0f..1f`. */
    val progress: Float get() = if (totalMillis == 0L) 0f else 1f - remainingMillis.toFloat() / totalMillis

    /** The timer can be started. */
    val canStart: Boolean get() = phase == RunPhase.ADD && timer.isConfigured

    private companion object {
        const val MILLIS_PER_SECOND = 1_000L
    }
}

/**
 * ViewModel of the classic focus timer. Remaining time is derived from the monotonic [source], so
 * it stays exact however often the UI refreshes; [tickMillis] only sets the refresh rate.
 *
 * Flow: [setTimer] (ADD) → [start] (RUN) ⇄ [pause] / [resume] (PAUSE) → [stop] (STOP) or time
 * runs out (TIME_UP) → [dismiss] (END) → [reset] (ADD).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class TimerViewModel(
    private val source: ElapsedTimeSource,
    private val tickMillis: Long = DEFAULT_TICK_MILLIS,
) : ViewModel() {

    private data class Core(
        val timer: Timer = Timer(),
        val phase: RunPhase = RunPhase.ADD,
        val countdown: Countdown = Countdown(0),
    )

    private val core = MutableStateFlow(Core())

    val uiState: StateFlow<TimerUiState> = core
        .flatMapLatest { core ->
            if (core.phase == RunPhase.RUN) {
                flow {
                    while (true) {
                        val now = source.elapsedRealtimeMillis()
                        if (core.countdown.isFinishedAt(now)) {
                            timeUp(core)
                            break
                        }
                        emit(core.toUiState(core.countdown.remainingAt(now)))
                        delay(tickMillis)
                    }
                }
            } else {
                flowOf(core.toUiState(core.countdown.remainingAt(source.elapsedRealtimeMillis())))
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), TimerUiState())

    private fun Core.toUiState(remaining: Long) =
        TimerUiState(timer, phase, countdown.totalMillis, remaining)

    private fun timeUp(ran: Core) {
        core.update { if (it === ran) it.copy(phase = RunPhase.TIME_UP) else it }
    }

    /** Chooses the timer to run; only while configuring. */
    fun setTimer(timer: Timer) {
        core.update {
            if (it.phase != RunPhase.ADD) it
            else Core(timer, RunPhase.ADD, Countdown(timer.time?.totalSeconds?.times(MILLIS_PER_SECOND) ?: 0))
        }
    }

    /** Starts the configured timer. */
    fun start() {
        core.update {
            if (it.phase != RunPhase.ADD || !it.timer.isConfigured) it
            else it.copy(phase = RunPhase.RUN, countdown = it.countdown.startedAt(source.elapsedRealtimeMillis()))
        }
    }

    fun pause() {
        core.update {
            if (it.phase != RunPhase.RUN) it
            else it.copy(phase = RunPhase.PAUSE, countdown = it.countdown.pausedAt(source.elapsedRealtimeMillis()))
        }
    }

    fun resume() {
        core.update {
            if (it.phase != RunPhase.PAUSE) it
            else it.copy(phase = RunPhase.RUN, countdown = it.countdown.startedAt(source.elapsedRealtimeMillis()))
        }
    }

    /** Ends the run early. */
    fun stop() {
        core.update {
            if (it.phase != RunPhase.RUN && it.phase != RunPhase.PAUSE) it
            else it.copy(phase = RunPhase.STOP, countdown = it.countdown.pausedAt(source.elapsedRealtimeMillis()))
        }
    }

    /** Acknowledges a stopped or finished run. */
    fun dismiss() {
        core.update {
            if (it.phase != RunPhase.STOP && it.phase != RunPhase.TIME_UP) it else it.copy(phase = RunPhase.END)
        }
    }

    /** Back to configuring, keeping the same timer ready to run again. */
    fun reset() {
        core.update { Core(it.timer, RunPhase.ADD, Countdown(it.countdown.totalMillis)) }
    }

    private companion object {
        const val MILLIS_PER_SECOND = 1_000L
        const val DEFAULT_TICK_MILLIS = 100L
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
