package com.agasmus.quranfirst.domain.onboarding

enum class CapabilityState { READY, ACTION_REQUIRED, UNAVAILABLE }

data class OnboardingCapabilityStatus(
    val usageAccess: CapabilityState,
    val displayOverOtherApps: CapabilityState,
)

interface OnboardingCapabilityProvider {
    fun currentStatus(): OnboardingCapabilityStatus
}

enum class SettingsLaunchResult { REQUESTED, UNAVAILABLE }

interface PermissionSettingsLauncher {
    fun openUsageAccessSettings(): SettingsLaunchResult
    fun openDisplayOverOtherAppsSettings(): SettingsLaunchResult
}
