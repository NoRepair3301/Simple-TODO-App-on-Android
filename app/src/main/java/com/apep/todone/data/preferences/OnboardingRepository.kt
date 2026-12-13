package com.apep.todone.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Remembers whether the user has already seen the onboarding screens. */
interface OnboardingRepository {
    /** Emits `true` once onboarding has been completed. */
    val isCompleted: Flow<Boolean>

    /** Records that onboarding has been completed. */
    suspend fun markCompleted()
}

/** [OnboardingRepository] stored in Preferences DataStore. */
class DataStoreOnboardingRepository(
    private val dataStore: DataStore<Preferences>,
) : OnboardingRepository {

    override val isCompleted: Flow<Boolean> =
        dataStore.data.map { it[KEY_COMPLETED] ?: false }

    override suspend fun markCompleted() {
        dataStore.edit { it[KEY_COMPLETED] = true }
    }

    private companion object {
        val KEY_COMPLETED = booleanPreferencesKey("onboarding_completed")
    }
}
