package com.apep.todone.focus

import app.cash.turbine.test
import com.apep.todone.data.repository.TaskRepository
import com.apep.todone.domain.model.Pomodoro
import com.apep.todone.domain.model.Task
import com.apep.todone.domain.model.Time
import com.apep.todone.domain.model.Timer
import com.apep.todone.util.FakePresetRepository
import com.apep.todone.util.MainDispatcherRule
import com.apep.todone.util.fakeTaskRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class FocusViewModelTest {
    @get:Rule
    val mainRule = MainDispatcherRule()

    private lateinit var tasks: TaskRepository
    private lateinit var presets: FakePresetRepository
    private lateinit var viewModel: FocusViewModel

    @Before
    fun setUp() {
        tasks = fakeTaskRepository()
        presets = FakePresetRepository()
        viewModel = FocusViewModel(tasks, presets)
    }

    private fun settle() = mainRule.dispatcher.scheduler.runCurrent()

    private suspend fun FocusViewModel.current(): FocusUiState {
        var result = FocusUiState()
        uiState.test { settle(); result = expectMostRecentItem() }
        return result
    }

    @Test
    fun `starts in setup with later steps locked`() = runTest {
        val state = viewModel.current()
        assertEquals(FocusStage.SETUP, state.stage)
        assertFalse(state.canChooseKind)
        assertFalse(state.canEditTimer)
        assertFalse(state.canGo)
    }

    @Test
    fun `offers only pending tasks in step 1`() = runTest {
        tasks.saveTask(Task(label = "open"))
        tasks.saveTask(Task(label = "finished", isDone = true))
        assertEquals(listOf("open"), viewModel.current().availableTasks.map { it.label })
    }

    @Test
    fun `picking a task unlocks step 2`() = runTest {
        val id = tasks.saveTask(Task(label = "open"))
        viewModel.toggleTask(id)
        val state = viewModel.current()
        assertTrue(state.canChooseKind)
        assertEquals(listOf("open"), state.sessionTasks.map { it.label })
        viewModel.toggleTask(id)
        assertFalse(viewModel.current().canChooseKind)
    }

    @Test
    fun `new task is created and picked`() = runTest {
        viewModel.addNewTask("  Write report ")
        val state = viewModel.current()
        assertEquals(listOf("Write report"), state.sessionTasks.map { it.label })
        assertEquals(1, tasks.observeTasks().first().size)
    }

    @Test
    fun `blank new task is ignored`() = runTest {
        viewModel.addNewTask("   ")
        assertTrue(tasks.observeTasks().first().isEmpty())
    }

    @Test
    fun `focusOnTask preselects a task from the Tasks screen`() = runTest {
        val id = tasks.saveTask(Task(label = "open"))
        viewModel.focusOnTask(id)
        assertTrue(viewModel.current().canChooseKind)
    }

    @Test
    fun `kind cannot be chosen before a task is picked`() = runTest {
        viewModel.selectKind(TimerKind.CLASSIC)
        assertEquals(null, viewModel.current().timerKind)
    }

    @Test
    fun `classic flow sets the timer and enables go`() = runTest {
        viewModel.focusOnTask(tasks.saveTask(Task(label = "open")))
        viewModel.selectKind(TimerKind.CLASSIC)
        viewModel.openEditTimer()
        assertEquals(FocusDialog.EditClassic, viewModel.current().dialog)

        viewModel.updateClassicDraft(Time(0, 30, 0))
        viewModel.confirmClassic()
        val state = viewModel.current()
        assertEquals(FocusDialog.None, state.dialog)
        assertEquals(Time(0, 30, 0), state.timer.time)
        assertTrue(state.canGo)
    }

    @Test
    fun `a zero classic time is rejected`() = runTest {
        viewModel.focusOnTask(tasks.saveTask(Task(label = "open")))
        viewModel.selectKind(TimerKind.CLASSIC)
        viewModel.openEditTimer()
        viewModel.updateClassicDraft(Time.ZERO)
        viewModel.confirmClassic()
        val state = viewModel.current()
        assertEquals(FocusDialog.EditClassic, state.dialog)
        assertFalse(state.canGo)
    }

    @Test
    fun `pomodoro wizard walks five steps and builds the pomodoro`() = runTest {
        viewModel.focusOnTask(tasks.saveTask(Task(label = "open")))
        viewModel.selectKind(TimerKind.POMODORO)
        viewModel.openEditTimer()
        assertEquals(FocusDialog.EditPomodoro(1), viewModel.current().dialog)

        viewModel.updatePomodoroDraft { it.copy(workMinutes = 50, shortBreakMinutes = 10, longBreakMinutes = 30, sessionsPerSet = 3, sets = 2) }
        repeat(POMODORO_STEPS + 2) { viewModel.nextPomodoroStep() }
        assertEquals(FocusDialog.EditPomodoro(POMODORO_STEPS), viewModel.current().dialog)

        viewModel.confirmPomodoro()
        val state = viewModel.current()
        assertEquals(
            Pomodoro(Time.ofMinutes(50), Time.ofMinutes(10), Time.ofMinutes(30), workSessionPerSet = 3, sets = 2),
            state.pomodoro,
        )
        assertTrue(state.canGo)
    }

    @Test
    fun `previous step goes back and closes from the first`() = runTest {
        viewModel.focusOnTask(tasks.saveTask(Task(label = "open")))
        viewModel.selectKind(TimerKind.POMODORO)
        viewModel.openEditTimer()
        viewModel.nextPomodoroStep()
        viewModel.previousPomodoroStep()
        assertEquals(FocusDialog.EditPomodoro(1), viewModel.current().dialog)
        viewModel.previousPomodoroStep()
        assertEquals(FocusDialog.None, viewModel.current().dialog)
    }

    @Test
    fun `pomodoro with no work time is rejected`() = runTest {
        viewModel.focusOnTask(tasks.saveTask(Task(label = "open")))
        viewModel.selectKind(TimerKind.POMODORO)
        viewModel.openEditTimer()
        viewModel.updatePomodoroDraft { it.copy(workMinutes = 0) }
        viewModel.confirmPomodoro()
        assertFalse(viewModel.current().canGo)
    }

    @Test
    fun `presets are saved and can be selected`() = runTest {
        viewModel.focusOnTask(tasks.saveTask(Task(label = "open")))
        viewModel.selectKind(TimerKind.CLASSIC)
        viewModel.openEditTimer()
        viewModel.updateClassicDraft(Time(1, 0, 0))
        viewModel.saveClassicPreset()
        viewModel.updatePomodoroDraft { it.copy(workMinutes = 40) }
        viewModel.savePomodoroPreset()

        val state = viewModel.current()
        assertEquals(listOf(Time(1, 0, 0)), state.timerPresets.map { it.time })
        assertEquals(1, state.pomodoroPresets.size)

        viewModel.selectTimerPreset(state.timerPresets.single())
        assertEquals(Time(1, 0, 0), viewModel.current().timer.time)
        viewModel.selectPomodoroPreset(state.pomodoroPresets.single())
        val chosen = viewModel.current()
        assertEquals(TimerKind.POMODORO, chosen.timerKind)
        assertEquals(Time.ofMinutes(40), chosen.pomodoro!!.workDuration)

        viewModel.removeTimerPreset(state.timerPresets.single())
        assertTrue(viewModel.current().timerPresets.isEmpty())
    }

    @Test
    fun `go starts the run only when ready and finishRun returns to setup`() = runTest {
        viewModel.go()
        assertEquals(FocusStage.SETUP, viewModel.current().stage)

        viewModel.focusOnTask(tasks.saveTask(Task(label = "open")))
        viewModel.selectKind(TimerKind.CLASSIC)
        viewModel.selectTimerPreset(Timer(Time(0, 5, 0), isPreset = true, isFocusPreset = true))
        viewModel.go()
        assertEquals(FocusStage.RUNNING, viewModel.current().stage)

        viewModel.finishRun()
        assertEquals(FocusStage.SETUP, viewModel.current().stage)
    }

    @Test
    fun `checking a session task marks it done but keeps it in the session`() = runTest {
        val id = tasks.saveTask(Task(label = "open"))
        viewModel.focusOnTask(id)
        viewModel.onTaskCheckedChange(viewModel.current().sessionTasks.single(), true)
        val state = viewModel.current()
        assertTrue(state.sessionTasks.single().isDone)
        assertTrue(state.availableTasks.isEmpty())
    }

    @Test
    fun `dialogs open and close`() = runTest {
        viewModel.openAddTasks()
        assertEquals(FocusDialog.AddTasks, viewModel.current().dialog)
        viewModel.closeDialog()
        assertEquals(FocusDialog.None, viewModel.current().dialog)
    }
}
