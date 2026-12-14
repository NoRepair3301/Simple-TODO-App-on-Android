package com.apep.todone.focus

import app.cash.turbine.test
import com.apep.todone.domain.model.Pomodoro
import com.apep.todone.domain.model.PomodoroPhase
import com.apep.todone.domain.model.Time
import com.apep.todone.domain.model.steps
import com.apep.todone.util.FakeElapsedTimeSource
import com.apep.todone.util.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class PomodoroViewModelTest {
    @get:Rule
    val mainRule = MainDispatcherRule()

    private val source = FakeElapsedTimeSource()

    // Created lazily so it is built after the rule has installed the test Main dispatcher.
    private val viewModel by lazy { PomodoroViewModel(source, tickMillis = 100) }

    /** 10 s work, 4 s short break, 6 s long break, 2 sessions, 2 sets. */
    private val pomodoro = Pomodoro(
        workDuration = Time(sec = 10),
        shortBreakDuration = Time(sec = 4),
        longBreakDuration = Time(sec = 6),
        workSessionPerSet = 2,
        sets = 2,
    )

    private fun settle() = mainRule.dispatcher.scheduler.runCurrent()

    private fun advance(millis: Long) {
        source.nowMillis += millis
        mainRule.dispatcher.scheduler.advanceTimeBy(millis)
        settle()
    }

    @Test
    fun `shows the first work session while configuring`() = runTest {
        viewModel.setPomodoro(pomodoro)
        viewModel.uiState.test {
            val state = expectMostRecentItem()
            assertEquals(RunPhase.ADD, state.phase)
            assertTrue(state.isWork)
            assertEquals("1/2", state.setLabel)
            assertEquals("1/2", state.numberLabel)
            assertEquals(10_000L, state.remainingMillis)
        }
    }

    @Test
    fun `moves from work to the short break automatically`() = runTest {
        viewModel.uiState.test {
            viewModel.setPomodoro(pomodoro)
            viewModel.begin()
            settle()
            advance(10_000)
            val state = expectMostRecentItem()
            assertEquals(RunPhase.RUN, state.phase)
            assertEquals(PomodoroPhase.SHORT_BREAK, state.step.phase)
            assertFalse(state.isWork)
            assertEquals(4_000L, state.remainingMillis)
        }
    }

    @Test
    fun `runs every block in order and ends in TIME_UP`() = runTest {
        viewModel.uiState.test {
            viewModel.setPomodoro(pomodoro)
            viewModel.begin()
            settle()
            val seen = mutableListOf<PomodoroPhase>()
            repeat(pomodoro.steps().size - 1) {
                seen += expectMostRecentItem().step.phase
                advance(pomodoro.steps()[it].duration.totalSeconds * 1_000L)
            }
            seen += expectMostRecentItem().step.phase
            assertEquals(
                listOf(
                    PomodoroPhase.WORK, PomodoroPhase.SHORT_BREAK, PomodoroPhase.WORK, PomodoroPhase.LONG_BREAK,
                    PomodoroPhase.WORK, PomodoroPhase.SHORT_BREAK, PomodoroPhase.WORK,
                ),
                seen,
            )
            advance(10_000)
            assertEquals(RunPhase.TIME_UP, expectMostRecentItem().phase)
        }
    }

    @Test
    fun `second set reports set 2`() = runTest {
        viewModel.uiState.test {
            viewModel.setPomodoro(pomodoro)
            viewModel.begin()
            settle()
            // work, short, work, long
            advance(10_000 + 4_000 + 10_000 + 6_000)
            val state = expectMostRecentItem()
            assertEquals("2/2", state.setLabel)
            assertEquals("1/2", state.numberLabel)
            assertTrue(state.isWork)
        }
    }

    @Test
    fun `pause freezes the current block`() = runTest {
        viewModel.uiState.test {
            viewModel.setPomodoro(pomodoro)
            viewModel.begin()
            settle()
            advance(3_000)
            viewModel.pause()
            settle()
            advance(60_000)
            val state = expectMostRecentItem()
            assertEquals(RunPhase.PAUSE, state.phase)
            assertEquals(7_000L, state.remainingMillis)
            viewModel.resume()
            settle()
            advance(2_000)
            assertEquals(5_000L, expectMostRecentItem().remainingMillis)
        }
    }

    @Test
    fun `stop then dismiss then reset starts over from the first block`() = runTest {
        viewModel.uiState.test {
            viewModel.setPomodoro(pomodoro)
            viewModel.begin()
            settle()
            advance(12_000)
            viewModel.stop()
            settle()
            assertEquals(RunPhase.STOP, expectMostRecentItem().phase)
            viewModel.dismiss()
            settle()
            assertEquals(RunPhase.END, expectMostRecentItem().phase)
            viewModel.reset()
            settle()
            val state = expectMostRecentItem()
            assertEquals(RunPhase.ADD, state.phase)
            assertEquals(PomodoroPhase.WORK, state.step.phase)
            assertEquals(10_000L, state.remainingMillis)
        }
    }

    @Test
    fun `progress reflects the current block`() = runTest {
        viewModel.uiState.test {
            viewModel.setPomodoro(pomodoro)
            viewModel.begin()
            settle()
            advance(5_000)
            assertEquals(0.5f, expectMostRecentItem().progress, 0.0001f)
        }
    }
}
