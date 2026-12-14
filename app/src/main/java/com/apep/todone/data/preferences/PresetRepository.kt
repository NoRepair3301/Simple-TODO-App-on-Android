package com.apep.todone.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.apep.todone.domain.model.Pomodoro
import com.apep.todone.domain.model.Time
import com.apep.todone.domain.model.Timer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Saved focus timers and pomodoros ("My Presets"), newest last. */
interface PresetRepository {
    val timerPresets: Flow<List<Timer>>
    val pomodoroPresets: Flow<List<Pomodoro>>

    /** Saves [timer] as a preset; a duplicate is ignored and the list is capped at [MAX_PRESETS]. */
    suspend fun addTimerPreset(timer: Timer)

    suspend fun removeTimerPreset(timer: Timer)

    /** Saves [pomodoro] as a preset; a duplicate is ignored and the list is capped at [MAX_PRESETS]. */
    suspend fun addPomodoroPreset(pomodoro: Pomodoro)

    suspend fun removePomodoroPreset(pomodoro: Pomodoro)

    companion object {
        const val MAX_PRESETS = 10
    }
}

/**
 * Text format of the presets inside DataStore. A timer is its length in seconds; a pomodoro is
 * `work/shortBreak/longBreak/sessions/sets` with durations in seconds. Entries are comma separated
 * and malformed ones are skipped when reading.
 */
object PresetCodec {
    fun encodeTimers(timers: List<Timer>): String =
        timers.mapNotNull { it.time?.totalSeconds }.joinToString(",")

    fun decodeTimers(text: String): List<Timer> = text.split(",").mapNotNull { entry ->
        entry.toIntOrNull()?.takeIf { it > 0 }?.let {
            Timer(Time.fromTotalSeconds(it), isPreset = true, isFocusPreset = true)
        }
    }

    fun encodePomodoros(pomodoros: List<Pomodoro>): String = pomodoros.joinToString(",") {
        listOf(
            it.workDuration.totalSeconds,
            it.shortBreakDuration.totalSeconds,
            it.longBreakDuration.totalSeconds,
            it.workSessionPerSet,
            it.sets,
        ).joinToString("/")
    }

    fun decodePomodoros(text: String): List<Pomodoro> = text.split(",").mapNotNull { entry ->
        val parts = entry.split("/").map { it.toIntOrNull() ?: return@mapNotNull null }
        if (parts.size != POMODORO_FIELDS || parts[0] <= 0 || parts[3] < 1 || parts[4] < 1) {
            null
        } else {
            Pomodoro(
                workDuration = Time.fromTotalSeconds(parts[0]),
                shortBreakDuration = Time.fromTotalSeconds(parts[1]),
                longBreakDuration = Time.fromTotalSeconds(parts[2]),
                workSessionPerSet = parts[3],
                sets = parts[4],
                isPreset = true,
            )
        }
    }

    private const val POMODORO_FIELDS = 5
}

/** [PresetRepository] stored in Preferences DataStore using [PresetCodec]. */
class DataStorePresetRepository(private val dataStore: DataStore<Preferences>) : PresetRepository {

    override val timerPresets: Flow<List<Timer>> =
        dataStore.data.map { PresetCodec.decodeTimers(it[KEY_TIMERS].orEmpty()) }

    override val pomodoroPresets: Flow<List<Pomodoro>> =
        dataStore.data.map { PresetCodec.decodePomodoros(it[KEY_POMODOROS].orEmpty()) }

    override suspend fun addTimerPreset(timer: Timer) {
        val saved = timer.copy(isPreset = true, isFocusPreset = true)
        dataStore.edit { prefs ->
            val current = PresetCodec.decodeTimers(prefs[KEY_TIMERS].orEmpty())
            if (saved.isConfigured && current.none { it.time == saved.time }) {
                prefs[KEY_TIMERS] = PresetCodec.encodeTimers((current + saved).takeLast(PresetRepository.MAX_PRESETS))
            }
        }
    }

    override suspend fun removeTimerPreset(timer: Timer) {
        dataStore.edit { prefs ->
            val current = PresetCodec.decodeTimers(prefs[KEY_TIMERS].orEmpty())
            prefs[KEY_TIMERS] = PresetCodec.encodeTimers(current.filterNot { it.time == timer.time })
        }
    }

    override suspend fun addPomodoroPreset(pomodoro: Pomodoro) {
        val saved = pomodoro.copy(isPreset = true)
        dataStore.edit { prefs ->
            val current = PresetCodec.decodePomodoros(prefs[KEY_POMODOROS].orEmpty())
            if (current.none { it == saved }) {
                prefs[KEY_POMODOROS] =
                    PresetCodec.encodePomodoros((current + saved).takeLast(PresetRepository.MAX_PRESETS))
            }
        }
    }

    override suspend fun removePomodoroPreset(pomodoro: Pomodoro) {
        dataStore.edit { prefs ->
            val current = PresetCodec.decodePomodoros(prefs[KEY_POMODOROS].orEmpty())
            prefs[KEY_POMODOROS] = PresetCodec.encodePomodoros(current.filterNot { it == pomodoro.copy(isPreset = true) })
        }
    }

    private companion object {
        val KEY_TIMERS = stringPreferencesKey("focus_timer_presets")
        val KEY_POMODOROS = stringPreferencesKey("focus_pomodoro_presets")
    }
}
