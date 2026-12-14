package com.apep.todone

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import com.apep.todone.clock.ClockSource
import com.apep.todone.clock.SystemClockSource
import com.apep.todone.data.local.ToDoneDatabase
import com.apep.todone.data.preferences.DataStoreOnboardingRepository
import com.apep.todone.data.preferences.DataStorePresetRepository
import com.apep.todone.data.preferences.OnboardingRepository
import com.apep.todone.data.preferences.PresetRepository
import com.apep.todone.data.repository.RoomTaskRepository
import com.apep.todone.data.repository.TaskRepository
import com.apep.todone.focus.ElapsedTimeSource
import com.apep.todone.focus.SystemElapsedTimeSource

private val Context.settingsDataStore by preferencesDataStore(name = "settings")

/**
 * Hand-rolled dependency container, created once by [ToDoneApplication].
 *
 * New repositories are added here and handed to ViewModels through
 * [com.apep.todone.ui.ToDoneViewModelFactory].
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    private val database: ToDoneDatabase by lazy { ToDoneDatabase.create(appContext) }

    val taskRepository: TaskRepository by lazy { RoomTaskRepository(database.taskDao()) }

    val presetRepository: PresetRepository by lazy { DataStorePresetRepository(appContext.settingsDataStore) }

    val elapsedTimeSource: ElapsedTimeSource = SystemElapsedTimeSource
    val clockSource: ClockSource by lazy { SystemClockSource(appContext) }

    val onboardingRepository: OnboardingRepository by lazy {
        DataStoreOnboardingRepository(appContext.settingsDataStore)
    }
}
