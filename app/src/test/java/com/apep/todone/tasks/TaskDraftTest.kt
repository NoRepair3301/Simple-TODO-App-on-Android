package com.apep.todone.tasks

import com.apep.todone.domain.model.RecurringPeriod
import com.apep.todone.domain.model.Task
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TaskDraftTest {
    @Test
    fun `blank label cannot be saved`() {
        assertFalse(TaskDraft(label = "   ").canSave)
        assertTrue(TaskDraft(label = "Read").canSave)
    }

    @Test
    fun `toTask trims text and drops an empty description`() {
        val task = TaskDraft(label = "  Read  ", description = "  ").toTask()
        assertEquals("Read", task.label)
        assertNull(task.description)
        assertNull(task.taskId)
    }

    @Test
    fun `toTask keeps the id`() {
        assertEquals(7L, TaskDraft(label = "Read").toTask(7).taskId)
    }

    @Test
    fun `recurring task never auto deletes and keeps its period`() {
        val task = TaskDraft(
            label = "Gym", isRecurring = true, recurringPeriod = RecurringPeriod.WEEKLY, autoDeleteEnabled = true,
        ).toTask()
        assertTrue(task.isRecurring)
        assertEquals(RecurringPeriod.WEEKLY, task.recurringPeriod)
        assertFalse(task.autoDeleteEnabled)
    }

    @Test
    fun `non recurring task has no period even if one was remembered`() {
        val task = TaskDraft(label = "Gym", recurringPeriod = RecurringPeriod.MONTHLY).toTask()
        assertNull(task.recurringPeriod)
    }

    @Test
    fun `from mirrors a task`() {
        val task = Task(
            label = "A", description = "d", isDone = true, isImportant = true, autoDeleteEnabled = true, taskId = 3,
        )
        val draft = TaskDraft.from(task)
        assertEquals("A", draft.label)
        assertEquals("d", draft.description)
        assertTrue(draft.isDone && draft.isImportant && draft.autoDeleteEnabled)
        assertEquals(task.copy(taskId = 3), draft.toTask(3))
    }
}
