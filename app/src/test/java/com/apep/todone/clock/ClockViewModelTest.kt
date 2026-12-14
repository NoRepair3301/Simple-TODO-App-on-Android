package com.apep.todone.clock

import app.cash.turbine.test
import com.apep.todone.util.FakeClockSource
import com.apep.todone.util.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ClockViewModelTest {
    @get:Rule
    val mainRule = MainDispatcherRule()

    private val source = FakeClockSource()

    /** Lets the combine/stateIn pipeline finish what the last action triggered. */
    private fun settle() = mainRule.dispatcher.scheduler.runCurrent()
    // Created lazily so it is built after the rule has installed the test Main dispatcher.
    private val viewModel by lazy { ClockViewModel(source) }

    @Test
    fun `starts on the clock tool showing the source time`() = runTest {
        viewModel.uiState.test {
            val state = expectMostRecentItem()
            assertEquals(ClockMode.CLOCK, state.mode)
            assertEquals("6:05:56", state.display.time)
            assertEquals(ClockAccent.BLUE, state.accent)
            assertFalse(state.isDimmed)
        }
    }

    @Test
    fun `selectMode switches tool`() = runTest {
        viewModel.uiState.test {
            viewModel.selectMode(ClockMode.STOPWATCH)
            settle()
            assertEquals(ClockMode.STOPWATCH, expectMostRecentItem().mode)
        }
    }

    @Test
    fun `ticks every second while observed`() = runTest {
        viewModel.uiState.test {
            assertEquals("6:05:56", expectMostRecentItem().display.time)
            source.nowValue = source.nowValue.plusSeconds(1)
            mainRule.dispatcher.scheduler.advanceTimeBy(1_000)
            settle()
            assertEquals("6:05:57", expectMostRecentItem().display.time)
        }
    }

    @Test
    fun `cycleAccent walks through every colour and wraps`() = runTest {
        viewModel.uiState.test {
            val seen = mutableListOf<ClockAccent>()
            repeat(ClockAccent.entries.size) {
                viewModel.cycleAccent()
                settle()
                seen += expectMostRecentItem().accent
            }
            assertEquals(ClockAccent.entries.drop(1) + ClockAccent.BLUE, seen)
        }
    }

    @Test
    fun `toggleDim flips the dim flag`() = runTest {
        viewModel.uiState.test {
            viewModel.toggleDim()
            settle()
            assertTrue(expectMostRecentItem().isDimmed)
            viewModel.toggleDim()
            settle()
            assertFalse(expectMostRecentItem().isDimmed)
        }
    }

    @Test
    fun `full screen toggles on long press`() {
        assertFalse(viewModel.isFullScreen.value)
        viewModel.toggleFullScreen()
        assertTrue(viewModel.isFullScreen.value)
        viewModel.toggleFullScreen()
        assertFalse(viewModel.isFullScreen.value)
    }

    @Test
    fun `time zone alert shows only on mismatch and can be dismissed`() = runTest {
        val mismatched = ClockViewModel(FakeClockSource(timeZoneAutomatic = false))
        mismatched.uiState.test {
            assertTrue(expectMostRecentItem().showTimeZoneAlert)
            mismatched.dismissTimeZoneAlert()
            settle()
            val state = expectMostRecentItem()
            assertFalse(state.showTimeZoneAlert)
            assertTrue(state.timeZoneMismatch)
        }
        viewModel.uiState.test {
            assertFalse(expectMostRecentItem().showTimeZoneAlert)
        }
    }
}
