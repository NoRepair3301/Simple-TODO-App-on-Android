package com.apep.todone.ui.navigation

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.apep.todone.onboarding.AppStage
import com.apep.todone.onboarding.AppViewModel
import com.apep.todone.onboarding.OnboardingScreen
import com.apep.todone.onboarding.SplashScreen
import com.apep.todone.ui.ToDoneViewModelFactory

/**
 * Root composable. Moves from splash to onboarding (first launch only) to the [MainScreen] shell
 * according to [AppViewModel.stage].
 */
@Composable
fun ToDoneApp(
    modifier: Modifier = Modifier,
    appViewModel: AppViewModel = viewModel(factory = ToDoneViewModelFactory),
) {
    val stage by appViewModel.stage.collectAsStateWithLifecycle()
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Crossfade(targetState = stage, label = "app-stage") { current ->
            when (current) {
                AppStage.SPLASH -> SplashScreen()
                AppStage.ONBOARDING -> OnboardingScreen(onGetStarted = appViewModel::completeOnboarding)
                AppStage.MAIN -> MainScreen()
            }
        }
    }
}
