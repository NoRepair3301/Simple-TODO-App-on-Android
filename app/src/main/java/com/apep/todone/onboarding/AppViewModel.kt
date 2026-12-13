package com.apep.todone.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apep.todone.data.preferences.OnboardingRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Which top-level part of the app is on screen. */
enum class AppStage { SPLASH, ONBOARDING, MAIN }

/**
 * Root ViewModel: shows the splash for [splashDurationMillis], then either the onboarding (first
 * launch) or the main Tasks / Clock / Focus shell.
 */
class AppViewModel(
    private val onboardingRepository: OnboardingRepository,
    private val splashDurationMillis: Long = DEFAULT_SPLASH_MILLIS,
) : ViewModel() {

    private val _stage = MutableStateFlow(AppStage.SPLASH)
    val stage: StateFlow<AppStage> = _stage.asStateFlow()

    init {
        viewModelScope.launch {
            delay(splashDurationMillis)
            _stage.value = if (onboardingRepository.isCompleted.first()) AppStage.MAIN else AppStage.ONBOARDING
        }
    }

    /** Called by the "Get Started" button: remembers the choice and enters the app. */
    fun completeOnboarding() {
        _stage.value = AppStage.MAIN
        viewModelScope.launch { onboardingRepository.markCompleted() }
    }

    companion object {
        const val DEFAULT_SPLASH_MILLIS = 1_200L
    }
}
