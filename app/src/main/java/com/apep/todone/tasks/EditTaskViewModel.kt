package com.apep.todone.tasks

import androidx.lifecycle.viewModelScope
import com.apep.todone.data.repository.TaskRepository
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** ViewModel of the "Edit Task" dialog for the task with [taskId]. */
class EditTaskViewModel(
    repository: TaskRepository,
    private val taskId: Long,
) : TaskFormViewModel(repository, TaskFormState(isEditing = false, isLoading = true)) {

    init {
        viewModelScope.launch {
            val task = repository.getTask(taskId)
            if (task == null) {
                mutableState.update { it.copy(isLoading = false, isFinished = true) }
            } else {
                val draft = TaskDraft.from(task)
                baseline = draft
                mutableState.update { it.copy(draft = draft, hasChanges = false, isLoading = false) }
            }
        }
    }

    /** Makes the label and description editable ("Edit Task" link). */
    fun startEditing() {
        mutableState.update { it.copy(isEditing = true) }
    }

    /** Marks the task done (or not done) straight away and closes the dialog. */
    fun toggleDone() {
        val draft = mutableState.value.draft
        if (!draft.canSave) return
        val updated = draft.copy(isDone = !draft.isDone)
        baseline = updated
        mutableState.update { it.copy(draft = updated, hasChanges = false, isFinished = true) }
        viewModelScope.launch { repository.saveTask(updated.toTask(taskId)) }
    }

    override fun save() {
        val draft = mutableState.value.draft
        if (!draft.canSave || mutableState.value.isLoading) return
        baseline = draft
        mutableState.update { it.copy(isFinished = true) }
        viewModelScope.launch { repository.saveTask(draft.toTask(taskId)) }
    }
}
