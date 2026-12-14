package com.apep.todone.domain.model

/**
 * A pomodoro configuration: alternating work and break periods grouped into sets.
 *
 * @property workDuration Length of one work session.
 * @property shortBreakDuration Break between work sessions inside a set.
 * @property longBreakDuration Break after the last work session of a set.
 * @property workSessionPerSet Number of work sessions in one set.
 * @property sets Number of sets to run.
 * @property isPreset `true` when saved as a preset.
 */
data class Pomodoro(
    val workDuration: Time = Time.ofMinutes(25),
    val shortBreakDuration: Time = Time.ofMinutes(5),
    val longBreakDuration: Time = Time.ofMinutes(15),
    val workSessionPerSet: Int = 4,
    val sets: Int = 1,
    val isPreset: Boolean = false,
) {
    init {
        require(!workDuration.isZero) { "workDuration must be greater than zero" }
        require(workSessionPerSet >= 1) { "workSessionPerSet must be at least 1" }
        require(sets >= 1) { "sets must be at least 1" }
    }

    /** Total number of work sessions across all sets. */
    val totalWorkSessions: Int get() = workSessionPerSet * sets

    /**
     * Total running time: every work session plus the breaks between them. The last session of a
     * set is followed by the long break, except after the final set where nothing follows.
     */
    val totalDuration: Time
        get() {
            var seconds = totalWorkSessions * workDuration.totalSeconds
            seconds += sets * (workSessionPerSet - 1) * shortBreakDuration.totalSeconds
            seconds += (sets - 1) * longBreakDuration.totalSeconds
            return Time.fromTotalSeconds(seconds)
        }

    companion object {
        /** The classic 25 / 5 / 15 pomodoro. */
        val Classic = Pomodoro(isPreset = true)
    }
}
