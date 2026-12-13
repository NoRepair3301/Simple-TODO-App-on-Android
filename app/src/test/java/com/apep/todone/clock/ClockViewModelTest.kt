package com.apep.todone.clock

import org.junit.Assert.assertEquals
import org.junit.Test

class ClockViewModelTest {
    @Test
    fun `starts on the clock tool`() {
        assertEquals(ClockMode.CLOCK, ClockViewModel().uiState.value.mode)
    }

    @Test
    fun `selectMode switches tool`() {
        val viewModel = ClockViewModel()
        viewModel.selectMode(ClockMode.STOPWATCH)
        assertEquals(ClockMode.STOPWATCH, viewModel.uiState.value.mode)
        viewModel.selectMode(ClockMode.TIMER)
        assertEquals(ClockMode.TIMER, viewModel.uiState.value.mode)
    }
}
