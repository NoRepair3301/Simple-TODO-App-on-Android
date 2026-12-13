package com.apep.todone.domain.model

/**
 * A single to-do item.
 *
 * @property label Short title shown in the task list.
 * @property description Optional longer text describing the task.
 * @property isDone Whether the task has been checked off.
 * @property autoDeleteEnabled When `true` the task is removed automatically once it is done.
 * @property isImportant Marks the task with a star in the list.
 * @property isRecurring Whether the task repeats; when `true`, [recurringPeriod] says how often.
 * @property recurringPeriod How often a recurring task repeats, `null` for one-off tasks.
 * @property taskId Persistent identifier, `null` until the task has been saved.
 */
data class Task(
    val label: String,
    val description: String? = null,
    val isDone: Boolean = false,
    val autoDeleteEnabled: Boolean = false,
    val isImportant: Boolean = false,
    val isRecurring: Boolean = false,
    val recurringPeriod: RecurringPeriod? = null,
    val taskId: Long? = null,
) {
    init {
        require(label.isNotBlank()) { "A task needs a label" }
        require(isRecurring || recurringPeriod == null) {
            "recurringPeriod can only be set on recurring tasks"
        }
    }

    /** `true` once the task has been persisted and has an id. */
    val isSaved: Boolean get() = taskId != null
}

/** How often a recurring [Task] repeats. */
enum class RecurringPeriod { DAILY, WEEKLY, MONTHLY }
