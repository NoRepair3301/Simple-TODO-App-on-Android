package com.apep.todone.focus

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

/** Stateful entry point of the Focus screen (placeholder content for now). */
@Composable
fun FocusScreen(viewModel: FocusViewModel, modifier: Modifier = Modifier) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    FocusContent(state = state, modifier = modifier)
}

@Composable
fun FocusContent(state: FocusUiState, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = stringResource(R.string.focus_placeholder),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.todoneColors.subtleText,
        )
    }
}
