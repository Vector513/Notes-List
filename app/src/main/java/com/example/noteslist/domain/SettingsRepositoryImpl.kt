package com.example.noteslist.domain

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "app_settings")

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    context: Context
) : SettingsRepository {

    private val dataStore = context.dataStore

    override val stackSpacing: Flow<Float> = dataStore.data.map { prefs ->
        prefs[KEY_STACK_SPACING] ?: SettingsRepository.DEFAULT_STACK_SPACING
    }

    override val stackMaxVisible: Flow<Int> = dataStore.data.map { prefs ->
        prefs[KEY_STACK_MAX_VISIBLE] ?: SettingsRepository.DEFAULT_STACK_MAX_VISIBLE
    }

    override suspend fun setStackSpacing(dp: Float) {
        dataStore.edit { it[KEY_STACK_SPACING] = dp }
    }

    override suspend fun setStackMaxVisible(count: Int) {
        dataStore.edit { it[KEY_STACK_MAX_VISIBLE] = count }
    }

    companion object {
        private val KEY_STACK_SPACING = floatPreferencesKey("stack_spacing")
        private val KEY_STACK_MAX_VISIBLE = intPreferencesKey("stack_max_visible")
    }
}
