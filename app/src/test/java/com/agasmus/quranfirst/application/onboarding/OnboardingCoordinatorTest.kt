package com.agasmus.quranfirst.application.onboarding

import com.agasmus.quranfirst.domain.onboarding.CapabilityState
import com.agasmus.quranfirst.domain.onboarding.OnboardingCapabilityProvider
import com.agasmus.quranfirst.domain.onboarding.OnboardingCapabilityStatus
import com.agasmus.quranfirst.domain.onboarding.OnboardingRepository
import com.agasmus.quranfirst.domain.onboarding.PermissionSettingsLauncher
import com.agasmus.quranfirst.domain.onboarding.SettingsLaunchResult
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OnboardingCoordinatorTest {
    @Test
    fun firstRunCompletionStateIsFalse() = runBlocking {
        val coordinator = coordinator(completed = false)
        assertEquals(false, coordinator.onboardingCompleted().first())
    }

    @Test
    fun completedOnboardingStateIsTrue() = runBlocking {
        val coordinator = coordinator(completed = true)
        assertEquals(true, coordinator.onboardingCompleted().first())
    }

    @Test
    fun completionIsDelegatedToRepository() = runBlocking {
        val repository = FakeOnboardingRepository(completed = false)
        val coordinator = coordinator(repository = repository)

        coordinator.completeOnboarding()

        assertTrue(repository.completed)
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
        repository: FakeOnboardingRepository = FakeOnboardingRepository(completed),
        status: OnboardingCapabilityStatus = OnboardingCapabilityStatus(
            CapabilityState.ACTION_REQUIRED,
            CapabilityState.ACTION_REQUIRED,
        ),
        launcher: FakeSettingsLauncher = FakeSettingsLauncher(),
    ) = OnboardingCoordinator(
        repository = repository,
        capabilityProvider = object : OnboardingCapabilityProvider {
            override fun currentStatus() = status
        },
        permissionSettingsLauncher = launcher,
    )

    private class FakeOnboardingRepository(var completed: Boolean) : OnboardingRepository {
        override fun completionState() = flowOf(completed)
        override suspend fun markCompleted() {
            completed = true
        }
    }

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
