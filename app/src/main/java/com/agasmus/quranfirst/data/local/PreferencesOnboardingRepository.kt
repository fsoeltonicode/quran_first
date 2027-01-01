package com.agasmus.quranfirst.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.migrations.SharedPreferencesMigration
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.agasmus.quranfirst.domain.onboarding.OnboardingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private const val DATASTORE_NAME = "quran_first_preferences"
private const val LEGACY_SHARED_PREFERENCES_NAME = "quran_first_preferences"
private const val ONBOARDING_COMPLETED_NAME = "onboarding_completed"

private val ONBOARDING_COMPLETED = booleanPreferencesKey(ONBOARDING_COMPLETED_NAME)

private val Context.quranFirstDataStore: DataStore<Preferences> by preferencesDataStore(
    name = DATASTORE_NAME,
    produceMigrations = { context ->
        listOf(
            SharedPreferencesMigration(
                context = context,
                sharedPreferencesName = LEGACY_SHARED_PREFERENCES_NAME,
                keysToMigrate = setOf(ONBOARDING_COMPLETED_NAME),
            ),
        )
    },
)

class PreferencesOnboardingRepository(context: Context) : OnboardingRepository {
    private val dataStore = context.applicationContext.quranFirstDataStore

    override fun completionState(): Flow<Boolean> =
        dataStore.data.map { preferences -> preferences[ONBOARDING_COMPLETED] ?: false }

    override suspend fun markCompleted() {
        dataStore.edit { preferences ->
            preferences[ONBOARDING_COMPLETED] = true
        }
    }
}
