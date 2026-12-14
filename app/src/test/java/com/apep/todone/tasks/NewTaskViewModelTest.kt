package com.apep.todone.tasks

import com.apep.todone.data.repository.TaskRepository
import com.apep.todone.domain.model.RecurringPeriod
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

class NewTaskViewModelTest {
    @get:Rule
    val mainRule = MainDispatcherRule()

    private lateinit var repository: TaskRepository
    private lateinit var viewModel: NewTaskViewModel

    @Before
    fun setUp() {
        repository = fakeTaskRepository()
        viewModel = NewTaskViewModel(repository)
    }

    @Test
    fun `starts empty and editable`() {
        val state = viewModel.state.value
        assertEquals(TaskDraft(), state.draft)
        assertTrue(state.isEditing)
        assertFalse(state.isFinished)
    }

    @Test
    fun `save inserts the task and finishes`() = runTest {
        viewModel.onLabelChange("Buy milk")
        viewModel.onDescriptionChange("2 litres")
        viewModel.toggleImportant()
        viewModel.save()

        val saved = repository.observeTasks().first().single()
        assertEquals("Buy milk", saved.label)
        assertEquals("2 litres", saved.description)
        assertTrue(saved.isImportant)
        assertTrue(viewModel.state.value.isFinished)
    }

    @Test
    fun `save with a blank label does nothing`() = runTest {
        viewModel.save()
        assertTrue(repository.observeTasks().first().isEmpty())
        assertFalse(viewModel.state.value.isFinished)
    }

    @Test
    fun `turning recurring on switches auto delete off and blocks it`() {
        viewModel.toggleAutoDelete()
        assertTrue(viewModel.state.value.draft.autoDeleteEnabled)
        viewModel.toggleRecurring()
        assertFalse(viewModel.state.value.draft.autoDeleteEnabled)
        viewModel.toggleAutoDelete()
        assertFalse(viewModel.state.value.draft.autoDeleteEnabled)
    }

    @Test
    fun `recurring period cycles only while recurring`() {
        viewModel.cycleRecurringPeriod()
        assertEquals(RecurringPeriod.DAILY, viewModel.state.value.draft.recurringPeriod)
        viewModel.toggleRecurring()
        viewModel.cycleRecurringPeriod()
        assertEquals(RecurringPeriod.WEEKLY, viewModel.state.value.draft.recurringPeriod)
        viewModel.cycleRecurringPeriod()
        viewModel.cycleRecurringPeriod()
        assertEquals(RecurringPeriod.DAILY, viewModel.state.value.draft.recurringPeriod)
    }

    @Test
    fun `closing an untouched dialog finishes immediately`() {
        viewModel.requestClose()
        assertTrue(viewModel.state.value.isFinished)
        assertFalse(viewModel.state.value.showDiscardConfirmation)
    }

    @Test
    fun `closing after typing asks for confirmation`() {
        viewModel.onLabelChange("x")
        viewModel.requestClose()
        assertTrue(viewModel.state.value.showDiscardConfirmation)
        assertFalse(viewModel.state.value.isFinished)
    }

    @Test
    fun `returning keeps the draft`() {
        viewModel.onLabelChange("x")
        viewModel.requestClose()
        viewModel.dismissDiscardConfirmation()
        assertFalse(viewModel.state.value.showDiscardConfirmation)
        assertEquals("x", viewModel.state.value.draft.label)
    }

    @Test
    fun `confirming the discard finishes without saving`() = runTest {
        viewModel.onLabelChange("x")
        viewModel.requestClose()
        viewModel.confirmDiscard()
        assertTrue(viewModel.state.value.isFinished)
        assertTrue(repository.observeTasks().first().isEmpty())
    }

    @Test
    fun `undoing every change makes closing silent again`() {
        viewModel.toggleImportant()
        viewModel.toggleImportant()
        assertFalse(viewModel.state.value.hasChanges)
    }
}
