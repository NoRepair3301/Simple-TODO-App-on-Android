package com.apep.todone.tasks

/** What the Tasks screen is currently doing. Exactly one state is active at a time. */
sealed interface TodoScreenState {
    /** Browsing the list. */
    data object Default : TodoScreenState

    /** Multi-select mode; [selectedTaskIds] holds the ticked tasks. */
    data class SelectionMode(val selectedTaskIds: Set<Long> = emptySet()) : TodoScreenState

    /** Editing the existing task with [taskId]. */
    data class EditTask(val taskId: Long) : TodoScreenState

    /** Creating a new task. */
    data object AddTask : TodoScreenState

    /** Asking the user to confirm deleting the tasks in [taskIds]. */
    data class DeleteConfirmation(val taskIds: Set<Long>) : TodoScreenState
}
