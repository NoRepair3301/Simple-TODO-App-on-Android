package com.apep.todone.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.apep.todone.ToDoneApplication
import com.apep.todone.clock.ClockViewModel
import com.apep.todone.clock.StopwatchViewModel
import com.apep.todone.focus.FocusViewModel
import com.apep.todone.focus.PomodoroViewModel
import com.apep.todone.focus.TimerViewModel
import com.apep.todone.onboarding.AppViewModel
import com.apep.todone.tasks.EditTaskViewModel
import com.apep.todone.tasks.NewTaskViewModel
import com.apep.todone.tasks.TasksViewModel

internal fun CreationExtras.application(): ToDoneApplication =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as ToDoneApplication

/**
 * Creates every ViewModel in the app. Register new ViewModels here and pull their dependencies
 * from `application().container`.
 *
 * Use with `viewModel(factory = ToDoneViewModelFactory)`.
 */
val ToDoneViewModelFactory: ViewModelProvider.Factory = viewModelFactory {
    initializer { AppViewModel(application().container.onboardingRepository) }
    initializer { TasksViewModel(application().container.taskRepository) }
    initializer { NewTaskViewModel(application().container.taskRepository) }
    initializer {
        FocusViewModel(application().container.taskRepository, application().container.presetRepository)
    }
    initializer { TimerViewModel(application().container.elapsedTimeSource) }
    initializer { PomodoroViewModel(application().container.elapsedTimeSource) }
    initializer { ClockViewModel(application().container.clockSource) }
    initializer { StopwatchViewModel(application().container.clockSource) }
}

/** Factory for an [EditTaskViewModel] bound to the task with [taskId]. */
fun editTaskViewModelFactory(taskId: Long): ViewModelProvider.Factory = viewModelFactory {
    initializer { EditTaskViewModel(application().container.taskRepository, taskId) }
}
