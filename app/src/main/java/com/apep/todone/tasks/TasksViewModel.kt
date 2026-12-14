package com.apep.todone.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apep.todone.data.repository.TaskRepository
import com.apep.todone.domain.model.Task
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Everything the Tasks screen renders.
 *
 * [tasks] lists the pending tasks first and the completed ones after them.
 */
data class TasksUiState(
    val tasks: List<Task> = emptyList(),
    val screenState: TodoScreenState = TodoScreenState.Default,
) {
    /** Tasks that still need doing. */
    val pending: List<Task> get() = tasks.filterNot { it.isDone }

    /** Tasks that have been checked off. */
    val completed: List<Task> get() = tasks.filter { it.isDone }
}

/** ViewModel of the Tasks screen: exposes the task list and drives the [TodoScreenState] machine. */
class TasksViewModel(private val repository: TaskRepository) : ViewModel() {

    private val screenState = MutableStateFlow<TodoScreenState>(TodoScreenState.Default)

    /** The task list together with the current [TodoScreenState]. */
    val uiState: StateFlow<TasksUiState> =
        combine(repository.observeTasks(), screenState) { tasks, state ->
            TasksUiState(tasks = tasks.sortedBy { it.isDone }, screenState = state)
        }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), TasksUiState())

    /** Checks or unchecks [task]. */
    fun onTaskCheckedChange(task: Task, isDone: Boolean) {
        val id = task.taskId ?: return
        viewModelScope.launch { repository.setTaskDone(id, isDone) }
    }

    /** Opens the "Add Task" dialog. */
    fun startAddTask() {
        screenState.value = TodoScreenState.AddTask
    }

    /** Opens the dialog for the task with [taskId]. */
    fun startEditTask(taskId: Long) {
        screenState.value = TodoScreenState.EditTask(taskId)
    }

    /** Enters selection mode, optionally with [taskId] already ticked. */
    fun enterSelectionMode(taskId: Long? = null) {
        screenState.value = TodoScreenState.SelectionMode(setOfNotNull(taskId))
    }

    /** Ticks or unticks [taskId] while in selection mode; ignored in any other state. */
    fun toggleSelection(taskId: Long) {
        screenState.update { state ->
            if (state is TodoScreenState.SelectionMode) {
                val selected = state.selectedTaskIds
                state.copy(selectedTaskIds = if (taskId in selected) selected - taskId else selected + taskId)
            } else {
                state
            }
        }
    }

    /** Ticks every task while in selection mode, or clears the ticks if all are already ticked. */
    fun toggleSelectAll() {
        if (screenState.value !is TodoScreenState.SelectionMode) return
        viewModelScope.launch {
            val allIds = repository.observeTasks().first().mapNotNull { it.taskId }.toSet()
            screenState.update { state ->
                if (state is TodoScreenState.SelectionMode) {
                    val everythingSelected = allIds.isNotEmpty() && state.selectedTaskIds.containsAll(allIds)
                    state.copy(selectedTaskIds = if (everythingSelected) emptySet() else allIds)
                } else {
                    state
                }
            }
        }
    }

    /** Asks for confirmation before deleting the single task with [taskId] (from its edit dialog). */
    fun requestDelete(taskId: Long) {
        screenState.value = TodoScreenState.DeleteConfirmation(setOf(taskId))
    }

    /** Asks for confirmation before deleting the current selection; does nothing if it is empty. */
    fun requestDeleteSelected() {
        val state = screenState.value
        if (state is TodoScreenState.SelectionMode && state.selectedTaskIds.isNotEmpty()) {
            screenState.value = TodoScreenState.DeleteConfirmation(state.selectedTaskIds)
        }
    }

    /** Deletes the tasks awaiting confirmation and returns to the list. */
    fun confirmDelete() {
        val state = screenState.value as? TodoScreenState.DeleteConfirmation ?: return
        screenState.value = TodoScreenState.Default
        viewModelScope.launch { repository.deleteTasks(state.taskIds) }
    }

    /** Leaves whatever sub-state is active and returns to the plain list. */
    fun cancel() {
        screenState.value = TodoScreenState.Default
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
