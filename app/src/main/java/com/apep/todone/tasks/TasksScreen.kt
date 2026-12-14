package com.apep.todone.tasks

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.apep.todone.R
import com.apep.todone.domain.model.Task
import com.apep.todone.ui.ToDoneViewModelFactory
import com.apep.todone.ui.components.TaskStatusIcons
import com.apep.todone.ui.components.ToDoneCheckbox
import com.apep.todone.ui.editTaskViewModelFactory
import com.apep.todone.ui.theme.Dimens
import com.apep.todone.ui.theme.ToDoneTheme
import com.apep.todone.ui.theme.todoneColors
import java.util.UUID

/**
 * Stateful entry point of the Tasks screen.
 *
 * @param onFocusTask Called with the task's id when "Focus Task" is pressed in its dialog, so the
 * shell can add it to the focus session and move to the Focus screen.
 */
@Composable
fun TasksScreen(
    viewModel: TasksViewModel,
    modifier: Modifier = Modifier,
    onFocusTask: (taskId: Long) -> Unit = {},
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val screenState = state.screenState

    BackHandler(enabled = screenState is TodoScreenState.SelectionMode) { viewModel.cancel() }

    TasksContent(
        state = state,
        onTaskClick = { task ->
            val id = task.taskId ?: return@TasksContent
            if (screenState is TodoScreenState.SelectionMode) viewModel.toggleSelection(id) else viewModel.startEditTask(id)
        },
        onTaskLongClick = { task -> task.taskId?.let { viewModel.enterSelectionMode(it) } },
        onTaskCheckedChange = { task, checked ->
            val id = task.taskId
            if (id != null && screenState is TodoScreenState.SelectionMode) viewModel.toggleSelection(id)
            else viewModel.onTaskCheckedChange(task, checked)
        },
        onAddTask = viewModel::startAddTask,
        onSelectAll = viewModel::toggleSelectAll,
        onDeleteSelected = viewModel::requestDeleteSelected,
        modifier = modifier,
    )

    when (screenState) {
        TodoScreenState.AddTask -> {
            val key = rememberSaveable { UUID.randomUUID().toString() }
            NewTaskDialog(
                viewModel = viewModel(key = "new-task-$key", factory = ToDoneViewModelFactory),
                onDismiss = viewModel::cancel,
            )
        }
        is TodoScreenState.EditTask -> {
            val key = rememberSaveable { UUID.randomUUID().toString() }
            EditTaskDialog(
                viewModel = viewModel(
                    key = "edit-task-$key",
                    factory = editTaskViewModelFactory(screenState.taskId),
                ),
                onFocusTask = {
                    viewModel.cancel()
                    onFocusTask(screenState.taskId)
                },
                onDelete = { viewModel.requestDelete(screenState.taskId) },
                onDismiss = viewModel::cancel,
            )
        }
        is TodoScreenState.DeleteConfirmation -> DeleteConfirmationDialog(
            count = screenState.taskIds.size,
            onReturn = viewModel::cancel,
            onConfirm = viewModel::confirmDelete,
        )
        TodoScreenState.Default, is TodoScreenState.SelectionMode -> Unit
    }
}

