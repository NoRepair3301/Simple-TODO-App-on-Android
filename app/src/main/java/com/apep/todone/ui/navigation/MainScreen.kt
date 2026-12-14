package com.apep.todone.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.apep.todone.clock.ClockScreen
import com.apep.todone.clock.ClockViewModel
import com.apep.todone.focus.FocusScreen
import com.apep.todone.focus.FocusViewModel
import com.apep.todone.focus.PomodoroViewModel
import com.apep.todone.focus.TimerViewModel
import com.apep.todone.tasks.TasksScreen
import com.apep.todone.tasks.TasksViewModel
import com.apep.todone.ui.ToDoneViewModelFactory
import kotlinx.coroutines.launch

/**
 * Shell shown after onboarding: a [ToDoneHeader] above a swipeable pager holding the Tasks, Clock
 * and Focus screens. Each screen gets its own ViewModel from [ToDoneViewModelFactory].
 */
@Composable
fun MainScreen(modifier: Modifier = Modifier) {
    val destinations = TopLevelDestination.entries
    val pagerState = rememberPagerState(
        initialPage = TopLevelDestination.Tasks.ordinal,
        pageCount = { destinations.size },
    )
    val scope = rememberCoroutineScope()
    val focusViewModel = viewModel<FocusViewModel>(factory = ToDoneViewModelFactory)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        ToDoneHeader(
            current = destinations[pagerState.currentPage],
            onDestinationSelected = { destination ->
                scope.launch { pagerState.animateScrollToPage(destination.ordinal) }
            },
        )
        HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { page ->
            when (destinations[page]) {
                TopLevelDestination.Tasks ->
                    TasksScreen(
                        viewModel = viewModel<TasksViewModel>(factory = ToDoneViewModelFactory),
                        onFocusTask = { taskId ->
                            focusViewModel.focusOnTask(taskId)
                            scope.launch { pagerState.animateScrollToPage(TopLevelDestination.Focus.ordinal) }
                        },
                    )
                TopLevelDestination.Clock ->
                    ClockScreen(viewModel<ClockViewModel>(factory = ToDoneViewModelFactory))
                TopLevelDestination.Focus ->
                    FocusScreen(
                        viewModel = focusViewModel,
                        timerViewModel = viewModel<TimerViewModel>(factory = ToDoneViewModelFactory),
                        pomodoroViewModel = viewModel<PomodoroViewModel>(factory = ToDoneViewModelFactory),
                    )
            }
        }
    }
}
