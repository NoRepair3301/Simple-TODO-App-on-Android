package com.apep.todone.domain.model

/** What a [PomodoroStep] asks of the user. */
enum class PomodoroPhase { WORK, SHORT_BREAK, LONG_BREAK }

/**
 * One block of a running [Pomodoro].
 *
 * @property phase Work, short break or long break.
 * @property duration How long the block lasts.
 * @property set The set this block belongs to, from 1.
 * @property number The work session or break number inside the set, from 1. The break that follows
 * session `n` is break `n`, so the last break of a set is the long one.
 */
data class PomodoroStep(
    val phase: PomodoroPhase,
    val duration: Time,
    val set: Int,
    val number: Int,
) {
    /** `true` for both kinds of break. */
    val isBreak: Boolean get() = phase != PomodoroPhase.WORK
}

/**
 * Expands the configuration into the ordered list of blocks to run: for every set, each work
 * session followed by a short break, with the long break after the last session of every set but
 * the final one. The sum of the durations equals [Pomodoro.totalDuration].
 */
fun Pomodoro.steps(): List<PomodoroStep> = buildList {
    for (set in 1..sets) {
        for (session in 1..workSessionPerSet) {
            add(PomodoroStep(PomodoroPhase.WORK, workDuration, set, session))
            val lastOfSet = session == workSessionPerSet
            val lastOfAll = lastOfSet && set == sets
            when {
                lastOfAll -> Unit
                lastOfSet -> add(PomodoroStep(PomodoroPhase.LONG_BREAK, longBreakDuration, set, session))
                else -> add(PomodoroStep(PomodoroPhase.SHORT_BREAK, shortBreakDuration, set, session))
            }
        }
    }
}
