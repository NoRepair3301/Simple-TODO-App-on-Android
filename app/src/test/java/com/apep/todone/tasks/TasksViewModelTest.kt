package com.apep.todone.tasks

import app.cash.turbine.test
import com.apep.todone.data.repository.TaskRepository
import com.apep.todone.domain.model.Task
import com.apep.todone.util.MainDispatcherRule
import com.apep.todone.util.fakeTaskRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class TasksViewModelTest {
    @get:Rule
    val mainRule = MainDispatcherRule()

    private lateinit var repository: TaskRepository
    private lateinit var viewModel: TasksViewModel

    @Before
    fun setUp() {
        repository = fakeTaskRepository()
        viewModel = TasksViewModel(repository)
    }

    @Test
    fun `starts in default state with no tasks`() = runTest {
        viewModel.uiState.test {
            val state = awaitItem()
            assertEquals(TodoScreenState.Default, state.screenState)
            assertTrue(state.tasks.isEmpty())
        }
    }

    @Test
    fun `exposes tasks from the repository`() = runTest {
        repository.saveTask(Task(label = "A"))
        viewModel.uiState.test {
            assertEquals(listOf("A"), expectMostRecentItem().tasks.map { it.label })
        }
    }

    @Test
    fun `checking a task updates it`() = runTest {
        val id = repository.saveTask(Task(label = "A"))
        viewModel.uiState.test {
            val task = expectMostRecentItem().tasks.single()
            viewModel.onTaskCheckedChange(task, true)
            assertTrue(expectMostRecentItem().tasks.single { it.taskId == id }.isDone)
        }
    }

    @Test
    fun `checking an unsaved task does nothing`() = runTest {
        viewModel.onTaskCheckedChange(Task(label = "unsaved"), true)
        assertTrue(repository.observeTasks().first().isEmpty())
    }

    @Test
    fun `start add and edit set the matching state`() = runTest {
        viewModel.startAddTask()
        assertEquals(TodoScreenState.AddTask, viewModel.currentScreenState())
        viewModel.startEditTask(5)
        assertEquals(TodoScreenState.EditTask(5), viewModel.currentScreenState())
        viewModel.cancel()
        assertEquals(TodoScreenState.Default, viewModel.currentScreenState())
    }

    @Test
    fun `selection mode starts with the long-pressed task ticked`() = runTest {
        viewModel.enterSelectionMode(3)
        assertEquals(TodoScreenState.SelectionMode(setOf(3)), viewModel.currentScreenState())
    }

    @Test
    fun `toggleSelection ticks and unticks`() = runTest {
        viewModel.enterSelectionMode()
        viewModel.toggleSelection(1)
        viewModel.toggleSelection(2)
        viewModel.toggleSelection(1)
        assertEquals(TodoScreenState.SelectionMode(setOf(2)), viewModel.currentScreenState())
    }

    @Test
    fun `toggleSelection outside selection mode is ignored`() = runTest {
        viewModel.toggleSelection(1)
        assertEquals(TodoScreenState.Default, viewModel.currentScreenState())
    }

    @Test
    fun `delete flow asks for confirmation then deletes`() = runTest {
        val a = repository.saveTask(Task(label = "A"))
        val b = repository.saveTask(Task(label = "B"))
        viewModel.uiState.test {
            viewModel.enterSelectionMode(a)
            viewModel.requestDeleteSelected()
            assertEquals(TodoScreenState.DeleteConfirmation(setOf(a)), expectMostRecentItem().screenState)

            viewModel.confirmDelete()
            val state = expectMostRecentItem()
            assertEquals(TodoScreenState.Default, state.screenState)
            assertEquals(listOf(b), state.tasks.map { it.taskId })
        }
    }

    @Test
    fun `requestDeleteSelected with nothing selected stays in selection mode`() = runTest {
        viewModel.enterSelectionMode()
        viewModel.requestDeleteSelected()
        assertEquals(TodoScreenState.SelectionMode(emptySet()), viewModel.currentScreenState())
    }

    @Test
    fun `cancelling the confirmation deletes nothing`() = runTest {
        val a = repository.saveTask(Task(label = "A"))
        viewModel.enterSelectionMode(a)
        viewModel.requestDeleteSelected()
        viewModel.cancel()
        assertEquals(1, repository.observeTasks().first().size)
        assertFalse(viewModel.currentScreenState() is TodoScreenState.DeleteConfirmation)
    }

    @Test
    fun `confirmDelete outside confirmation does nothing`() = runTest {
        val a = repository.saveTask(Task(label = "A"))
        viewModel.confirmDelete()
        assertEquals(listOf(a), repository.observeTasks().first().map { it.taskId })
    }

    @Test
    fun `pending tasks are listed before completed ones`() = runTest {
        repository.saveTask(Task(label = "done first", isDone = true))
        repository.saveTask(Task(label = "pending"))
        viewModel.uiState.test {
            val state = expectMostRecentItem()
            assertEquals(listOf("pending", "done first"), state.tasks.map { it.label })
            assertEquals(listOf("pending"), state.pending.map { it.label })
            assertEquals(listOf("done first"), state.completed.map { it.label })
        }
    }

    @Test
    fun `toggleSelectAll ticks everything then clears it`() = runTest {
        val a = repository.saveTask(Task(label = "A"))
        val b = repository.saveTask(Task(label = "B", isDone = true))
        viewModel.enterSelectionMode()
        viewModel.toggleSelectAll()
        assertEquals(TodoScreenState.SelectionMode(setOf(a, b)), viewModel.currentScreenState())
        viewModel.toggleSelectAll()
        assertEquals(TodoScreenState.SelectionMode(emptySet()), viewModel.currentScreenState())
    }

    @Test
    fun `toggleSelectAll outside selection mode is ignored`() = runTest {
        repository.saveTask(Task(label = "A"))
        viewModel.toggleSelectAll()
        assertEquals(TodoScreenState.Default, viewModel.currentScreenState())
    }

    @Test
    fun `requestDelete from the edit dialog asks for confirmation of that task`() = runTest {
        val a = repository.saveTask(Task(label = "A"))
        viewModel.startEditTask(a)
        viewModel.requestDelete(a)
        assertEquals(TodoScreenState.DeleteConfirmation(setOf(a)), viewModel.currentScreenState())
        viewModel.confirmDelete()
        assertTrue(repository.observeTasks().first().isEmpty())
        assertEquals(TodoScreenState.Default, viewModel.currentScreenState())
    }

    private suspend fun TasksViewModel.currentScreenState(): TodoScreenState {
        var result: TodoScreenState = TodoScreenState.Default
        uiState.test { result = expectMostRecentItem().screenState }
        return result
    }
}