/** Stateless Tasks screen: the task list (pending first), selection bar, "Add Task" button. */
@Composable
fun TasksContent(
    state: TasksUiState,
    onTaskClick: (Task) -> Unit,
    onTaskLongClick: (Task) -> Unit,
    onTaskCheckedChange: (Task, Boolean) -> Unit,
    onAddTask: () -> Unit,
    onSelectAll: () -> Unit,
    onDeleteSelected: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val selection = state.screenState as? TodoScreenState.SelectionMode
    Box(modifier.fillMaxSize()) {
        if (state.tasks.isEmpty()) {
            Text(
                text = stringResource(R.string.tasks_empty),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.todoneColors.subtleText,
                modifier = Modifier.align(Alignment.Center),
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = if (selection != null) SelectionBarHeight + Dimens.SpaceMd else Dimens.SpaceLg,
                    bottom = AddButtonClearance,
                ),
                verticalArrangement = Arrangement.spacedBy(Dimens.SpaceMd),
            ) {
                items(state.tasks, key = { it.taskId ?: it.label }) { task ->
                    TaskRow(
                        task = task,
                        selected = selection != null && task.taskId in selection.selectedTaskIds,
                        onClick = { onTaskClick(task) },
                        onLongClick = { onTaskLongClick(task) },
                        onCheckedChange = { onTaskCheckedChange(task, it) },
                    )
                }
            }
        }

        if (selection != null) {
            SelectionBar(
                allSelected = state.tasks.isNotEmpty() &&
                    state.tasks.all { it.taskId in selection.selectedTaskIds },
                onSelectAll = onSelectAll,
                onDelete = onDeleteSelected,
                deleteEnabled = selection.selectedTaskIds.isNotEmpty(),
                modifier = Modifier.align(Alignment.TopCenter),
            )
        } else {
            Button(
                onClick = onAddTask,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = Dimens.SpaceMd, bottom = Dimens.SpaceLg)
                    .width(AddButtonWidth)
                    .height(AddButtonHeight),
                shape = MaterialTheme.shapes.extraLarge,
            ) {
                Text(stringResource(R.string.tasks_add), style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TaskRow(
    task: Task,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onCheckedChange: (Boolean) -> Unit,
) {
    val rowShape = RoundedCornerShape(percent = 50)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .clip(rowShape)
            .background(if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .height(RowHeight)
            .padding(horizontal = 35.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ToDoneCheckbox(checked = task.isDone, onCheckedChange = onCheckedChange)
        Text(
            text = task.label,
            style = MaterialTheme.typography.titleLarge,
            color = if (task.isDone) MaterialTheme.todoneColors.doneText else MaterialTheme.colorScheme.secondary,
            textDecoration = if (task.isDone) TextDecoration.LineThrough else null,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = Dimens.SpaceLg),
        )
        TaskStatusIcons(
            isImportant = task.isImportant,
            isRecurring = task.isRecurring,
            autoDelete = task.autoDeleteEnabled,
        )
    }
}

@Composable
private fun SelectionBar(
    allSelected: Boolean,
    deleteEnabled: Boolean,
    onSelectAll: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(SelectionBarHeight)
            .background(MaterialTheme.colorScheme.primary)
            .padding(horizontal = Dimens.SpaceSm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        TextButton(onClick = onSelectAll) {
            Text(
                text = stringResource(if (allSelected) R.string.tasks_deselect_all else R.string.tasks_select_all),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onPrimary,
            )
        }
        TextButton(onClick = onDelete, enabled = deleteEnabled) {
            Text(
                text = stringResource(R.string.tasks_delete),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.error.copy(alpha = if (deleteEnabled) 1f else 0.5f),
            )
        }
    }
}

private val RowHeight = 56.dp
private val SelectionBarHeight = 56.dp
private val AddButtonWidth = 163.dp
private val AddButtonHeight = 64.dp
private val AddButtonClearance = 104.dp

@Preview(showBackground = true, backgroundColor = 0xFF000000, widthDp = 412, heightDp = 800)
@Composable
private fun TasksContentPreview() {
    ToDoneTheme(darkTheme = true) {
        TasksContent(
            state = TasksUiState(
                tasks = listOf(
                    Task("Take the dog for a walk", isImportant = true, taskId = 1),
                    Task("Do the laundry", isRecurring = true, taskId = 2),
                    Task("Finish physics homework", isDone = true, autoDeleteEnabled = true, taskId = 3),
                ),
            ),
            onTaskClick = {}, onTaskLongClick = {}, onTaskCheckedChange = { _, _ -> },
            onAddTask = {}, onSelectAll = {}, onDeleteSelected = {},
        )
    }
}
