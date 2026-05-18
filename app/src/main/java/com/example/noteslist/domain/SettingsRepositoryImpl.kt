package com.example.noteslist.domain

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : SettingsRepository {

    override val stackSpacing: Flow<Float> = dataStore.data.map { prefs ->
        prefs[KEY_STACK_SPACING] ?: SettingsRepository.DEFAULT_STACK_SPACING
    }

    override val stackMaxVisible: Flow<Int> = dataStore.data.map { prefs ->
        prefs[KEY_STACK_MAX_VISIBLE] ?: SettingsRepository.DEFAULT_STACK_MAX_VISIBLE
    }

    override val isFirstLaunch: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[KEY_FIRST_LAUNCH_COMPLETED] != true
    }

    override suspend fun setStackSpacing(dp: Float) {
        dataStore.edit { it[KEY_STACK_SPACING] = dp }
    }

    override suspend fun setStackMaxVisible(count: Int) {
        dataStore.edit { it[KEY_STACK_MAX_VISIBLE] = count }
    }

    override suspend fun setFirstLaunchCompleted() {
        dataStore.edit { it[KEY_FIRST_LAUNCH_COMPLETED] = true }
    }

    companion object {
        private val KEY_STACK_SPACING = floatPreferencesKey("stack_spacing")
        private val KEY_STACK_MAX_VISIBLE = intPreferencesKey("stack_max_visible")
        private val KEY_FIRST_LAUNCH_COMPLETED = booleanPreferencesKey("first_launch_completed")
    }
}
