package com.agasmus.quranfirst.data.local

import android.content.Context
import com.agasmus.quranfirst.domain.onboarding.OnboardingRepository

class PreferencesOnboardingRepository(context: Context) : OnboardingRepository {
    private val preferences = context.applicationContext.getSharedPreferences(
        PREFERENCES_NAME,
        Context.MODE_PRIVATE,
    )

    override fun isCompleted(): Boolean =
        preferences.getBoolean(ONBOARDING_COMPLETED, false)

    override fun markCompleted() {
        preferences.edit().putBoolean(ONBOARDING_COMPLETED, true).apply()
    }

    private companion object {
        const val PREFERENCES_NAME = "quran_first_preferences"
        const val ONBOARDING_COMPLETED = "onboarding_completed"
    }
}
