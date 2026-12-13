package com.apep.todone.clock

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** The three tools of the Clock screen. */
enum class ClockMode { CLOCK, STOPWATCH, TIMER }

/** Everything the Clock screen renders. */
data class ClockUiState(val mode: ClockMode = ClockMode.CLOCK)

/** ViewModel of the Clock screen. */
class ClockViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(ClockUiState())
    val uiState: StateFlow<ClockUiState> = _uiState.asStateFlow()

    fun selectMode(mode: ClockMode) {
        _uiState.update { it.copy(mode = mode) }
    }
}
