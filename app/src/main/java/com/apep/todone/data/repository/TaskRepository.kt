package com.apep.todone.data.repository

import com.apep.todone.domain.model.Task
import kotlinx.coroutines.flow.Flow

/** Source of truth for [Task]s. ViewModels depend on this interface, never on Room directly. */
interface TaskRepository {
    /** Emits every task, oldest first, whenever the list changes. */
    fun observeTasks(): Flow<List<Task>>

    /** Returns the task with [taskId], or `null` if there is none. */
    suspend fun getTask(taskId: Long): Task?

    /** Inserts a new task (when it has no id) or updates an existing one; returns its id. */
    suspend fun saveTask(task: Task): Long

    /** Checks or unchecks the task with [taskId]. */
    suspend fun setTaskDone(taskId: Long, isDone: Boolean)

    /** Removes the tasks with the given ids. */
    suspend fun deleteTasks(taskIds: Collection<Long>)

    /** Removes every task that is marked as done. */
    suspend fun deleteCompletedTasks()
}
