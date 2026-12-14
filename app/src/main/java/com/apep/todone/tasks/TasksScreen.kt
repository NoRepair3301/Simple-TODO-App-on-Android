package com.apep.todone.tasks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.apep.todone.R
import com.apep.todone.domain.model.Task
import com.apep.todone.ui.components.ToDoneCheckbox
import com.apep.todone.ui.theme.Dimens
import com.apep.todone.ui.theme.todoneColors

/** Stateful entry point of the Tasks screen. */
@Composable
fun TasksScreen(viewModel: TasksViewModel, modifier: Modifier = Modifier) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    TasksContent(
        state = state,
        onTaskCheckedChange = viewModel::onTaskCheckedChange,
        modifier = modifier,
    )
}

/** Stateless Tasks screen: the task list, or an empty message. */
@Composable
fun TasksContent(
    state: TasksUiState,
    onTaskCheckedChange: (Task, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (state.tasks.isEmpty()) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = stringResource(R.string.tasks_empty),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.todoneColors.subtleText,
            )
        }
        return
    }
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(Dimens.ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(Dimens.SpaceLg),
    ) {
        items(state.tasks, key = { it.taskId ?: it.label }) { task ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                ToDoneCheckbox(
                    checked = task.isDone,
                    onCheckedChange = { onTaskCheckedChange(task, it) },
                )
                Text(
                    text = task.label,
                    style = MaterialTheme.typography.titleLarge,
                    color = if (task.isDone) {
                        MaterialTheme.todoneColors.doneText
                    } else {
                        MaterialTheme.colorScheme.onBackground
                    },
                    textDecoration = if (task.isDone) TextDecoration.LineThrough else null,
                    modifier = Modifier.padding(start = Dimens.SpaceMd),
                )
            }
        }
    }
}
