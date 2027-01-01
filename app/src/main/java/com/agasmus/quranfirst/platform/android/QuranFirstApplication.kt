package com.agasmus.quranfirst.platform.android

import android.app.Application
import com.agasmus.quranfirst.application.onboarding.OnboardingCoordinator
import com.agasmus.quranfirst.data.local.PreferencesOnboardingRepository
import com.agasmus.quranfirst.platform.android.permissions.AndroidOnboardingCapabilityProvider
import com.agasmus.quranfirst.platform.android.permissions.AndroidPermissionSettingsLauncher

class QuranFirstApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

class AppContainer(context: Application) {
    val onboardingCoordinator = OnboardingCoordinator(
        repository = PreferencesOnboardingRepository(context),
        capabilityProvider = AndroidOnboardingCapabilityProvider(context),
        permissionSettingsLauncher = AndroidPermissionSettingsLauncher(context),
    )
}
