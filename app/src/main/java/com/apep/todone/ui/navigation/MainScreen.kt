package com.apep.todone.ui.navigation

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.apep.todone.clock.ClockScreen
import com.apep.todone.clock.ClockViewModel
import com.apep.todone.clock.StopwatchViewModel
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
    val clockViewModel = viewModel<ClockViewModel>(factory = ToDoneViewModelFactory)
    val clockFullScreen by clockViewModel.isFullScreen.collectAsStateWithLifecycle()
    val fullScreen = clockFullScreen && pagerState.currentPage == TopLevelDestination.Clock.ordinal
    SystemBarsEffect(hidden = fullScreen)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .then(if (fullScreen) Modifier else Modifier.statusBarsPadding().navigationBarsPadding()),
    ) {
        if (!fullScreen) {
            ToDoneHeader(
                current = destinations[pagerState.currentPage],
                onDestinationSelected = { destination ->
                    scope.launch { pagerState.animateScrollToPage(destination.ordinal) }
                },
            )
        }
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f),
            userScrollEnabled = !fullScreen,
        ) { page ->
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
                    ClockScreen(
                        viewModel = clockViewModel,
                        stopwatchViewModel = viewModel<StopwatchViewModel>(factory = ToDoneViewModelFactory),
                    )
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

/** Hides the status and navigation bars while [hidden], showing them again when it turns `false`. */
@Composable
private fun SystemBarsEffect(hidden: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    DisposableEffect(hidden) {
        val window = (view.context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        if (hidden) {
            controller?.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller?.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller?.show(WindowInsetsCompat.Type.systemBars())
        }
        onDispose { controller?.show(WindowInsetsCompat.Type.systemBars()) }
    }
}
