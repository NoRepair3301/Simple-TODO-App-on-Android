package com.apep.todone.tasks

import androidx.lifecycle.ViewModel
import com.apep.todone.data.repository.TaskRepository
import com.apep.todone.domain.model.RecurringPeriod
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Shared behaviour of [NewTaskViewModel] and [EditTaskViewModel]: field edits, the chip toggles
 * and the discard-confirmation flow.
 */
abstract class TaskFormViewModel(
    protected val repository: TaskRepository,
    initial: TaskFormState,
) : ViewModel() {

    protected val mutableState = MutableStateFlow(initial)

    /** What the dialog currently shows. */
    val state: StateFlow<TaskFormState> = mutableState.asStateFlow()

    /** The draft as last saved or loaded; used to tell whether closing would lose changes. */
    protected var baseline: TaskDraft = initial.draft

    protected fun updateDraft(transform: (TaskDraft) -> TaskDraft) {
        mutableState.update {
            val draft = transform(it.draft)
            it.copy(draft = draft, hasChanges = draft != baseline)
        }
    }

    /** Updates the task label. */
    fun onLabelChange(label: String) = updateDraft { it.copy(label = label) }

    /** Updates the task description. */
    fun onDescriptionChange(description: String) = updateDraft { it.copy(description = description) }

    /** Marks the task important, or removes the mark. */
    fun toggleImportant() = updateDraft { it.copy(isImportant = !it.isImportant) }

    /** Turns recurrence on or off; recurring tasks cannot auto-delete, so that switches off. */
    fun toggleRecurring() = updateDraft {
        val recurring = !it.isRecurring
        it.copy(isRecurring = recurring, autoDeleteEnabled = it.autoDeleteEnabled && !recurring)
    }

    /** Moves a recurring task to the next repetition period (daily, weekly, monthly, daily...). */
    fun cycleRecurringPeriod() = updateDraft {
        if (!it.isRecurring) {
            it
        } else {
            val all = RecurringPeriod.entries
            it.copy(recurringPeriod = all[(it.recurringPeriod.ordinal + 1) % all.size])
        }
    }

    /** Flips auto-delete; ignored while the task is recurring. */
    fun toggleAutoDelete() = updateDraft {
        if (it.isRecurring) it else it.copy(autoDeleteEnabled = !it.autoDeleteEnabled)
    }

    /** Closes the dialog, asking for confirmation first when there are unsaved changes. */
    fun requestClose() {
        mutableState.update { state ->
            if (state.hasChanges) state.copy(showDiscardConfirmation = true) else state.copy(isFinished = true)
        }
    }

    /** "No, Return": keeps editing. */
    fun dismissDiscardConfirmation() {
        mutableState.update { it.copy(showDiscardConfirmation = false) }
    }

    /** "Yes, Cancel": throws the changes away and closes. */
    fun confirmDiscard() {
        mutableState.update { it.copy(showDiscardConfirmation = false, isFinished = true) }
    }

    /** Persists the draft and closes the dialog; does nothing while the label is blank. */
    abstract fun save()
}
