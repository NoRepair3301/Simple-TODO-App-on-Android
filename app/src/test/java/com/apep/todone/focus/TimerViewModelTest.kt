package com.apep.todone.focus

import app.cash.turbine.test
import com.apep.todone.domain.model.Time
import com.apep.todone.domain.model.Timer
import com.apep.todone.util.FakeElapsedTimeSource
import com.apep.todone.util.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class TimerViewModelTest {
    @get:Rule
    val mainRule = MainDispatcherRule()

    private val source = FakeElapsedTimeSource()

    // Created lazily so it is built after the rule has installed the test Main dispatcher.
    private val viewModel by lazy { TimerViewModel(source, tickMillis = 100) }

    private val fiveSeconds = Timer(Time(sec = 5))

    private fun settle() = mainRule.dispatcher.scheduler.runCurrent()

    private fun advance(millis: Long) {
        source.nowMillis += millis
        mainRule.dispatcher.scheduler.advanceTimeBy(millis)
        settle()
    }

    @Test
    fun `starts in ADD with nothing to run`() = runTest {
        viewModel.uiState.test {
            val state = expectMostRecentItem()
            assertEquals(RunPhase.ADD, state.phase)
            assertFalse(state.canStart)
        }
    }

    @Test
    fun `setTimer makes it startable`() = runTest {
        viewModel.uiState.test {
            viewModel.setTimer(fiveSeconds)
            settle()
            val state = expectMostRecentItem()
            assertTrue(state.canStart)
            assertEquals(Time(sec = 5), state.remaining)
        }
    }

    @Test
    fun `start without a configured timer does nothing`() = runTest {
        viewModel.setTimer(Timer(Time.ZERO))
        viewModel.start()
        viewModel.uiState.test { assertEquals(RunPhase.ADD, expectMostRecentItem().phase) }
    }

    @Test
    fun `counts down while running`() = runTest {
        viewModel.uiState.test {
            viewModel.setTimer(fiveSeconds)
            viewModel.start()
            settle()
            advance(2_000)
            val state = expectMostRecentItem()
            assertEquals(RunPhase.RUN, state.phase)
            assertEquals(3_000L, state.remainingMillis)
            assertEquals(Time(sec = 3), state.remaining)
            assertEquals(0.4f, state.progress, 0.0001f)
        }
    }

    @Test
    fun `pause freezes and resume continues`() = runTest {
        viewModel.uiState.test {
            viewModel.setTimer(fiveSeconds)
            viewModel.start()
            settle()
            advance(1_000)
            viewModel.pause()
            settle()
            advance(10_000)
            val paused = expectMostRecentItem()
            assertEquals(RunPhase.PAUSE, paused.phase)
            assertEquals(4_000L, paused.remainingMillis)

            viewModel.resume()
            settle()
            advance(1_000)
            val resumed = expectMostRecentItem()
            assertEquals(RunPhase.RUN, resumed.phase)
            assertEquals(3_000L, resumed.remainingMillis)
        }
    }

    @Test
    fun `reaching zero moves to TIME_UP`() = runTest {
        viewModel.uiState.test {
            viewModel.setTimer(fiveSeconds)
            viewModel.start()
            settle()
            advance(5_000)
            val state = expectMostRecentItem()
            assertEquals(RunPhase.TIME_UP, state.phase)
            assertEquals(0L, state.remainingMillis)
        }
    }

    @Test
    fun `stop ends early and keeps what was left`() = runTest {
        viewModel.uiState.test {
            viewModel.setTimer(fiveSeconds)
            viewModel.start()
            settle()
            advance(2_000)
            viewModel.stop()
            settle()
            val state = expectMostRecentItem()
            assertEquals(RunPhase.STOP, state.phase)
            assertEquals(3_000L, state.remainingMillis)
        }
    }

    @Test
    fun `dismiss then reset returns to ADD with the timer ready`() = runTest {
        viewModel.uiState.test {
            viewModel.setTimer(fiveSeconds)
            viewModel.start()
            settle()
            advance(5_000)
            viewModel.dismiss()
            settle()
            assertEquals(RunPhase.END, expectMostRecentItem().phase)

            viewModel.reset()
            settle()
            val state = expectMostRecentItem()
            assertEquals(RunPhase.ADD, state.phase)
            assertEquals(5_000L, state.remainingMillis)
            assertTrue(state.canStart)
        }
    }

    @Test
    fun `dismiss only works from STOP or TIME_UP`() = runTest {
        viewModel.setTimer(fiveSeconds)
        viewModel.start()
        viewModel.dismiss()
        viewModel.uiState.test { assertEquals(RunPhase.RUN, expectMostRecentItem().phase) }
    }

    @Test
    fun `setTimer is ignored while running`() = runTest {
        viewModel.setTimer(fiveSeconds)
        viewModel.start()
        viewModel.setTimer(Timer(Time(sec = 30)))
        viewModel.uiState.test { assertEquals(5_000L, expectMostRecentItem().totalMillis) }
    }
}
