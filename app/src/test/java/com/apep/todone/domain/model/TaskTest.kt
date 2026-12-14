package com.apep.todone.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TaskTest {
    @Test
    fun `new task has sensible defaults`() {
        val task = Task(label = "Buy milk")
        assertFalse(task.isDone)
        assertFalse(task.isImportant)
        assertFalse(task.isRecurring)
        assertFalse(task.autoDeleteEnabled)
        assertFalse(task.isSaved)
    }

    @Test
    fun `task with an id is saved`() {
        assertTrue(Task(label = "x", taskId = 3).isSaved)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `blank label is rejected`() {
        Task(label = "  ")
    }

    @Test(expected = IllegalArgumentException::class)
    fun `recurring period requires a recurring task`() {
        Task(label = "x", isRecurring = false, recurringPeriod = RecurringPeriod.DAILY)
    }

    @Test
    fun `recurring task keeps its period`() {
        val task = Task(label = "Gym", isRecurring = true, recurringPeriod = RecurringPeriod.WEEKLY)
        assertEquals(RecurringPeriod.WEEKLY, task.recurringPeriod)
    }
}
