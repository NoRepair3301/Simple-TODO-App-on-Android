package com.apep.todone.tasks

import com.apep.todone.data.repository.TaskRepository
import com.apep.todone.domain.model.Task
import com.apep.todone.util.MainDispatcherRule
import com.apep.todone.util.fakeTaskRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class EditTaskViewModelTest {
    @get:Rule
    val mainRule = MainDispatcherRule()

    private lateinit var repository: TaskRepository
    private var taskId = 0L

    @Before
    fun setUp() = runTest {
        repository = fakeTaskRepository()
        taskId = repository.saveTask(Task(label = "Reply to emails", description = "Clients", isImportant = true))
    }

    private fun viewModel(id: Long = taskId) = EditTaskViewModel(repository, id)

    @Test
    fun `loads the task read only`() {
        val state = viewModel().state.value
        assertFalse(state.isLoading)
        assertFalse(state.isEditing)
        assertFalse(state.hasChanges)
        assertEquals("Reply to emails", state.draft.label)
        assertEquals("Clients", state.draft.description)
        assertTrue(state.draft.isImportant)
    }

    @Test
    fun `a missing task finishes the dialog`() {
        assertTrue(viewModel(id = 999).state.value.isFinished)
    }

    @Test
    fun `startEditing unlocks the fields`() {
        val vm = viewModel()
        vm.startEditing()
        assertTrue(vm.state.value.isEditing)
    }

    @Test
    fun `save writes the changes back to the same task`() = runTest {
        val vm = viewModel()
        vm.startEditing()
        vm.onLabelChange("Reply to all emails")
        assertTrue(vm.state.value.hasChanges)
        vm.save()

        val saved = repository.getTask(taskId)
        assertNotNull(saved)
        assertEquals("Reply to all emails", saved!!.label)
        assertEquals(taskId, saved.taskId)
        assertTrue(vm.state.value.isFinished)
    }

    @Test
    fun `save with a blank label is ignored`() = runTest {
        val vm = viewModel()
        vm.onLabelChange(" ")
        vm.save()
        assertEquals("Reply to emails", repository.getTask(taskId)!!.label)
        assertFalse(vm.state.value.isFinished)
    }

    @Test
    fun `toggleDone marks the task done immediately and closes`() = runTest {
        val vm = viewModel()
        vm.toggleDone()
        assertTrue(repository.getTask(taskId)!!.isDone)
        assertTrue(vm.state.value.isFinished)
    }

    @Test
    fun `toggleDone on a done task marks it not done`() = runTest {
        repository.setTaskDone(taskId, true)
        val vm = viewModel()
        vm.toggleDone()
        assertFalse(repository.getTask(taskId)!!.isDone)
    }

    @Test
    fun `closing with edits asks for confirmation and discarding leaves the task alone`() = runTest {
        val vm = viewModel()
        vm.toggleImportant()
        vm.requestClose()
        assertTrue(vm.state.value.showDiscardConfirmation)
        vm.confirmDiscard()
        assertTrue(vm.state.value.isFinished)
        assertTrue(repository.getTask(taskId)!!.isImportant)
    }

    @Test
    fun `closing without edits finishes silently`() {
        val vm = viewModel()
        vm.requestClose()
        assertTrue(vm.state.value.isFinished)
        assertFalse(vm.state.value.showDiscardConfirmation)
    }
}
