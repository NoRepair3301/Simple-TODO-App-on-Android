package com.apep.todone.data.repository

import com.apep.todone.data.local.TaskDao
import com.apep.todone.data.local.toDomain
import com.apep.todone.data.local.toEntity
import com.apep.todone.domain.model.Task
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** [TaskRepository] backed by a Room [TaskDao]. */
class RoomTaskRepository(private val dao: TaskDao) : TaskRepository {

    override fun observeTasks(): Flow<List<Task>> =
        dao.observeAll().map { rows -> rows.map { it.toDomain() } }

    override suspend fun getTask(taskId: Long): Task? = dao.getById(taskId)?.toDomain()

    override suspend fun saveTask(task: Task): Long = dao.upsert(task.toEntity())

    override suspend fun setTaskDone(taskId: Long, isDone: Boolean) = dao.setDone(taskId, isDone)

    override suspend fun deleteTasks(taskIds: Collection<Long>) {
        if (taskIds.isNotEmpty()) dao.deleteByIds(taskIds.toList())
    }

    override suspend fun deleteCompletedTasks() = dao.deleteDone()
}
