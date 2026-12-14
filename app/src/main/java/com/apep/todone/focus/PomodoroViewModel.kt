package com.apep.todone.focus

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apep.todone.domain.model.Pomodoro
import com.apep.todone.domain.model.PomodoroPhase
import com.apep.todone.domain.model.PomodoroStep
import com.apep.todone.domain.model.Time
import com.apep.todone.domain.model.steps
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

/** Everything the pomodoro run screen renders. */
data class PomodoroUiState(
    val pomodoro: Pomodoro = Pomodoro.Classic,
    val phase: RunPhase = RunPhase.ADD,
    val stepIndex: Int = 0,
    val remainingMillis: Long = 0,
) {
    /** The block being run, or the first one while configuring. */
    val step: PomodoroStep get() = pomodoro.steps().let { it[stepIndex.coerceIn(it.indices)] }

    /** `true` during a work session. */
    val isWork: Boolean get() = step.phase == PomodoroPhase.WORK

    /** Remaining time of the current block, rounded up to whole seconds. */
    val remaining: Time get() = Time.fromTotalSeconds(((remainingMillis + MILLIS_PER_SECOND - 1) / MILLIS_PER_SECOND).toInt())

    /** Fraction of the current block that has elapsed, `0f..1f`. */
    val progress: Float
        get() {
            val total = step.duration.totalSeconds * MILLIS_PER_SECOND
            return if (total == 0L) 0f else 1f - remainingMillis.toFloat() / total
        }

    /** `Set: 1/2`. */
    val setLabel: String get() = "${step.set}/${pomodoro.sets}"

    /** `1/3`, the session or break number inside the set. */
    val numberLabel: String get() = "${step.number}/${pomodoro.workSessionPerSet}"

    private companion object {
        const val MILLIS_PER_SECOND = 1_000L
    }
}

/**
 * ViewModel of the pomodoro run. It walks through [steps] automatically: when a block finishes the
 * next one starts straight away, and after the last one the phase becomes [RunPhase.TIME_UP].
 *
 * Uses the same phases as [TimerViewModel]: [begin] (RUN), [pause] / [resume] (PAUSE), [stop] (STOP),
 * [dismiss] (END), [reset] (ADD).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class PomodoroViewModel(
    private val source: ElapsedTimeSource,
    private val tickMillis: Long = DEFAULT_TICK_MILLIS,
) : ViewModel() {

    private data class Core(
        val pomodoro: Pomodoro = Pomodoro.Classic,
        val phase: RunPhase = RunPhase.ADD,
        val stepIndex: Int = 0,
        val countdown: Countdown = Countdown(0),
    ) {
        fun toUiState(remaining: Long) = PomodoroUiState(pomodoro, phase, stepIndex, remaining)
    }

    private val core = MutableStateFlow(Core())

    val uiState: StateFlow<PomodoroUiState> = core
        .flatMapLatest { core ->
            if (core.phase == RunPhase.RUN) {
                flow {
                    while (true) {
                        val now = source.elapsedRealtimeMillis()
                        if (core.countdown.isFinishedAt(now)) {
                            advance(core)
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
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), PomodoroUiState())

    private fun countdownFor(pomodoro: Pomodoro, index: Int) =
        Countdown(pomodoro.steps()[index].duration.totalSeconds * MILLIS_PER_SECOND)

    /**
     * Moves to the next block, or to TIME_UP after the last. The next block starts at the exact
     * instant the finished one ran out, so time is not lost when the UI was not ticking.
     */
    private fun advance(ran: Core) {
        core.update {
            if (it !== ran) return@update it
            val countdown = it.countdown
            val finishedAt = (countdown.startedAtMillis ?: 0) + countdown.totalMillis - countdown.bankedMillis
            val next = it.stepIndex + 1
            if (next >= it.pomodoro.steps().size) {
                it.copy(phase = RunPhase.TIME_UP)
            } else {
                it.copy(stepIndex = next, countdown = countdownFor(it.pomodoro, next).startedAt(finishedAt))
            }
        }
    }

    /** Chooses the pomodoro to run; only while configuring. */
    fun setPomodoro(pomodoro: Pomodoro) {
        core.update {
            if (it.phase != RunPhase.ADD) it else Core(pomodoro, RunPhase.ADD, 0, countdownFor(pomodoro, 0))
        }
    }

    /** Starts the first work session. */
    fun begin() {
        core.update {
            if (it.phase != RunPhase.ADD) it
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

    /** Back to configuring with the same pomodoro ready to run again. */
    fun reset() {
        core.update { Core(it.pomodoro, RunPhase.ADD, 0, countdownFor(it.pomodoro, 0)) }
    }

    private companion object {
        const val MILLIS_PER_SECOND = 1_000L
        const val DEFAULT_TICK_MILLIS = 100L
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
