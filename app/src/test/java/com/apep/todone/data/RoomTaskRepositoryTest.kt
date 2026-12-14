package com.apep.todone.data

import app.cash.turbine.test
import com.apep.todone.data.repository.RoomTaskRepository
import com.apep.todone.domain.model.Task
import com.apep.todone.util.FakeTaskDao
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RoomTaskRepositoryTest {
    private val repository = RoomTaskRepository(FakeTaskDao())

    @Test
    fun `saving a new task assigns an id`() = runTest {
        val id = repository.saveTask(Task(label = "A"))
        assertTrue(id > 0)
        assertEquals(id, repository.getTask(id)?.taskId)
    }

    @Test
    fun `saving an existing task updates it`() = runTest {
        val id = repository.saveTask(Task(label = "A"))
        repository.saveTask(Task(label = "A edited", taskId = id))
        assertEquals("A edited", repository.getTask(id)?.label)
        repository.observeTasks().test {
            assertEquals(1, awaitItem().size)
        }
    }

    @Test
    fun `unknown task is null`() = runTest {
        assertNull(repository.getTask(99))
    }

    @Test
    fun `observeTasks emits new lists as tasks change`() = runTest {
        repository.observeTasks().test {
            assertTrue(awaitItem().isEmpty())
            repository.saveTask(Task(label = "A"))
            assertEquals(listOf("A"), awaitItem().map { it.label })
            repository.saveTask(Task(label = "B"))
            assertEquals(listOf("A", "B"), awaitItem().map { it.label })
        }
    }

    @Test
    fun `setTaskDone toggles completion`() = runTest {
        val id = repository.saveTask(Task(label = "A"))
        repository.setTaskDone(id, true)
        assertEquals(true, repository.getTask(id)?.isDone)
        repository.setTaskDone(id, false)
        assertEquals(false, repository.getTask(id)?.isDone)
    }

    @Test
    fun `deleteTasks removes only the given ids`() = runTest {
        val a = repository.saveTask(Task(label = "A"))
        val b = repository.saveTask(Task(label = "B"))
        repository.deleteTasks(listOf(a))
        assertNull(repository.getTask(a))
        assertNotNull(repository.getTask(b))
    }

    @Test
    fun `deleteTasks with no ids is a no-op`() = runTest {
        val a = repository.saveTask(Task(label = "A"))
        repository.deleteTasks(emptyList())
        assertNotNull(repository.getTask(a))
    }

    @Test
    fun `deleteCompletedTasks keeps open tasks`() = runTest {
        val open = repository.saveTask(Task(label = "open"))
        repository.saveTask(Task(label = "done", isDone = true))
        repository.deleteCompletedTasks()
        repository.observeTasks().test {
            assertEquals(listOf(open), awaitItem().map { it.taskId })
        }
    }
}
