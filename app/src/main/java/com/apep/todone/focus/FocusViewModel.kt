package com.apep.todone.focus

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apep.todone.data.preferences.PresetRepository
import com.apep.todone.data.repository.TaskRepository
import com.apep.todone.domain.model.Pomodoro
import com.apep.todone.domain.model.Task
import com.apep.todone.domain.model.Time
import com.apep.todone.domain.model.Timer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** The two kinds of focus timer. */
enum class TimerKind { CLASSIC, POMODORO }

/** Whether the user is setting a session up or is in the middle of one. */
enum class FocusStage { SETUP, RUNNING }

/** The dialog currently open over the Focus screen, if any. */
sealed interface FocusDialog {
    data object None : FocusDialog

    /** Step 1: pick or create the tasks for the session. */
    data object AddTasks : FocusDialog

    /** Step 3 for a classic timer: pick hours, minutes and seconds. */
    data object EditClassic : FocusDialog

    /** Step 3 for a pomodoro: the five-question wizard, currently on [step] (1..[POMODORO_STEPS]). */
    data class EditPomodoro(val step: Int) : FocusDialog
}

/** Number of questions in the pomodoro wizard. */
const val POMODORO_STEPS = 5

/** The pomodoro wizard's answers, in whole minutes (work and breaks) and counts. */
data class PomodoroDraft(
    val workMinutes: Int = 25,
    val shortBreakMinutes: Int = 5,
    val longBreakMinutes: Int = 15,
    val sessionsPerSet: Int = 4,
    val sets: Int = 1,
) {
    /** The draft needs a work duration, a session and a set to make a valid [Pomodoro]. */
    val isValid: Boolean get() = workMinutes > 0 && sessionsPerSet >= 1 && sets >= 1

    fun toPomodoro(): Pomodoro = Pomodoro(
        workDuration = Time.ofMinutes(workMinutes),
        shortBreakDuration = Time.ofMinutes(shortBreakMinutes),
        longBreakDuration = Time.ofMinutes(longBreakMinutes),
        workSessionPerSet = sessionsPerSet,
        sets = sets,
    )

    companion object {
        fun from(pomodoro: Pomodoro) = PomodoroDraft(
            workMinutes = pomodoro.workDuration.totalSeconds / SECONDS_PER_MINUTE,
            shortBreakMinutes = pomodoro.shortBreakDuration.totalSeconds / SECONDS_PER_MINUTE,
            longBreakMinutes = pomodoro.longBreakDuration.totalSeconds / SECONDS_PER_MINUTE,
            sessionsPerSet = pomodoro.workSessionPerSet,
            sets = pomodoro.sets,
        )

        private const val SECONDS_PER_MINUTE = 60
    }
}

/**
 * Everything the Focus setup screen renders.
 *
 * @property availableTasks Tasks that are not done, offered in the "Add pending tasks" dialog.
 * @property sessionTasks The tasks picked for the session, done ones included.
 * @property timer The classic timer chosen for the session.
 * @property pomodoro The pomodoro chosen for the session.
 */
data class FocusUiState(
    val stage: FocusStage = FocusStage.SETUP,
    val dialog: FocusDialog = FocusDialog.None,
    val availableTasks: List<Task> = emptyList(),
    val selectedTaskIds: Set<Long> = emptySet(),
    val sessionTasks: List<Task> = emptyList(),
    val timerKind: TimerKind? = null,
    val timer: Timer = Timer(),
    val classicDraft: Time = Time.ofMinutes(DEFAULT_CLASSIC_MINUTES),
    val pomodoro: Pomodoro? = null,
    val pomodoroDraft: PomodoroDraft = PomodoroDraft(),
    val timerPresets: List<Timer> = emptyList(),
    val pomodoroPresets: List<Pomodoro> = emptyList(),
) {
    /** Step 2 unlocks once at least one task is picked. */
    val canChooseKind: Boolean get() = selectedTaskIds.isNotEmpty()

    /** Step 3 unlocks once a kind is chosen. */
    val canEditTimer: Boolean get() = canChooseKind && timerKind != null

    /** "Go !" is available once the chosen kind has a usable timer. */
    val canGo: Boolean
        get() = canChooseKind && when (timerKind) {
            TimerKind.CLASSIC -> timer.isConfigured
            TimerKind.POMODORO -> pomodoro != null
            null -> false
        }

    companion object {
        const val DEFAULT_CLASSIC_MINUTES = 45
    }
}

/**
 * ViewModel of the Focus screen's three-step setup: pick tasks, pick a timer type, adjust the timer.
 * Running the timer itself is the job of [TimerViewModel] and [PomodoroViewModel]; this ViewModel
 * only records the choices and whether a session is [FocusStage.RUNNING].
 */
