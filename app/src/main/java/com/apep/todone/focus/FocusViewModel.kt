package com.apep.todone.focus

import androidx.lifecycle.ViewModel
import com.apep.todone.domain.model.Pomodoro
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Everything the Focus screen renders. */
data class FocusUiState(val pomodoro: Pomodoro = Pomodoro.Classic)

/** ViewModel of the Focus screen. */
class FocusViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(FocusUiState())
    val uiState: StateFlow<FocusUiState> = _uiState.asStateFlow()

    /** Replaces the active pomodoro configuration. */
    fun updatePomodoro(pomodoro: Pomodoro) {
        _uiState.update { it.copy(pomodoro = pomodoro) }
    }
}
