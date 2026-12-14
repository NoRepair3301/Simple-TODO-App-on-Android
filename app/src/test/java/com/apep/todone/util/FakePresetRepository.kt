package com.apep.todone.util

import com.apep.todone.data.preferences.PresetRepository
import com.apep.todone.domain.model.Pomodoro
import com.apep.todone.domain.model.Timer
import kotlinx.coroutines.flow.MutableStateFlow

/** In-memory [PresetRepository] for ViewModel tests. */
class FakePresetRepository : PresetRepository {
    private val timers = MutableStateFlow<List<Timer>>(emptyList())
    private val pomodoros = MutableStateFlow<List<Pomodoro>>(emptyList())

    override val timerPresets = timers
    override val pomodoroPresets = pomodoros

    override suspend fun addTimerPreset(timer: Timer) {
        if (timers.value.none { it.time == timer.time }) timers.value = timers.value + timer
    }

    override suspend fun removeTimerPreset(timer: Timer) {
        timers.value = timers.value.filterNot { it.time == timer.time }
    }

    override suspend fun addPomodoroPreset(pomodoro: Pomodoro) {
        if (pomodoro !in pomodoros.value) pomodoros.value = pomodoros.value + pomodoro
    }

    override suspend fun removePomodoroPreset(pomodoro: Pomodoro) {
        pomodoros.value = pomodoros.value - pomodoro
    }
}
