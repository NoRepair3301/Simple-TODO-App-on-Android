package com.apep.todone.tasks

import androidx.lifecycle.viewModelScope
import com.apep.todone.data.repository.TaskRepository
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** ViewModel of the "Add Task" dialog. */
class NewTaskViewModel(repository: TaskRepository) :
    TaskFormViewModel(repository, TaskFormState()) {

    override fun save() {
        val draft = mutableState.value.draft
        if (!draft.canSave) return
        baseline = draft
        mutableState.update { it.copy(isFinished = true) }
        viewModelScope.launch { repository.saveTask(draft.toTask()) }
    }
}