class FocusViewModel(
    private val tasks: TaskRepository,
    private val presets: PresetRepository,
) : ViewModel() {

    private val local = MutableStateFlow(FocusUiState())

    val uiState: StateFlow<FocusUiState> = combine(
        local,
        tasks.observeTasks(),
        presets.timerPresets,
        presets.pomodoroPresets,
    ) { local, allTasks, timerPresets, pomodoroPresets ->
        local.copy(
            availableTasks = allTasks.filterNot { it.isDone },
            sessionTasks = allTasks.filter { it.taskId in local.selectedTaskIds },
            timerPresets = timerPresets,
            pomodoroPresets = pomodoroPresets,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), FocusUiState())

    // Step 1 -----------------------------------------------------------------------------------

    fun openAddTasks() = setDialog(FocusDialog.AddTasks)

    fun closeDialog() = setDialog(FocusDialog.None)

    /** Ticks or unticks a task for the session. */
    fun toggleTask(taskId: Long) {
        local.update {
            it.copy(selectedTaskIds = if (taskId in it.selectedTaskIds) it.selectedTaskIds - taskId else it.selectedTaskIds + taskId)
        }
    }

    /** Creates a new task from [label] and adds it to the session; blank labels are ignored. */
    fun addNewTask(label: String) {
        if (label.isBlank()) return
        viewModelScope.launch {
            val id = tasks.saveTask(Task(label = label.trim()))
            local.update { it.copy(selectedTaskIds = it.selectedTaskIds + id) }
        }
    }

    /** Adds one task to the session, used by "Focus Task" on the Tasks screen. */
    fun focusOnTask(taskId: Long) {
        local.update { it.copy(selectedTaskIds = it.selectedTaskIds + taskId) }
    }

    /** Checks or unchecks a session task while the timer runs. */
    fun onTaskCheckedChange(task: Task, isDone: Boolean) {
        val id = task.taskId ?: return
        viewModelScope.launch { tasks.setTaskDone(id, isDone) }
    }

    // Step 2 -----------------------------------------------------------------------------------

    fun selectKind(kind: TimerKind) {
        local.update { if (it.canChooseKind) it.copy(timerKind = kind) else it }
    }

    // Step 3: classic --------------------------------------------------------------------------

    /** Opens the editor for the chosen kind; does nothing before a kind is chosen. */
    fun openEditTimer() {
        local.update {
            when {
                !it.canEditTimer -> it
                it.timerKind == TimerKind.CLASSIC -> it.copy(
                    dialog = FocusDialog.EditClassic,
                    classicDraft = it.timer.time ?: it.classicDraft,
                )
                else -> it.copy(
                    dialog = FocusDialog.EditPomodoro(step = 1),
                    pomodoroDraft = it.pomodoro?.let(PomodoroDraft::from) ?: it.pomodoroDraft,
                )
            }
        }
    }

    fun updateClassicDraft(time: Time) {
        local.update { it.copy(classicDraft = time) }
    }

    /** Uses the drafted time as the session timer and closes the dialog; a zero time is rejected. */
    fun confirmClassic() {
        local.update {
            if (it.classicDraft.isZero) it
            else it.copy(timer = Timer(it.classicDraft), dialog = FocusDialog.None)
        }
    }

    fun saveClassicPreset() {
        val time = local.value.classicDraft
        if (time.isZero) return
        viewModelScope.launch { presets.addTimerPreset(Timer(time, isPreset = true, isFocusPreset = true)) }
    }

    fun selectTimerPreset(timer: Timer) {
        local.update { it.copy(timer = timer, timerKind = TimerKind.CLASSIC) }
    }

    fun removeTimerPreset(timer: Timer) {
        viewModelScope.launch { presets.removeTimerPreset(timer) }
    }

    // Step 3: pomodoro -------------------------------------------------------------------------

    fun updatePomodoroDraft(transform: (PomodoroDraft) -> PomodoroDraft) {
        local.update { it.copy(pomodoroDraft = transform(it.pomodoroDraft)) }
    }

    /** "Proceed": moves the wizard one question on, or stays on the last one. */
    fun nextPomodoroStep() {
        local.update {
            val dialog = it.dialog as? FocusDialog.EditPomodoro ?: return@update it
            it.copy(dialog = dialog.copy(step = (dialog.step + 1).coerceAtMost(POMODORO_STEPS)))
        }
    }

    /** Moves the wizard one question back, or closes it from the first one. */
    fun previousPomodoroStep() {
        local.update {
            val dialog = it.dialog as? FocusDialog.EditPomodoro ?: return@update it
            if (dialog.step == 1) it.copy(dialog = FocusDialog.None) else it.copy(dialog = dialog.copy(step = dialog.step - 1))
        }
    }

    /** "Set Pomodoro Timer": uses the answers as the session pomodoro and closes the wizard. */
    fun confirmPomodoro() {
        local.update {
            if (!it.pomodoroDraft.isValid) it
            else it.copy(pomodoro = it.pomodoroDraft.toPomodoro(), dialog = FocusDialog.None)
        }
    }

    fun savePomodoroPreset() {
        val draft = local.value.pomodoroDraft
        if (!draft.isValid) return
        viewModelScope.launch { presets.addPomodoroPreset(draft.toPomodoro().copy(isPreset = true)) }
    }

    fun selectPomodoroPreset(pomodoro: Pomodoro) {
        local.update { it.copy(pomodoro = pomodoro, timerKind = TimerKind.POMODORO) }
    }

    fun removePomodoroPreset(pomodoro: Pomodoro) {
        viewModelScope.launch { presets.removePomodoroPreset(pomodoro) }
    }

    // Running ----------------------------------------------------------------------------------

    /** "Go !": marks the session as running; the screen then starts the matching timer. */
    fun go() {
        local.update { if (it.canGo) it.copy(stage = FocusStage.RUNNING, dialog = FocusDialog.None) else it }
    }

    /** Returns to setup after a session ended, was stopped or timed out. */
    fun finishRun() {
        local.update { it.copy(stage = FocusStage.SETUP) }
    }

    private fun setDialog(dialog: FocusDialog) {
        local.update { it.copy(dialog = dialog) }
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
