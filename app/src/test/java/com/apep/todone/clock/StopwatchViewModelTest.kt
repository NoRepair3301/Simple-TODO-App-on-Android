package com.apep.todone.clock

import app.cash.turbine.test
import com.apep.todone.domain.model.Time
import com.apep.todone.util.FakeClockSource
import com.apep.todone.util.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class StopwatchViewModelTest {
    @get:Rule
    val mainRule = MainDispatcherRule()

    private val source = FakeClockSource()
    // Created lazily so it is built after the rule has installed the test Main dispatcher.
    private val viewModel by lazy { StopwatchViewModel(source, tickMillis = 10) }

    private fun advance(millis: Long) {
        source.elapsedMillis += millis
        mainRule.dispatcher.scheduler.advanceTimeBy(millis)
        settle()
    }

    /** Lets the flatMapLatest pipeline finish what the last action triggered. */
    private fun settle() = mainRule.dispatcher.scheduler.runCurrent()

    @Test
    fun `starts idle at zero`() = runTest {
        viewModel.uiState.test {
            val state = expectMostRecentItem()
            assertEquals(StopwatchStatus.IDLE, state.status)
            assertEquals(0L, state.elapsedMillis)
            assertEquals("00:00", state.timeText)
            assertFalse(state.canReset)
        }
    }

    @Test
    fun `runs while started`() = runTest {
        viewModel.uiState.test {
            viewModel.start()
            settle()
            advance(1_230)
            val state = expectMostRecentItem()
            assertEquals(StopwatchStatus.RUNNING, state.status)
            assertEquals(1_230L, state.elapsedMillis)
            assertEquals("00:01", state.timeText)
            assertEquals(23, state.centiseconds)
            assertTrue(state.canReset)
        }
    }

    @Test
    fun `pause freezes the time and start resumes from it`() = runTest {
        viewModel.uiState.test {
            viewModel.start()
            settle()
            advance(2_000)
            viewModel.pause()
            settle()
            advance(5_000)
            val paused = expectMostRecentItem()
            assertEquals(StopwatchStatus.PAUSED, paused.status)
            assertEquals(2_000L, paused.elapsedMillis)

            viewModel.start()
            settle()
            advance(1_000)
            assertEquals(3_000L, expectMostRecentItem().elapsedMillis)
        }
    }

    @Test
    fun `reset clears everything`() = runTest {
        viewModel.uiState.test {
            viewModel.start()
            settle()
            advance(4_000)
            viewModel.reset()
            settle()
            val state = expectMostRecentItem()
            assertEquals(StopwatchStatus.IDLE, state.status)
            assertEquals(0L, state.elapsedMillis)
        }
    }

    @Test
    fun `starting twice does not restart the clock`() = runTest {
        viewModel.uiState.test {
            viewModel.start()
            settle()
            advance(1_000)
            viewModel.start()
            settle()
            advance(1_000)
            assertEquals(2_000L, expectMostRecentItem().elapsedMillis)
        }
    }

    @Test
    fun `pause when not running does nothing`() = runTest {
        viewModel.pause()
            settle()
        viewModel.uiState.test { assertEquals(StopwatchStatus.IDLE, expectMostRecentItem().status) }
    }

    @Test
    fun `time text includes hours after an hour`() {
        val state = StopwatchUiState(StopwatchStatus.PAUSED, elapsedMillis = 3_723_450)
        assertEquals(Time(1, 2, 3), state.time)
        assertEquals("01:02:03", state.timeText)
        assertEquals(45, state.centiseconds)
    }
}
