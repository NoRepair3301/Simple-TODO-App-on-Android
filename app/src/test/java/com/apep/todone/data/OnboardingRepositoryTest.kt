package com.apep.todone.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.apep.todone.data.preferences.DataStoreOnboardingRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class OnboardingRepositoryTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @After
    fun tearDown() = scope.cancel()

    private fun repository() = DataStoreOnboardingRepository(
        PreferenceDataStoreFactory.create(scope = scope) { folder.newFile("prefs.preferences_pb") },
    )

    @Test
    fun `onboarding starts incomplete`() = runTest {
        assertFalse(repository().isCompleted.first())
    }

    @Test
    fun `markCompleted is remembered`() = runTest {
        val repository = repository()
        repository.markCompleted()
        assertTrue(repository.isCompleted.first())
    }
}
