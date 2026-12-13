package com.apep.todone.focus

import com.apep.todone.domain.model.Pomodoro
import com.apep.todone.domain.model.Time
import org.junit.Assert.assertEquals
import org.junit.Test

class FocusViewModelTest {
    @Test
    fun `starts with the classic pomodoro`() {
        assertEquals(Pomodoro.Classic, FocusViewModel().uiState.value.pomodoro)
    }

    @Test
    fun `updatePomodoro replaces the configuration`() {
        val viewModel = FocusViewModel()
        val custom = Pomodoro(workDuration = Time.ofMinutes(50), sets = 2)
        viewModel.updatePomodoro(custom)
        assertEquals(custom, viewModel.uiState.value.pomodoro)
    }
}
