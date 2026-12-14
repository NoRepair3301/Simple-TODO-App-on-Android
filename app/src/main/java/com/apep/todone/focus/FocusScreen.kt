package com.apep.todone.focus

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.apep.todone.R
import com.apep.todone.domain.model.PomodoroPhase
import com.apep.todone.domain.model.Time

/**
 * Stateful entry point of the Focus screen. [FocusViewModel] owns the setup and the choice of
 * timer; [TimerViewModel] and [PomodoroViewModel] run the chosen one. This composable is the glue:
 * it starts the right timer on "Go !" and returns to setup once a run has been dismissed.
 */
@Composable
fun FocusScreen(
    viewModel: FocusViewModel,
    timerViewModel: TimerViewModel,
    pomodoroViewModel: PomodoroViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val timer by timerViewModel.uiState.collectAsStateWithLifecycle()
    val pomodoro by pomodoroViewModel.uiState.collectAsStateWithLifecycle()

    // A stopped or timed-out run is acknowledged with "Done" (phase END), which returns to setup.
    LaunchedEffect(timer.phase) {
        if (timer.phase == RunPhase.END) {
            timerViewModel.reset()
            viewModel.finishRun()
        }
    }
    LaunchedEffect(pomodoro.phase) {
        if (pomodoro.phase == RunPhase.END) {
            pomodoroViewModel.reset()
            viewModel.finishRun()
        }
    }

    val running = state.stage == FocusStage.RUNNING
    BackHandler(enabled = running) {
        when (state.timerKind) {
            TimerKind.CLASSIC -> timerViewModel.stop()
            TimerKind.POMODORO -> pomodoroViewModel.stop()
            null -> viewModel.finishRun()
        }
    }

    Box(modifier.fillMaxSize()) {
        if (running) {
            when (state.timerKind) {
                TimerKind.POMODORO -> FocusRunContent(
                    display = pomodoro.toDisplay(),
                    tasks = state.sessionTasks,
                    actions = RunActions(
                        onPause = pomodoroViewModel::pause,
                        onResume = pomodoroViewModel::resume,
                        onStop = pomodoroViewModel::stop,
                        onDone = pomodoroViewModel::dismiss,
                        onTaskCheckedChange = viewModel::onTaskCheckedChange,
                    ),
                )
                else -> FocusRunContent(
                    display = timer.toDisplay(),
                    tasks = state.sessionTasks,
                    actions = RunActions(
                        onPause = timerViewModel::pause,
                        onResume = timerViewModel::resume,
                        onStop = timerViewModel::stop,
                        onDone = timerViewModel::dismiss,
                        onTaskCheckedChange = viewModel::onTaskCheckedChange,
                    ),
                )
            }
        } else {
            FocusSetupContent(
                state = state,
                actions = FocusSetupActions(
                    onAddTasks = viewModel::openAddTasks,
                    onSelectKind = viewModel::selectKind,
                    onEditTimer = viewModel::openEditTimer,
                    onSelectTimerPreset = viewModel::selectTimerPreset,
                    onSelectPomodoroPreset = viewModel::selectPomodoroPreset,
                    onRemoveTimerPreset = viewModel::removeTimerPreset,
                    onRemovePomodoroPreset = viewModel::removePomodoroPreset,
                    onGo = {
                        when (state.timerKind) {
                            TimerKind.CLASSIC -> {
                                timerViewModel.setTimer(state.timer)
                                timerViewModel.start()
                            }
                            TimerKind.POMODORO -> state.pomodoro?.let {
                                pomodoroViewModel.setPomodoro(it)
                                pomodoroViewModel.begin()
                            }
                            null -> Unit
                        }
                        viewModel.go()
                    },
                ),
            )
        }
    }

    FocusDialogHost(state, viewModel)
}

@Composable
private fun FocusDialogHost(state: FocusUiState, viewModel: FocusViewModel) {
    when (val dialog = state.dialog) {
        FocusDialog.None -> Unit
        FocusDialog.AddTasks -> AddTasksDialog(
            availableTasks = state.availableTasks,
            sessionTasks = state.sessionTasks,
            selectedTaskIds = state.selectedTaskIds,
            onToggleTask = viewModel::toggleTask,
            onAddNewTask = viewModel::addNewTask,
            onProceed = viewModel::closeDialog,
        )
        FocusDialog.EditClassic -> ClassicTimerDialog(
            time = state.classicDraft,
            onTimeChange = viewModel::updateClassicDraft,
            onSet = viewModel::confirmClassic,
            onSavePreset = viewModel::saveClassicPreset,
            onDismiss = viewModel::closeDialog,
        )
        is FocusDialog.EditPomodoro -> PomodoroWizardDialog(
            step = dialog.step,
            draft = state.pomodoroDraft,
            onDraftChange = viewModel::updatePomodoroDraft,
            onProceed = viewModel::nextPomodoroStep,
            onBack = viewModel::previousPomodoroStep,
            onSet = viewModel::confirmPomodoro,
            onSavePreset = viewModel::savePomodoroPreset,
        )
    }
}

@Composable
private fun TimerUiState.toDisplay(): RunDisplay = RunDisplay(
    setText = null,
    positionText = null,
    totalText = Time.fromTotalSeconds((totalMillis / MILLIS_PER_SECOND).toInt()).toClockString(),
    timeText = remaining.toRunText(),
    progress = progress,
    label = stringResource(phaseLabel(phase, R.string.focus_run_focus)),
    isRelax = false,
    phase = phase,
)

@Composable
private fun PomodoroUiState.toDisplay(): RunDisplay {
    val step = step
    return RunDisplay(
        setText = setLabel,
        positionText = stringResource(
            if (step.isBreak) R.string.focus_run_break else R.string.focus_run_session,
            numberLabel,
        ),
        totalText = step.duration.toClockString(),
        timeText = remaining.toRunText(),
        progress = progress,
        label = stringResource(phaseLabel(phase, if (step.phase == PomodoroPhase.WORK) R.string.focus_run_work else R.string.focus_run_relax)),
        isRelax = step.isBreak,
        phase = phase,
    )
}

private fun phaseLabel(phase: RunPhase, running: Int): Int = when (phase) {
    RunPhase.PAUSE -> R.string.focus_run_paused
    RunPhase.TIME_UP, RunPhase.STOP -> R.string.focus_run_time_up
    else -> running
}

private const val MILLIS_PER_SECOND = 1_000L
