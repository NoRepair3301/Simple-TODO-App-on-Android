package com.apep.todone.util

import com.apep.todone.data.local.TaskDao
import com.apep.todone.data.local.TaskEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** In-memory [TaskDao] that mimics Room's auto-generated ids and REPLACE conflict strategy. */
class FakeTaskDao : TaskDao {
    private val rows = MutableStateFlow<Map<Long, TaskEntity>>(emptyMap())
    private var nextId = 1L

    override fun observeAll(): Flow<List<TaskEntity>> = rows.map { it.values.sortedBy(TaskEntity::id) }

    override suspend fun getById(id: Long): TaskEntity? = rows.value[id]

    override suspend fun upsert(task: TaskEntity): Long {
        val id = if (task.id == 0L) nextId++ else task.id
        rows.value = rows.value + (id to task.copy(id = id))
        return id
    }

    override suspend fun setDone(id: Long, isDone: Boolean) {
        rows.value[id]?.let { rows.value = rows.value + (id to it.copy(isDone = isDone)) }
    }

    override suspend fun deleteByIds(ids: List<Long>) {
        rows.value = rows.value - ids.toSet()
    }

    override suspend fun deleteDone() {
        rows.value = rows.value.filterValues { !it.isDone }
    }
}
