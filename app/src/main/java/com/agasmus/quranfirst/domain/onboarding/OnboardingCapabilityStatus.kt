package com.agasmus.quranfirst.domain.onboarding

enum class CapabilityState { READY, ACTION_REQUIRED, UNAVAILABLE }

data class OnboardingCapabilityStatus(
    val usageAccess: CapabilityState,
    val displayOverOtherApps: CapabilityState,
)

interface OnboardingCapabilityProvider {
    fun currentStatus(): OnboardingCapabilityStatus
}

interface PermissionSettingsLauncher {
    fun openUsageAccessSettings()
    fun openDisplayOverOtherAppsSettings()
}
