package com.apep.todone.onboarding

import com.apep.todone.data.preferences.OnboardingRepository
import com.apep.todone.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModelTest {
    @get:Rule
    val mainRule = MainDispatcherRule(kotlinx.coroutines.test.StandardTestDispatcher())

    private class FakeOnboardingRepository(completed: Boolean) : OnboardingRepository {
        private val state = MutableStateFlow(completed)
        override val isCompleted = state
        override suspend fun markCompleted() {
            state.value = true
        }
    }

    @Test
    fun `shows the splash first`() = runTest {
        val viewModel = AppViewModel(FakeOnboardingRepository(false), splashDurationMillis = 1_000)
        assertEquals(AppStage.SPLASH, viewModel.stage.value)
    }

    @Test
    fun `first launch goes to onboarding after the splash`() = runTest {
        val viewModel = AppViewModel(FakeOnboardingRepository(false), splashDurationMillis = 1_000)
        mainRule.dispatcher.scheduler.advanceTimeBy(999)
        assertEquals(AppStage.SPLASH, viewModel.stage.value)
        mainRule.dispatcher.scheduler.advanceUntilIdle()
        assertEquals(AppStage.ONBOARDING, viewModel.stage.value)
    }

    @Test
    fun `returning user skips onboarding`() = runTest {
        val viewModel = AppViewModel(FakeOnboardingRepository(true), splashDurationMillis = 1_000)
        mainRule.dispatcher.scheduler.advanceUntilIdle()
        assertEquals(AppStage.MAIN, viewModel.stage.value)
    }

    @Test
    fun `completing onboarding enters the app and is remembered`() = runTest {
        val repository = FakeOnboardingRepository(false)
        val viewModel = AppViewModel(repository, splashDurationMillis = 0)
        mainRule.dispatcher.scheduler.advanceUntilIdle()
        viewModel.completeOnboarding()
        mainRule.dispatcher.scheduler.advanceUntilIdle()
        assertEquals(AppStage.MAIN, viewModel.stage.value)
        assertTrue(repository.isCompleted.first())
    }
}
