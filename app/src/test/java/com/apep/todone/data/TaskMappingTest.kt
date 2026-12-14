package com.apep.todone.data

import com.apep.todone.data.local.TaskEntity
import com.apep.todone.data.local.toDomain
import com.apep.todone.data.local.toEntity
import com.apep.todone.domain.model.RecurringPeriod
import com.apep.todone.domain.model.Task
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TaskMappingTest {
    @Test
    fun `unsaved task maps to entity id 0`() {
        assertEquals(0L, Task(label = "x").toEntity().id)
    }

    @Test
    fun `task survives a round trip through the entity`() {
        val task = Task(
            label = "Gym",
            description = "Legs",
            isDone = true,
            autoDeleteEnabled = true,
            isImportant = true,
            isRecurring = true,
            recurringPeriod = RecurringPeriod.MONTHLY,
            taskId = 7,
        )
        assertEquals(task, task.toEntity().toDomain())
    }

    @Test
    fun `entity without a period maps to null`() {
        val entity = TaskEntity(1, "x", null, false, false, false, false, null)
        assertNull(entity.toDomain().recurringPeriod)
    }
}
