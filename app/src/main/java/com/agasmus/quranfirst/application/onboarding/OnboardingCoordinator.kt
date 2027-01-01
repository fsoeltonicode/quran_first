package com.agasmus.quranfirst.application.onboarding

import com.agasmus.quranfirst.domain.onboarding.OnboardingCapabilityProvider
import com.agasmus.quranfirst.domain.onboarding.OnboardingCapabilityStatus
import com.agasmus.quranfirst.domain.onboarding.OnboardingRepository
import com.agasmus.quranfirst.domain.onboarding.PermissionSettingsLauncher
import com.agasmus.quranfirst.domain.onboarding.SettingsLaunchResult
import kotlinx.coroutines.flow.Flow

class OnboardingCoordinator(
    private val repository: OnboardingRepository,
    private val capabilityProvider: OnboardingCapabilityProvider,
    private val permissionSettingsLauncher: PermissionSettingsLauncher,
) {
    fun onboardingCompleted(): Flow<Boolean> = repository.completionState()

    suspend fun completeOnboarding() = repository.markCompleted()

    fun capabilityStatus(): OnboardingCapabilityStatus = capabilityProvider.currentStatus()

    fun openUsageAccessSettings(): SettingsLaunchResult =
        permissionSettingsLauncher.openUsageAccessSettings()

    fun openDisplayOverOtherAppsSettings(): SettingsLaunchResult =
        permissionSettingsLauncher.openDisplayOverOtherAppsSettings()
}
