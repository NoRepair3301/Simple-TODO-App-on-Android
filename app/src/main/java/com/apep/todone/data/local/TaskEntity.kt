package com.apep.todone.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.apep.todone.domain.model.RecurringPeriod
import com.apep.todone.domain.model.Task

/** Room row for a [Task]. */
@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val label: String,
    val description: String?,
    val isDone: Boolean,
    val autoDeleteEnabled: Boolean,
    val isImportant: Boolean,
    val isRecurring: Boolean,
    val recurringPeriod: String?,
)

/** Converts a database row to the domain model. */
fun TaskEntity.toDomain(): Task = Task(
    label = label,
    description = description,
    isDone = isDone,
    autoDeleteEnabled = autoDeleteEnabled,
    isImportant = isImportant,
    isRecurring = isRecurring,
    recurringPeriod = recurringPeriod?.let { RecurringPeriod.valueOf(it) },
    taskId = id,
)

/** Converts the domain model to a database row; unsaved tasks get id `0` so Room generates one. */
fun Task.toEntity(): TaskEntity = TaskEntity(
    id = taskId ?: 0,
    label = label,
    description = description,
    isDone = isDone,
    autoDeleteEnabled = autoDeleteEnabled,
    isImportant = isImportant,
    isRecurring = isRecurring,
    recurringPeriod = recurringPeriod?.name,
)
