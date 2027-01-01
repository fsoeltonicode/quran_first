package com.agasmus.quranfirst.application.onboarding

import com.agasmus.quranfirst.domain.onboarding.CapabilityState
import com.agasmus.quranfirst.domain.onboarding.OnboardingCapabilityProvider
import com.agasmus.quranfirst.domain.onboarding.OnboardingCapabilityStatus
import com.agasmus.quranfirst.domain.onboarding.OnboardingRepository
import com.agasmus.quranfirst.domain.onboarding.PermissionSettingsLauncher
import com.agasmus.quranfirst.domain.onboarding.SettingsLaunchResult
import com.agasmus.quranfirst.navigation.StartDestination
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OnboardingCoordinatorTest {
    @Test
    fun firstRunRoutesToOnboarding() {
        val coordinator = coordinator(completed = false)
        assertEquals(StartDestination.ONBOARDING, coordinator.startDestination())
    }

    @Test
    fun completedOnboardingRoutesToDashboard() {
        val coordinator = coordinator(completed = true)
        assertEquals(StartDestination.DASHBOARD, coordinator.startDestination())
    }

    @Test
    fun capabilityStatusComesFromPlatformPort() {
        val expected = OnboardingCapabilityStatus(
            usageAccess = CapabilityState.READY,
            displayOverOtherApps = CapabilityState.ACTION_REQUIRED,
        )
        val coordinator = coordinator(status = expected)
        assertEquals(expected, coordinator.capabilityStatus())
    }

    @Test
    fun settingsActionsAreDelegatedToPlatformPort() {
        val launcher = FakeSettingsLauncher()
        val coordinator = coordinator(launcher = launcher)
        coordinator.openUsageAccessSettings()
        coordinator.openDisplayOverOtherAppsSettings()
        assertTrue(launcher.usageSettingsOpened)
        assertTrue(launcher.overlaySettingsOpened)
    }

    private fun coordinator(
        completed: Boolean = false,
        status: OnboardingCapabilityStatus = OnboardingCapabilityStatus(
            CapabilityState.ACTION_REQUIRED,
            CapabilityState.ACTION_REQUIRED,
        ),
        launcher: FakeSettingsLauncher = FakeSettingsLauncher(),
    ) = OnboardingCoordinator(
        repository = object : OnboardingRepository {
            override fun isCompleted() = completed
            override fun markCompleted() = Unit
        },
        capabilityProvider = object : OnboardingCapabilityProvider {
            override fun currentStatus() = status
        },
        permissionSettingsLauncher = launcher,
    )

    private class FakeSettingsLauncher : PermissionSettingsLauncher {
        var usageSettingsOpened = false
        var overlaySettingsOpened = false

        override fun openUsageAccessSettings(): SettingsLaunchResult {
            usageSettingsOpened = true
            return SettingsLaunchResult.REQUESTED
        }

        override fun openDisplayOverOtherAppsSettings(): SettingsLaunchResult {
            overlaySettingsOpened = true
            return SettingsLaunchResult.REQUESTED
        }
    }
}
