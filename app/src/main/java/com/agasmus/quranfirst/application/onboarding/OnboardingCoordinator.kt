package com.agasmus.quranfirst.application.onboarding

import com.agasmus.quranfirst.domain.onboarding.OnboardingRepository
import com.agasmus.quranfirst.navigation.StartDestination
import com.agasmus.quranfirst.navigation.StartDestinationResolver

class OnboardingCoordinator(
    private val repository: OnboardingRepository,
) {
    fun startDestination(): StartDestination =
        StartDestinationResolver.resolve(repository.isCompleted())

    fun completeOnboarding() {
        repository.markCompleted()
    }
}
