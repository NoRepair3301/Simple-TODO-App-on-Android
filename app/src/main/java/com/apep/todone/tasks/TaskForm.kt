package com.apep.todone.tasks

import com.apep.todone.domain.model.RecurringPeriod
import com.apep.todone.domain.model.Task

/**
 * The editable fields of the add / edit task dialog.
 *
 * [recurringPeriod] is remembered even while [isRecurring] is off so toggling the chip back on
 * restores the last choice.
 */
data class TaskDraft(
    val label: String = "",
    val description: String = "",
    val isDone: Boolean = false,
    val isImportant: Boolean = false,
    val isRecurring: Boolean = false,
    val recurringPeriod: RecurringPeriod = RecurringPeriod.DAILY,
    val autoDeleteEnabled: Boolean = false,
) {
    /** A task needs a non-blank label before it can be saved. */
    val canSave: Boolean get() = label.isNotBlank()

    /** Builds the domain [Task]; recurring tasks never auto-delete, as the design's footnote says. */
    fun toTask(taskId: Long? = null): Task = Task(
        label = label.trim(),
        description = description.trim().ifEmpty { null },
        isDone = isDone,
        autoDeleteEnabled = autoDeleteEnabled && !isRecurring,
        isImportant = isImportant,
        isRecurring = isRecurring,
        recurringPeriod = recurringPeriod.takeIf { isRecurring },
        taskId = taskId,
    )

    companion object {
        /** Creates a draft that mirrors [task]. */
        fun from(task: Task) = TaskDraft(
            label = task.label,
            description = task.description.orEmpty(),
            isDone = task.isDone,
            isImportant = task.isImportant,
            isRecurring = task.isRecurring,
            recurringPeriod = task.recurringPeriod ?: RecurringPeriod.DAILY,
            autoDeleteEnabled = task.autoDeleteEnabled,
        )
    }
}

/**
 * Everything the task dialog renders.
 *
 * @property isEditing Whether the label and description are editable; always `true` for new tasks.
 * @property hasChanges Whether [draft] differs from what was loaded or last saved.
 * @property isLoading `true` while an existing task is being fetched.
 * @property showDiscardConfirmation Shows the "Are you sure you want to cancel?" prompt.
 * @property isFinished Set once the dialog should close (saved, discarded or task not found).
 */
data class TaskFormState(
    val draft: TaskDraft = TaskDraft(),
    val isEditing: Boolean = true,
    val hasChanges: Boolean = false,
    val isLoading: Boolean = false,
    val showDiscardConfirmation: Boolean = false,
    val isFinished: Boolean = false,
)
