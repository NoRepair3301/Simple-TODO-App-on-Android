package com.apep.todone.clock

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.apep.todone.R
import com.apep.todone.ui.theme.todoneColors

/** Stateful entry point of the Clock screen (placeholder content for now). */
@Composable
fun ClockScreen(viewModel: ClockViewModel, modifier: Modifier = Modifier) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ClockContent(state = state, modifier = modifier)
}

@Composable
fun ClockContent(state: ClockUiState, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = stringResource(R.string.clock_placeholder),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.todoneColors.clockDigits,
        )
    }
}
